package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps culling disabled for each SkinPort model part, not just the outer
 * model call. Renderer/batching hooks can change the GL state between child
 * parts, so the state has to be enforced at the actual ModelRenderer draw.
 */
@Mixin(ModelRenderer.class)
public abstract class MixinModelRenderer_SkinPortBackfaces {
    @Unique
    private boolean riftflux$skinPortCullWasEnabled;

    @Unique
    private boolean riftflux$skinPortCullStateCaptured;

    @Inject(method = {"render(F)V", "renderWithRotation(F)V"}, at = @At("HEAD"))
    private void riftflux$disableCullForSkinPortPart(float scale, CallbackInfo ci) {
        if (!SkinPortBackfaceRenderState.isActive()) {
            return;
        }

        this.riftflux$skinPortCullWasEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        this.riftflux$skinPortCullStateCaptured = true;
        if (this.riftflux$skinPortCullWasEnabled) {
            GL11.glDisable(GL11.GL_CULL_FACE);
        }
    }

    @Inject(method = {"render(F)V", "renderWithRotation(F)V"}, at = @At("RETURN"))
    private void riftflux$restoreCullAfterSkinPortPart(float scale, CallbackInfo ci) {
        if (!this.riftflux$skinPortCullStateCaptured) {
            return;
        }

        if (this.riftflux$skinPortCullWasEnabled) {
            GL11.glEnable(GL11.GL_CULL_FACE);
        } else {
            GL11.glDisable(GL11.GL_CULL_FACE);
        }
        this.riftflux$skinPortCullStateCaptured = false;
    }
}
