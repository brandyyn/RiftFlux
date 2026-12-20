package com.voidsrift.riftflux.mixin.early.asjcore;

import com.voidsrift.riftflux.optimization.ASJRenderPostShadersBridge;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips ASJCore's RenderPostShaders.dispatchObjects() when no registered ShadedObject has any
 * queued translations, avoiding per-frame CollectionsKt.sort (Arrays.sort/ComparableTimSort),
 * TextureManager.bindTexture, ArrayList iterator allocation, and ASJShaderHelper.releaseShader
 * (glUseProgram(0)) on every RenderWorldLastEvent.
 */
@Pseudo
@Mixin(targets = "alexsocol.asjlib.render.RenderPostShaders", remap = false)
public abstract class MixinASJRenderPostShaders_SkipEmpty {
    @Shadow @Final
    private static ArrayList<?> shaders;

    @Inject(method = "dispatchObjects()V", at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$skipWhenNoQueuedObjects(CallbackInfo ci) {
        if (!ASJRenderPostShadersBridge.hasAnyQueuedTranslation(shaders)) {
            ci.cancel();
        }
    }
}
