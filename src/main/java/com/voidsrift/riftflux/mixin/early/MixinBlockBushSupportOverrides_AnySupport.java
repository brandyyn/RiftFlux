package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RFPlantContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDeadBush;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockStem;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Relaxes support checks on vanilla BlockBush subclasses that override
 * BlockBush.canPlaceBlockOn, without changing their world-generation rules.
 */
@Mixin({
        BlockCrops.class,
        BlockDeadBush.class,
        BlockLilyPad.class,
        BlockMushroom.class,
        BlockNetherWart.class,
        BlockStem.class
})
public abstract class MixinBlockBushSupportOverrides_AnySupport {

    @Inject(method = "canPlaceBlockOn", at = @At("HEAD"), cancellable = true)
    private void riftflux$allowPlacementSupportOnAnyBlock(Block ground,
                                                           CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.allowPlantsOnAnyBlock
                || !RFPlantContext.isItemBlockPlacementCall()
                || ground == null
                || ground == Blocks.air) {
            return;
        }

        cir.setReturnValue(true);
    }
}
