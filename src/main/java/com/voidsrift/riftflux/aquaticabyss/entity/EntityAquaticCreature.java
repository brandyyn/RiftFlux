package com.voidsrift.riftflux.aquaticabyss.entity;

import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import com.voidsrift.riftflux.waterbreath.WaterBreath;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Base of every Aquatic Abyss creature (1.1.1 {@code AquaticCreature}).
 *
 * <p>The original kept its client-visible state in custom DataWatcher entries. RiftFlux does not add those, so the
 * state lives in fields sent with the spawn packet ({@link IEntityAdditionalSpawnData}) and re-sent through
 * {@link EntitySyncHelper} whenever a setter calls {@link #markSyncDirty()}. Subclasses add fields by overriding
 * {@link #writeClientData(NBTTagCompound)} / {@link #readClientData(NBTTagCompound)}.</p>
 */
public abstract class EntityAquaticCreature extends EntityCreature implements IEntitySyncData, IEntityAdditionalSpawnData {
    public int randNumTick;
    public float currentYaw;
    public float currentPitch;
    public float prevCurrentYaw;
    public float prevCurrentPitch;
    public float scale = 1.0F;
    protected double netSpeed;
    protected double dPosX;
    protected double dPosY;
    protected double dPosZ;
    protected Vec3 targetVec;
    /** Seed of the cosmetic details (colours, markings); rolled on both sides from the synced value. */
    private long detailsSeed;
    private boolean firstUpdate = true;
    private boolean syncDirty;
    /** Client: ticks since the last position packet, and the gap before it. */
    private int ticksSincePositionPacket;
    private int positionPacketInterval = 3;
    /** Server: the rider's vertical input, 1 rise (jump), -1 dive (sprint), 0 none. Set from the network thread. */
    public volatile int riderVertical;

    public EntityAquaticCreature(World world) {
        super(world);
        detailsSeed = rand.nextLong();
    }

    // ------------------------------------------------------------------------------------------------
    // Sync
    // ------------------------------------------------------------------------------------------------

    /** Queues a full sync packet at the end of this server tick. No-op on the client. */
    protected final void markSyncDirty() {
        if (worldObj != null && !worldObj.isRemote) {
            syncDirty = true;
        }
    }

    /** Writes client-visible state. Subclasses must call super. */
    protected void writeClientData(NBTTagCompound tag) {
        tag.setLong("Details", detailsSeed);
    }

    /** Reads state written by {@link #writeClientData(NBTTagCompound)}. Subclasses must call super. */
    protected void readClientData(NBTTagCompound tag) {
        detailsSeed = tag.getLong("Details");
    }

    @Override
    public final void rf$writeSyncData(NBTTagCompound tag) {
        writeClientData(tag);
    }

    @Override
    public final void rf$readSyncData(NBTTagCompound tag) {
        readClientData(tag);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        NBTTagCompound tag = new NBTTagCompound();
        writeClientData(tag);
        ByteBufUtils.writeTag(buffer, tag);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        NBTTagCompound tag = ByteBufUtils.readTag(buffer);
        if (tag != null) {
            readClientData(tag);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Details
    // ------------------------------------------------------------------------------------------------

    public long getDetailsSeed() {
        return detailsSeed;
    }

    public void setDetails(Random seed) {
        randNumTick = seed.nextInt(100);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    /** Counts toward the water creature cap like squid; tamed creatures do not use up the cap. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return type == EnumCreatureType.waterCreature && !(forSpawnCount && getTamed());
    }

    /** Tick the cached {@link #isInWater()} result belongs to; Integer.MIN_VALUE: not computed yet. */
    private int waterCheckTick = Integer.MIN_VALUE;
    private boolean cachedInWater;

    /** How far the water test box is shrunk from the bottom up (how deep the body must be to count as in water). */
    protected double getWaterCheckInset() {
        return 0.4D;
    }

    /**
     * Evaluated once per tick. handleMaterialAcceleration scans the blocks around the body and also applies the water
     * current to it; this is asked many times a tick (movement, land checks, breath, animation) and every frame by
     * the renderer, which repeated the scan and the current push each time.
     */
    @Override
    public boolean isInWater() {
        if (waterCheckTick != ticksExisted) {
            waterCheckTick = ticksExisted;
            cachedInWater = worldObj.handleMaterialAcceleration(
                    boundingBox.expand(0.0D, -getWaterCheckInset(), 0.0D), Material.water, this);
        }
        return cachedInWater;
    }

    public boolean onLand() {
        return !isInWater() && onGround;
    }

    public boolean getTamed() {
        return false;
    }

    /** Whether running out of air on land hurts this creature (configured per creature, e.g. tamed or ghost serpents). */
    protected boolean canDrownOnLand() {
        return true;
    }

    public boolean getRotatePitch() {
        return true;
    }

    /**
     * Water-mob breathing like vanilla squid, with the configured breath ({@code water mob breath}): refilled in water,
     * counting down on land, then 1 heart of drowning damage per second.
     */
    @Override
    public void onEntityUpdate() {
        int air = getAir();
        super.onEntityUpdate();
        int breath = WaterBreath.getBreathTicks(this);
        if (breath == WaterBreath.INFINITE || !canDrownOnLand()) {
            setAir(300);
        } else if (isEntityAlive() && !isInWater()) {
            setAir(--air);
            if (getAir() == -20) {
                setAir(0);
                attackEntityFrom(DamageSource.drown, 2.0F);
            }
        } else {
            setAir(breath);
        }
    }

    /**
     * Client: a slow swimmer only gets a position packet once it has moved 1/8 block, often several ticks apart, and
     * vanilla interpolates each packet over 3 ticks, so it glides and then stalls. Interpolate over the gap between
     * packets instead, so the movement stays continuous.
     */
    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        positionPacketInterval = Math.max(increments, Math.min(ticksSincePositionPacket, 20));
        ticksSincePositionPacket = 0;
        super.setPositionAndRotation2(x, y, z, yaw, pitch, positionPacketInterval);
    }

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) {
            ++ticksSincePositionPacket;
        }
        super.onUpdate();
        if (firstUpdate) {
            firstUpdate = false;
            setDetails(new Random(detailsSeed));
        }
        if (riddenByEntity == null) {
            riderVertical = 0;
        }
        if (syncDirty) {
            syncDirty = false;
            EntitySyncHelper.sync(this);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) {
            // The body follows the interpolated yaw; head-yaw packets arrive in steps and would make it snap.
            renderYawOffset = rotationYawHead = rotationYaw;
        } else {
            rotationYaw = renderYawOffset = rotationYawHead = MathHelper.wrapAngleTo180_float(rotationYawHead);
        }
        if (dPosX * dPosX + dPosY * dPosY + dPosZ * dPosZ < 1.6000002E-5F) {
            rotationPitch = 0.0F;
        }

        currentYaw = wrapAngleAround(currentYaw, rotationYaw);
        currentPitch = wrapAngleAround(currentPitch, rotationPitch);
        prevCurrentYaw = currentYaw;
        prevCurrentPitch = currentPitch;
        currentYaw += (rotationYaw - currentYaw) * 0.6F;
    }

    protected abstract void moveCreature();

    public boolean findNewPath() {
        return rand.nextInt(70) == 0 || onLand() && rand.nextInt(10) == 0;
    }

    protected double addPathY() {
        return getEyeHeight();
    }

    public boolean setRandomPath() {
        double x = posX + (3.0D + rand.nextFloat() * 3.0D) * (rand.nextBoolean() ? 1 : -1);
        double y = posY + (rand.nextFloat() - 0.5D) * 6.0D + addPathY();
        double z = posZ + (3.0D + rand.nextFloat() * 3.0D) * (rand.nextBoolean() ? 1 : -1);
        if (onLand()) {
            x = posX + (2.0D + rand.nextFloat() * 8.0D) * (rand.nextBoolean() ? 1 : -1);
            z = posZ + (2.0D + rand.nextFloat() * 8.0D) * (rand.nextBoolean() ? 1 : -1);
        }
        return trySetPath(x, y, z);
    }

    protected final boolean trySetPath(double x, double y, double z) {
        if (isClearPath(x, y, z)) {
            targetVec = Vec3.createVectorHelper(x, y, z);
            return true;
        }
        return false;
    }

    public boolean isClearPath(double x, double y, double z) {
        boolean water = worldObj.getBlock((int)x, (int)y, (int)z).getMaterial() == Material.water;
        return water && canSee(x, y, z);
    }

    /** Like {@link #isClearPath} but also accepts water one block below the target. */
    public boolean isClearPathOrAbove(double x, double y, double z) {
        boolean water = worldObj.getBlock((int)x, (int)y, (int)z).getMaterial() == Material.water;
        boolean waterBelow = worldObj.getBlock((int)x, (int)y - 1, (int)z).getMaterial() == Material.water;
        return (water || waterBelow) && canSee(x, y, z);
    }

    private boolean canSee(double x, double y, double z) {
        return worldObj.rayTraceBlocks(Vec3.createVectorHelper(posX, posY + getEyeHeight(), posZ),
                Vec3.createVectorHelper(x, y, z)) == null;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (isInWater()) {
            double d0 = posY;
            moveFlying(strafe, forward, isAIEnabled() ? 0.04F : 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.84D;
            motionY *= 0.84D;
            motionZ *= 0.84D;
            if (isCollidedHorizontally && isOffsetPositionInLiquid(motionX, motionY + 0.6F - posY + d0, motionZ)) {
                motionY = 0.3F;
            }
        } else if (handleLavaMovement()) {
            double d0 = posY;
            moveFlying(strafe, forward, 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.5D;
            motionY *= 0.5D;
            motionZ *= 0.5D;
            motionY -= 0.02D;
            if (isCollidedHorizontally && isOffsetPositionInLiquid(motionX, motionY + 0.6F - posY + d0, motionZ)) {
                motionY = 0.3F;
            }
        } else {
            float friction = 0.91F;
            if (onGround) {
                friction = groundSlipperiness() * 0.91F;
            }

            float f3 = 0.16277136F / (friction * friction * friction);
            float speed = onGround ? getAIMoveSpeed() * f3 : jumpMovementFactor;
            moveFlying(strafe, forward, speed);
            friction = 0.91F;
            if (onGround) {
                friction = groundSlipperiness() * 0.91F * 0.1F;
            }

            if (isOnLadder()) {
                float max = 0.15F;
                motionX = MathHelper.clamp_double(motionX, -max, max);
                motionZ = MathHelper.clamp_double(motionZ, -max, max);
                fallDistance = 0.0F;
                if (motionY < -0.15D) {
                    motionY = -0.15D;
                }
            }

            moveEntity(motionX, motionY, motionZ);
            if (isCollidedHorizontally && isOnLadder()) {
                motionY = 0.2D;
            }

            if (worldObj.isRemote && (!worldObj.blockExists((int)posX, 0, (int)posZ)
                    || !worldObj.getChunkFromBlockCoords((int)posX, (int)posZ).isChunkLoaded)) {
                motionY = posY > 0.0D ? -0.1D : 0.0D;
            } else {
                motionY -= 0.08D;
            }

            friction *= 0.4F;
            motionY *= 0.98F;
            motionX *= friction;
            motionZ *= friction;
        }

        updateSwimLimbSwing();
    }

    private float groundSlipperiness() {
        Block block = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1,
                MathHelper.floor_double(posZ));
        return block.slipperiness;
    }

    /** Limb swing from the distance moved this tick; the server uses the tracked per-tick movement. */
    protected final void updateSwimLimbSwing() {
        prevLimbSwingAmount = limbSwingAmount;
        double dx = posX - prevPosX;
        double dy = posY - prevPosY;
        double dz = posZ - prevPosZ;
        if (!worldObj.isRemote) {
            dx = dPosX;
            dy = dPosY;
            dz = dPosZ;
        }

        float target = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz) * 4.0F;
        if (target > 1.0F) {
            target = 1.0F;
        }

        if (!isInWater() && !onGround) {
            limbSwingAmount *= 0.4F;
        } else {
            float delta = target - limbSwingAmount;
            limbSwingAmount += delta >= 0.0F ? delta * 0.4F : delta * 0.1F;
        }
        limbSwing += limbSwingAmount;
    }

    @Override
    public void knockBack(Entity entity, float strength, double x, double z) {
        double xx = motionX;
        double yy = motionY;
        double zz = motionZ;
        super.knockBack(entity, strength, x, z);
        if (isInWater()) {
            motionX += (xx - motionX) * 0.5D;
            motionY += (yy - motionY) * 0.8F;
            motionZ += (zz - motionZ) * 0.5D;
        } else {
            motionY += (yy - motionY) * 0.4F;
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setLong("details", detailsSeed);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        detailsSeed = tag.getLong("details");
    }

    @Override
    public boolean getCanSpawnHere() {
        return worldObj.checkNoEntityCollision(boundingBox);
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
    }

    /** Shifts {@code angle} by whole turns so it lies within 180 degrees of {@code target}. */
    public static float wrapAngleAround(float angle, float target) {
        while (target - angle >= 180.0F) {
            angle += 360.0F;
        }
        while (target - angle < -180.0F) {
            angle -= 360.0F;
        }
        return angle;
    }
}
