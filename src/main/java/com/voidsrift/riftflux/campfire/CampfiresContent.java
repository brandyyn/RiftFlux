package com.voidsrift.riftflux.campfire;

import com.voidsrift.riftflux.campfire.common.CommonProxy;
import cpw.mods.fml.common.FMLCommonHandler;

/**
 * Entry points for the Campfires module (port of Campfire Backport), called from RiftFlux's lifecycle in place of the
 * standalone mod's {@code @Mod} class. Nothing registers while the module is off.
 */
public final class CampfiresContent {
    /** Null while the module is off. */
    public static CommonProxy proxy;

    private CampfiresContent() {
    }

    public static boolean isEnabled() {
        return CampfiresConfig.enableModule;
    }

    public static void preInit() {
        if (!isEnabled()) {
            return;
        }
        proxy = FMLCommonHandler.instance().getSide().isClient()
                ? com.voidsrift.riftflux.campfire.client.ClientProxyFactory.create()
                : new CommonProxy();
        proxy.preInit();
    }

    public static void init() {
        if (proxy != null) {
            proxy.init();
        }
    }

    public static void postInit() {
        if (proxy != null) {
            proxy.postInit();
        }
    }

    public static void loadComplete() {
        if (proxy != null) {
            proxy.loadComplete();
        }
    }
}
