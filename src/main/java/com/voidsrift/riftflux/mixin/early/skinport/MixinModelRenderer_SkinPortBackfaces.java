package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import com.voidsrift.riftflux.mixinhooks.SkinPortArmPartFlag;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps culling disabled through each SkinPort model part's complete render
 * call, including its children and overlay geometry, without WeakHashMap lookups
 * or WrapMethod primitive-float boxing.
 */
@Mixin(ModelRenderer.class)
public abstract class MixinModelRenderer_SkinPortBackfaces implements SkinPortArmPartFlag {
    @Unique
    private boolean riftflux$skinPortArmPart;
    @Unique
    private boolean riftflux$skinPortCullOverridden;
    @Unique
    private boolean riftflux$skinPortPrevCullEnabled;

    @Override
    public boolean riftflux$isSkinPortArmPart() {
        return this.riftflux$skinPortArmPart;
    }

    @Override
    public void riftflux$setSkinPortArmPart(boolean value) {
        this.riftflux$skinPortArmPart = value;
    }

    @ModifyVariable(method = "render(F)V", at = @At("HEAD"), argsOnly = true)
    private float riftflux$beginSkinPortPartCull(float scale) {
        if (!this.riftflux$skinPortArmPart || !SkinPortBackfaceRenderState.hasOpenCullScope()
                || !SkinPortBackfaceRenderState.isActiveFor((ModelRenderer) (Object) this)) {
            return scale;
        }
        boolean wasEnabled = SkinPortBackfaceRenderState.isCullEnabled();
        this.riftflux$skinPortPrevCullEnabled = wasEnabled;
        this.riftflux$skinPortCullOverridden = true;
        if (wasEnabled) {
            SkinPortBackfaceRenderState.setCullEnabled(false);
        }
        return scale;
    }

    @Inject(method = "render(F)V", at = @At("RETURN"))
    private void riftflux$endSkinPortPartCull(float scale, CallbackInfo ci) {
        if (this.riftflux$skinPortCullOverridden) {
            this.riftflux$skinPortCullOverridden = false;
            SkinPortBackfaceRenderState.setCullEnabled(this.riftflux$skinPortPrevCullEnabled);
        }
    }
}
