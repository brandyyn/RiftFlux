package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.fishing.client.FishingClientController;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraftforge.common.MinecraftForge;

/** Bootstrap for RiftFlux's shadow-based fishing content. */
public final class FishingContent {
    public static ItemToontownFish toontownFish;

    private static boolean preInitialized;
    private static boolean initialized;
    private static boolean clientInitialized;

    private FishingContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableFishingModule;
    }

    public static void preInit() {
        if (preInitialized) {
            return;
        }
        preInitialized = true;
        if (!isEnabled()) {
            return;
        }

        FishingCatalog.configure(ModConfig.fishingFish, ModConfig.fishingRarityWeights);
        FishingWaterRules.configure(ModConfig.fishingWaterBlocks);
        FishingLootPools.configure(ModConfig.fishingLootPools);
        FishingEventRules.configure(ModConfig.fishingEventRules);
        toontownFish = new ItemToontownFish();
        GameRegistry.registerItem(toontownFish, "toontown_fish");
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!isEnabled()) {
            return;
        }

        FishingEvents events = new FishingEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
    }

    public static void serverStopping() {
        FishingServerController.clearAll();
    }

    public static void initClient() {
        if (clientInitialized) {
            return;
        }
        clientInitialized = true;
        if (!isEnabled()) {
            return;
        }
        FishingClientController.bootstrap();
    }
}
