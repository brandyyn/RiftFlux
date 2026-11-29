package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.ExplosionScreenShake;
import net.minecraft.client.renderer.EntityRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies explosion camera shake as view-space rotation, so only the camera moves (never the player). */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_ExplosionShake {
    @Inject(method = "orientCamera(F)V", at = @At("HEAD"))
    private void riftflux$applyExplosionShake(float partialTicks, CallbackInfo ci) {
        float roll = ExplosionScreenShake.getRoll(partialTicks);
        float pitch = ExplosionScreenShake.getPitch(partialTicks);
        float yaw = ExplosionScreenShake.getYaw(partialTicks);
        if (roll != 0.0F) {
            GL11.glRotatef(roll, 0.0F, 0.0F, 1.0F);
        }
        if (pitch != 0.0F) {
            GL11.glRotatef(pitch, 1.0F, 0.0F, 0.0F);
        }
        if (yaw != 0.0F) {
            GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
        }
    }
}
