package com.voidsrift.riftflux.combat;

import cpw.mods.fml.common.registry.IThrowableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

/** Shared, source-based ranged attack classification for RiftFlux combat bonuses. */
public final class RangedAttackHelper {
    private RangedAttackHelper() {
    }

    public static boolean isRangedDamage(DamageSource source, EntityPlayer attacker) {
        if (source == null || attacker == null || source.getEntity() != attacker) {
            return false;
        }
        Entity directSource = source.getSourceOfDamage();
        return source.isProjectile()
                || directSource instanceof IProjectile
                || source instanceof EntityDamageSourceIndirect && directSource != null && directSource != attacker;
    }

    public static EntityPlayer getPlayerShooter(Entity projectile) {
        Entity shooter = null;
        // Check IThrowableEntity before EntityArrow. Several RiftFlux projectiles
        // extend EntityArrow but keep their shooter in their own synced field.
        if (projectile instanceof IThrowableEntity) {
            shooter = ((IThrowableEntity)projectile).getThrower();
        } else if (projectile instanceof EntityThrowable) {
            shooter = ((EntityThrowable)projectile).getThrower();
        } else if (projectile instanceof EntityArrow) {
            shooter = ((EntityArrow)projectile).shootingEntity;
        }
        return shooter instanceof EntityPlayer ? (EntityPlayer)shooter : null;
    }
}
