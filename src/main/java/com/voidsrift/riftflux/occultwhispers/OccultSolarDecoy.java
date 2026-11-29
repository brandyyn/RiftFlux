package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultSolarDecoy extends OccultTameable {
    private boolean champion;
    private long expiresAt;
    private NBTTagCompound villager;

    public OccultSolarDecoy(World world) {
        super(world);
        setSize(0.6F, 1.8F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.1, false));
        tasks.addTask(4, new EntityAIFollowOwner(this, 1, 9, 3));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    OccultSolarDecoy(World world, EntityPlayer owner, EntityVillager hire) {
        this(world);
        champion = hire == null;
        setTamed(true);
        func_152115_b(owner.getUniqueID().toString());
        expiresAt = world.getTotalWorldTime() + 12000;
        if (champion) {
            setCustomNameTag("Herobrine");
            setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
            setEquipmentDropChance(0, 0);
        } else {
            setCustomNameTag(owner.getCommandSenderName());
            villager = new NBTTagCompound();
            hire.writeToNBT(villager);
        }
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(25);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override public EntityAgeable createChild(EntityAgeable entity) { return null; }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!func_152114_e(player) || player.getHeldItem() != null || !player.isSneaking()) return false;
        if (!worldObj.isRemote && returnVillager()) setDead();
        return true;
    }

    @Override
    protected void updateAITick() {
        if (expiresAt != 0 && worldObj.getTotalWorldTime() >= expiresAt) {
            if (returnVillager()) setDead();
            else expiresAt = worldObj.getTotalWorldTime() + 200;
        } else {
            super.updateAITick();
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        if (!worldObj.isRemote) returnVillager();
        super.onDeath(source);
    }

    private boolean returnVillager() {
        if (villager == null) return true;
        EntityVillager resident = new EntityVillager(worldObj);
        resident.readFromNBT(villager);
        resident.setLocationAndAngles(posX, boundingBox.minY, posZ, rotationYaw, 0);
        if (!worldObj.spawnEntityInWorld(resident)) return false;
        villager = null;
        return true;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return target != getOwner() && target.attackEntityFrom(DamageSource.causeMobDamage(this), champion ? 9 : 3);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setBoolean("Champion", champion);
        data.setLong("ExpiresAt", expiresAt);
        if (villager != null) data.setTag("Resident", villager);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        champion = data.getBoolean("Champion");
        expiresAt = data.getLong("ExpiresAt");
        villager = data.hasKey("Resident", 10) ? data.getCompoundTag("Resident") : null;
    }
}
