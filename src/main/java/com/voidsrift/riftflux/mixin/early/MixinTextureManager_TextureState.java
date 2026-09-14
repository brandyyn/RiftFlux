package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps GeckoLib's texture cache in step with vanilla TextureManager binds.
 * Angelica tracks the driver binding separately, so a stale Gecko cache can
 * make a later model bind a texture id that it incorrectly considers current.
 */
@Mixin(TextureManager.class)
public abstract class MixinTextureManager_TextureState {
    @Inject(method = "bindTexture", at = @At("RETURN"))
    private void riftflux$synchronizeTextureBinding(ResourceLocation texture, CallbackInfo ci) {
        GlTextureStateCompat.synchronizeCurrentBinding();
    }
}
