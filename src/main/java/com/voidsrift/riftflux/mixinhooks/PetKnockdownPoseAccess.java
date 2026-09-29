package com.voidsrift.riftflux.mixinhooks;

import net.minecraft.entity.EntityLivingBase;

/** Added to {@code RendererLivingEntity}: the knocked-down body transform, for things drawn on the pet (hats). */
public interface PetKnockdownPoseAccess {
    /** Applies the same GL transform {@code rotateCorpse} uses for a knocked-down pet, from its feet. */
    void riftflux$applyKnockdownPose(EntityLivingBase entity, float bodyYaw, float partialTicks);
}
