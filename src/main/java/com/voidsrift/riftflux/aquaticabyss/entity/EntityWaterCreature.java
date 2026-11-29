package com.voidsrift.riftflux.aquaticabyss.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/** Independently wandering water creature; only the Seahorse uses it here. */
public abstract class EntityWaterCreature extends EntityAquaticCreature implements IAnimals {

    public EntityWaterCreature(World world) {
        super(world);
    }

    @Override
    protected double getWaterCheckInset() {
        return 0.1D;
    }

    @Override
    public void onUpdate() {
        double prevX = posX;
        double prevY = posY;
        double prevZ = posZ;
        super.onUpdate();
        dPosX = posX - prevX;
        dPosY = posY - prevY;
        dPosZ = posZ - prevZ;
        if (!worldObj.isRemote) {
            if (getTamed() && ticksExisted % 100 == 0) {
                heal(2.0F);
            }

        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!isInWater()) {
            if (onGround) {
                currentPitch *= 0.6F;
            } else {
                double d = MathHelper.sqrt_double(dPosX * dPosX + dPosZ * dPosZ);
                float pitch = -((float)Math.atan2(dPosY, d)) * (180F / (float)Math.PI);
                currentPitch += (pitch - currentPitch) * 0.4F;
            }
        } else {
            currentPitch += (rotationPitch - currentPitch) * 0.05F;
        }

        if (!worldObj.isRemote) {
            moveCreature();
        }
    }

    @Override
    protected void moveCreature() {
        double targetSpeed = 0.0D;
        if (targetVec != null) {
            getLookHelper().setLookPosition(targetVec.xCoord, targetVec.yCoord, targetVec.zCoord, 10.0F, 85.0F);
            if (isCollidedHorizontally && motionY < 0.2F) {
                motionY = 0.2F;
            }

            targetSpeed = getMovementSpeed();
            if (!getTamed() && riddenByEntity instanceof EntityPlayer) {
                targetSpeed *= 2.2F;
            }

            double closestDist = getClosestPathDist();
            if (targetVec.squareDistanceTo(posX, posY, posZ) < closestDist * closestDist) {
                targetVec = null;
            }
        }

        if (findNewPath() && ticksExisted > 20) {
            setRandomPath();
        }

        Vec3 vec = getLookVec();
        targetSpeed *= getSwimSpeedScale();
        netSpeed += (targetSpeed - netSpeed) * 0.1D;
        if (onLand()) {
            netSpeed = 0.0D;
            if (targetVec != null && rand.nextInt(20) == 0) {
                motionX = vec.xCoord * 0.17F;
                motionY = 0.2F;
                motionZ = vec.zCoord * 0.17F;
            }
        }

        moveEntity(vec.xCoord * netSpeed, vec.yCoord * netSpeed, vec.zCoord * netSpeed);
    }

    public final double getMovementSpeed() {
        return getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * 0.8F;
    }

    /** Multiplier on the creature's own swimming (wandering). */
    protected double getSwimSpeedScale() {
        return 1.0D;
    }

    public float getClosestPathDist() {
        return 1.0F;
    }


}
