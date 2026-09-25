package com.voidsrift.riftflux.mixin.early.skinport;

import com.gtnewhorizons.angelica.api.tesr.ModelPartMeshBuilder;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps SkinPort arm-layer display lists on the live render path while its
 * cull state is disabled.  Deferred entity batching would otherwise draw them
 * after the state has been restored.
 */
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher", remap = false)
@Pseudo
public abstract class MixinAngelicaModelPartBatcher_SkinPortBackfaces {

    @Inject(
            method = "partDraw(Lnet/minecraft/client/model/ModelRenderer;FLcom/gtnewhorizons/angelica/api/tesr/ModelPartMeshBuilder;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void riftflux$renderSkinPortPartsLive(
            ModelRenderer part,
            float scale,
            ModelPartMeshBuilder builder,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (SkinPortBackfaceRenderState.isActiveFor(part)) {
            cir.setReturnValue(false);
        }
    }
}
