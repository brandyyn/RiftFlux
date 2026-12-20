package com.voidsrift.riftflux.mixin.late.etfuturum;

import com.voidsrift.riftflux.optimization.EtFuturumSpectatorBridge;
import net.minecraftforge.client.event.RenderLivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Short-circuits Et Futurum Requiem's SpectatorModeClient.onRenderEntity(RenderLivingEvent.Pre)
 * when SPECTATING_ENTITIES is empty, avoiding a WeakHashMap.get (and expungeStaleEntries) on every
 * living entity rendered every frame.
 */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.spectator.SpectatorModeClient", remap = false)
public abstract class MixinSpectatorModeClient_FastEmpty {
    @Inject(method = "onRenderEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$skipWhenNoSpectatingEntities(RenderLivingEvent.Pre event, CallbackInfo ci) {
        if (EtFuturumSpectatorBridge.hasNoSpectatingEntities()) {
            ci.cancel();
        }
    }
}
