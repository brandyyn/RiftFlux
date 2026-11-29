package com.voidsrift.riftflux.minecart;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

/**
 * Moving vehicles plowing through living things: they are never stopped or slowed, and knock what they hit out of the
 * way, harder the faster they go. Above RoadKillSpeed they also deal damage, like Railcraft's locomotives, growing
 * with speed up to RoadKillMaxDamage at the vehicle's full speed.
 */
public final class RoadKill {
    /** Below this speed (blocks per tick, squared) a vehicle counts as standing still and collides as usual. */
    private static final double MOVING_SPEED_SQ = 0.02D * 0.02D;
    /** Knockback along the vehicle's travel, per block per tick of its speed. */
    private static final double FORWARD_KNOCK = 1.2D;
    /** Knockback away from the vehicle's path, per block per tick of its speed, and at least this much. */
    private static final double SIDE_KNOCK = 0.8D;
    private static final double MIN_SIDE_KNOCK = 0.25D;

    private RoadKill() {
    }

    /**
     * Server side. Knocks {@code target} out of the way (and damages it at road kill speed) and returns true when
     * {@code vehicle} is moving and should pass through it instead of colliding. Safe to call several times a tick for
     * the same pair: knockback only ever raises the target's velocity to the hit's, and damage respects hurt immunity.
     *
     * @param driver    whoever drives the vehicle: never hit, and credited with kills (may be null)
     * @param fullSpeed the vehicle's full speed in blocks per tick, where damage reaches the cap
     * @param shove     whether a moving vehicle below road kill speed plows through; false leaves slow collisions
     *                  to vanilla (empty carts picking up mobs)
     */
    public static boolean hit(Entity vehicle, Entity driver, Entity target, double fullSpeed, boolean shove) {
        // Cheapest and most decisive checks first: most queries are for non-living entities or still vehicles.
        if (!(target instanceof EntityLivingBase) || target == driver) {
            return false;
        }
        double speedSq = vehicle.motionX * vehicle.motionX + vehicle.motionZ * vehicle.motionZ;
        if (speedSq <= MOVING_SPEED_SQ) {
            return false;
        }
        // Standing on top of it (Railcraft's carts are solid): riding along, not in the way.
        if (target.boundingBox.minY > (vehicle.boundingBox.minY + vehicle.boundingBox.maxY) * 0.5D) {
            return false;
        }
        boolean damage = MinecartConfig.roadKill && speedSq > MinecartConfig.roadKillSpeedSq;
        if (!damage && !shove || target.ridingEntity != null || target instanceof IBossDisplayData || !target.isEntityAlive()) {
            return false;
        }
        double speed = Math.sqrt(speedSq);
        EntityLivingBase living = (EntityLivingBase) target;
        // Skip building a damage source while the target is still immune from the last hit; the vehicle's path is
        // queried several times a tick, so this is the common case once something has been hit.
        if (damage && MinecartConfig.roadKillMaxDamage > 0.0F && living.hurtResistantTime <= living.maxHurtResistantTime / 2
                && (MinecartConfig.roadKillHitsPlayers || !(target instanceof EntityPlayer))) {
            DamageSource source = driver != null
                    ? new EntityDamageSourceIndirect("riftflux.cart", vehicle, driver)
                    : new EntityDamageSource("riftflux.cart", vehicle);
            // Grows from nothing at RoadKillSpeed to the cap at full speed.
            double threshold = Math.sqrt(MinecartConfig.roadKillSpeedSq);
            double share = fullSpeed > threshold ? (speed - threshold) / (fullSpeed - threshold) : 1.0D;
            living.attackEntityFrom(source, MinecartConfig.roadKillMaxDamage * (float) Math.min(1.0D, share));
        }
        knock(vehicle, target, speed, damage);
        return true;
    }

    /** Sends the target forwards along the vehicle's travel and out to the side it is on, upwards when run over. */
    private static void knock(Entity vehicle, Entity target, double speed, boolean runOver) {
        double dirX = vehicle.motionX / speed;
        double dirZ = vehicle.motionZ / speed;
        double offX = target.posX - vehicle.posX;
        double offZ = target.posZ - vehicle.posZ;
        double ahead = offX * dirX + offZ * dirZ;
        double sideX = offX - dirX * ahead;
        double sideZ = offZ - dirZ * ahead;
        double sideLength = Math.sqrt(sideX * sideX + sideZ * sideZ);
        if (sideLength < 1.0E-3D) {
            // Dead centre: pick the vehicle's right.
            sideX = -dirZ;
            sideZ = dirX;
            sideLength = 1.0D;
        }
        double side = Math.max(MIN_SIDE_KNOCK, speed * SIDE_KNOCK) / sideLength;
        double pushX = dirX * speed * FORWARD_KNOCK + sideX * side;
        double pushZ = dirZ * speed * FORWARD_KNOCK + sideZ * side;
        double lift = runOver ? Math.min(0.9D, 0.2D + speed * 0.6D) : 0.1D;

        // Raise the target's velocity to the hit's rather than adding to it, so repeated queries stay idempotent.
        double pushSq = pushX * pushX + pushZ * pushZ;
        if (target.motionX * pushX + target.motionZ * pushZ < pushSq) {
            target.motionX = pushX;
            target.motionZ = pushZ;
            target.velocityChanged = true;
        }
        if (target.motionY < lift) {
            target.motionY = lift;
            target.velocityChanged = true;
        }
        target.isAirBorne = true;
    }
}
