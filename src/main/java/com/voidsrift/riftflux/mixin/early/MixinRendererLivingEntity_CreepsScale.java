package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws creatures resized by the More Creeps rays at their scale; the feet stay on the ground. */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity_CreepsScale {
    @Inject(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;preRenderCallback(Lnet/minecraft/entity/EntityLivingBase;F)V",
                    shift = At.Shift.AFTER
            )
    )
    private void riftflux$scaleCreepsRayTarget(EntityLivingBase entity, double x, double y, double z, float yaw,
                                               float partialTicks, CallbackInfo ci) {
        float scale = ((ICreepsScalable) entity).riftflux$getCreepsScale();
        if (scale != 1.0F) {
            GL11.glScalef(scale, scale, scale);
        }
    }
}
