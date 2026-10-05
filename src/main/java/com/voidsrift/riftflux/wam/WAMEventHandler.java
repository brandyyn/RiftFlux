package com.voidsrift.riftflux.wam;

import com.voidsrift.riftflux.wam.entity.EntityEnderTroll;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.util.AxisAlignedBB;

import java.util.List;

/**
 * Ender Troll and Enderman rivalry. Run from the troll's own update: it used to be a LivingUpdateEvent handler, i.e.
 * every living entity in the world checked every 20 ticks whether it was a troll or an enderman. Aggro is mutual and
 * the search range is the same both ways, so the troll's search alone finds every pair.
 */
public final class WAMEventHandler {
    private static final double TROLL_TARGET_RANGE = 24.0D;

    private WAMEventHandler() {
    }

    /** Called from {@link EntityEnderTroll#onLivingUpdate()} on the server. */
    public static void tickTroll(EntityEnderTroll troll) {
        if ((troll.ticksExisted + troll.getEntityId()) % 20 != 0 || hasLiveMutualTarget(troll)) {
            return;
        }
        EntityEnderman enderman = findNearest(EntityEnderman.class, troll, TROLL_TARGET_RANGE);
        if (enderman != null) {
            setMutualAggro(troll, enderman);
        }
    }

    private static boolean hasLiveMutualTarget(EntityLiving living) {
        EntityLivingBase target = living.getAttackTarget();
        if (!(target instanceof EntityLiving) || !target.isEntityAlive()
                || living.getDistanceSqToEntity(target) > TROLL_TARGET_RANGE * TROLL_TARGET_RANGE) {
            return false;
        }
        EntityLiving targetLiving = (EntityLiving) target;
        if (living instanceof EntityEnderTroll) {
            return target instanceof EntityEnderman
                    && targetLiving.getAttackTarget() == living;
        }
        if (living instanceof EntityEnderman) {
            return target instanceof EntityEnderTroll
                    && targetLiving.getAttackTarget() == living;
        }
        return false;
    }

    private static void setMutualAggro(EntityEnderTroll troll, EntityEnderman enderman) {
        if (troll == null || enderman == null || !troll.isEntityAlive() || !enderman.isEntityAlive()) {
            return;
        }

        troll.setAttackTarget(enderman);
        troll.setRevengeTarget(enderman);
        troll.getNavigator().tryMoveToEntityLiving(enderman, 1.0D);
        enderman.setAttackTarget(troll);
        enderman.setRevengeTarget(troll);
        enderman.setScreaming(true);
        enderman.getNavigator().tryMoveToEntityLiving(troll, 1.0D);
    }

    private static <T extends EntityLiving> T findNearest(Class<T> type, EntityLiving source, double range) {
        AxisAlignedBB bounds = source.boundingBox.expand(range, 8.0D, range);
        @SuppressWarnings("unchecked")
        List<T> found = source.worldObj.getEntitiesWithinAABB(type, bounds);
        T best = null;
        double bestDistance = Double.MAX_VALUE;

        for (T candidate : found) {
            if (candidate == null || candidate == source || !candidate.isEntityAlive()) {
                continue;
            }
            double distance = source.getDistanceSqToEntity(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }

        return best;
    }
}
