package com.voidsrift.riftflux.fishing.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;

public interface ClientFishingHooks {
    boolean riftflux$hasAttachedFishingHook(EntityPlayer player);

    static boolean isAttached(EntityFishHook hook, EntityPlayer player) {
        return hook != null
                && !hook.isDead
                && hook.worldObj == player.worldObj
                && hook.field_146042_b == player
                && hook.field_146043_c != null
                && !hook.field_146043_c.isDead;
    }
}
