package com.voidsrift.riftflux.mixin.early.skinport;

import com.gtnewhorizons.angelica.glsm.GLStateManager;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Angelica-aware version of the SkinPort per-part cull hook.  Updating
 * Angelica's state cache is required; raw GL11 calls alone can be overwritten
 * by the cached entity render state before the display list is drawn.
 */
@Mixin(ModelRenderer.class)
public abstract class MixinModelRenderer_SkinPortBackfaces_Angelica {
    @Unique
    private boolean riftflux$skinPortCullWasEnabled;

    @Unique
    private boolean riftflux$skinPortCullStateCaptured;

    @Inject(method = {"render(F)V", "renderWithRotation(F)V"}, at = @At("HEAD"))
    private void riftflux$disableCullForSkinPortPart(float scale, CallbackInfo ci) {
        if (!SkinPortBackfaceRenderState.isActive()) {
            return;
        }

        this.riftflux$skinPortCullWasEnabled = GLStateManager.glIsEnabled(GL11.GL_CULL_FACE);
        this.riftflux$skinPortCullStateCaptured = true;
        if (this.riftflux$skinPortCullWasEnabled) {
            GLStateManager.disableCull();
        }
    }

    @Inject(method = {"render(F)V", "renderWithRotation(F)V"}, at = @At("RETURN"))
    private void riftflux$restoreCullAfterSkinPortPart(float scale, CallbackInfo ci) {
        if (!this.riftflux$skinPortCullStateCaptured) {
            return;
        }

        if (this.riftflux$skinPortCullWasEnabled) {
            GLStateManager.enableCull();
        } else {
            GLStateManager.disableCull();
        }
        this.riftflux$skinPortCullStateCaptured = false;
    }
}
