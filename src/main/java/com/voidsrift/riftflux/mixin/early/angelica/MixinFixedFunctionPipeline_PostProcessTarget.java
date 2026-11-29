package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import net.minecraft.client.shader.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Preserve RiftFlux's world target through Angelica's non-shader pipeline setup. */
@Pseudo
@Mixin(targets = "net.coderbot.iris.pipeline.FixedFunctionWorldRenderingPipeline", remap = false)
public abstract class MixinFixedFunctionPipeline_PostProcessTarget {
    @Redirect(method = "beginLevelRendering()V", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/shader/Framebuffer;bindFramebuffer(Z)V",
                    remap = true), require = 1)
    private void riftflux$retainWorldTarget(Framebuffer framebuffer, boolean viewport) {
        if (!PostProcessRenderer.retainWorldTargetForPipeline(framebuffer, viewport)) {
            framebuffer.bindFramebuffer(viewport);
        }
    }
}
