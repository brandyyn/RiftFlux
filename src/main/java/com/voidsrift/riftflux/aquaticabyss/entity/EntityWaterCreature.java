package com.voidsrift.riftflux.aquaticabyss.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/** Schooling, fleeing water creature (1.1.1 {@code WaterCreature}); only the Seahorse uses it here. */
public abstract class EntityWaterCreature extends EntityAquaticCreature implements IAnimals {
    /** Server only. */
    public AquaticSchool school;
    protected double fleeDistance = 10.0D;
    protected EntityLivingBase fleeFromEntity;
    protected EntityLivingBase followEntity;
    protected Vec3 fleeLookVec;

    public EntityWaterCreature(World world) {
        super(world);
        if (!world.isRemote) {
            initSchool();
        }
    }

    public void initSchool() {
        school = new AquaticSchool(this);
    }

    @Override
    public boolean isInWater() {
        return worldObj.handleMaterialAcceleration(boundingBox.expand(0.0D, -0.1D, 0.0D), Material.water, this);
    }

    public boolean shouldLeaveSchool() {
        return rand.nextInt(1800) == 0;
    }

    public boolean canCombineWith(AquaticSchool otherSchool) {
        return true;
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

            EntityWaterCreature leader = school.getLeader();
            if (leader == null || leader.isDead) {
                school.chooseRandomLeader();
            }
            if (leader == this) {
                school.updateSchool();
            }
            if (!school.ridinSolo() && shouldLeaveSchool()) {
                school.removeCreature(this);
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
        if (fleeFromEntity != null && riddenByEntity == null) {
            if (fleeLookVec == null || rand.nextInt(30) == 0) {
                fleeLookVec = Vec3.createVectorHelper(posX - fleeFromEntity.posX, randomFleeY(), posZ - fleeFromEntity.posZ);
                for (int i = 0; i < 4 && !isClearPath(posX + fleeLookVec.xCoord, posY + fleeLookVec.yCoord, posZ + fleeLookVec.zCoord); ++i) {
                    fleeLookVec.yCoord = randomFleeY();
                }

                fleeLookVec = fleeLookVec.normalize();
                float length = 4.0F;
                fleeLookVec.xCoord *= length;
                fleeLookVec.yCoord *= length;
                fleeLookVec.zCoord *= length;
            }

            getLookHelper().setLookPosition(posX + fleeLookVec.xCoord, posY + fleeLookVec.yCoord, posZ + fleeLookVec.zCoord, 10.0F, 85.0F);
            if (isCollidedHorizontally && motionY < 0.2F) {
                motionY = 0.2F;
            }

            targetSpeed = getMovementSpeed() * 2.0D;
            if (getDistanceSqToEntity(fleeFromEntity) > fleeDistance * fleeDistance) {
                resetFleeDistance();
                fleeFromEntity = null;
                fleeLookVec = null;
            }
        } else if (followEntity != null) {
            getLookHelper().setLookPositionWithEntity(followEntity, 6.0F, 85.0F);
            if (isCollidedHorizontally && motionY < 0.2F) {
                motionY = 0.2F;
            }
            if (getDistanceSqToEntity(followEntity) > 1.0D) {
                targetSpeed = getMovementSpeed();
            }
        } else if (targetVec != null) {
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

        if (findNewPath() && ticksExisted > 20 && school.getLeader() == this) {
            setRandomPath();
        }

        if (getFlees()) {
            fleeFromNearbyPlayers();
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

    private double randomFleeY() {
        return 2.0D + (2.0D + rand.nextFloat() * 3.0D) * (rand.nextBoolean() ? 1 : -1);
    }

    public final double getMovementSpeed() {
        return getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * 0.8F;
    }

    /** Multiplier on the creature's own swimming (wandering, schooling, fleeing). */
    protected double getSwimSpeedScale() {
        return 1.0D;
    }

    public void resetFleeDistance() {
        fleeDistance = 8.0D + rand.nextFloat() * 4.0D;
    }

    public float getClosestPathDist() {
        return 1.0F;
    }

    public boolean getFlees() {
        return false;
    }

    public void fleeFromNearbyPlayers() {
        if (getTamed()) {
            return;
        }
        List<?> list = worldObj.getEntitiesWithinAABB(EntityPlayer.class, boundingBox.expand(6.0D, 4.0D, 6.0D));
        for (int i = 0; i < list.size(); ++i) {
            EntityPlayer player = (EntityPlayer)list.get(i);
            double distSq = getDistanceSqToEntity(player);
            if (distSq > 36.0D) {
                continue;
            }
            float angle = (float)Math.atan2(player.posZ - posZ, player.posX - posX) * (180F / (float)Math.PI) - 90.0F;
            angle = wrapAngleAround(angle, rotationYaw);
            float delta = Math.abs(angle - rotationYaw);
            if (delta < 90.0F || distSq < 4.0D && delta < 120.0F) {
                fleeFromEntity = player;
                targetVec = null;
            }
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!worldObj.isRemote) {
            if (!school.ridinSolo()) {
                school.removeCreature(this);
            }
            if (school.getLeader() == this) {
                school.chooseRandomLeader();
            }
        }
    }
}
