package com.voidsrift.riftflux.mixin.late;

import com.voidsrift.riftflux.entity.EntityScale;
import com.voidsrift.riftflux.mixinhooks.PetKnockdownPoseAccess;
import com.voidsrift.riftflux.pets.PetKnockdown;
import hats.client.render.RenderHat;
import hats.common.entity.EntityHat;
import java.nio.FloatBuffer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.sugar.Local;
import hats.client.core.HatInfoClient;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
    /**
     * Hats compares individual matrix entries before and after preRenderCallback
     * to recover the wearer's scale. Its Z entry is off-diagonal and becomes
     * zero in a straight-on GUI view, producing 0/0. Column lengths recover the
     * same axis scales without depending on the camera's rotation. Hats 4.0.1 measures in both branches of
     * renderHat (indices 0, 5 and 8, before and after the callback): 12 reads.
     */
    @Redirect(
            method = "renderHat",
            at = @At(value = "INVOKE", target = "Ljava/nio/FloatBuffer;get(I)F"),
            require = 12,
            allow = 12
    )
    private float riftflux$measureScaleColumn(FloatBuffer matrix, int index) {
        int column = index == 5 ? 4 : index;
        float x = matrix.get(column);
        float y = matrix.get(column + 1);
        float z = matrix.get(column + 2);
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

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
    // Two @ModifyArg handlers instead of @ModifyArgs, which boxed all 19 arguments for every hat drawn each frame.
    // Index 7 takes index 6 (head yaw follows the body); index 8 (pitch) becomes 0.
    @ModifyArg(
            method = "renderHat",
            at = @At(value = "INVOKE", target = "Lhats/client/render/HatRendererHelper;renderHat(Lhats/client/core/HatInfoClient;FFFFFFFFFFFFFFFZZF)V"),
            index = 7
    )
    private float riftflux$straightenKnockedDownHeadYaw(HatInfoClient info, float a1, float a2, float a3, float a4,
            float a5, float a6, float a7, float a8, float a9, float a10, float a11, float a12, float a13, float a14,
            float a15, boolean b1, boolean b2, float a16, @Local(argsOnly = true) EntityHat hat) {
        return riftflux$isKnockedDownWearer(hat) ? a6 : a7;
    }

    @ModifyArg(
            method = "renderHat",
            at = @At(value = "INVOKE", target = "Lhats/client/render/HatRendererHelper;renderHat(Lhats/client/core/HatInfoClient;FFFFFFFFFFFFFFFZZF)V"),
            index = 8
    )
    private float riftflux$straightenKnockedDownHeadPitch(float pitch, @Local(argsOnly = true) EntityHat hat) {
        return riftflux$isKnockedDownWearer(hat) ? 0.0F : pitch;
    }

    private static boolean riftflux$isKnockedDownWearer(EntityHat hat) {
        return hat.renderingParent != null && riftflux$getKnockdownPose(hat.renderingParent) != null;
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
