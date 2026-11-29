package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultRaisedDead extends OccultTameable implements IEntityAdditionalSpawnData {
    private boolean boneFlayer;
    private long expiresAt;

    public OccultRaisedDead(World world) {
        super(world);
        setSize(0.8F, 1.8F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1, false));
        tasks.addTask(3, new EntityAIFollowOwner(this, 1, 10, 3));
        tasks.addTask(4, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    OccultRaisedDead(World world, EntityPlayer owner, boolean skeleton) {
        this(world);
        setVariant(skeleton);
        setTamed(true);
        func_152115_b(owner.getUniqueID().toString());
    }

    private void setVariant(boolean skeleton) {
        boneFlayer = skeleton;
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(skeleton ? 0.4 : 0.35);
    }

    public boolean isBoneFlayer() {
        return boneFlayer;
    }

    void expireAt(long time) { expiresAt = time; }

    @Override
    protected void updateAITick() {
        if (expiresAt != 0 && worldObj.getTotalWorldTime() >= expiresAt) setDead();
        else super.updateAITick();
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEAD; }
    @Override public EntityAgeable createChild(EntityAgeable parent) { return null; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (player.getHeldItem() != null || !func_152114_e(player)) return false;
        if (!worldObj.isRemote) {
            boolean stay = !isSitting();
            aiSit.setSitting(stay);
            setSitting(stay);
            if (stay) {
                setAttackTarget(null);
                getNavigator().clearPathEntity();
            }
            CultStatue.tell(player, stay ? "urn.servant_stay" : "urn.servant_follow");
        }
        return true;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (target == getOwner() || target instanceof OccultRaisedDead && ((OccultRaisedDead) target).getOwner() == getOwner()) {
            return false;
        }
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), boneFlayer ? 6 : 4);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        setVariant(data.getBoolean("BoneFlayer"));
        expiresAt = data.getLong("ExpiresAt");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setBoolean("BoneFlayer", boneFlayer);
        data.setLong("ExpiresAt", expiresAt);
    }

    @Override public void writeSpawnData(ByteBuf buffer) { buffer.writeBoolean(boneFlayer); }
    @Override public void readSpawnData(ByteBuf buffer) { boneFlayer = buffer.readBoolean(); }
}
