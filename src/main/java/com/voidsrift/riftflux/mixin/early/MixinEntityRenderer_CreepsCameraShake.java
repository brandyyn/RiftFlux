package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.morecreeps.client.CreepsCameraShake;
import net.minecraft.client.renderer.EntityRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the More Creeps ray camera shake in view space, so only the camera moves (never the player). */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_CreepsCameraShake {
    @Inject(method = "orientCamera(F)V", at = @At("HEAD"))
    private void riftflux$applyCreepsCameraShake(float partialTicks, CallbackInfo ci) {
        float y = CreepsCameraShake.getOffsetY(partialTicks);
        float z = CreepsCameraShake.getOffsetZ(partialTicks);
        if (y != 0.0F || z != 0.0F) {
            GL11.glTranslatef(0.0F, y, z);
        }
    }
}
