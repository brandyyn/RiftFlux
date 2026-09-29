package com.voidsrift.riftflux.pigs;

import com.voidsrift.riftflux.mixinhooks.IPetPig;
import com.voidsrift.riftflux.pets.PetKnockdown;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;

/** When a pet pig may fight, and whom (the rules of a tamed wolf's {@code func_142018_a}). */
final class PigFighting {
    private PigFighting() {
    }

    /** Tamed, allowed to fight (helmet or FightWithoutHelmet), awake, and its roster mode lets it engage. */
    static boolean mayFight(EntityPig pig, EntityLivingBase target) {
        return ((IPetPig) pig).riftflux$isTamed()
                && PigHelmets.canFight(pig)
                && !PetKnockdown.isKnockedDown(pig)
                && (target == null || PetRosterService.canEngageTarget(pig, target));
    }

    static EntityLivingBase getOwner(EntityPig pig) {
        Object owner = ((IEntityOwnable) (Object) pig).getOwner();
        return owner instanceof EntityLivingBase ? (EntityLivingBase) owner : null;
    }

    /** Like a wolf: never creepers or ghasts, the owner's own pets, or players the owner may not fight. */
    static boolean shouldAttack(EntityLivingBase target, EntityLivingBase owner) {
        if (target instanceof EntityCreeper || target instanceof EntityGhast) {
            return false;
        }
        if (target instanceof IEntityOwnable && ((IEntityOwnable) target).getOwner() == owner) {
            return false;
        }
        if (target instanceof EntityHorse && ((EntityHorse) target).isTame()) {
            return false;
        }
        return !(target instanceof EntityPlayer && owner instanceof EntityPlayer
                && !((EntityPlayer) owner).canAttackPlayer((EntityPlayer) target));
    }
}
