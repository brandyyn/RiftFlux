package com.voidsrift.riftflux.fairylights;

import com.voidsrift.riftflux.fairylights.config.Configurator;
import com.voidsrift.riftflux.fairylights.player.PlayerData;
import com.voidsrift.riftflux.fairylights.proxy.CommonProxy;
import com.voidsrift.riftflux.fairylights.world.FastenerWorldIndex;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Loader;

/**
 * Entry points for the integrated Fairy Lights module, invoked from RiftFlux's lifecycle.
 * Zero registration cost while disabled or when standalone {@code fairylights} is installed.
 */
public final class FairyLightsContent {
    private static boolean active;

    private FairyLightsContent() {
    }

    public static boolean isEnabled() {
        return FairyLightsConfig.enableModule;
    }

    public static boolean isActive() {
        return active;
    }

    public static void preInit() {
        active = false;
        if (!FairyLightsConfig.enableModule) {
            return;
        }
        if (Loader.isModLoaded("fairylights")) {
            FMLLog.warning("[RiftFlux] Standalone 'fairylights' mod detected; skipping integrated Fairy Lights module. "
                    + "Remove the standalone fairylights JAR to use RiftFlux's integrated module.");
            return;
        }
        active = true;
        Configurator.syncFromModuleConfig();
        FairyLights.proxy = FMLCommonHandler.instance().getSide().isClient()
                ? com.voidsrift.riftflux.fairylights.proxy.ClientProxyFactory.create()
                : new CommonProxy();
    }

    public static void init() {
        if (!active || FairyLights.proxy == null) {
            return;
        }
        FairyLights.proxy.initGUI();
        FairyLights.proxy.initBlocks();
        FairyLights.proxy.initItems();
        FairyLights.proxy.initCrafting();
        FairyLights.proxy.initEntities();
        FairyLights.proxy.initRenders();
        FairyLights.proxy.initHandlers();
        FairyLights.proxy.initNetwork();
        FairyLights.proxy.initEggs();
    }

    public static void postInit() {
        if (!active) {
            return;
        }
        try {
            Class.forName("shadersmod.client.Shaders");
            FairyLights.isShadersModInstalled = true;
        } catch (ClassNotFoundException ignored) {
            FairyLights.isShadersModInstalled = false;
        }
    }

    public static void serverStopping() {
        if (!active) {
            return;
        }
        PlayerData.clear();
        FastenerWorldIndex.clear();
    }
}
