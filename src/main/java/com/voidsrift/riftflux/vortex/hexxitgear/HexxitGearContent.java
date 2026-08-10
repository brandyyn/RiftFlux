package com.voidsrift.riftflux.vortex.hexxitgear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.block.BlockHexbiscus;
import com.voidsrift.riftflux.vortex.hexxitgear.event.HexxitGearEvents;
import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import com.voidsrift.riftflux.vortex.hexxitgear.world.HexbiscusWorldGenerator;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraftforge.common.MinecraftForge;

/** RiftFlux-owned bootstrap for all former Hexxit Gear content. */
public final class HexxitGearContent {
    public static Block hexbiscus;

    private static boolean initialized;
    private static boolean clientInitialized;

    private HexxitGearContent() {
    }

    public static void preInit() {
        hexbiscus = new BlockHexbiscus()
                .setBlockName("hexxitgear.flora.hexbiscus")
                .setBlockTextureName("riftflux:hexxitgear/hexbiscus");
        GameRegistry.registerBlock(hexbiscus, "hexbiscus");
        HexxitGearItems.init();
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        HexxitGearEvents events = new HexxitGearEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        GameRegistry.registerWorldGenerator(
                new HexbiscusWorldGenerator(ModConfig.hexbiscusDimensionBlacklist),
                100
        );
    }

    public static void initClient() {
        if (clientInitialized) {
            return;
        }
        clientInitialized = true;
        com.voidsrift.riftflux.vortex.hexxitgear.client.HexxitGearClientEvents.init();
    }

    public static void postInit() {
        HexxitGearItems.registerRecipes();
    }
}
