package com.voidsrift.riftflux;

import net.minecraft.world.World;

public class CommonProxy {
    public void configureRpgInventoryProxies() {
        rpgInventory.RpgInventoryMod.proxy = new rpgInventory.handlers.proxy.CommonProxy();
        addonBasic.RpgBaseAddon.proxy = new addonBasic.ServerProxy();
        addonArchmage.RpgArchmageAddon.proxy = new addonArchmage.MSCommonProxy();
        addonMasters.RpgMastersAddon.proxy = new addonMasters.RBCommonProxy();
        addonDread.RpgDreadAddon.proxy = new addonDread.ServerProxy();
        rpgVanillaShields.RpgVanillaShields.proxy = new rpgVanillaShields.CommonProxy();
    }

    public net.mcft.copy.betterstorage.proxy.CommonProxy createBetterStorageProxy() {
        return new net.mcft.copy.betterstorage.proxy.CommonProxy();
    }

    public void preInitClientFeatures() { /* no-op on server */ }

    public void initClientFeatures() { /* no-op on server */ }
    
    public boolean isJumpKeyDown() {
        return false;
    }

    public void openPaintingSelectorScreen() {
        // no-op on server
    }

    public void applyBlessingSync(String blessing, boolean hasSource, int x, int y, int z, int dim) {
        // no-op on server
    }

    public void applyToroHealthDamage(int entityId, int damage) {
        // no-op on server
    }

    public void applyRespawnDelaySync(long remainingMs) {
        // no-op on server
    }

    public void applyFenceOverrideSync(boolean fullSync, int dimensionId, boolean enabled, int[] coordinates) {
        // no-op on server
    }

    public void applyCrossedPlantFacingSync(int dimensionId, int x, int y, int z, int facing) {
        // no-op on server
    }

    public void applyCelestialFogEventSync(int dimensionId, boolean dayFog, boolean nightFog, boolean weatherFog) {
        // no-op on server
    }

    public void spawnBubbleWandSuds(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
    ) {
        // no-op on server
    }
}
