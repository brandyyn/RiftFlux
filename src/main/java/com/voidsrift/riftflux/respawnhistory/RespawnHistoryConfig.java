package com.voidsrift.riftflux.respawnhistory;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for Respawn History. Read while the coremod loads the config (the module switch decides whether
 * its mixins load), so this class must not touch Minecraft classes.
 */
public final class RespawnHistoryConfig {
    public static final String CATEGORY = "respawnhistory";

    public static boolean enableModule = true;
    public static int maxPoints = 4;

    private RespawnHistoryConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Respawn History: remembers the last respawn points you set (beds, "
                + "lit campfires, /spawnpoint) together with the block that was there. When you die you respawn at the "
                + "newest one that still works: a campfire must still be lit, a bed must still be the same block (and "
                + "not wet, with the Wet Beds module). Points whose block is gone are forgotten; points that only fail "
                + "for now (unlit campfire, wet or blocked bed) are kept and skipped.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, true,
                "Master switch for Respawn History. Off: vanilla single respawn point. Requires restart.");
        maxPoints = config.getInt("MaxPoints", CATEGORY, 4, 1, 16,
                "How many respawn points are remembered per player, newest first.");
    }
}
