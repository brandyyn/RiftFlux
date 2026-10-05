package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Selected only when DisableMipmapping is enabled at startup. */
@Mixin(GameSettings.class)
public abstract class MixinGameSettings_DisableMipmapping {
    @Shadow public int mipmapLevels;

    @Inject(method = "loadOptions", at = @At("RETURN"))
    private void riftflux$forceBaseLevel(CallbackInfo ci) {
        mipmapLevels = 0;
    }

    @Inject(method = "setOptionFloatValue", at = @At("HEAD"), cancellable = true)
    private void riftflux$preventMipmapChanges(GameSettings.Options option, float value, CallbackInfo ci) {
        if (option == GameSettings.Options.MIPMAP_LEVELS) {
            mipmapLevels = 0;
            ci.cancel();
        }
    }
}
