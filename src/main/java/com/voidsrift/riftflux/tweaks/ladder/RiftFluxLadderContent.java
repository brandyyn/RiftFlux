package com.voidsrift.riftflux.tweaks.ladder;

import cpw.mods.fml.common.registry.GameRegistry;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/**
 * Registers the ladder-related content for RiftFlux.
 */
public final class RiftFluxLadderContent {

    private RiftFluxLadderContent() {}

    public static Block floatingLadderBlock;

    public static Block extensionBlock() {
        return ModConfig.useVanillaHangingLadders ? Blocks.ladder : floatingLadderBlock;
    }

    /**
     * The block placed when a ladder item held as {@code held} extends the column containing {@code target}, or null.
     * Vanilla mode extends any BlockLadder column, vanilla or modded, with its own item. Separate mode extends any
     * ladder column with the Hanging Ladder item.
     */
    public static Block extensionFor(Block held, Block target) {
        // Most callers hold something that is not a ladder: the type check rejects them first.
        if (!(held instanceof BlockLadder)) return null;
        if (ModConfig.useVanillaHangingLadders) return target == held ? held : null;
        return held == floatingLadderBlock && target instanceof BlockLadder ? held : null;
    }

    /** Whether {@code block} continues a column started by {@code column} (same rules as {@link #extensionFor}). */
    public static boolean continuesColumn(Block block, Block column) {
        return ModConfig.useVanillaHangingLadders ? block == column : block instanceof BlockLadder;
    }

    public static void init() {
        if (!ModConfig.enableLaddersModule || ModConfig.useVanillaHangingLadders) return;
        if (floatingLadderBlock == null) {
            floatingLadderBlock = new BlockFloatingLadder();
            GameRegistry.registerBlock(floatingLadderBlock, "floating_ladder");
            GameRegistry.addShapelessRecipe(new ItemStack(floatingLadderBlock), Blocks.ladder);
        }
    }
}
