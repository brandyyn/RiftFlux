package com.voidsrift.riftflux.mixin.late.matteroverdrive;

import java.util.List;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Matter Overdrive RenderParticlesHandler.renderParticles camera interpolation and GL
 * state setup on every RenderWorldLastEvent when all particle blending layer lists are empty.
 */
@Pseudo
@Mixin(targets = "matteroverdrive.client.render.RenderParticlesHandler", remap = false)
public abstract class MixinMORenderParticlesHandler_SkipEmpty {

    @Shadow(remap = false)
    List<EntityFX>[] fxes;

    @Unique
    private boolean riftflux$maybeNonEmpty;

    @Inject(
            method = "addEffect(Lnet/minecraft/client/particle/EntityFX;Lmatteroverdrive/client/render/RenderParticlesHandler$Blending;)V",
            at = @At("HEAD"),
            remap = false,
            require = 0
    )
    private void riftflux$markNonEmpty(EntityFX fx, @Coerce Object blending, CallbackInfo ci) {
        this.riftflux$maybeNonEmpty = true;
    }

    @Inject(
            method = "clearEffects()V",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private void riftflux$markEmptyOnClear(CallbackInfo ci) {
        this.riftflux$maybeNonEmpty = false;
    }

    @Inject(
            method = "renderParticles(Lnet/minecraft/entity/Entity;F)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptyRender(Entity viewer, float partialTicks, CallbackInfo ci) {
        if (!this.riftflux$maybeNonEmpty) {
            ci.cancel();
            return;
        }
        List<EntityFX>[] lists = this.fxes;
        if (lists == null) {
            this.riftflux$maybeNonEmpty = false;
            ci.cancel();
            return;
        }
        for (int i = 0; i < lists.length; i++) {
            List<EntityFX> list = lists[i];
            if (list != null && !list.isEmpty()) {
                return;
            }
        }
        this.riftflux$maybeNonEmpty = false;
        ci.cancel();
    }
}
