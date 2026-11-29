package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.client.freelook.FreelookHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Third-person freelook. Only applied when freelook is enabled in config.
 * WrapOperation is used so these chain with photo mode's redirects on the same call sites.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_Freelook {

    @Shadow
    private Minecraft mc;

    @Inject(method = "updateCameraAndRender", at = @At("HEAD"))
    private void riftflux$updateFreelook(float partialTicks, CallbackInfo ci) {
        FreelookHandler.updateFrame(this.mc);
    }

    @WrapOperation(
            method = "updateCameraAndRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;setAngles(FF)V"
            )
    )
    private void riftflux$freelookMouse(EntityClientPlayerMP player, float yaw, float pitch, Operation<Void> original) {
        if (FreelookHandler.isActive()) {
            FreelookHandler.turnCamera(yaw, pitch);
        } else {
            original.call(player, yaw, pitch);
        }
    }

    @WrapOperation(
            method = "setupCameraTransform(FI)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/EntityRenderer;orientCamera(F)V"
            )
    )
    private void riftflux$freelookOrientCamera(EntityRenderer renderer, float partialTicks, Operation<Void> original) {
        Entity view = this.mc.renderViewEntity;
        if (!FreelookHandler.isActive() || view == null) {
            original.call(renderer, partialTicks);
            return;
        }
        FreelookHandler.swapInCameraAngles(view);
        try {
            original.call(renderer, partialTicks);
        } finally {
            FreelookHandler.restoreAngles(view);
        }
    }

    // Particle billboards read the view entity's angles here; keep them facing the freelook camera.
    @WrapOperation(
            method = "renderWorld(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ActiveRenderInfo;updateRenderInfo(Lnet/minecraft/entity/player/EntityPlayer;Z)V"
            ),
            require = 0
    )
    private void riftflux$freelookRenderInfo(EntityPlayer player, boolean thirdPerson, Operation<Void> original) {
        if (!FreelookHandler.isActive() || player == null) {
            original.call(player, thirdPerson);
            return;
        }
        FreelookHandler.swapInCameraAngles(player);
        try {
            original.call(player, thirdPerson);
        } finally {
            FreelookHandler.restoreAngles(player);
        }
    }
}
