package com.voidsrift.riftflux.mixinhooks;

import net.minecraft.entity.player.EntityPlayer;

/** Added to {@code EntityLivingBase}: calls its protected {@code getExperiencePoints} without reflection. */
public interface EntityExperienceInvoker {
    int riftflux$getExperiencePoints(EntityPlayer player);
}
