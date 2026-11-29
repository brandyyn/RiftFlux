package com.voidsrift.riftflux.mixin.early.voxel;

import com.voidsrift.riftflux.client.voxel.VoxelBlocks;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draws ladders as 3D shapes when their texture has one. */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_VoxelLadders {
    @Inject(method = "renderBlockLadder", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderVoxelLadder(Block ladder, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (VoxelBlocks.renderLadder((RenderBlocks) (Object) this, ladder, x, y, z)) {
            cir.setReturnValue(true);
        }
    }
}
