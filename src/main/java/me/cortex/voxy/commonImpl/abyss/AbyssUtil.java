package me.cortex.voxy.commonImpl.abyss;

// Coordinate helpers for the Mine in Abyss layer stacking, originally written by semyon422
public class AbyssUtil {
    // Each abyss section is a 16384 wide strip of world x, stacked 480 blocks apart when rendered
    private static final int SECTION_WIDTH = 16384;
    private static final int SECTION_HEIGHT = 480;

    private static final String[] SECTION_NAMES = {
            "L0/L1S1",
            "L1S2",
            "L1S3",
            "L1S4/L2S1",
            "L2S2",
            "L2S3/L3S1",
            "L3S2",
            "L3S3",
            "L3S4/L4S1",
            "L4S2",
            "L4S3",
            "L4S4",
            "L4S5/L5S1",
            "L5S2",
            "L5S3",
    };

    public static int getSection(double x) {
        return (int) (x / SECTION_WIDTH + 0.5);
    }

    public static String getSectionName(int section) {
        if (section < 0 || section >= SECTION_NAMES.length) return "";
        return SECTION_NAMES[section];
    }

    // Sections past L1S4 receive no natural sky light
    public static boolean isDeepSection(int section) {
        return section > 3;
    }

    public static boolean isDeepSection(double x) {
        return isDeepSection(getSection(x));
    }

    public record Coords(double x, double y) {}

    public static Coords toAbyss(double x, double y) {
        int section = getSection(x);
        double localX = SECTION_WIDTH * ((x / SECTION_WIDTH + 0.5) % 1 - 0.5);
        return new Coords(localX, y - section * SECTION_HEIGHT);
    }
}
