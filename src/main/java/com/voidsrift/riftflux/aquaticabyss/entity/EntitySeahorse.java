package com.voidsrift.riftflux.aquaticabyss.entity;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssConfig;
import com.voidsrift.riftflux.aquaticabyss.bone.Euler;
import com.voidsrift.riftflux.entity.EntityScale;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Rideable seahorse (based on 1.1.1 {@code Seahorse}). Seahorses school and flee from players, but any player can
 * ride one without taming it and steers it by looking. A ridden seahorse keeps at least {@link #MIN_RIDE_DEPTH}
 * blocks of water above it.
 */
public class EntitySeahorse extends EntityWaterCreature {
    /** Blocks of water a ridden seahorse keeps above its body. */
    private static final int MIN_RIDE_DEPTH = 3;

    public int mark;
    public float red = 0.79607844F;
    public float green = 0.8509804F;
    public float blue = 0.43529412F;
    public boolean colorful;
    private float netRideSpeed;
    private float netRideVertical;

    public EntitySeahorse(World world) {
        super(world);
        float size = AquaticAbyssConfig.seahorseSize;
        setSize(0.95F * size, 2.2F * size);
        scale = size;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(AquaticAbyssConfig.seahorseHealth);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
    }

    @Override
    protected double getSwimSpeedScale() {
        return AquaticAbyssConfig.seahorseSwimSpeed;
    }

    @Override
    public void setDetails(Random seed) {
        super.setDetails(seed);
        colorful = seed.nextInt(3) == 0;
        if (colorful) {
            red = seed.nextFloat();
            green = seed.nextFloat();
            blue = seed.nextFloat();
        }
        mark = seed.nextInt(3);
    }

    @Override
    public void initSchool() {
        super.initSchool();
        school.setMaxSize(6 + rand.nextInt(2));
        school.setRadius(school.getMaxSize() * 1.2F);
    }

    @Override
    public boolean isInWater() {
        return worldObj.handleMaterialAcceleration(boundingBox.expand(0.0D, -1.1D * scale, 0.0D), Material.water, this);
    }

    @Override
    public boolean getRotatePitch() {
        return false;
    }

    @Override
    public float getClosestPathDist() {
        return 2.0F;
    }

    @Override
    public boolean setRandomPath() {
        double x = posX + (4.0D + rand.nextFloat() * 5.0D) * (rand.nextBoolean() ? 1 : -1);
        double y = posY + (rand.nextFloat() - 0.5D) * 8.0D + addPathY();
        double z = posZ + (4.0D + rand.nextFloat() * 5.0D) * (rand.nextBoolean() ? 1 : -1);
        if (onLand()) {
            x = posX + (2.0D + rand.nextFloat() * 8.0D) * (rand.nextBoolean() ? 1 : -1);
            z = posZ + (2.0D + rand.nextFloat() * 8.0D) * (rand.nextBoolean() ? 1 : -1);
        }
        return trySetPath(x, y, z);
    }

    @Override
    public void resetFleeDistance() {
        fleeDistance = 10.0D + rand.nextFloat() * 6.0D;
        if (rand.nextInt(10) == 0) {
            fleeDistance = 24.0D + rand.nextFloat() * 8.0D;
        }
    }

    @Override
    public boolean getFlees() {
        return riddenByEntity == null;
    }

    @Override
    public boolean shouldDismountInWater(Entity rider) {
        return false;
    }

    @Override
    public void updateRiderPosition() {
        if (riddenByEntity != null) {
            Vec3 vec = new Euler(0.0F, rotationYaw, 0.0F).rotateVector(-0.3F * scale);
            riddenByEntity.setPosition(posX + vec.xCoord, posY + vec.yCoord + riddenByEntity.getYOffset() + 1.4D * scale * EntityScale.get(this),
                    posZ + vec.zCoord);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (riddenByEntity != null) {
            targetVec = null;
            followEntity = null;
            fleeFromEntity = null;
            fleeLookVec = null;
        }
    }

    /** A ridden seahorse cannot rise while fewer than {@link #MIN_RIDE_DEPTH} blocks of water are above it. */
    @Override
    public void moveEntity(double dx, double dy, double dz) {
        if (dy > 0.0D && riddenByEntity != null && isInWater() && !hasWaterAbove(MIN_RIDE_DEPTH)) {
            dy = 0.0D;
            if (motionY > 0.0D) {
                motionY = 0.0D;
            }
        }
        super.moveEntity(dx, dy, dz);
    }

    private boolean hasWaterAbove(int blocks) {
        int x = MathHelper.floor_double(posX);
        int z = MathHelper.floor_double(posZ);
        int top = MathHelper.floor_double(boundingBox.maxY);
        for (int y = top + 1; y <= top + blocks; y++) {
            if (worldObj.getBlock(x, y, z).getMaterial() != Material.water) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!(riddenByEntity instanceof EntityPlayer)) {
            super.moveEntityWithHeading(strafe, forward);
            return;
        }

        float target = wrapAngleAround(riddenByEntity.rotationYaw, rotationYaw);
        float yaw = rotationYaw + (target - rotationYaw) * 0.2F;
        if (Math.abs(target - yaw) > 30.0F || dPosX * dPosX + dPosY * dPosY + dPosZ * dPosZ > 1.6000002E-5F) {
            prevRotationYaw = rotationYaw = rotationYawHead = renderYawOffset = yaw;
        }

        EntityPlayer player = (EntityPlayer)riddenByEntity;
        if (!worldObj.isRemote) {
            double speed = getMovementSpeed() * 1.8D * AquaticAbyssConfig.seahorseRideSpeed;
            // Forward follows the rider's yaw on the level; jump rises and sprint dives.
            Vec3 vec = new Euler(0.0F, rotationYaw, 0.0F).rotateVector(1.0F);
            netRideSpeed = (float)(netRideSpeed + (speed * player.moveForward - netRideSpeed) * 0.1F);
            netRideVertical = (float)(netRideVertical + (speed * riderVertical - netRideVertical) * 0.2F);
            if (isInWater()) {
                moveEntity(vec.xCoord * netRideSpeed, netRideVertical, vec.zCoord * netRideSpeed);
            }
            super.moveEntityWithHeading(player.moveStrafing * (float)AquaticAbyssConfig.seahorseRideSpeed, 0.0F);
        } else {
            updateSwimLimbSwing();
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return (source.getEntity() == null || source.getEntity() != riddenByEntity) && super.attackEntityFrom(source, damage);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!worldObj.isRemote && riddenByEntity == null && player.getCurrentEquippedItem() == null) {
            player.rotationYaw = rotationYawHead;
            player.mountEntity(this);
            return true;
        }
        return super.interact(player);
    }

    @Override
    public boolean getCanSpawnHere() {
        return super.getCanSpawnHere() && posY <= 48.0D;
    }
}
