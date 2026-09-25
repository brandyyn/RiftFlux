package com.voidsrift.riftflux.rose;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ModItems;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.legacy.LegendGear;

public final class RiftRoseContent {
    public static Block riftRose;

    private static boolean preInited;
    private static boolean initialized;
    private static boolean recipesInitialized;

    private RiftRoseContent() {
    }

    public static void preInit() {
        if (preInited) {
            return;
        }
        preInited = true;
        if (!ModConfig.enableRiftRoses) {
            return;
        }

        riftRose = new BlockRiftRose();
        GameRegistry.registerBlock(riftRose, ItemBlock.class, "rift_rose");
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (riftRose == null) {
            return;
        }

    }

    public static void postInit() {
        if (recipesInitialized || riftRose == null) {
            return;
        }
        recipesInitialized = true;

        if (LegendGear.itemMagicPowder == null || LegendGear2.starDust == null) {
            return;
        }

        GameRegistry.addShapelessRecipe(
                new ItemStack(LegendGear.itemMagicPowder),
                new ItemStack(riftRose)
        );
        GameRegistry.addShapelessRecipe(
                new ItemStack(ModItems.starmetalLumps, 2),
                new ItemStack(LegendGear.itemMagicPowder),
                new ItemStack(LegendGear2.starDust, 1, 1),
                new ItemStack(riftRose)
        );
        GameRegistry.addShapelessRecipe(
                new ItemStack(ModItems.starmetalLumps, 3),
                new ItemStack(LegendGear.itemMagicPowder),
                new ItemStack(LegendGear2.starDust, 1, 4),
                new ItemStack(riftRose)
        );
    }
}
