package com.voidsrift.riftflux.mixin.early.vortex;

import com.voidsrift.riftflux.vortex.lib.helper.ArmoredArmsGlintHelper;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ModelRenderer.class)
public abstract class MixinModelRendererArmoredArmsGlint {
    @ModifyVariable(method = "render(F)V", at = @At("HEAD"), argsOnly = true)
    private float riftflux$applyArmoredArmsArmorGlintColor(float scale) {
        ArmoredArmsGlintHelper.applyArmorModelGlintColorIfActive();
        return scale;
    }
}
