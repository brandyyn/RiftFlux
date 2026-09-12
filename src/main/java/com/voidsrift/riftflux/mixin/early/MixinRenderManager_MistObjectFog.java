package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies one uniform origin-distance mist factor to each world entity renderer. */
@Mixin(RenderManager.class)
public abstract class MixinRenderManager_MistObjectFog {
    @Inject(
            method = "func_147939_a(Lnet/minecraft/entity/Entity;DDDFFZ)Z",
            at = @At("HEAD")
    )
    private void riftflux$applyMistObjectFog(
            Entity entity,
            double x,
            double y,
            double z,
            float yaw,
            float partialTicks,
            boolean renderOutlines,
            CallbackInfoReturnable<Boolean> cir
    ) {
        // MistRenderer's world-pass gate keeps RenderManager's inventory/player preview
        // path completely untouched.
        // Hats use the shared radial distance/color path, with their texture alpha kept
        // intact so the custom entity alpha fade cannot make the Hat transparent early.
        MistRenderer.applyObjectFog(partialTicks, entity, x, y, z);
    }

    @Inject(
            method = "func_147939_a(Lnet/minecraft/entity/Entity;DDDFFZ)Z",
            at = @At("RETURN")
    )
    private void riftflux$clearMistObjectFog(
            Entity entity,
            double x,
            double y,
            double z,
            float yaw,
            float partialTicks,
            boolean renderOutlines,
            CallbackInfoReturnable<Boolean> cir
    ) {
        MistRenderer.clearObjectFog();
    }
}
