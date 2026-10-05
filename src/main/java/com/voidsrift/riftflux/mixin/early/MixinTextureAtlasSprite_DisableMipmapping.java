package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlasSprite.class)
public abstract class MixinTextureAtlasSprite_DisableMipmapping {
    // The atlas loop is bypassed separately. This also removes vanilla's
    // per-frame copies when another mod directly requests sprite mipmaps.
    @Inject(method = "generateMipmaps", at = @At("HEAD"), cancellable = true)
    private void riftflux$keepLoadedFrames(int levels, CallbackInfo ci) {
        ci.cancel();
    }
}
