package com.voidsrift.riftflux.mist;

import net.minecraftforge.common.config.Configuration;

/** Configuration for the visual Overworld Mist module. */
public final class MistConfig {
    public static boolean enabled;
    public static boolean allowFogOverlap;
    public static float dayChance;
    public static float nightChance;
    /** Event fade-in duration in seconds. Zero makes the fade-in immediate. */
    public static float transitionInSeconds = 60.0F;
    /** Event fade-out duration in seconds. Zero makes the fade-out immediate. */
    public static float transitionOutSeconds = 60.0F;
    public static int[] heights = new int[] {125};

    private MistConfig() {}

    public static void load(Configuration config) {
        String category = "Mist";
        enabled = config.getBoolean("Enabled", category, true, "Enable visual Overworld mist events.");
        allowFogOverlap = config.getBoolean("AllowFogOverlap", category, false,
                "Allow mist and day/night/weather fog together. Otherwise an active fog event takes priority.");
        dayChance = config.getFloat("DayMistChancePercent", category, 15, 0, 100, "Chance per day for visual mist.");
        nightChance = config.getFloat("NightMistChancePercent", category, 15, 0, 100, "Chance per night for visual mist.");
        transitionInSeconds = config.getFloat("TransitionInSeconds", category, 60.0F, 0.0F, 120.0F,
                "How long the mist event takes to fade in, in seconds. Lower values are faster; 0 is immediate.");
        transitionOutSeconds = config.getFloat("TransitionOutSeconds", category, 60.0F, 0.0F, 120.0F,
                "How long the mist event takes to fade out, in seconds. Lower values are faster; 0 is immediate.");
        heights = config.get(category, "RandomMaximumMistHeights", new int[] {125},
                "Mist ceilings rolled once per event. Add multiple values, e.g. 125, 200. Each entry must be between 0 and 256.", 0, 256).getIntList();
        it.unimi.dsi.fastutil.ints.IntArrayList validHeights = new it.unimi.dsi.fastutil.ints.IntArrayList();
        for (int height : heights) {
            if (height >= 0 && height <= 256) validHeights.add(height);
            else cpw.mods.fml.common.FMLLog.warning("[RiftFlux] Ignoring out-of-range Mist ceiling: %d", height);
        }
        heights = validHeights.isEmpty() ? new int[] {125} : validHeights.toIntArray();
    }
}
