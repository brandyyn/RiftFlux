/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.Loader
 *  net.minecraftforge.common.DimensionManager
 */
package diversity.configurations;

import com.voidsrift.riftflux.diversity.DiversityConfig;

public enum ConfigVillager {
    TICK_UNTIL_RANDOM_VILLAGER_BECOMES_CHIEF("5000"),
    REMOVE_VANILLA_SPAWN_EGG("true");

    private ConfigVillager(String value) {
    }

    public int getIntegerConfig() {
        return this == TICK_UNTIL_RANDOM_VILLAGER_BECOMES_CHIEF
                ? DiversityConfig.tickUntilRandomVillagerBecomesChief
                : 0;
    }

    public String getStringConfig() {
        return this == REMOVE_VANILLA_SPAWN_EGG
                ? Boolean.toString(DiversityConfig.removeVanillaSpawnEgg)
                : Integer.toString(DiversityConfig.tickUntilRandomVillagerBecomesChief);
    }

    public static void saveConfig(boolean isWorld) {
    }

    public static void loadConfig(boolean isWorld) {
    }
}
