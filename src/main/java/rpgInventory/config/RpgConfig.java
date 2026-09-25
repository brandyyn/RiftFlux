/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.config.Configuration
 */
package rpgInventory.config;

import com.voidsrift.riftflux.ModConfig;

public class RpgConfig {
    public static RpgConfig instance = new RpgConfig();
    public boolean render3D = true;
    public boolean useSpell = true;

    private RpgConfig() {
    }

    public void syncFromRiftFluxConfig() {
        this.render3D = ModConfig.rpgInventoryRender3DItems;
    }
}
