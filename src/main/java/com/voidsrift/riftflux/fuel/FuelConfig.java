package com.voidsrift.riftflux.fuel;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for fuel burn times. Read while the coremod loads the config, so this class must not touch
 * Minecraft classes.
 */
public final class FuelConfig {
    public static final String CATEGORY = "fuel";

    public static double burnTimeMultiplier = 1.0D;
    public static String[] customBurnTimes = new String[0];
    public static String[] blacklist = new String[0];

    private FuelConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Burn times of every furnace fuel, vanilla and modded. Applies wherever "
                + "TileEntityFurnace.getItemBurnTime is used, which includes many modded generators and furnaces; mods with "
                + "their own fuel tables are unaffected. 200 ticks smelts one item. Requires restart to enable or disable.");
        burnTimeMultiplier = config.get(CATEGORY, "BurnTimeMultiplier", 1.0D,
                "Multiplier for every fuel's burn time. 0.5 = half as long, 2.0 = twice as long, 1.0 = vanilla. "
                        + "Fuels never drop below 1 tick.", 0.01D, 100.0D).getDouble();
        customBurnTimes = config.getStringList("CustomBurnTimes", CATEGORY, new String[0],
                "Items with an exact burn time in ticks, ignoring the multiplier. Format: match|ticks. match accepts "
                        + "modid:item, modid:item:meta, or ore:name. Example: minecraft:coal:1|800. 0 = not a fuel; "
                        + "items that are not normally fuel become fuel. The Blacklist takes precedence.");
        blacklist = config.getStringList("Blacklist", CATEGORY, new String[0],
                "Items whose burn time is never changed (vanilla/mod value). Format: modid:item, modid:item:meta, or ore:name.");
    }

    public static boolean isActive() {
        return burnTimeMultiplier != 1.0D || customBurnTimes.length > 0 || blacklist.length > 0;
    }
}
