package com.voidsrift.riftflux.mixin.early.particles;

import com.voidsrift.riftflux.optimization.ParticleLayer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EffectRenderer.class, priority = 1100)
public abstract class MixinEffectRenderer_CompactLayers {
    @Shadow private List<EntityFX>[] fxLayers;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void riftflux$installLayers(CallbackInfo ci) {
        // Angelica may supply a fifth layer. Preserve other mods' specialized list implementations.
        for (int i = 0; i < fxLayers.length; i++) {
            List<EntityFX> layer = fxLayers[i];
            if (layer != null && layer.getClass() == ArrayList.class && layer.isEmpty()) {
                fxLayers[i] = new ParticleLayer<>();
            }
        }
    }

    @Inject(method = "updateEffects", at = @At("RETURN"), require = 1)
    private void riftflux$compactLayers(CallbackInfo ci) {
        for (List<EntityFX> layer : fxLayers) {
            if (layer instanceof ParticleLayer) ((ParticleLayer<?>) layer).finishTick();
        }
    }
}
