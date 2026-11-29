package com.voidsrift.riftflux.mixin.early.angelica;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.voidsrift.riftflux.mist.MistRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Hooks the context overload once, including callers through the older forwarding overload. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.VertexKey", remap = false)
public abstract class MixinAngelicaVertexKey_ContextObjectFogMode {
    @ModifyReturnValue(method = "packFromState(ZZZZILcom/gtnewhorizons/angelica/glsm/GLContextState;)J",
            at = @At("RETURN"), require = 1)
    private static long riftflux$forceUniformObjectFogMode(long packed) {
        if (!MistRenderer.usesUniformObjectFog()) {
            return packed;
        }
        // VertexKey's two-bit fog-distance field starts at bit 8 in Angelica 2.2.30.
        return (packed & ~(3L << 8)) | (3L << 8);
    }
}
