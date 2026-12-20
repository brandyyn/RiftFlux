package com.voidsrift.riftflux.mixin.early.angelica;

import com.gtnewhorizons.angelica.api.tesr.ModelPartMeshBuilder;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Single zero-allocation gate on Angelica's ModelPartBatcher.partDraw -> queuePart replacing the
 * previously stacked SkinPort and MistObjectFog @WrapOperation chains (which boxed float/boolean
 * and invoked two MixinExtras bridge lambdas on every ModelRenderer box every frame).
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher", remap = false)
public abstract class MixinAngelicaModelPartBatcher_PartDrawGate {
    @Shadow
    private boolean queuePart(ModelRenderer part, float scale, ModelPartMeshBuilder builder) {
        throw new AssertionError();
    }

    @Redirect(
            method = "partDraw(Lnet/minecraft/client/model/ModelRenderer;FLcom/gtnewhorizons/angelica/api/tesr/ModelPartMeshBuilder;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/gtnewhorizons/angelica/rendering/tesr/ModelPartBatcher;queuePart(Lnet/minecraft/client/model/ModelRenderer;FLcom/gtnewhorizons/angelica/api/tesr/ModelPartMeshBuilder;)Z"
            ),
            require = 0
    )
    private static boolean riftflux$gateModelPartBatching(
            @Coerce Object self,
            ModelRenderer part,
            float scale,
            ModelPartMeshBuilder builder
    ) {
        if (MistRenderer.hasSpecialObjectFog()) {
            return false;
        }
        if (SkinPortBackfaceRenderState.hasOpenCullScope()
                && SkinPortBackfaceRenderState.isActiveFor(part)) {
            return false;
        }
        return ((MixinAngelicaModelPartBatcher_PartDrawGate) self).queuePart(part, scale, builder);
    }
}
