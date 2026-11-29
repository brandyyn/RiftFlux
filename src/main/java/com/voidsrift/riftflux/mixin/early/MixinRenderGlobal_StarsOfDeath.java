package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.starsofdeath.client.StarsOfDeathRenderer;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws Stars of Death after the sky; loaded only while the module is enabled.
 *
 * <p>Priority below the default so this callback runs before {@code MixinRenderGlobal_PostProcessSkyBloom} at the
 * same return. Post-processing copies the finished sky there as its celestial source and later rebuilds sky pixels
 * from that copy (atmosphere mask, celestial bloom). Stars drawn after the copy are fogged over instead of being
 * restored like the sun, moon and vanilla stars.
 */
@Mixin(value = RenderGlobal.class, priority = 900)
public abstract class MixinRenderGlobal_StarsOfDeath {
    @Inject(method = "renderSky(F)V", at = @At("RETURN"))
    private void riftflux$renderStarsOfDeath(float partialTicks, CallbackInfo ci) {
        StarsOfDeathRenderer.renderSky(partialTicks);
    }
}
