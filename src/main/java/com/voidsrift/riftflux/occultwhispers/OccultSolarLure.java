package com.voidsrift.riftflux.occultwhispers;

import java.util.List;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultSolarLure extends EntityLiving {
    private long expiresAt;
    private long nextPulse;

    public OccultSolarLure(World world) {
        super(world);
        setSize(0.4F, 0.4F);
        isImmuneToFire = true;
        expiresAt = world.getTotalWorldTime() + 240;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
    }

    @Override public boolean canBePushed() { return false; }
    @Override protected boolean canDespawn() { return false; }

    @Override
    @SuppressWarnings("unchecked")
    public void onUpdate() {
        if (worldObj.isRemote) return;
        long now = worldObj.getTotalWorldTime();
        if (now >= expiresAt || !isEntityAlive()) {
            setDead();
            return;
        }
        if (now < nextPulse) return;
        // A stationary lure needs to catch new arrivals, but does not scan every tick.
        nextPulse = now + 20;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(posX - 12, posY - 3, posZ - 12, posX + 12, posY + 5, posZ + 12);
        List<EntityMob> nearby = worldObj.getEntitiesWithinAABB(EntityMob.class, area);
        for (EntityMob mob : nearby) {
            if (mob.isEntityAlive() && mob.getAttackTarget() != this && mob.getDistanceSqToEntity(this) < 144
                    && mob.getEntitySenses().canSee(this)) {
                mob.setAttackTarget(this);
            }
        }
        ((WorldServer) worldObj).func_147487_a("happyVillager", posX, posY + 0.2, posZ, 17, 0.5, 0.5, 0.5, 0.05);
    }

    @Override public void writeEntityToNBT(NBTTagCompound data) { super.writeEntityToNBT(data); data.setLong("ExpiresAt", expiresAt); }
    @Override public void readEntityFromNBT(NBTTagCompound data) { super.readEntityFromNBT(data); expiresAt = data.getLong("ExpiresAt"); }
}
