package com.voidsrift.riftflux.rpginventory;

import addonArchmage.RpgArchmageAddon;
import addonBasic.RpgBaseAddon;
import addonMasters.RpgMastersAddon;
import addonDread.RpgDreadAddon;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import rpgInventory.RpgInventoryMod;
import rpgInventory.config.RpgItemTuning;
import rpgVanillaShields.RpgVanillaShields;

public final class RPGInventoryContent {
    private static boolean preInited;
    private static boolean initialized;
    private static boolean postInited;
    private static RpgInventoryMod core;
    private static RpgBaseAddon baseAddon;
    private static RpgArchmageAddon archmageAddon;
    private static RpgMastersAddon mastersAddon;
    private static RpgDreadAddon dreadAddon;
    private static RpgVanillaShields vanillaShields;

    private RPGInventoryContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableRpgInventoryModule;
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (!isEnabled() || preInited) {
            return;
        }
        preInited = true;
        riftflux.proxy.configureRpgInventoryProxies();

        core = new RpgInventoryMod();
        baseAddon = new RpgBaseAddon();
        archmageAddon = new RpgArchmageAddon();
        mastersAddon = new RpgMastersAddon();
        dreadAddon = new RpgDreadAddon();
        vanillaShields = new RpgVanillaShields();

        core.preInit(event);
        baseAddon.preInit(event);
        archmageAddon.preInit(event);
        mastersAddon.preInit(event);
        dreadAddon.preInit(event);
        vanillaShields.preInit(event);
        RpgItemTuning.applyConfiguredValues();
    }

    public static void init(FMLInitializationEvent event) {
        if (!isEnabled() || initialized) {
            return;
        }
        initialized = true;
        core.load(event);
        baseAddon.load(event);
        archmageAddon.load(event);
        mastersAddon.load(event);
        dreadAddon.load(event);
        vanillaShields.load(event);
    }

    public static void postInit(FMLPostInitializationEvent event) {
        if (!isEnabled() || postInited) {
            return;
        }
        postInited = true;
        core.postInit(event);
        dreadAddon.postInit(event);
    }

    public static void serverStopping(FMLServerStoppingEvent event) {
        if (isEnabled() && mastersAddon != null) {
            mastersAddon.onServerStopping(event);
        }
    }
}
