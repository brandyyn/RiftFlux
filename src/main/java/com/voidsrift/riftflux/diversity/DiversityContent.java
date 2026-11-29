package com.voidsrift.riftflux.diversity;

import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;
import diversity.Diversity;
import diversity.proxy.ClientProxy;
import diversity.proxy.ServerProxy;

public final class DiversityContent {
    private static final Diversity MODULE = new Diversity();
    private static boolean preInitialized;
    private static boolean initialized;
    private static boolean postInitialized;

    private DiversityContent() {
    }

    public static boolean isEnabled() {
        return DiversityConfig.enableDiversity;
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (!isEnabled() || preInitialized) {
            return;
        }
        preInitialized = true;
        DiversityConfig.syncEconomy(ModConfig.config);
        Diversity.instance = riftflux.instance;
        Diversity.proxy = FMLCommonHandler.instance().getSide() == Side.CLIENT
                ? new ClientProxy()
                : new ServerProxy();
        MODULE.preInit(event);
    }

    public static void init(FMLInitializationEvent event) {
        if (!isEnabled() || !preInitialized || initialized) {
            return;
        }
        initialized = true;
        MODULE.init(event);
    }

    public static void postInit(FMLPostInitializationEvent event) {
        if (!isEnabled() || !initialized || postInitialized) {
            return;
        }
        postInitialized = true;
        CavernLiquids.resolve();
        MODULE.postInit(event);
    }
}
