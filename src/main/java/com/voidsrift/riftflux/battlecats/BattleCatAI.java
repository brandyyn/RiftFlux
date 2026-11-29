package com.voidsrift.riftflux.battlecats;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.MathHelper;

/** Combat tasks added to ocelots by the Battle Cats module. Only the pounce also applies to wild ocelots. */
public final class BattleCatAI {
    private BattleCatAI() {
    }

    /**
     * A crouch-and-spring pounce at the current attack target (a wild ocelot's prey, or a tamed cat's opponent): the
     * cat stops and crouches (vanilla's synced sneak flag, so the model shows it), then leaps at the target in an arc
     * scaled to the distance, striking once if it reaches the target in the air. A deadline cooldown follows.
     */
    public static final class Pounce extends EntityAIBase {
        private static final int WINDUP_TICKS = 15;
        private static final int MAX_AIR_TICKS = 40;
        private static final double MIN_DISTANCE_SQ = 2.5D * 2.5D;
        private static final double MAX_DISTANCE_SQ = 6.0D * 6.0D;

        private final EntityOcelot cat;
        private EntityLivingBase target;
        private int phaseTicks;
        private boolean leaping;
        private boolean leftGround;
        private boolean struck;
        private int cooldownUntil;

        public Pounce(EntityOcelot cat) {
            this.cat = cat;
            // Move, look and jump: nothing else steers the cat while it pounces.
            this.setMutexBits(7);
        }

        @Override
        public boolean shouldExecute() {
            if (this.cat.ticksExisted < this.cooldownUntil || !this.cat.onGround || this.cat.isSitting()) {
                return false;
            }
            EntityLivingBase target = this.cat.getAttackTarget();
            if (target == null || !target.isEntityAlive() || this.cat.getRNG().nextInt(4) != 0) {
                return false;
            }
            double distanceSq = this.cat.getDistanceSqToEntity(target);
            if (distanceSq < MIN_DISTANCE_SQ || distanceSq > MAX_DISTANCE_SQ || !this.cat.getEntitySenses().canSee(target)) {
                return false;
            }
            this.target = target;
            return true;
        }

        @Override
        public boolean continueExecuting() {
            if (!this.leaping) {
                return this.target.isEntityAlive() && this.cat.getAttackTarget() == this.target;
            }
            return this.phaseTicks < MAX_AIR_TICKS && !(this.leftGround && this.cat.onGround);
        }

        @Override
        public boolean isInterruptible() {
            return !this.leaping;
        }

        @Override
        public void startExecuting() {
            this.phaseTicks = 0;
            this.leaping = false;
            this.leftGround = false;
            this.struck = false;
            this.cat.getNavigator().clearPathEntity();
            this.cat.setSneaking(true);
        }

        @Override
        public void updateTask() {
            ++this.phaseTicks;
            if (!this.leaping) {
                this.cat.getLookHelper().setLookPositionWithEntity(this.target, 30.0F, 30.0F);
                if (this.phaseTicks >= WINDUP_TICKS) {
                    this.leap();
                }
                return;
            }
            if (!this.cat.onGround) {
                this.leftGround = true;
            }
            if (!this.struck && this.target.isEntityAlive() && this.cat.getDistanceSqToEntity(this.target) < 2.25D) {
                this.struck = true;
                this.cat.attackEntityAsMob(this.target);
            }
        }

        private void leap() {
            this.leaping = true;
            this.phaseTicks = 0;
            this.cat.setSneaking(false);
            double dx = this.target.posX - this.cat.posX;
            double dz = this.target.posZ - this.cat.posZ;
            double horizontal = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (horizontal < 1.0E-4D) {
                return;
            }
            // About 0.17 blocks/tick of horizontal speed per block of distance lands the arc on targets 2.5-6 away.
            double speed = Math.min(1.1D, Math.max(0.5D, horizontal * 0.17D));
            this.cat.motionX = dx / horizontal * speed;
            this.cat.motionZ = dz / horizontal * speed;
            this.cat.motionY = 0.5D;
            this.cat.rotationYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
            this.cat.renderYawOffset = this.cat.rotationYaw;
        }

        @Override
        public void resetTask() {
            this.cat.setSneaking(false);
            this.target = null;
            this.leaping = false;
            this.cooldownUntil = this.cat.ticksExisted + 60 + this.cat.getRNG().nextInt(40);
        }
    }

    /** Melee attack above the follow-owner task, so a tamed cat engages its target like a tamed wolf. */
    public static final class Attack extends EntityAIAttackOnCollide {
        private final EntityOcelot cat;

        public Attack(EntityOcelot cat) {
            super(cat, 1.2D, true);
            this.cat = cat;
        }

        @Override
        public boolean shouldExecute() {
            return this.cat.isTamed() && !this.cat.isSitting() && super.shouldExecute();
        }
    }

    /** Retaliation against whatever hurt the cat; wild ocelots keep fleeing instead. No call for help: nearby wild ocelots would join in. */
    public static final class Retaliate extends EntityAIHurtByTarget {
        private final EntityOcelot cat;

        public Retaliate(EntityOcelot cat) {
            super(cat, false);
            this.cat = cat;
        }

        @Override
        public boolean shouldExecute() {
            return this.cat.isTamed() && super.shouldExecute();
        }
    }
}
