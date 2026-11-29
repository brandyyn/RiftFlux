package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class OccultDamnedSoul extends EntityMob implements OccultDemon {
    private long expiresAt;

    public OccultDamnedSoul(World world) {
        super(world);
        setSize(0.6F, 1.8F);
        isImmuneToFire = true;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1, false));
        tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        tasks.addTask(5, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(28);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.32);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
    }

    void setExpiration(long deadline) { expiresAt = deadline; }
    @Override protected boolean isAIEnabled() { return true; }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEAD; }
    @Override protected String getLivingSound() { return "mob.zombie.say"; }
    @Override protected String getHurtSound() { return "mob.zombie.hurt"; }
    @Override protected String getDeathSound() { return "mob.zombie.death"; }

    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        if (killedByPlayer && expiresAt == 0) entityDropItem(new ItemStack(OccultUrns.bloodOfDamned), 0);
    }

    @Override
    protected void updateAITick() {
        if (expiresAt != 0 && worldObj.getTotalWorldTime() >= expiresAt) setDead();
        else super.updateAITick();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setLong("ExpiresAt", expiresAt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        expiresAt = data.getLong("ExpiresAt");
    }
}
