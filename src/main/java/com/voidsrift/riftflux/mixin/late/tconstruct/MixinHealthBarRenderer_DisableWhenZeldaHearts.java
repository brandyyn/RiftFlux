package com.voidsrift.riftflux.mixin.late.tconstruct;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tconstruct.client.HealthBarRenderer;
import zelda.Config;

@Mixin(value = HealthBarRenderer.class, remap = false)
public class MixinHealthBarRenderer_DisableWhenZeldaHearts {
    @Inject(method = "renderHealthbar", at = @At("HEAD"), cancellable = true)
    private void riftflux$disableWhenZeldaHearts(RenderGameOverlayEvent.Pre event, CallbackInfo ci) {
        if (Config.HEARTS_ENABLED) {
            ci.cancel();
        }
    }
}
