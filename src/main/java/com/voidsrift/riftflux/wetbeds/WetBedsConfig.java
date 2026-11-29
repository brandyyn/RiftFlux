package com.voidsrift.riftflux.wetbeds;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for Wet Beds. Read while the coremod loads the config (the module switch and the darkening
 * option decide whether the render mixin loads), so this class must not touch Minecraft classes.
 */
public final class WetBedsConfig {
    public static final String CATEGORY = "wetbeds";

    /** You cannot respawn at a wet bed. */
    public static final int RESPAWN_BLOCK = 0;
    /** Wetness never stops respawning. */
    public static final int RESPAWN_ALLOW = 1;
    /** You respawn at a wet bed once; after that it stops working as a respawn point until it is dry. */
    public static final int RESPAWN_ONCE = 2;

    public static boolean enableModule = true;
    public static float wetDays = 1.0F;
    public static boolean preventSleep = true;
    public static int respawnMode = RESPAWN_BLOCK;
    public static String[] extraBedBlocks = {};
    public static String[] blacklist = {"totemic:totemicTipi", "totemic:dummyTotemicTipi"};
    public static boolean bumPee = true;
    public static boolean darkenWetBeds = true;
    public static float wetShade = 0.6F;

    private WetBedsConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Wet Beds: a bed that rain falls on (or that a More Creeps bum pees "
                + "on) gets wet. A wet bed cannot be slept in and, depending on RespawnMode, cannot be respawned at "
                + "(respawning needs the Respawn History module). Players whose respawn history holds the bed are told "
                + "\"My bed is wet...\". Nothing scans for rain: remembered respawn beds are checked when rain starts or "
                + "stops, when their chunk loads soon after rain, and when you respawn; beds are never chunk-loaded.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, true,
                "Master switch for Wet Beds. Off: no handlers, checks, network channel or rendering. Requires restart.");
        wetDays = config.getFloat("WetDays", CATEGORY, 1.0F, 0.0F, 30.0F,
                "Minecraft days (24000 ticks each) a bed stays wet after it was last rained or peed on. 0: wet only while "
                        + "rain is falling on it.");
        preventSleep = config.getBoolean("PreventSleep", CATEGORY, true,
                "Wet beds, and beds rain is falling on, cannot be slept in.");
        String mode = config.getString("RespawnMode", CATEGORY, "BLOCK",
                "BLOCK: you cannot respawn at a wet bed (Respawn History moves on to your previous point). ALLOW: wetness "
                        + "does not affect respawning. ONCE: you still respawn at a wet bed once, then it stops working as "
                        + "a respawn point until it is dry.",
                new String[]{"BLOCK", "ALLOW", "ONCE"});
        respawnMode = "ALLOW".equalsIgnoreCase(mode) ? RESPAWN_ALLOW
                : "ONCE".equalsIgnoreCase(mode) ? RESPAWN_ONCE : RESPAWN_BLOCK;
        extraBedBlocks = config.getStringList("ExtraBedBlocks", CATEGORY, new String[0],
                "Blocks (modid:name) treated as beds besides vanilla beds and every bed that extends them (for example "
                        + "Et Futurum beds). Unknown names match nothing.");
        blacklist = config.getStringList("Blacklist", CATEGORY,
                new String[]{"totemic:totemicTipi", "totemic:dummyTotemicTipi"},
                "Blocks (modid:name) that never get wet, even if they are beds. Unknown names match nothing.");
        bumPee = config.getBoolean("BumPee", CATEGORY, true,
                "A More Creeps bum peeing on a bed makes it wet.");
        darkenWetBeds = config.getBoolean("DarkenWetBeds", CATEGORY, true,
                "Client: wet vanilla-rendered beds (vanilla and beds drawn the same way) look darker. Requires restart.");
        wetShade = config.getFloat("WetShade", CATEGORY, 0.6F, 0.1F, 1.0F,
                "Client: colour multiplier for wet beds. Lower is darker.");
    }

    public static long wetTicks() {
        return (long) (wetDays * 24000.0F);
    }
}
