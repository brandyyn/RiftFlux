package com.voidsrift.riftflux.entity;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.avatar.appa.EntityBison;
import com.voidsrift.riftflux.avatar.appa.EntityBisonSeat;
import com.voidsrift.riftflux.palaria.entity.EntityNimatin;
import com.voidsrift.riftflux.palaria.entity.EntityNimatinSeat;
import com.voidsrift.riftflux.util.ConfigResolver;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

public final class MobSeatDismount {
    private MobSeatDismount() {
    }

    public static boolean dismount(Entity passenger) {
        if (passenger == null || passenger.ridingEntity == null) {
            return false;
        }
        if (passenger.ridingEntity instanceof EntityBisonSeat) {
            EntityBisonSeat seat = (EntityBisonSeat) passenger.ridingEntity;
            EntityBison parent = seat.getParent();
            if (parent != null && parent.ejectSeatPassenger(passenger)) {
                return true;
            }
        }
        if (passenger.ridingEntity instanceof EntityNimatinSeat) {
            EntityNimatinSeat seat = (EntityNimatinSeat) passenger.ridingEntity;
            EntityNimatin parent = seat.getParent();
            if (parent != null && parent.ejectSeatPassenger(passenger)) {
                return true;
            }
        }
        passenger.mountEntity(null);
        return true;
    }

    /** True for the invisible passenger seats owned by Appa or Nimatin. */
    public static boolean isAvatarSeat(Entity mount) {
        return mount instanceof EntityBisonSeat || mount instanceof EntityNimatinSeat;
    }

    public static boolean dismountWhenAttackedByPlayer(
            EntityLivingBase passenger,
            DamageSource source,
            float amount
    ) {
        if (amount <= 0.0F || source == null || !(source.getEntity() instanceof EntityPlayer)) {
            return false;
        }
        return dismountWhenAttackedByPlayer(passenger, (EntityPlayer) source.getEntity());
    }

    public static boolean dismountWhenAttackedByPlayer(
            EntityLivingBase passenger,
            EntityPlayer attacker
    ) {
        if (!ModConfig.dismountMobsWhenAttackedByPlayer
                || passenger == null
                || attacker == null
                || passenger.worldObj == null
                || passenger.worldObj.isRemote
                || passenger instanceof EntityPlayer
                || passenger.ridingEntity == null
                // Something the attacker carries (a knocked-down pet on its head) stays carried.
                || passenger.ridingEntity == attacker
                || ConfigResolver.matchesConfiguredEntity(
                        passenger,
                        ModConfig.playerAttackDismountMobBlacklist
                )) {
            return false;
        }
        return dismount(passenger);
    }
}
