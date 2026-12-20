package com.voidsrift.riftflux.mixin.late.alfheim;

import java.util.HashMap;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Alfheim's RenderEntityThrym.onWorldLastRender(RenderWorldLastEvent) when no Thrym domes
 * are active, avoiding per-frame HashMap key iterator allocation and GL11.glColor4f state churn.
 */
@Pseudo
@Mixin(targets = "alfheim.client.render.entity.RenderEntityThrym", remap = false)
public abstract class MixinAlfheimThrym_SkipEmpty {
    @Shadow @Final
    private static HashMap<?, ?> domes;

    @Inject(method = "onWorldLastRender(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$skipEmptyThrymDomes(RenderWorldLastEvent event, CallbackInfo ci) {
        if (domes == null || domes.isEmpty()) {
            ci.cancel();
        }
    }
}
