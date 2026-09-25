package com.voidsrift.riftflux.combat;

import cpw.mods.fml.common.registry.IThrowableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

/** Shared, source-based ranged attack classification for RiftFlux combat bonuses. */
public final class RangedAttackHelper {
    private RangedAttackHelper() {
    }

    public static boolean isRangedDamage(DamageSource source, EntityPlayer attacker) {
        if (source == null || attacker == null || getPlayerAttacker(source) != attacker) {
            return false;
        }
        Entity directSource = source.getSourceOfDamage();
        return source.isProjectile()
                || directSource instanceof IProjectile
                || source instanceof EntityDamageSourceIndirect
                && directSource != null
                && directSource != attacker;
    }

    /** Classifies projectile/indirect damage without requiring a player attacker. */
    public static boolean isRangedDamage(DamageSource source) {
        if (source == null) {
            return false;
        }
        Entity directSource = source.getSourceOfDamage();
        return source.isProjectile()
                || directSource instanceof IProjectile
                || source instanceof EntityDamageSourceIndirect;
    }

    /** Classifies direct entity attacks while excluding projectiles and indirect sources. */
    public static boolean isMeleeDamage(DamageSource source) {
        return source instanceof EntityDamageSource
                && !(source instanceof EntityDamageSourceIndirect)
                && !isRangedDamage(source)
                && source.getEntity() != null;
    }

    public static EntityPlayer getPlayerAttacker(DamageSource source) {
        if (source == null) {
            return null;
        }
        Entity attributed = source.getEntity();
        if (attributed instanceof EntityPlayer) {
            return (EntityPlayer)attributed;
        }
        return getPlayerShooter(source.getSourceOfDamage());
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
