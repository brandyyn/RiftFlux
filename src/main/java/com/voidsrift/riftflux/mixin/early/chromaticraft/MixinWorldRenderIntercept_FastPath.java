package com.voidsrift.riftflux.mixin.early.chromaticraft;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.chromaticraft.ChromatiCraftWorldShaderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps inactive ChromatiCraft terrain rendering on DragonAPI's batched display-list path. */
@Pseudo
@Mixin(targets = "Reika.ChromatiCraft.Auxiliary.Render.WorldRenderIntercept", remap = false)
public abstract class MixinWorldRenderIntercept_FastPath {

    @Inject(method = "apply", at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$keepVanillaTerrainDisplayListBatch(
            java.nio.IntBuffer displayLists,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ModConfig.optimizeChromatiCraftWorldShaderDispatch
                || ChromatiCraftWorldShaderState.hasActiveTerrainShader()) {
            return;
        }
        // Returning false makes ShaderRegistry issue its original glCallLists(IntBuffer),
        // instead of letting WorldRenderIntercept expand the batch into glCallList calls.
        cir.setReturnValue(Boolean.FALSE);
    }

}
