package com.voidsrift.riftflux.occultwhispers;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultShadowOrb extends Entity {
    private UUID ownerId;
    private float damage;
    private long expiresAt;

    public OccultShadowOrb(World world) {
        super(world);
        setSize(0.5F, 0.5F);
    }

    OccultShadowOrb(WorldServer world, EntityPlayerMP owner, float damage) {
        this(world);
        ownerId = owner.getUniqueID();
        this.damage = damage;
        expiresAt = world.getTotalWorldTime() + 30;
        Vec3 look = owner.getLookVec();
        setPosition(owner.posX, owner.posY + owner.getEyeHeight() - 0.2, owner.posZ);
        motionX = look.xCoord * 0.5;
        motionY = look.yCoord * 0.5;
        motionZ = look.zCoord * 0.5;
    }

    @Override protected void entityInit() {}

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) return;
        long now = worldObj.getTotalWorldTime();
        if (ownerId == null || now >= expiresAt) {
            setDead();
            return;
        }
        Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
        Vec3 motion = Vec3.createVectorHelper(motionX, motionY, motionZ);
        if (ChthonicKnife.loadedRayDistance(worldObj, start, motion, 1) < 1) {
            setDead();
            return;
        }
        Vec3 end = start.addVector(motionX, motionY, motionZ);
        MovingObjectPosition hit = worldObj.rayTraceBlocks(start, end);
        if (hit != null) {
            setDead();
            return;
        }
        setPosition(end.xCoord, end.yCoord, end.zCoord);
        motionX *= 0.93;
        motionY *= 0.93;
        motionZ *= 0.93;
        // Ten ticks is the shortest effective interval for repeating damage against a vanilla target.
        if ((ticksExisted + getEntityId()) % 10 == 0) {
            EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
            if (owner != null && owner.isEntityAlive() && owner.worldObj == worldObj) {
                OccultMunich.pulse((WorldServer) worldObj, this, owner, posX, posY, posZ, 3, damage);
            }
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        ownerId = tag.hasKey("OwnerMost", 4) && tag.hasKey("OwnerLeast", 4)
                ? new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast")) : null;
        damage = MathHelper.clamp_float(tag.getFloat("Damage"), 0, 20);
        expiresAt = tag.getLong("ExpiresAt");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
        tag.setFloat("Damage", damage);
        tag.setLong("ExpiresAt", expiresAt);
    }
}
