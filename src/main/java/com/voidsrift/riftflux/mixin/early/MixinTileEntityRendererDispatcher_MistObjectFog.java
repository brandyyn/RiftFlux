package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies one uniform origin-distance mist factor to each world tile-entity renderer. */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class MixinTileEntityRendererDispatcher_MistObjectFog {
    @Inject(
            method = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDF)V",
            at = @At("HEAD")
    )
    private void riftflux$applyMistObjectFog(
            TileEntity tileEntity,
            double x,
            double y,
            double z,
            float partialTicks,
            CallbackInfo ci
    ) {
        // MistRenderer's world-pass gate keeps item/GUI tile previews out of this hook.
        MistRenderer.applyObjectFog(partialTicks, x, y, z);
    }

    @Inject(
            method = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDF)V",
            at = @At("RETURN")
    )
    private void riftflux$clearMistObjectFog(
            TileEntity tileEntity,
            double x,
            double y,
            double z,
            float partialTicks,
            CallbackInfo ci
    ) {
        MistRenderer.clearObjectFog();
    }
}
