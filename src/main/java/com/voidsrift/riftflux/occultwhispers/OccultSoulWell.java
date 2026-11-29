package com.voidsrift.riftflux.occultwhispers;

import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultSoulWell extends Entity {
    private int radius;
    private int damage;
    private long expiresAt;
    private long nextPulse;
    private UUID ownerId;

    public OccultSoulWell(World world) {
        super(world);
        setSize(0.4F, 0.4F);
    }

    OccultSoulWell(World world, EntityPlayerMP owner, int faith) {
        this(world);
        radius = Math.min(16, 5 + (int) (faith * 0.003));
        damage = Math.min(20, 1 + faith / 500);
        expiresAt = world.getTotalWorldTime() + Math.min(800, 470 + faith / 10);
        ownerId = owner.getUniqueID();
    }

    @Override
    protected void entityInit() {}

    @Override
    @SuppressWarnings("unchecked")
    public void onUpdate() {
        if (worldObj.isRemote) {
            return;
        }
        long now = worldObj.getTotalWorldTime();
        if (now >= expiresAt || ownerId == null) {
            setDead();
            return;
        }
        if (now < nextPulse) {
            return;
        }
        // Vanilla hurt resistance limits repeated drains. Only active wells pulse, staggered by entity ID.
        if (nextPulse == 0) {
            nextPulse = now + 1 + (getEntityId() & 3);
            return;
        }
        nextPulse = now + 10;
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (owner == null || !owner.isEntityAlive()) {
            return;
        }
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(posX - radius, posY - 5, posZ - radius,
                posX + radius, posY + radius, posZ + radius);
        WorldServer world = (WorldServer) worldObj;
        world.func_147487_a("witchMagic", posX, posY + 0.4, posZ, 12, 0.8, 0.3, 0.8, 0.05);
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, area);
        DamageSource drain = null;
        int hit = 0;
        for (EntityLivingBase target : targets) {
            if (target == owner || !target.isEntityAlive() || target.isEntityUndead()
                    || getDistanceSqToEntity(target) > radius * radius) {
                continue;
            }
            if (drain == null) {
                drain = DamageSource.causeIndirectMagicDamage(this, owner);
            }
            if (target.attackEntityFrom(drain, damage)) {
                hit++;
            }
        }
        if (hit > 0) {
            owner.heal(hit * damage / 3.0F);
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        radius = MathHelper.clamp_int(tag.getInteger("Radius"), 1, 16);
        damage = MathHelper.clamp_int(tag.getInteger("Damage"), 1, 20);
        expiresAt = tag.getLong("ExpiresAt");
        if (tag.hasKey("OwnerMost", 4) && tag.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("Radius", radius);
        tag.setInteger("Damage", damage);
        tag.setLong("ExpiresAt", expiresAt);
        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }
}
