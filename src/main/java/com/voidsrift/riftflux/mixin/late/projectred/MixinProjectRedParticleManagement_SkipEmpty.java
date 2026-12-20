package com.voidsrift.riftflux.mixin.late.projectred;

import java.util.ArrayList;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skips ProjectRed ParticleManagement's per-frame glPushAttrib/glPopAttrib when no particles exist. */
@Pseudo
@Mixin(targets = "mrtjp.projectred.core.libmc.fx.ParticleManagement", remap = false)
public abstract class MixinProjectRedParticleManagement_SkipEmpty {
    @Shadow @Final
    private ArrayList<?> particles;

    @Inject(
            method = "onRenderWorldLast(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$skipEmptyProjectRedParticles(RenderWorldLastEvent event, CallbackInfo ci) {
        if (this.particles == null || this.particles.isEmpty()) {
            ci.cancel();
        }
    }
}
