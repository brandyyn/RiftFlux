package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.voidsrift.riftflux.client.PostProcessPresentation;
import net.minecraft.client.shader.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The invocation belongs to Angelica's priority-1000 overwrite.
@Mixin(value = Framebuffer.class, priority = 1100)
public abstract class MixinFramebuffer_PostProcessPresentation {
    @Inject(method = "bindFramebuffer(Z)V", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$bindOwnedPresentationTarget(boolean viewport, CallbackInfo ci) {
        if (PostProcessPresentation.routeMainBind((Framebuffer) (Object) this, viewport)) ci.cancel();
    }

    // The presentation method also establishes state consumed by the next world
    // frame. Preserve its contract and omit only the redundant texture draw.
    @WrapWithCondition(method = "framebufferRender(II)V", at = @At(value = "INVOKE",
            target = "Lcom/gtnewhorizon/gtnhlib/client/renderer/postprocessing/PostProcessingHelper;drawFullscreenQuad()V",
            remap = false), require = 1)
    private boolean riftflux$drawUnlessAlreadyPresented(int width, int height) {
        return !PostProcessPresentation.consume((Framebuffer) (Object) this, width, height);
    }
}
