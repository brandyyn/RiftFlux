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
 * Skips Alfheim's RenderEntityMuspelheimSunSlash.renderQueue(RenderWorldLastEvent) when no
 * sun slashes are queued, avoiding per-frame GL matrix translation, HashMap value iterator
 * allocation, and map clear calls.
 */
@Pseudo
@Mixin(targets = "alfheim.client.render.entity.RenderEntityMuspelheimSunSlash", remap = false)
public abstract class MixinAlfheimSunSlash_SkipEmpty {
    @Shadow @Final
    private static HashMap<?, ?> renderQueue;

    @Inject(method = "renderQueue(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$skipEmptySunSlashQueue(RenderWorldLastEvent event, CallbackInfo ci) {
        if (renderQueue == null || renderQueue.isEmpty()) {
            ci.cancel();
        }
    }
}
