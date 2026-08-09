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
    public boolean DefaultRotation = true;
    public boolean lapisWeaponRepair = true;
    public boolean glovesFprendering = false;

    private RpgConfig() {
    }

    public void syncFromRiftFluxConfig() {
        this.render3D = ModConfig.rpgInventoryRender3DItems;
        this.DefaultRotation = ModConfig.rpgInventoryDefaultRotation;
        this.lapisWeaponRepair = ModConfig.rpgInventoryLapisJewelryRepairsWeapons;
        this.glovesFprendering = ModConfig.rpgInventoryExperimentalGloveRendering;
    }
}
