package com.voidsrift.riftflux.mixin.late.vortex;

import com.voidsrift.riftflux.vortex.lib.helper.ArmoredArmsGlintHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.artur114.armoredarms.client.util.TextureEnchant", remap = false)
public abstract class MixinArmoredArmsArmorGlintTexture {
    @Inject(method = "bind", at = @At("HEAD"), require = 0)
    private void riftflux$beginChestArmorGlintPass(CallbackInfo ci) {
        ArmoredArmsGlintHelper.beginArmorGlintPass();
    }

    // One @ModifyArg per channel: @ModifyArgs boxes every argument into an Args object on every draw.
    @ModifyArg(method = "bind", index = 0, require = 0,
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1))
    private float riftflux$chestGlintRed(float value) {
        return ArmoredArmsGlintHelper.chestArmorGlintChannel(0, value);
    }

    @ModifyArg(method = "bind", index = 1, require = 0,
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1))
    private float riftflux$chestGlintGreen(float value) {
        return ArmoredArmsGlintHelper.chestArmorGlintChannel(1, value);
    }

    @ModifyArg(method = "bind", index = 2, require = 0,
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1))
    private float riftflux$chestGlintBlue(float value) {
        return ArmoredArmsGlintHelper.chestArmorGlintChannel(2, value);
    }

    @ModifyArg(method = "bind", index = 3, require = 0,
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1))
    private float riftflux$chestGlintAlpha(float value) {
        return ArmoredArmsGlintHelper.chestArmorGlintChannel(3, value);
    }

    @Inject(method = "postBind", at = @At("HEAD"), require = 0)
    private void riftflux$resetChestArmorGlintBlend(CallbackInfo ci) {
        ArmoredArmsGlintHelper.endArmorGlintPass();
    }
}
