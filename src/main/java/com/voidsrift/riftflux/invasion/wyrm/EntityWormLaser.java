package com.voidsrift.riftflux.invasion.wyrm;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityWormLaser
extends Entity
implements IEntityAdditionalSpawnData {
    private static final float DAMAGE = 35.0f;
    private static final int DMG_COOLDOWN = 10;
    private static final double SWEEP_SPEED = 0.05;
    private static final double INITIAL_OFFSET = 5.0;
    private static final double MAX_RANGE = 350.0;
    private static final int SOUND_INTERVAL = 15;
    private static final int HARD_LIFETIME_CAP = 600;
    private static final double BEAM_MAX_LENGTH = 160.0;
    private static final int GROUNDED_GRACE = 15;
    private EntityWormSegment ownerRef = null;
    private int ownerEntityId = -1;
    private boolean eyePositiveZ = true;
    private double endX;
    private double endY;
    private double endZ;
    private boolean endInitialised = false;
    private int damageCooldown = 0;
    private int soundCooldown = 0;
    private int groundedTicks = 0;
    private final double[] socketOffset = new double[3];

    public EntityWormLaser(World world) {
        super(world);
        this.setSize(0.1f, 0.1f);
        this.noClip = true;
        this.isImmuneToFire = true;
        this.ignoreFrustumCheck = true;
    }

    public EntityWormLaser(World world, EntityWormSegment owner) {
        this(world);
        double dNeg;
        double dPos;
        this.ownerRef = owner;
        this.ownerEntityId = owner.getEntityId();
        EntityPlayer target = world.getClosestPlayerToEntity(owner, 350.0);
        owner.getEyeSocketOffset(true, owner.rotationYaw, owner.rotationPitch, owner.roll, this.socketOffset);
        double posX = this.socketOffset[0];
        double posY = this.socketOffset[1];
        double posZ = this.socketOffset[2];
        owner.getEyeSocketOffset(false, owner.rotationYaw, owner.rotationPitch, owner.roll, this.socketOffset);
        double negX = this.socketOffset[0];
        double negY = this.socketOffset[1];
        double negZ = this.socketOffset[2];
        this.eyePositiveZ = target != null
                ? (dPos = target.getDistanceSq(owner.posX + posX, owner.posY + posY, owner.posZ + posZ))
                <= (dNeg = target.getDistanceSq(owner.posX + negX, owner.posY + negY, owner.posZ + negZ))
                : this.rand.nextBoolean();
        owner.getEyeSocketOffset(this.eyePositiveZ, owner.rotationYaw, owner.rotationPitch, owner.roll, this.socketOffset);
        double sx = owner.posX + this.socketOffset[0];
        double sy = owner.posY + this.socketOffset[1];
        double sz = owner.posZ + this.socketOffset[2];
        this.setPosition(sx, sy, sz);
        this.endX = sx;
        this.endY = sy;
        this.endZ = sz;
    }

    @Override
    protected void entityInit() {
    }

    public float getBeamEndX() {
        return (float)this.endX;
    }

    public float getBeamEndY() {
        return (float)this.endY;
    }

    public float getBeamEndZ() {
        return (float)this.endZ;
    }

    public EntityWormSegment getOwnerSegment() {
        if (!this.worldObj.isRemote) {
            return this.ownerRef;
        }
        if (this.ownerEntityId == -1) {
            return null;
        }
        if (this.ownerRef != null && !this.ownerRef.isDead && this.ownerRef.getEntityId() == this.ownerEntityId) {
            return this.ownerRef;
        }
        Entity e = this.worldObj.getEntityByID(this.ownerEntityId);
        this.ownerRef = e instanceof EntityWormSegment ? (EntityWormSegment)e : null;
        return this.ownerRef;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        AxisAlignedBB bb;
        MovingObjectPosition playerHit;
        Vec3 solidSurface;
        EntityPlayer nearest;
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        EntityWormSegment owner = this.getOwnerSegment();
        if (owner == null || owner.isDead || this.ticksExisted > 600) {
            this.setDead();
            return;
        }
        if (owner.isSegmentAirborne()) {
            this.groundedTicks = 0;
        } else if (++this.groundedTicks >= 15) {
            this.setDead();
            return;
        }
        owner.getEyeSocketOffset(this.eyePositiveZ, owner.rotationYaw, owner.rotationPitch, owner.roll, this.socketOffset);
        double ox = owner.posX + this.socketOffset[0];
        double oy = owner.posY + this.socketOffset[1];
        double oz = owner.posZ + this.socketOffset[2];
        this.setPosition(ox, oy, oz);
        if (this.damageCooldown > 0) {
            --this.damageCooldown;
        }
        if (this.soundCooldown > 0) {
            --this.soundCooldown;
        }
        if ((nearest = this.worldObj.getClosestPlayerToEntity(this, 350.0)) != null) {
            double ez;
            double ey;
            double ex;
            double dist;
            double playerX = nearest.posX;
            double playerY = nearest.posY + (double)nearest.getEyeHeight();
            double playerZ = nearest.posZ;
            if (!this.endInitialised) {
                double dx = playerX - ox;
                double dz = playerZ - oz;
                double hlen = Math.sqrt(dx * dx + dz * dz);
                double px = hlen > 1.0E-6 ? -dz / hlen : 1.0;
                double pz = hlen > 1.0E-6 ? dx / hlen : 0.0;
                double side = this.rand.nextBoolean() ? 1 : -1;
                double offset = 5.0 + this.rand.nextDouble() * 2.0;
                this.endX = playerX + px * side * offset;
                this.endY = playerY;
                this.endZ = playerZ + pz * side * offset;
                this.endInitialised = true;
                this.soundCooldown = 0;
            }
            if ((dist = Math.sqrt((ex = playerX - this.endX) * ex + (ey = playerY - this.endY) * ey + (ez = playerZ - this.endZ) * ez)) > 0.05) {
                this.endX += ex / dist * 0.05;
                this.endY += ey / dist * 0.05;
                this.endZ += ez / dist * 0.05;
            } else {
                this.endX = playerX;
                this.endY = playerY;
                this.endZ = playerZ;
            }
            if (!this.worldObj.isRemote && this.soundCooldown <= 0) {
                this.worldObj.playSoundAtEntity(this, "riftflux:void_wyrm_beam", 4.0f, 0.8f + this.rand.nextFloat() * 0.3f);
                this.soundCooldown = 15;
            }
        } else if (!this.endInitialised) {
            this.endX = ox;
            this.endY = oy;
            this.endZ = oz;
        }
        Vec3 origin = Vec3.createVectorHelper(ox, oy, oz);
        double dirX = this.endX - ox;
        double dirY = this.endY - oy;
        double dirZ = this.endZ - oz;
        double dirLen = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        if (dirLen < 1.0E-6) {
            this.endX = ox;
            this.endY = oy;
            this.endZ = oz;
            return;
        }
        double ndx = dirX / dirLen;
        double ndy = dirY / dirLen;
        double ndz = dirZ / dirLen;
        double beamLen = 160.0;
        for (double d = 4.0; d <= 160.0; d += 4.0) {
            int cx = (int)Math.floor(ox + ndx * d) >> 4;
            int cz = (int)Math.floor(oz + ndz * d) >> 4;
            if (this.worldObj.getChunkProvider().chunkExists(cx, cz)) continue;
            beamLen = Math.max(4.0, d - 4.0);
            break;
        }
        Vec3 farEnd = Vec3.createVectorHelper(ox + ndx * beamLen, oy + ndy * beamLen, oz + ndz * beamLen);
        Vec3 traceStart = Vec3.createVectorHelper(ox, oy, oz);
        MovingObjectPosition blockHit = this.worldObj.rayTraceBlocks(traceStart, farEnd, false);
        Vec3 beamEnd = solidSurface = blockHit != null ? blockHit.hitVec : farEnd;
        if (nearest != null && (playerHit = (bb = nearest.boundingBox.expand(0.2, 0.2, 0.2)).calculateIntercept(origin, solidSurface)) != null) {
            beamEnd = playerHit.hitVec;
            if (!this.worldObj.isRemote && this.damageCooldown <= 0) {
                nearest.attackEntityFrom(DamageSource.causeMobDamage(owner), 35.0f);
                this.damageCooldown = 10;
            }
        }
        this.endX = beamEnd.xCoord;
        this.endY = beamEnd.yCoord;
        this.endZ = beamEnd.zCoord;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean isInRangeToRenderDist(double distanceSq) {
        double range = Math.max(256.0, 350.0);
        return distanceSq < range * range;
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return false;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.setDead();
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
    }

    public boolean isPositiveZEye() {
        return this.eyePositiveZ;
    }

    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(this.ownerEntityId);
        buffer.writeBoolean(this.eyePositiveZ);
    }

    public void readSpawnData(ByteBuf buffer) {
        this.ownerEntityId = buffer.readInt();
        this.eyePositiveZ = buffer.readBoolean();
    }
}
