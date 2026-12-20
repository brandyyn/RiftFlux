package com.voidsrift.riftflux.mixin.early.skinport;

import com.gtnewhorizons.angelica.api.tesr.ModelPartMeshBuilder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Keeps SkinPort arm-layer display lists on the live render path while its
 * cull state is disabled. Deferred entity batching would otherwise draw them
 * after the state has been restored.
 */
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher", remap = false)
@Pseudo
public abstract class MixinAngelicaModelPartBatcher_SkinPortBackfaces {

    @WrapOperation(
            method = "partDraw(Lnet/minecraft/client/model/ModelRenderer;FLcom/gtnewhorizons/angelica/api/tesr/ModelPartMeshBuilder;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/gtnewhorizons/angelica/rendering/tesr/ModelPartBatcher;queuePart(Lnet/minecraft/client/model/ModelRenderer;FLcom/gtnewhorizons/angelica/api/tesr/ModelPartMeshBuilder;)Z"
            )
    )
    private static boolean riftflux$renderSkinPortPartsLive(
            @Coerce Object self,
            ModelRenderer part,
            float scale,
            ModelPartMeshBuilder builder,
            Operation<Boolean> original
    ) {
        if (SkinPortBackfaceRenderState.isActiveFor(part)) {
            return false;
        }
        return original.call(self, part, scale, builder);
    }
}
