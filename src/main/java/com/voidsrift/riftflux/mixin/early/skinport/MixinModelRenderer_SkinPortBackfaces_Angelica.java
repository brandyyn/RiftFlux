package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Angelica-aware version of the SkinPort per-part cull hook. Culling changes
 * go through Angelica's state manager so its cache stays aligned with OpenGL.
 */
@Mixin(ModelRenderer.class)
public abstract class MixinModelRenderer_SkinPortBackfaces_Angelica {
    @Unique
    private boolean riftflux$skinPortCullWasEnabled;

    @Unique
    private boolean riftflux$skinPortCullStateCaptured;

    @Inject(method = "render(F)V", at = @At("HEAD"))
    private void riftflux$disableCullForSkinPortPart(float scale, CallbackInfo ci) {
        this.riftflux$skinPortCullStateCaptured = false;
        if (!SkinPortBackfaceRenderState.isActiveFor((ModelRenderer) (Object) this)) {
            return;
        }

        this.riftflux$skinPortCullWasEnabled = SkinPortBackfaceRenderState.isCullEnabled();
        this.riftflux$skinPortCullStateCaptured = true;
        if (this.riftflux$skinPortCullWasEnabled) {
            SkinPortBackfaceRenderState.setCullEnabled(false);
        }
    }

    @Inject(method = "render(F)V", at = @At("RETURN"))
    private void riftflux$restoreCullAfterSkinPortPart(float scale, CallbackInfo ci) {
        if (!this.riftflux$skinPortCullStateCaptured) {
            return;
        }
        this.riftflux$skinPortCullStateCaptured = false;
        SkinPortBackfaceRenderState.setCullEnabled(this.riftflux$skinPortCullWasEnabled);
    }
}
