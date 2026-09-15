package com.voidsrift.riftflux.vortex.hexxitgear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.block.BlockMoonlightVoidLotus;
import com.voidsrift.riftflux.vortex.hexxitgear.block.BlockVoidLotus;
import com.voidsrift.riftflux.vortex.hexxitgear.event.HexxitGearEvents;
import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import com.voidsrift.riftflux.vortex.hexxitgear.world.VoidLotusWorldGenerator;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraftforge.common.MinecraftForge;

/** RiftFlux-owned bootstrap for all former Hexxit Gear content. */
public final class HexxitGearContent {
    public static Block voidLotus;
    public static Block moonlightVoidLotus;

    private static boolean initialized;
    private static boolean clientInitialized;

    private HexxitGearContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableVortexGearModule;
    }

    public static void preInit() {
        if (!isEnabled()) {
            return;
        }
        voidLotus = new BlockVoidLotus()
                .setBlockName("hexxitgear.flora.voidlotus")
                .setBlockTextureName("riftflux:void_lotus");
        GameRegistry.registerBlock(voidLotus, "void_lotus");
        moonlightVoidLotus = new BlockMoonlightVoidLotus()
                .setBlockName("hexxitgear.flora.moonlightvoidlotus")
                .setBlockTextureName("riftflux:moonlight_void_lotus");
        GameRegistry.registerBlock(moonlightVoidLotus, "moonlight_void_lotus");
        HexxitGearItems.init();
    }

    public static void init() {
        if (!isEnabled() || initialized) {
            return;
        }
        initialized = true;

        HexxitGearEvents events = new HexxitGearEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        GameRegistry.registerWorldGenerator(
                new VoidLotusWorldGenerator(
                        voidLotus,
                        ModConfig.voidLotusBiomeWhitelist,
                        ModConfig.voidLotusBiomeBlacklist,
                        ModConfig.voidLotusDimensionWhitelist,
                        ModConfig.voidLotusDimensionBlacklist,
                        ModConfig.voidLotusGenerationRarity
                ),
                100
        );
        GameRegistry.registerWorldGenerator(
                new VoidLotusWorldGenerator(
                        moonlightVoidLotus,
                        ModConfig.moonlightVoidLotusBiomeWhitelist,
                        ModConfig.moonlightVoidLotusBiomeBlacklist,
                        ModConfig.moonlightVoidLotusDimensionWhitelist,
                        ModConfig.moonlightVoidLotusDimensionBlacklist,
                        ModConfig.moonlightVoidLotusGenerationRarity
                ),
                100
        );
    }

    public static void initClient() {
        if (!isEnabled() || clientInitialized) {
            return;
        }
        clientInitialized = true;
        com.voidsrift.riftflux.vortex.hexxitgear.client.HexxitGearClientEvents.init();
    }

    public static void postInit() {
        if (!isEnabled()) {
            return;
        }
        HexxitGearItems.registerRecipes();
    }
}
