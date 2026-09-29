package com.voidsrift.riftflux.mixin.late;

import com.voidsrift.riftflux.entity.EntityScale;
import com.voidsrift.riftflux.mixinhooks.PetKnockdownPoseAccess;
import com.voidsrift.riftflux.pets.PetKnockdown;
import hats.client.render.RenderHat;
import hats.common.entity.EntityHat;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/**
 * Hats draws a hat in its own pass from the wearer's feet, outside the wearer's renderer, so two things RiftFlux does
 * to the wearer's model never reached it:
 * <ul>
 *     <li>the shrink/grow ray and mob-size scale: the whole hat transform is scaled about the feet, which moves the
 *     head position and sizes the hat together;</li>
 *     <li>the knocked-down pet pose: the hat gets the same lying-down transform (with the upright body yaw undone,
 *     since Hats adds it back) and, like the model's head, a head turned straight with the body.</li>
 * </ul>
 */
@Mixin(value = RenderHat.class, remap = false)
public abstract class MixinHatsRenderHat_EntityScale {
    @Inject(
            method = "renderHat",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0, shift = At.Shift.AFTER)
    )
    private void riftflux$matchWearerTransform(EntityHat hat, double x, double y, double z, float yaw, float partialTicks,
                                               CallbackInfo ci) {
        EntityLivingBase wearer = hat.renderingParent;
        if (wearer == null) {
            return;
        }
        PetKnockdownPoseAccess pose = riftflux$getKnockdownPose(wearer);
        if (pose != null) {
            float bodyYaw = riftflux$interpolateYaw(wearer.prevRenderYawOffset, wearer.renderYawOffset, partialTicks);
            pose.riftflux$applyKnockdownPose(wearer, bodyYaw, partialTicks);
            // Undo the upright body rotation (rotateCorpse's 180 - yaw) that Hats' own placement includes.
            GL11.glRotatef(bodyYaw - 180.0F, 0.0F, 1.0F, 0.0F);
        }
        float scale = EntityScale.get(wearer);
        if (scale != 1.0F) {
            GL11.glScalef(scale, scale, scale);
        }
    }

    /** The knocked-down model's head is drawn straight (no head yaw or pitch); keep the hat on it. */
    @ModifyArgs(
            method = "renderHat",
            at = @At(value = "INVOKE", target = "Lhats/client/render/HatRendererHelper;renderHat(Lhats/client/core/HatInfoClient;FFFFFFFFFFFFFFFZZF)V")
    )
    private void riftflux$straightenKnockedDownHead(Args args, EntityHat hat, double x, double y, double z, float yaw,
                                                    float partialTicks) {
        if (hat.renderingParent != null && riftflux$getKnockdownPose(hat.renderingParent) != null) {
            args.set(7, args.get(6));
            args.set(8, Float.valueOf(0.0F));
        }
    }

    private static PetKnockdownPoseAccess riftflux$getKnockdownPose(EntityLivingBase wearer) {
        if (!PetKnockdown.isKnockedDown(wearer)) {
            return null;
        }
        Render render = RenderManager.instance.getEntityRenderObject(wearer);
        return render instanceof PetKnockdownPoseAccess ? (PetKnockdownPoseAccess) render : null;
    }

    private static float riftflux$interpolateYaw(float previous, float current, float partialTicks) {
        return previous + MathHelper.wrapAngleTo180_float(current - previous) * partialTicks;
    }
}
