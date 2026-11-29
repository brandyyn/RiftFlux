package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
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
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultDemonMob extends EntityMob implements OccultDemon, IEntityAdditionalSpawnData {
    private long expiresAt;
    private long nextSpell;
    private boolean spirit;

    public OccultDemonMob(World world) {
        super(world);
        setSize(0.8F, 2.3F);
        isImmuneToFire = true;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1, false));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 12));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    void summonFor(int ticks) {
        expiresAt = worldObj.getTotalWorldTime() + ticks;
        spirit = true;
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(60);
        setHealth(60);
    }

    public boolean isSpirit() { return spirit; }

    void exorcise() {
        if (expiresAt > 0) expiresAt = Math.min(expiresAt, worldObj.getTotalWorldTime() + 60);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(9);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected String getLivingSound() { return "mob.blaze.breathe"; }
    @Override protected String getHurtSound() { return "mob.wither.hurt"; }
    @Override protected String getDeathSound() { return "mob.wither.death"; }

    @Override
    protected void updateAITick() {
        long now = worldObj.getTotalWorldTime();
        if (expiresAt > 0 && now >= expiresAt) {
            setDead();
            return;
        }
        super.updateAITick();
        if (now < nextSpell) return;
        EntityLivingBase target = getAttackTarget();
        if (target == null || target instanceof OccultDemon || getDistanceSqToEntity(target) > 225
                || !getEntitySenses().canSee(target)) return;
        nextSpell = now + 70;
        OccultDemonFireball bolt = new OccultDemonFireball(worldObj, this, 4);
        bolt.setThrowableHeading(target.posX - posX, target.posY + target.getEyeHeight() - bolt.posY,
                target.posZ - posZ, 0.9F, 4);
        if (worldObj.spawnEntityInWorld(bolt)) worldObj.playSoundAtEntity(this, "mob.ghast.fireball", 0.55F, 0.85F);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (target instanceof OccultDemon || !super.attackEntityAsMob(target)) return false;
        target.setFire(4);
        return true;
    }

    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        if (killedByPlayer && expiresAt == 0) entityDropItem(new ItemStack(OccultMunich.graveDirt), 0);
    }

    @Override public void writeEntityToNBT(NBTTagCompound data) { super.writeEntityToNBT(data); data.setLong("ExpiresAt", expiresAt); }
    @Override public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        expiresAt = data.getLong("ExpiresAt");
        spirit = expiresAt > 0;
    }
    @Override public void writeSpawnData(ByteBuf buffer) { buffer.writeBoolean(spirit); }
    @Override public void readSpawnData(ByteBuf buffer) { spirit = buffer.readBoolean(); }
}
