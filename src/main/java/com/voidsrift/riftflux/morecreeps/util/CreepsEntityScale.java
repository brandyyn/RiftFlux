package com.voidsrift.riftflux.morecreeps.util;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.IEntityCanChangeSize;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.entity.EntityScale;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.IBossDisplayData;

/**
 * Shrink and grow ray support for creatures without their own 1.2.5 size logic (option RaysAffectAllMobs): vanilla
 * mobs, other RiftFlux mobs and More Creeps creatures that 1.2.5 did not let the rays resize. The scale is stored on
 * the entity ({@link ICreepsScalable}), saved with it, sent to clients and applied to the hitbox and the rendered model.
 */
public final class CreepsEntityScale {
    private CreepsEntityScale() {
    }

    /** True when the rays resize {@code entity} through this class. Players, bosses and multi-part mobs are left alone. */
    public static boolean canScale(Entity entity) {
        return ItemsConfig.RAYS_AFFECT_ALL_MOBS
                && entity instanceof EntityLiving
                && entity instanceof ICreepsScalable
                && !(entity instanceof IBossDisplayData)
                && entity.getParts() == null
                && !(entity instanceof EntityCreepBase && entity instanceof IEntityCanChangeSize);
    }

    /** The creature a ray hit: the owner when {@code entity} is a body part of a larger creature. */
    public static Entity resolveTarget(Entity entity) {
        return com.voidsrift.riftflux.entity.EntityParts.resolve(entity);
    }

    public static float getScale(Entity entity) {
        return EntityScale.get(entity);
    }

    /** Grows {@code entity} one ray step up to the configured maximum. Server side; returns true when it grew. */
    public static boolean grow(Entity entity) {
        float scale = getScale(entity);
        if (scale >= ItemsConfig.RAY_ALL_MOBS_MAX_SIZE) {
            return false;
        }
        setScale(entity, Math.min(ItemsConfig.RAY_ALL_MOBS_MAX_SIZE, scale + ItemsConfig.RAY_ALL_MOBS_STEP));
        return true;
    }

    /**
     * Shrinks {@code entity} one ray step down to the configured minimum. Server side; returns false when it already is
     * at the minimum, where the shrink ray finishes it off as 1.2.5 did with its own creatures.
     */
    public static boolean shrink(Entity entity) {
        float scale = getScale(entity);
        if (scale <= ItemsConfig.RAY_ALL_MOBS_MIN_SIZE) {
            return false;
        }
        setScale(entity, Math.max(ItemsConfig.RAY_ALL_MOBS_MIN_SIZE, scale - ItemsConfig.RAY_ALL_MOBS_STEP));
        return true;
    }

    private static void setScale(Entity entity, float scale) {
        EntityScale.set(entity, scale);
    }

}
