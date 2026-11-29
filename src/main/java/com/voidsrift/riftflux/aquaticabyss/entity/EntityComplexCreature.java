package com.voidsrift.riftflux.aquaticabyss.entity;

import com.voidsrift.riftflux.aquaticabyss.bone.Bone;
import com.voidsrift.riftflux.aquaticabyss.bone.Euler;
import com.voidsrift.riftflux.entity.IPreviewBounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEntityScale;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * A long creature built from a chain of bones, each backed by an {@link EntityBodyPart} hitbox
 * (1.1.1 {@code ComplexCreature}). The creature itself cannot be hit; damage arrives through its parts.
 */
public abstract class EntityComplexCreature extends EntityAquaticCreature implements IPreviewBounds {
    /** How often the server re-sends its tick count and limb swing so the client animation stays in phase. */
    private static final int ANIMATION_SYNC_INTERVAL = 100;

    protected final Bone baseBone = new Bone();
    protected final Bone[] boneList;
    protected final EntityBodyPart[] partList;
    private final Euler[] targetAngles;
    protected int moveTick;

    /** @param partLength segment lengths in model pixels, head first */
    protected EntityComplexCreature(World world, float[] partLength) {
        super(world);
        ignoreFrustumCheck = true;
        baseBone.setLength(0.0F);
        boneList = new Bone[partLength.length];
        targetAngles = new Euler[partLength.length];
        partList = new EntityBodyPart[partLength.length];
        for (int i = 0; i < boneList.length; ++i) {
            boneList[i] = new Bone();
            boneList[i].setLength((i == 0 ? partLength[i] : -partLength[i]) / 16.0F);
            targetAngles[i] = new Euler();
            partList[i] = new EntityBodyPart(this, partLength[i] / 16.0F);
        }
        updateParts();
    }

    @Override
    protected void writeClientData(NBTTagCompound tag) {
        super.writeClientData(tag);
        tag.setInteger("Ticks", ticksExisted);
        tag.setFloat("LimbSwing", limbSwing);
    }

    @Override
    protected void readClientData(NBTTagCompound tag) {
        super.readClientData(tag);
        ticksExisted = tag.getInteger("Ticks");
        limbSwing = tag.getFloat("LimbSwing");
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    /**
     * Vanilla's own in-water flag, set once per tick by its water update (Entity#handleWaterMovement, which also
     * applies the current and plays the entry splash). Long creatures used their own scan at a 0.3-block depth on top
     * of that; vanilla's 0.4 is close enough, so the second scan is gone.
     */
    @Override
    public boolean isInWater() {
        return inWater;
    }

    @Override
    public void onUpdate() {
        double prevX = posX;
        double prevY = posY;
        double prevZ = posZ;
        super.onUpdate();
        if (!worldObj.isRemote) {
            for (EntityBodyPart part : partList) {
                if (!part.spawned) {
                    worldObj.spawnEntityInWorld(part);
                    part.spawned = true;
                }
            }
            if (ticksExisted % ANIMATION_SYNC_INTERVAL == 0) {
                markSyncDirty();
            }
        }

        dPosX = posX - prevX;
        dPosY = posY - prevY;
        dPosZ = posZ - prevZ;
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
                currentPitch += (pitch - currentPitch) * 0.25F;
            }
        } else {
            currentPitch += (rotationPitch - currentPitch) * 0.1F;
        }

