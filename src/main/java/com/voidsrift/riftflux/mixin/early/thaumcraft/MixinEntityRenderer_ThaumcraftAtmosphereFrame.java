package com.voidsrift.riftflux.mixin.early.thaumcraft;

import com.voidsrift.riftflux.client.thaumcraft.ThaumcraftBiomeAtmosphere;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_ThaumcraftAtmosphereFrame {
    @Inject(method = "renderWorld(FJ)V", at = @At("HEAD"))
    private void riftflux$beginAtmosphereFrame(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        ThaumcraftBiomeAtmosphere.beginFrame();
    }

    @Inject(method = "renderWorld(FJ)V", at = @At("RETURN"))
    private void riftflux$endAtmosphereFrame(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        ThaumcraftBiomeAtmosphere.endFrame();
    }
}
