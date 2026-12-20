package com.voidsrift.riftflux.mixin.early.campfire;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.voidsrift.riftflux.campfire.client.particle.BigSmokeBatch;
import com.voidsrift.riftflux.campfire.client.particle.EntityBigSmokeFX;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.Entity;

/**
 * Draw adjacent big smoke particles together while preserving their position in the lit particle layer.
 */
@Mixin(EffectRenderer.class)
public abstract class MixinEffectRenderer
{

    @Inject(method = "renderLitParticles", at = @At("HEAD"))
    private void beginSmokeBatch(Entity entity, float partialTicks, CallbackInfo ci)
    {
        BigSmokeBatch.begin();
    }

    @Redirect(method = "renderLitParticles",
            at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;", remap = false),
            require = 1)
    private Object flushBeforeOtherParticles(List<?> layer, int index)
    {
        Object particle = layer.get(index);
        // Angelica can cull the last smoke in a run after this lookup. Flush at
        // the next non-smoke boundary even when the last smoke never renders.
        if (particle != null && particle.getClass() != EntityBigSmokeFX.class)
            BigSmokeBatch.flush();
        return particle;
    }

    @Inject(method = "renderLitParticles", at = @At("RETURN"))
    private void flushSmoke(Entity entity, float partialTicks, CallbackInfo ci)
    {
        BigSmokeBatch.end();
    }

}
