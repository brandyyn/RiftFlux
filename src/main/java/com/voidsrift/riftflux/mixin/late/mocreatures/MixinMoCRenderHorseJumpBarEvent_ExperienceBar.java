package com.voidsrift.riftflux.mixin.late.mocreatures;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mo'Creatures horses are not vanilla horses, so Forge's jump-bar switch never applies.
 * Mo'Creatures instead cancels the EXPERIENCE overlay for the whole ride and draws its
 * own jump bar there. Skip that handler unless jump is held, so experience stays visible.
 */
@Mixin(targets = "drzhark.mocreatures.client.events.MoCRenderHorseJumpBarEvent", remap = false)
public abstract class MixinMoCRenderHorseJumpBarEvent_ExperienceBar {
    @Inject(
            method = "RenderGameOverlayEvent(Lnet/minecraftforge/client/event/RenderGameOverlayEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$showExperienceUntilJumping(RenderGameOverlayEvent event, CallbackInfo ci) {
        if (event.type == RenderGameOverlayEvent.ElementType.EXPERIENCE
                && !Minecraft.getMinecraft().gameSettings.keyBindJump.getIsKeyPressed()) {
            ci.cancel();
        }
    }
}
