package com.voidsrift.riftflux.terramine;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/** Keeps airborne demon-eye models aligned with their interpolated entity rotation. */
public final class DemonEyeFlightOrientation {
    private DemonEyeFlightOrientation() {
    }

    public static void update(EntityLivingBase eye) {
        // Server keeps renderer state authoritative. Client eases only render-facing
        // fields; flight motion and network position interpolation remain unchanged.
        if (!eye.worldObj.isRemote || eye.ticksExisted <= 1) {
            eye.renderYawOffset = eye.rotationYaw;
            eye.rotationYawHead = eye.rotationYaw;
            return;
        }

        float bodyDelta = MathHelper.wrapAngleTo180_float(eye.rotationYaw - eye.renderYawOffset);
        eye.renderYawOffset += bodyDelta * 0.75F;

        float headDelta = MathHelper.wrapAngleTo180_float(eye.rotationYaw - eye.rotationYawHead);
        eye.rotationYawHead += headDelta * 0.85F;
    }
}
