package com.voidsrift.riftflux.tweaks.ladder;

import cpw.mods.fml.common.registry.GameRegistry;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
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

    public static void init() {
        if (!ModConfig.enableLaddersModule || ModConfig.useVanillaHangingLadders) return;
        if (floatingLadderBlock == null) {
            floatingLadderBlock = new BlockFloatingLadder();
            GameRegistry.registerBlock(floatingLadderBlock, "floating_ladder");
            GameRegistry.addShapelessRecipe(new ItemStack(floatingLadderBlock), Blocks.ladder);
        }
    }
}
