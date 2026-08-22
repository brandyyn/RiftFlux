package com.voidsrift.riftflux.sparklestone;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraftforge.common.MinecraftForge;

public final class SparklestoneContent {
    public static Block sparklestone;
    public static Block volcanicSparklestone;
    public static Block sparklestoneTile;
    public static Block sparklestoneBricks;
    public static Block sparklestoneShingles;

    private static boolean preInited;
    private static boolean clientInited;

    private SparklestoneContent() {
    }

    public static void preInit() {
        if (preInited) {
            return;
        }
        preInited = true;

        sparklestone = new BlockSparklestone("sparklestone", "Sparklestone_base");
        volcanicSparklestone = new BlockSparklestone(
                "sparklestone.volcanic",
                "Sparklestone_volcanic"
        );
        sparklestoneTile = new BlockSparklestone("sparklestone.tile", "Sparklestone_tile");
        sparklestoneBricks = new BlockSparklestone(
                "sparklestone.bricks",
                "Sparklestone_bricks"
        );
        sparklestoneShingles = new BlockSparklestone(
                "sparklestone.shingles",
                "Sparklestone_shingles"
        );

        GameRegistry.registerBlock(sparklestone, "sparklestone");
        GameRegistry.registerBlock(volcanicSparklestone, "volcanic_sparklestone");
        GameRegistry.registerBlock(sparklestoneTile, "sparklestone_tile");
        GameRegistry.registerBlock(sparklestoneBricks, "sparklestone_bricks");
        GameRegistry.registerBlock(sparklestoneShingles, "sparklestone_shingles");
        MinecraftForge.EVENT_BUS.register(new SparklestoneEvents());
    }

    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;

        SparklestoneRenderIds.sparklestoneRenderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(
                new RenderSparklestone(SparklestoneRenderIds.sparklestoneRenderId)
        );
    }
}
