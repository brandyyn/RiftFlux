package com.voidsrift.riftflux.compat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** Loaded only by the existing TravellersGear presence-gated armor calculation. */
public final class TravellersGearInventoryApi {
    private TravellersGearInventoryApi() {}
    public static ItemStack[] get(EntityPlayer player) {
        return travellersgear.api.TravellersGearAPI.getExtendedInventory(player);
    }
}
