package com.voidsrift.riftflux.occultwhispers;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultDeathOmen extends Entity {
    private UUID casterId;
    private UUID targetId;
    private long triggersAt;

    public OccultDeathOmen(World world) {
        super(world);
        setSize(0.5F, 0.5F);
    }

    OccultDeathOmen(World world, EntityPlayer caster, EntityLivingBase target, double x, double y, double z) {
        this(world);
        casterId = caster.getUniqueID();
        targetId = target.getUniqueID();
        triggersAt = world.getTotalWorldTime() + 100;
        setPosition(x, y, z);
    }

    @Override protected void entityInit() {}

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) return;
        if (casterId == null || targetId == null) {
            setDead();
            return;
        }
        if (worldObj.getTotalWorldTime() < triggersAt) return;
        EntityPlayerMP caster = OccultWhispersPlayerData.onlinePlayer(casterId);
        if (caster != null && caster.worldObj == worldObj) {
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(posX - 2.5, posY - 2.5, posZ - 2.5,
                    posX + 2.5, posY + 2.5, posZ + 2.5);
            for (Object entry : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
                EntityLivingBase target = (EntityLivingBase) entry;
                if (targetId.equals(target.getUniqueID()) && getDistanceSqToEntity(target) <= 6.25
                        && OccultElementalField.eligible(caster, target)) {
                    target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, caster), target.getMaxHealth() * 0.7F);
                    ((WorldServer) worldObj).func_147487_a("largesmoke", posX, posY + 0.5, posZ, 24, 0.6, 0.6, 0.6, 0.04);
                    break;
                }
            }
        }
        setDead();
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound data) {
        if (data.hasKey("CasterMost", 4) && data.hasKey("CasterLeast", 4)) {
            casterId = new UUID(data.getLong("CasterMost"), data.getLong("CasterLeast"));
        }
        if (data.hasKey("TargetMost", 4) && data.hasKey("TargetLeast", 4)) {
            targetId = new UUID(data.getLong("TargetMost"), data.getLong("TargetLeast"));
        }
        triggersAt = data.getLong("TriggersAt");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound data) {
        if (casterId != null) {
            data.setLong("CasterMost", casterId.getMostSignificantBits());
            data.setLong("CasterLeast", casterId.getLeastSignificantBits());
        }
        if (targetId != null) {
            data.setLong("TargetMost", targetId.getMostSignificantBits());
            data.setLong("TargetLeast", targetId.getLeastSignificantBits());
        }
        data.setLong("TriggersAt", triggersAt);
    }
}
