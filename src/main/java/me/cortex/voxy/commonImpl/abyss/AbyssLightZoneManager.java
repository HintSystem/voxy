package me.cortex.voxy.commonImpl.abyss;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import me.cortex.voxy.common.Logger;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Sky light overrides read from config/voxy_mia_light_zones.json, a json array of box or circle zones
public class AbyssLightZoneManager {
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("voxy_mia_light_zones.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type ENTRY_LIST = new TypeToken<ArrayList<Entry>>() {}.getType();

    // Replaced wholesale on reload since ingest and render threads read it concurrently
    private static volatile List<Zone> zones = List.of();

    private interface Zone {
        boolean contains(int x, int y, int z);
        int lightLevel();
    }

    private record BoxZone(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, int lightLevel) implements Zone {
        @Override
        public boolean contains(int x, int y, int z) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
        }
    }

    private record CircleZone(int centerX, int centerZ, int minY, int maxY, int radius, int lightLevel) implements Zone {
        @Override
        public boolean contains(int x, int y, int z) {
            if (y < minY || y > maxY) return false;
            long dx = x - centerX;
            long dz = z - centerZ;
            return dx * dx + dz * dz <= (long) radius * radius;
        }
    }

    private static class Entry {
        String type;
        String name;
        int x1, y1, z1;
        int x2, y2, z2;
        int x, z;
        int yMin, yMax;
        int radius;
        int lightLevel;
    }

    public static void loadConfig() {
        if (!Files.exists(CONFIG_PATH)) {
            createDefaultConfig();
            zones = List.of();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            List<Entry> entries = GSON.fromJson(reader, ENTRY_LIST);
            var loaded = new ArrayList<Zone>();
            if (entries != null) {
                for (var entry : entries) {
                    loaded.add(toZone(entry));
                }
            }
            zones = List.copyOf(loaded);
            Logger.info("Loaded " + loaded.size() + " abyss light zones");
        } catch (Exception e) {
            Logger.error("Failed to load " + CONFIG_PATH.getFileName(), e);
        }
    }

    private static Zone toZone(Entry entry) {
        if ("circle".equalsIgnoreCase(entry.type)) {
            return new CircleZone(entry.x, entry.z, entry.yMin, entry.yMax, entry.radius, clamp(entry.lightLevel));
        }
        return new BoxZone(
                Math.min(entry.x1, entry.x2), Math.min(entry.y1, entry.y2), Math.min(entry.z1, entry.z2),
                Math.max(entry.x1, entry.x2), Math.max(entry.y1, entry.y2), Math.max(entry.z1, entry.z2),
                clamp(entry.lightLevel)
        );
    }

    private static int clamp(int lightLevel) {
        return Math.max(0, Math.min(15, lightLevel));
    }

    private static void createDefaultConfig() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, "[]");
        } catch (IOException e) {
            Logger.error("Failed to create " + CONFIG_PATH.getFileName(), e);
        }
    }

    // Returns -1 when the position is outside every zone
    public static int getZoneLightLevel(int x, int y, int z) {
        for (var zone : zones) {
            if (zone.contains(x, y, z)) {
                return zone.lightLevel();
            }
        }
        return -1;
    }
}
