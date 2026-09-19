package me.cortex.voxy.client;

import me.cortex.voxy.commonImpl.abyss.AbyssUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class VoxyAbyssDebugScreenEntry implements DebugScreenEntry {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("voxy", "abyss_coords");

    @Override
    public void display(DebugScreenDisplayer lines, @Nullable Level level, @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
        if (level == null) return;

        var pos = Minecraft.getInstance().gameRenderer.mainCamera().blockPosition();
        int section = AbyssUtil.getSection(pos.getX());
        var abyss = AbyssUtil.toAbyss(pos.getX(), pos.getY());

        lines.addToGroup(ID, List.of("Abyss: " + (int) abyss.x() + " " + (int) abyss.y() + " " + pos.getZ() + " [" + AbyssUtil.getSectionName(section) + "]"));
    }
}
