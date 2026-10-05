package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.renderer.texture.TextureUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextureUtil.class)
public abstract class MixinTextureUtil_DisableMipmapping {
    @Shadow
    private static void uploadTextureSub(int level, int[] pixels, int width, int height,
            int x, int y, boolean blur, boolean clamp, boolean mipmapped) {
        throw new AssertionError();
    }

    @Inject(method = "generateMipmapData", at = @At("HEAD"), cancellable = true)
    private static void riftflux$keepBasePixels(int levels, int width, int[][] pixels,
            CallbackInfoReturnable<int[][]> cir) {
        cir.setReturnValue(pixels.length == 1 ? pixels : new int[][] {pixels[0]});
    }

    @ModifyVariable(method = "allocateTextureImpl", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static int riftflux$allocateBaseLevelOnly(int levels) {
        return 0;
    }

    @Inject(method = "uploadTextureMipmap", at = @At("HEAD"), cancellable = true)
    private static void riftflux$uploadBaseLevelOnly(int[][] pixels, int width, int height,
            int x, int y, boolean blur, boolean clamp, CallbackInfo ci) {
        uploadTextureSub(0, pixels[0], width, height, x, y, blur, clamp, false);
        ci.cancel();
    }
}
