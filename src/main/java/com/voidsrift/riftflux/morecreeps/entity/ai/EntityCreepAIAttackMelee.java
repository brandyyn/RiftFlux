package com.voidsrift.riftflux.morecreeps.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Melee attack with a configurable reach (1.12.2 {@code EntityAIAttackMelee} plus a range parameter). */
public class EntityCreepAIAttackMelee extends EntityAIBase {
    protected final int attackInterval = 20;
    protected EntityCreature attacker;
    protected int attackTick;
    protected World world;
    protected double speedTowardsTarget;
    protected boolean longMemory;
    protected PathEntity path;
    private int delayCounter;
    private double targetX;
    private double targetY;
    private double targetZ;
    private final double range;

    public EntityCreepAIAttackMelee(EntityCreature creature, double speed, double range, boolean useLongMemory) {
        this.attacker = creature;
        this.world = creature.worldObj;
        this.speedTowardsTarget = speed;
        this.range = range;
        this.longMemory = useLongMemory;
        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target == null || !target.isEntityAlive()) {
            return false;
        }

        path = attacker.getNavigator().getPathToEntityLiving(target);
        if (path != null) {
            return true;
        }
        return getAttackReachSqr(target) >= attacker.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
    }

    @Override
    public boolean continueExecuting() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target == null || !target.isEntityAlive()) {
            return false;
        }
        if (!longMemory) {
            return !attacker.getNavigator().noPath();
        }
        if (!attacker.isWithinHomeDistance(
                MathHelper.floor_double(target.posX),
                MathHelper.floor_double(target.posY),
                MathHelper.floor_double(target.posZ))) {
            return false;
        }
        return !(target instanceof EntityPlayer) || !((EntityPlayer) target).capabilities.isCreativeMode;
    }

    @Override
    public void startExecuting() {
        attacker.getNavigator().setPath(path, speedTowardsTarget);
        delayCounter = 0;
    }

    @Override
    public void resetTask() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.isCreativeMode) {
            attacker.setAttackTarget(null);
        }
        attacker.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target == null) {
            return;
        }

        attacker.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        double distanceSq = attacker.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
        --delayCounter;

        if ((longMemory || attacker.getEntitySenses().canSee(target)) && delayCounter <= 0
                && (targetX == 0.0D && targetY == 0.0D && targetZ == 0.0D
                || target.getDistanceSq(targetX, targetY, targetZ) >= 1.0D
                || attacker.getRNG().nextFloat() < 0.05F)) {
            targetX = target.posX;
            targetY = target.boundingBox.minY;
            targetZ = target.posZ;
            delayCounter = 4 + attacker.getRNG().nextInt(7);

            if (distanceSq > 1024.0D) {
                delayCounter += 10;
            } else if (distanceSq > 256.0D) {
                delayCounter += 5;
            }

            if (!attacker.getNavigator().tryMoveToEntityLiving(target, speedTowardsTarget)) {
                delayCounter += 15;
            }
        }

        attackTick = Math.max(attackTick - 1, 0);
        checkAndPerformAttack(target, distanceSq);
    }

    protected void checkAndPerformAttack(EntityLivingBase target, double distanceSq) {
        if (distanceSq <= getAttackReachSqr(target) && attackTick <= 0) {
            attackTick = attackInterval;
            attacker.swingItem();
            attacker.attackEntityAsMob(target);
        }
    }

    protected double getAttackReachSqr(EntityLivingBase target) {
        return range + target.width;
    }
}
