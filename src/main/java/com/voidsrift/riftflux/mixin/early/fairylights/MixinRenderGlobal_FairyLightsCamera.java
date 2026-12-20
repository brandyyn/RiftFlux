package com.voidsrift.riftflux.mixin.early.fairylights;

import com.voidsrift.riftflux.fairylights.client.renderer.FairyLightsCameraCapture;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Captures the frame's active frustum camera for the integrated Fairy Lights renderer without ASM coremods or reflection.
 */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_FairyLightsCamera {
    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void riftflux$captureFairyLightsCamera(EntityLivingBase viewEntity, ICamera camera, float partialTicks, CallbackInfo ci) {
        FairyLightsCameraCapture.setCurrentCamera(camera);
    }
}
