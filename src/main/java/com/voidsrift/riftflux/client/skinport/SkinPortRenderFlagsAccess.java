package com.voidsrift.riftflux.client.skinport;

import net.minecraft.entity.player.EntityPlayer;

/** Exposes SkinPort's per-player skin-part flags to the redirected arm draw. */
public interface SkinPortRenderFlagsAccess {
    int riftflux$getSkinCustomizationFlags(EntityPlayer player);
}
