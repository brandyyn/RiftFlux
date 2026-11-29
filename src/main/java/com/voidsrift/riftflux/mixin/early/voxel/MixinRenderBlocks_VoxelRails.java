package com.voidsrift.riftflux.mixin.early.voxel;

import com.voidsrift.riftflux.client.voxel.VoxelBlocks;
import net.minecraft.block.BlockRailBase;
import net.minecraft.client.renderer.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draws rails as 3D shapes when their texture has one. */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_VoxelRails {
    @Inject(method = "renderBlockMinecartTrack", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderVoxelRail(BlockRailBase rail, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (VoxelBlocks.renderRail((RenderBlocks) (Object) this, rail, x, y, z)) {
            cir.setReturnValue(true);
        }
    }
}