        if (!worldObj.isRemote) {
            moveCreature();
        }
        updateParts();
        collidePartsWithEntities();
    }

    /** Horizontal margin around each part within which it touches other entities. */
    private static final double PART_TOUCH_MARGIN = 0.2D;

    /**
     * One entity search over the whole body, then a box test per part. Each part used to search on its own every
     * tick on both sides, eight world queries per creature per tick.
     */
    private void collidePartsWithEntities() {
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (EntityBodyPart part : partList) {
            AxisAlignedBB box = part.boundingBox;
            minX = Math.min(minX, box.minX);
            minY = Math.min(minY, box.minY);
            minZ = Math.min(minZ, box.minZ);
            maxX = Math.max(maxX, box.maxX);
            maxY = Math.max(maxY, box.maxY);
            maxZ = Math.max(maxZ, box.maxZ);
        }
        List<?> touching = worldObj.getEntitiesWithinAABBExcludingEntity(this, AxisAlignedBB.getBoundingBox(
                minX - PART_TOUCH_MARGIN, minY, minZ - PART_TOUCH_MARGIN,
                maxX + PART_TOUCH_MARGIN, maxY, maxZ + PART_TOUCH_MARGIN));
        for (int i = 0; i < touching.size(); i++) {
            Entity entity = (Entity) touching.get(i);
            if (partList[0].isSameCreature(entity)) {
                continue;
            }
            AxisAlignedBB other = entity.boundingBox;
            for (EntityBodyPart part : partList) {
                AxisAlignedBB box = part.boundingBox;
                if (other.maxX > box.minX - PART_TOUCH_MARGIN && other.minX < box.maxX + PART_TOUCH_MARGIN
                        && other.maxY > box.minY && other.minY < box.maxY
                        && other.maxZ > box.minZ - PART_TOUCH_MARGIN && other.minZ < box.maxZ + PART_TOUCH_MARGIN) {
                    part.collideWith(entity);
                }
            }
            if (isDead) {
                return;
            }
        }
    }

    /** Model extent in model pixels: how far it reaches in front of and behind the origin, and its height. */
    protected abstract float[] getModelExtentPixels();

    @Override
    public float getPreviewLength() {
        float[] extent = getModelExtentPixels();
        return (extent[0] + extent[1]) / 16.0F * scale * CreepsEntityScale.getScale(this);
    }

    @Override
    public float getPreviewHeight() {
        return getModelExtentPixels()[2] / 16.0F * scale * CreepsEntityScale.getScale(this);
    }

    @Override
    public float getPreviewCenterOffset() {
        float[] extent = getModelExtentPixels();
        return (extent[1] - extent[0]) / 2.0F / 16.0F;
    }

    public double getStrikeRange() {
        return 4.0D;
    }

    @Override
    protected void moveCreature() {
        double targetSpeed = 0.0D;
        EntityLivingBase target = getAttackTarget();
        if (riddenByEntity instanceof EntityPlayer && canBeSteeredBy((EntityPlayer)riddenByEntity)) {
            targetSpeed = moveByRider((EntityPlayer)riddenByEntity);
        } else if (target != null) {
            ++moveTick;
            targetSpeed = moveByTarget(target);
        } else if (targetVec != null) {
            ++moveTick;
            targetSpeed = moveByPathing();
        } else if (findNewPath() && ticksExisted > 20) {
            setRandomPath();
        }

        Vec3 vec = getLookVec();
        netSpeed += (targetSpeed - netSpeed) * 0.1D;
        float dYaw = Math.abs(currentYaw - prevCurrentYaw);
        if (dYaw > 0.02F && netSpeed > targetSpeed * 0.6D) {
            netSpeed += (targetSpeed * 0.6D - netSpeed) * 0.4D;
        }

        if (onLand()) {
            netSpeed = 0.0D;
            Entity goal = getLandGoal();
            if (goal != null) {
                slitherToward(goal);
            } else if (targetVec != null && rand.nextInt(12) == 0) {
                motionX = vec.xCoord * 0.25D;
                motionY = 0.2F;
                motionZ = vec.zCoord * 0.25D;
            }
        }

        moveEntity(vec.xCoord * netSpeed, vec.yCoord * netSpeed, vec.zCoord * netSpeed);
    }

    /** Blocks per tick a creature crawls on land toward its {@link #getLandGoal() land goal}. */
    protected static final double LAND_CRAWL_SPEED = 0.045D;

    /**
     * Where this creature crawls while stranded on land (its target, its owner), or null to only flop. Swimming paths
     * need water, so without this a creature on land had nowhere to go and stayed put.
     */
    protected Entity getLandGoal() {
        return null;
    }

    /** Crawls slowly along the ground toward {@code goal}, climbing single-block steps. */
    private void slitherToward(Entity goal) {
        double dx = goal.posX - posX;
        double dz = goal.posZ - posZ;
        double distance = Math.sqrt(dx * dx + dz * dz);
        getLookHelper().setLookPosition(goal.posX, posY + getEyeHeight(), goal.posZ, 10.0F, 85.0F);
        if (distance < 1.5D) {
            return;
        }
        motionX = dx / distance * LAND_CRAWL_SPEED;
        motionZ = dz / distance * LAND_CRAWL_SPEED;
        if (isCollidedHorizontally && onGround) {
            motionY = 0.42D;
        }
    }

    protected boolean canBeSteeredBy(EntityPlayer rider) {
        return false;
    }

    /** Turns toward where the rider looks; returns the swim speed from the rider's forward input. */
    public double moveByRider(EntityPlayer rider) {
        return 0.0D;
    }

    public double moveByTarget(EntityLivingBase target) {
        return 0.0D;
    }

    public double moveByPathing() {
        getLookHelper().setLookPosition(targetVec.xCoord, targetVec.yCoord, targetVec.zCoord, 3.0F, 85.0F);
        if (isCollidedHorizontally && motionY < 0.2F) {
            motionY = 0.2F;
        }

        if (targetVec.squareDistanceTo(posX, posY, posZ) < 9.0D || moveTick > 120) {
            moveTick = 0;
            if (rand.nextInt(5) < 3) {
                setRandomPath();
            } else {
                targetVec = null;
            }
        }
        return getMovementSpeed();
    }

    public final double getMovementSpeed() {
        return getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * 1.8D;
    }

    public EntityBodyPart[] getPartList() {
        return partList;
    }

    public Bone[] getBoneList() {
        return boneList;
    }

    protected Euler[] getTargetAngles() {
        return targetAngles;
    }

    protected void updateParts() {
        baseBone.setRotation(currentPitch, rotationYaw, 0.0F);
        resetBoneAngles();
        updatePitchRotations(1.0F);
        updateYawRotations(1.0F);
        setBodyPartPositions();
    }

    /** Adds the pitch animation to the bones; {@code partialTick} 1 also advances the follow-the-head angles. */
    public void updatePitchRotations(float partialTick) {
    }

    /** Adds the yaw animation to the bones; {@code partialTick} 1 also advances the follow-the-head angles. */
    public void updateYawRotations(float partialTick) {
    }

    /** Configured size of this kind of creature; 1 = Aquatic Abyss size. */
    protected float getSizeScale() {
        return 1.0F;
    }

    /** Configured size times the shrink/grow ray scale; scales the body chain and its part hitboxes. */
    public float getBodyScale() {
        return getSizeScale() * CreepsEntityScale.getScale(this);
    }

    /** Reused by {@link #setBodyPartPositions()} so positioning the chain allocates nothing (it runs every tick). */
    private final Euler chainAngle = new Euler();
    private final double[] chainDirection = new double[3];

    protected void setBodyPartPositions() {
        float bodyScale = getBodyScale();
        double[] dir = chainDirection;

        chainAngle.setAngles(boneList[0].getRotation());
        chainAngle.rotate(baseBone.getRotation());
        chainAngle.direction(dir);
        double headHalf = boneList[0].getLength() * bodyScale / 2.0F;
        partList[0].setLocationAndAngles(posX + dir[0] * headHalf, posY + dir[1] * headHalf, posZ + dir[2] * headHalf,
                0.0F, 0.0F);

        baseBone.getRotation().direction(dir);
        double baseLength = baseBone.getLength();
        double chainX = dir[0] * baseLength;
        double chainY = dir[1] * baseLength;
        double chainZ = dir[2] * baseLength;
        chainAngle.setAngles(baseBone.getRotation());

        for (int i = 1; i < partList.length; ++i) {
            chainAngle.rotate(boneList[i].getRotation());
            chainAngle.direction(dir);
            double length = boneList[i].getLength() * bodyScale;
            double half = length / 2.0F;
            partList[i].setLocationAndAngles(posX + chainX + dir[0] * half, posY + chainY + dir[1] * half,
                    posZ + chainZ + dir[2] * half, 0.0F, 0.0F);
            chainX += dir[0] * length;
            chainY += dir[1] * length;
            chainZ += dir[2] * length;
        }
    }

    public void resetBoneAngles() {
        for (Bone bone : boneList) {
            bone.setRotation(0.0F, 0.0F, 0.0F);
        }
    }

    /**
     * Follow-the-leader bone angles: each bone takes the angle the bone in front of it had, blended by the partial
     * tick while rendering. Returns nothing; {@code pitch} selects the axis.
     */
    protected final void propagateTargetAngles(float partialTick, boolean pitch) {
        for (int i = boneList.length - 1; i > 1; --i) {
            Euler rotation = boneList[i].getRotation();
            float previous = pitch ? targetAngles[i - 1].x : targetAngles[i - 1].y;
            float current = pitch ? targetAngles[i].x : targetAngles[i].y;
            float value;
            if (partialTick == 1.0F) {
                value = previous;
                if (pitch) {
                    targetAngles[i].x = previous;
                } else {
                    targetAngles[i].y = previous;
                }
            } else {
                value = current + (previous - current) * partialTick;
            }
            if (pitch) {
                rotation.x += value;
            } else {
                rotation.y += value;
            }
        }
    }

    public void collideWithEntity(EntityBodyPart part, Entity entity, boolean pushed) {
    }

    /** A player right-clicked one of the body parts. */
    public boolean interactFromPart(EntityPlayer player) {
        return false;
    }

    /** Damages the target, removing it outright when the hit would kill a mob (it gets eaten). */
    public void eatOrDamageEntity(Entity target, float damage) {
        if (target instanceof EntityLiving && ((EntityLiving)target).getHealth() - damage < 0.0F) {
            target.setDead();
        }
        if (target.isEntityAlive()) {
            target.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        }
    }

    /** As {@link #eatOrDamageEntity(Entity, float)}, but only the head and first body part can swallow a mob. */
    public void eatOrDamageEntity(EntityBodyPart part, Entity target, float damage) {
        if (target instanceof EntityLiving) {
            EntityLiving living = (EntityLiving)target;
            if (living.getHealth() - damage < 0.0F && (part == partList[0] || part == partList[1])) {
                living.attackEntityFrom(DamageSource.causeMobDamage(this), 0.0F);
                living.setDead();
            }
        }
        if (target.isEntityAlive()) {
            target.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        }
    }

    /**
     * Damage reaches a complex creature only through its body parts. The void, /kill and drowning on land still
     * apply directly.
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return (source == DamageSource.outOfWorld || source == DamageSource.drown) && super.attackEntityFrom(source, damage);
    }

    public boolean attackEntityFromPart(EntityBodyPart part, DamageSource source, float damage) {
        if ("arrow".equals(source.getDamageType())) {
            damage *= 0.25F;
        }
        super.attackEntityFrom(source, damage);
        return true;
    }
}
