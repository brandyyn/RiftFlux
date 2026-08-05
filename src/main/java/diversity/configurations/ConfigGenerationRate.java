/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.Loader
 *  net.minecraftforge.common.DimensionManager
 */
package diversity.configurations;

import com.voidsrift.riftflux.diversity.DiversityConfig;

public enum ConfigGenerationRate {
    MAXDISTANCEBETWEENVILLAGES(32),
    MINDISTANCEBETWEENVILLAGES(8),
    MAXDISTANCEBETWEENSTRUCTURES(32),
    MINDISTANCEBETWEENSTRUCTURES(8),
    MAXDISTANCEBETWEENCAVES(32),
    MINDISTANCEBETWEENCAVES(8);

    private ConfigGenerationRate(int config) {
    }

    private ConfigGenerationRate(String config) {
    }

    public int getIntegerConfig() {
        return DiversityConfig.getGenerationRate(this.name());
    }

    public static void saveConfig(boolean isWorld) {
    }

    public static void loadConfig(boolean isWorld) {
    }
}
