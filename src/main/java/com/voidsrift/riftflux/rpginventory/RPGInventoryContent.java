package com.voidsrift.riftflux.rpginventory;

import addonArchmage.RpgArchmageAddon;
import addonBasic.RpgBaseAddon;
import addonMasters.RpgMastersAddon;
import addonDread.RpgDreadAddon;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.util.CreativeTabRegistry;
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
        if (!isEnabled()) {
            unregisterCreativeTabs();
            return;
        }
        if (preInited) {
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

        // Register distinct RPGInventory storage types before Baubles' item
        // icons are stitched. BaubleSlotTypeMappings controls cross-family
        // item acceptance without merging slot identities.
        RpgInventoryBaubleBridge.ensureDedicatedSlotTypes();

        core.preInit(event);
        baseAddon.preInit(event);
        archmageAddon.preInit(event);
        mastersAddon.preInit(event);
        dreadAddon.preInit(event);
        vanillaShields.preInit(event);
        RpgItemTuning.applyConfiguredValues();
    }

    public static void unregisterCreativeTabs() {
        CreativeTabRegistry.unregister(RpgInventoryMod.tab);
        CreativeTabRegistry.unregister(RpgBaseAddon.tab);
        CreativeTabRegistry.unregister(RpgArchmageAddon.tab);
        CreativeTabRegistry.unregister(RpgMastersAddon.tab);
        CreativeTabRegistry.unregister(RpgDreadAddon.tab);
        CreativeTabRegistry.unregister(RpgVanillaShields.tab);
        RpgInventoryMod.tab = null;
        RpgBaseAddon.tab = null;
        RpgArchmageAddon.tab = null;
        RpgMastersAddon.tab = null;
        RpgDreadAddon.tab = null;
        RpgVanillaShields.tab = null;
    }

    public static void init(FMLInitializationEvent event) {
        if (!isEnabled() || initialized) {
            return;
        }
        initialized = true;
        core.load(event);
        // Baubles may apply its saved/configured assignment list during
        // initialization. Re-assert private RPG slots before resolving their
        // canonical indexes so they cannot disappear from the live registry.
        RpgInventoryBaubleBridge.ensureDedicatedSlotTypes();
        RpgInventoryBaubleBridge.removeNativeAccessorySlots();
        RpgInventoryBaubleBridge.refreshSlotIndexes();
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
        RpgInventoryBaubleBridge.ensureDedicatedSlotTypes();
        RpgInventoryBaubleBridge.removeNativeAccessorySlots();
        RpgInventoryBaubleBridge.refreshSlotIndexes();
        core.postInit(event);
        dreadAddon.postInit(event);
    }

    public static void serverStopping(FMLServerStoppingEvent event) {
        if (isEnabled() && mastersAddon != null) {
            mastersAddon.onServerStopping(event);
        }
    }
}
