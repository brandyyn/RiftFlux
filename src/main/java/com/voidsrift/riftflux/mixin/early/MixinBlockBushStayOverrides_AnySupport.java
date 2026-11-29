package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RFPlantContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Relaxes stay checks for vanilla bushes that implement their own
 * canBlockStay method. Worldgen plants remain on their vanilla checks.
 */
@Mixin({
        BlockLilyPad.class,
        BlockMushroom.class,
        BlockNetherWart.class,
        BlockTallGrass.class
})
public abstract class MixinBlockBushStayOverrides_AnySupport {

    @Inject(method = "canBlockStay", at = @At("HEAD"), cancellable = true)
    private void riftflux$allowPlacedPlantStayOnAnyBlock(World world, int x, int y, int z,
                                                          CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.allowPlantsOnAnyBlock || world == null
                || (!RFPlantContext.isPlayerPlaced(world, x, y, z)
                && !RFPlantContext.isItemBlockPlacementCall())) {
            return;
        }

        // Keep the mushroom light rule unless its separate option is enabled.
        if (((Object) this) instanceof BlockMushroom
                && !com.voidsrift.riftflux.plants.MushroomSpread.ignoreLight()
                && world.getFullBlockLightValue(x, y, z) >= 13) {
            return;
        }

        Block ground = world.getBlock(x, y - 1, z);
        cir.setReturnValue(ground != null && ground != Blocks.air);
    }
}
