package com.voidsrift.riftflux.specialarmor;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;

public final class SlimeyBootsEvents {
    private static final double AIR_SPEED_FACTOR = 0.95F;
    private static final double FALL_SPEED_FACTOR = 0.2353455252;
    private static final int CONTACT_GRACE_TICKS = 5;
    private static final String BOUNCE_SOUND = "mob.slime.small";

    public interface BounceHolder {
        Bounce riftflux$getSlimeyBounce();

        void riftflux$setSlimeyBounce(Bounce bounce);
    }

    // Native bounce items get first chance to handle the landing.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onFall(LivingFallEvent event) {
        EntityLivingBase entity = event.entityLiving;
        if (entity.fallDistance <= 2.0F || !EnchantmentSlimey.isActiveOn(entity.getEquipmentInSlot(1))) {
            return;
        }
        if (entity.isSneaking()) {
            event.distance = 1.0F;
            return;
        }

        event.setCanceled(true);
        if (!entity.worldObj.isRemote) {
            entity.motionX /= AIR_SPEED_FACTOR;
            entity.motionZ /= AIR_SPEED_FACTOR;
            if (entity instanceof EntityPlayerMP) {
                // Server players report fall distance. Mobs have an authoritative impact velocity.
                double fallSpeed = Math.sqrt(entity.fallDistance / FALL_SPEED_FACTOR);
                entity.motionY = FALL_SPEED_FACTOR * fallSpeed / 2.0;
                entity.velocityChanged = true;
                trackBounce(entity, 0.0);
            } else {
                entity.motionY *= -0.9;
                trackBounce(entity, entity.motionY);
            }
            entity.isAirBorne = true;
            entity.onGround = false;
            event.distance = 0.0F;
        } else {
            trackBounce(entity, 0.0);
        }
        entity.playSound(BOUNCE_SOUND, 1.0F, 1.0F);
    }

    private static void trackBounce(EntityLivingBase entity, double reboundY) {
        if (entity instanceof FakePlayer) {
            return;
        }
        BounceHolder holder = (BounceHolder) entity;
        Bounce bounce = holder.riftflux$getSlimeyBounce();
        if (bounce == null) {
            holder.riftflux$setSlimeyBounce(new Bounce(entity, reboundY));
        } else if (reboundY != 0.0) {
            bounce.reboundY = reboundY;
            bounce.reboundTick = entity.ticksExisted + 1;
            bounce.speedSquared = horizontalSpeedSquared(entity);
            bounce.angle = Heading.atan2(entity.motionZ, entity.motionX);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingUpdateEvent event) {
        EntityLivingBase entity = event.entityLiving;
        BounceHolder holder = (BounceHolder) entity;
        Bounce bounce = holder.riftflux$getSlimeyBounce();
        if (bounce == null) {
            return;
        }
        if (entity.isDead || entity.noClip || !EnchantmentSlimey.isActiveOn(entity.getEquipmentInSlot(1))) {
            holder.riftflux$setSlimeyBounce(null);
            return;
        }

        int tick = entity.ticksExisted;
        if (bounce.reboundTick == tick) {
            entity.motionY = bounce.reboundY;
            bounce.reboundTick = 0;
        }
        boolean inAir = !entity.onGround && !entity.isInWater() && !entity.isOnLadder();
        if (inAir && bounce.speedSquared > 0.0) {
            preserveMomentum(entity, bounce, tick);
        }
        if (bounce.wasInAir && !inAir) {
            if (bounce.endTick == 0) {
                bounce.endTick = tick + CONTACT_GRACE_TICKS;
            } else if (tick > bounce.endTick) {
                holder.riftflux$setSlimeyBounce(null);
            }
        } else {
            bounce.endTick = 0;
            bounce.wasInAir = true;
        }
    }

    private static void preserveMomentum(EntityLivingBase entity, Bounce bounce, int tick) {
        double speedSquared = horizontalSpeedSquared(entity);
        if (speedSquared == 0.0) {
            if (bounce.stoppedTick == 0) {
                bounce.stoppedTick = tick + CONTACT_GRACE_TICKS;
            } else if (tick > bounce.stoppedTick) {
                bounce.speedSquared = 0.0;
            }
        } else if (speedSquared < bounce.speedSquared) {
            bounce.stoppedTick = 0;
            double scale = Math.sqrt(bounce.speedSquared / speedSquared) * AIR_SPEED_FACTOR;
            if (scale > 1.0) {
                entity.motionX *= scale;
                entity.motionZ *= scale;
                entity.isAirBorne = true;
                bounce.speedSquared = bounce.speedSquared * AIR_SPEED_FACTOR * AIR_SPEED_FACTOR;
                double angle = Heading.atan2(entity.motionZ, entity.motionX);
                if (Math.abs(angle - bounce.angle) > 1.0) {
                    entity.playSound(BOUNCE_SOUND, 1.0F, 1.0F);
                }
                bounce.angle = angle;
            } else {
                bounce.speedSquared = speedSquared;
                bounce.angle = Heading.atan2(entity.motionZ, entity.motionX);
            }
        }
    }

    private static double horizontalSpeedSquared(EntityLivingBase entity) {
        return entity.motionX * entity.motionX + entity.motionZ * entity.motionZ;
    }

    public static final class Bounce {
        private double reboundY;
        private int reboundTick;
        private int stoppedTick;
        private double speedSquared;
        private boolean wasInAir;
        private int endTick;
        private double angle;

        private Bounce(EntityLivingBase entity, double reboundY) {
            this.reboundY = reboundY;
            reboundTick = reboundY != 0.0 ? entity.ticksExisted + 1 : 0;
            speedSquared = horizontalSpeedSquared(entity);
        }
    }

    // Match the reference direction approximation so the one-radian sound threshold behaves the same.
    private static final class Heading {
        private static final double INDEX_BIAS = Double.longBitsToDouble(4805340802404319232L);
        private static final double[] ASIN = new double[257];
        private static final double[] COS = new double[257];

        static {
            for (int index = 0; index < ASIN.length; index++) {
                ASIN[index] = Math.asin(index / 256.0);
                COS[index] = Math.cos(ASIN[index]);
            }
        }

        private static double atan2(double y, double x) {
            double magnitudeSquared = x * x + y * y;
            if (Double.isNaN(magnitudeSquared)) {
                return Double.NaN;
            }
            boolean negativeY = y < 0.0;
            boolean negativeX = x < 0.0;
            x = negativeX ? -x : x;
            y = negativeY ? -y : y;
            boolean steep = y > x;
            if (steep) {
                double previousX = x;
                x = y;
                y = previousX;
            }
            long bits = Double.doubleToRawLongBits(magnitudeSquared);
            double inverseLength = Double.longBitsToDouble(6910469410427058090L - (bits >> 1));
            inverseLength *= 1.5 - 0.5 * magnitudeSquared * inverseLength * inverseLength;
            x *= inverseLength;
            y *= inverseLength;

            double biasedY = INDEX_BIAS + y;
            int index = (int) Double.doubleToRawLongBits(biasedY);
            double error = y * COS[index] - x * (biasedY - INDEX_BIAS);
            double angle = ASIN[index] + (6.0 + error * error) * error * (1.0 / 6.0);
            if (steep) {
                angle = Math.PI / 2.0 - angle;
            }
            if (negativeX) {
                angle = Math.PI - angle;
            }
            return negativeY ? -angle : angle;
        }
    }
}
