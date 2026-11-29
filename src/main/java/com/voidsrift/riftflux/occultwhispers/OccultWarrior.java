package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultWarrior extends OccultTameable implements IRangedAttackMob, IEntityAdditionalSpawnData {
    private final EntityAIAttackOnCollide melee;
    private final EntityAIArrowAttack ranged;
    private boolean archer;
    private boolean phalanx;

    public OccultWarrior(World world) {
        super(world);
        setSize(0.65F, 1.8F);
        melee = new EntityAIAttackOnCollide(this, 1, false);
        ranged = new EntityAIArrowAttack(this, 1, 35, 16.0F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, melee);
        tasks.addTask(3, new EntityAIFollowOwner(this, 1, 8, 3));
        tasks.addTask(4, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    OccultWarrior(World world, EntityPlayer owner, boolean archer, int faith) {
        this(world);
        setArcher(archer);
        setTamed(true);
        func_152115_b(owner.getUniqueID().toString());
        setCurrentItemOrArmor(0, new ItemStack(archer ? Items.bow : faith >= 400 ? OccultWarGear.gladius : Items.iron_sword));
        setEquipmentDropChance(0, 0);
    }

    private void setArcher(boolean newValue) {
        if (archer == newValue) return;
        tasks.removeTask(archer ? ranged : melee);
        archer = newValue;
        tasks.addTask(2, archer ? ranged : melee);
    }

    public boolean isArcher() { return archer; }

    void setPhalanx(boolean active) {
        if (phalanx == active) return;
        phalanx = active;
        aiSit.setSitting(active);
        setSitting(active);
        if (active) {
            getNavigator().clearPathEntity();
            setAttackTarget(null);
        }
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(25);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(24);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override public EntityAgeable createChild(EntityAgeable entity) { return null; }
    @Override public int getTotalArmorValue() { return phalanx ? 7 : 3; }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!func_152114_e(player) || player.getHeldItem() != null) return false;
        if (!worldObj.isRemote) setPhalanx(!phalanx);
        return true;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return !phalanx && target != getOwner()
                && target.attackEntityFrom(DamageSource.causeMobDamage(this), getHeldItem() != null
                        && getHeldItem().getItem() == OccultWarGear.gladius ? 8 : 6);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distance) {
        if (phalanx || target == getOwner() || !target.isEntityAlive()) return;
        EntityArrow arrow = new EntityArrow(worldObj, this, target, 1.45F, 7.0F);
        arrow.setDamage(2.5 + distance * 0.5);
        if (worldObj.spawnEntityInWorld(arrow)) worldObj.playSoundAtEntity(this, "random.bow", 0.7F, 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setBoolean("Archer", archer);
        data.setBoolean("Phalanx", phalanx);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        setArcher(data.getBoolean("Archer"));
        setPhalanx(data.getBoolean("Phalanx"));
    }

    @Override public void writeSpawnData(ByteBuf buffer) { buffer.writeBoolean(archer); }
    @Override public void readSpawnData(ByteBuf buffer) { archer = buffer.readBoolean(); }
}
