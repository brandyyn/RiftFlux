package com.voidsrift.riftflux.occultwhispers;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultUrnField extends Entity {
    private UUID ownerId;
    private long expiresAt;
    private long nextPulse;
    private int effect;
    private int power;
    private int duration;

    public OccultUrnField(World world) {
        super(world);
        setSize(0.15F, 0.15F);
    }

    OccultUrnField(World world, EntityPlayer owner, int effect, int power, int duration) {
        this(world);
        this.effect = effect;
        this.power = power;
        this.duration = duration;
        ownerId = owner.getUniqueID();
        expiresAt = world.getTotalWorldTime() + 200L * (duration + 1);
    }

    @Override protected void entityInit() {}

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) return;
        long now = worldObj.getTotalWorldTime();
        if (now >= expiresAt || ownerId == null || !OccultUrns.supports(effect)) {
            setDead();
            return;
        }
        if (nextPulse == 0) nextPulse = now + (getEntityId() & 7);
        if (now < nextPulse) return;
        // One pulse per second bounds target queries and gives entrants prompt feedback.
        nextPulse = now + 20;
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (owner != null && owner.worldObj == worldObj) {
            OccultUrns.pulse((WorldServer) worldObj, this, owner, posX, posY, posZ, effect, power, duration,
                    3 + power, true);
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound data) {
        effect = OccultUrns.effect(data);
        power = MathHelper.clamp_int(data.getInteger("Power"), 0, 3);
        duration = MathHelper.clamp_int(data.getInteger("Duration"), 0, 3);
        expiresAt = data.getLong("ExpiresAt");
        if (data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound data) {
        data.setInteger("Effect", effect);
        data.setInteger("Power", power);
        data.setInteger("Duration", duration);
        data.setLong("ExpiresAt", expiresAt);
        if (ownerId != null) {
            data.setLong("OwnerMost", ownerId.getMostSignificantBits());
            data.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }
}
