package com.voidsrift.riftflux.mixin.early.voxel;

import com.voidsrift.riftflux.client.voxel.VoxelBlocks;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draws vines (render type 20, vanilla and modded) as 3D shapes when their texture has one. */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_VoxelVines {
    @Inject(method = "renderBlockVine", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderVoxelVine(Block vine, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (VoxelBlocks.renderVine((RenderBlocks) (Object) this, vine, x, y, z)) {
            cir.setReturnValue(true);
        }
    }
}
