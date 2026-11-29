package com.voidsrift.riftflux.mixin.early.campfire;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.voidsrift.riftflux.campfire.client.particle.BigSmokeBatch;
import com.voidsrift.riftflux.campfire.client.particle.EntityBigSmokeFX;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.Entity;

/**
 * Lets runs of consecutive big smoke particles in the lit particle layer be drawn together (see {@link BigSmokeBatch}):
 * before the layer renders, each smoke particle learns whether the next particle is also batchable smoke, and anything
 * still batched is drawn when the layer ends.
 */
@Mixin(EffectRenderer.class)
public abstract class MixinEffectRenderer
{

    @Shadow
    private List[] fxLayers;

    @Inject(method = "renderLitParticles", at = @At("HEAD"))
    private void markSmokeRuns(Entity entity, float partialTicks, CallbackInfo ci)
    {
        if (!BigSmokeBatch.available())
            return;
        List layer = this.fxLayers[3];
        int size = layer.size();
        for (int i = 0; i < size; i++)
        {
            Object particle = layer.get(i);
            if (particle instanceof EntityBigSmokeFX)
            {
                Object next = i + 1 < size ? layer.get(i + 1) : null;
                ((EntityBigSmokeFX) particle).batchFlushAfter = !(next instanceof EntityBigSmokeFX)
                        || !((EntityBigSmokeFX) particle).sameBatch((EntityBigSmokeFX) next);
            }
        }
    }

    @Inject(method = "renderLitParticles", at = @At("RETURN"))
    private void flushSmoke(Entity entity, float partialTicks, CallbackInfo ci)
    {
        BigSmokeBatch.flush();
    }

}
