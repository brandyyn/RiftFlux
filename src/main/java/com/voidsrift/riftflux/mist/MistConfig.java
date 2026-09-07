package com.voidsrift.riftflux.mist;

import net.minecraftforge.common.config.Configuration;

/** Configuration for the visual Overworld Mist module. */
public final class MistConfig {
    public static boolean enabled;
    public static boolean paintings;
    public static boolean allowFogOverlap;
    public static float dayChance;
    public static float nightChance;
    public static int maxHeight;
    public static int[] heights = new int[0];

    private MistConfig() {}

    public static void load(Configuration config) {
        String category = "Mist";
        enabled = config.getBoolean("Enabled", category, true, "Enable visual Overworld mist events.");
        paintings = config.getBoolean("Paintings", category, true, "Include Misty World paintings in the painting selector. Requires restart.");
        allowFogOverlap = config.getBoolean("AllowFogOverlap", category, false,
                "Allow mist and day/night/weather fog together. Otherwise an active fog event takes priority.");
        dayChance = config.getFloat("DayMistChancePercent", category, 15, 0, 100, "Chance per day for visual mist.");
        nightChance = config.getFloat("NightMistChancePercent", category, 15, 0, 100, "Chance per night for visual mist.");
        maxHeight = config.getInt("MaximumMistHeight", category, 125, 0, 256,
                "Mist ceiling when RandomMaximumMistHeights is empty.");
        heights = config.get(category, "RandomMaximumMistHeights", new int[0],
                "Optional ceilings rolled once per mist event, e.g. 125, 200. Each entry must be between 0 and 256.", 0, 256).getIntList();
        it.unimi.dsi.fastutil.ints.IntArrayList validHeights = new it.unimi.dsi.fastutil.ints.IntArrayList();
        for (int height : heights) {
            if (height >= 0 && height <= 256) validHeights.add(height);
            else cpw.mods.fml.common.FMLLog.warning("[RiftFlux] Ignoring out-of-range Mist ceiling: %d", height);
        }
        heights = validHeights.toIntArray();
    }
}
