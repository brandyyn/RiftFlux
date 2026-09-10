package com.voidsrift.riftflux.mixin.early;

import gravestone.block.BlockGSGraveStone;
import gravestone.block.BlockGSMemorial;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prevents snow layers from being placed on gravestones and memorials. */
@Mixin(BlockSnow.class)
public abstract class MixinBlockSnow_NoGravestoneSnow {

    @Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
    private void riftflux$rejectGravestoneSnow(World world, int x, int y, int z,
                                               CallbackInfoReturnable<Boolean> cir) {
        // Walk through existing snow layers so old/externally placed layers
        // cannot be stacked into a snow cap on a gravestone or memorial.
        int supportY = y - 1;
        for (int layers = 0; layers < 8 && world.getBlock(x, supportY, z) == Blocks.snow_layer; layers++) {
            supportY--;
        }

        Block support = world.getBlock(x, supportY, z);
        if (support instanceof BlockGSGraveStone || support instanceof BlockGSMemorial) {
            cir.setReturnValue(false);
        }
    }
}
