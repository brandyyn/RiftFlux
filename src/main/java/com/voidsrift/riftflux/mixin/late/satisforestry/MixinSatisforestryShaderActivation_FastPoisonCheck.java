package com.voidsrift.riftflux.mixin.late.satisforestry;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Checks Potion.poison before Satisforestry's ShaderActivation.renderHUD runs Satisforestry.isPinkForest
 * (a chunk + biome lookup) on every RenderGameOverlayEvent.Pre element (15-20x per frame), since the
 * entire method is gated on ep.isPotionActive(Potion.poison).
 */
@Pseudo
@Mixin(targets = "Reika.Satisforestry.Render.ShaderActivation", remap = false)
public abstract class MixinSatisforestryShaderActivation_FastPoisonCheck {
    @Inject(method = "renderHUD", at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$skipWhenNotPoisoned(RenderGameOverlayEvent.Pre event, CallbackInfo ci) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || !player.isPotionActive(Potion.poison)) {
            ci.cancel();
        }
    }
}
