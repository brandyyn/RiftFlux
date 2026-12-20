package com.voidsrift.riftflux.mixin.late.thaumcraft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Thaumcraft ParticleEngine's per-frame texture bind, glPushMatrix, GL blend/depth/alpha state toggles,
 * and 4x dimension map containsKey+get lookups when all four particle layers for the current dimension are empty.
 */
@Pseudo
@Mixin(targets = "thaumcraft.client.fx.ParticleEngine", remap = false)
public abstract class MixinThaumcraftParticleEngine_SkipEmpty {
    // Exact external Thaumcraft field descriptor; cannot change type without breaking Thaumcraft callers.
    @Shadow
    private HashMap<Integer, ArrayList<?>>[] particles;

    @Unique private int riftflux$lastDim = Integer.MIN_VALUE;
    // Boxed Integer cached per dimension ID to avoid per-frame boxing when probing Thaumcraft's map.
    @Unique private Integer riftflux$lastDimKey;

    @Inject(method = "onRenderWorldLast", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipEmptyThaumcraftParticles(RenderWorldLastEvent event, CallbackInfo ci) {
        Map<?, ?>[] layers = this.particles;
        if (layers == null) {
            return;
        }
        WorldClient world = Minecraft.getMinecraft().theWorld;
        if (world == null || world.provider == null) {
            ci.cancel();
            return;
        }
        int dim = world.provider.dimensionId;
        Integer key = (dim == riftflux$lastDim && riftflux$lastDimKey != null) ? riftflux$lastDimKey : null;
        if (key == null) {
            key = Integer.valueOf(dim);
            riftflux$lastDim = dim;
            riftflux$lastDimKey = key;
        }
        for (int i = 0; i < layers.length; i++) {
            Map<?, ?> layer = layers[i];
            if (layer != null && !layer.isEmpty()) {
                Object list = layer.get(key);
                if (list instanceof ArrayList && !((ArrayList<?>) list).isEmpty()) {
                    return;
                }
            }
        }
        ci.cancel();
    }
}
