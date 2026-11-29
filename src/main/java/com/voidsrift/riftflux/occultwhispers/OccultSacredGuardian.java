package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultSacredGuardian extends OccultTameable implements IRangedAttackMob, IEntityAdditionalSpawnData {
    private static final String[] NAMES = {"Arariel", "Cassiel", "Eremiel", "Gadreel", "Hesediel", "Jophiel",
            "Leliel", "Muriel", "Pahaliah", "Raziel", "Seraphim", "Wormwood"};
    private boolean spiritLord;
    private long expiresAt;

    public OccultSacredGuardian(World world) {
        super(world);
        setSize(0.65F, 1.9F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIArrowAttack(this, 1, 25, 14));
        tasks.addTask(2, new EntityAIFollowOwner(this, 1.0, 8, 3));
        tasks.addTask(3, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    void bind(EntityPlayer owner, boolean lord) {
        setTamed(true);
        func_152115_b(owner.getUniqueID().toString());
        spiritLord = lord;
        if (lord) {
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(1000);
            getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        }
        setHealth(getMaxHealth());
        setSize(lord ? 0.9F : 0.65F, lord ? 2.75F : 1.9F);
        setCustomNameTag(lord ? net.minecraft.util.StatCollector.translateToLocal("entity.riftflux.occult.sacred_host") : NAMES[rand.nextInt(NAMES.length)]);
        setCurrentItemOrArmor(0, new ItemStack(lord ? Items.golden_sword : Items.iron_sword));
        setEquipmentDropChance(0, 0);
        expiresAt = worldObj.getTotalWorldTime() + (lord ? 36000 : 3600);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override protected void fall(float distance) {}
    @Override public EntityAgeable createChild(EntityAgeable partner) { return null; }
    public boolean isSacredHost() { return spiritLord; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(70);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35);
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote && expiresAt != 0 && worldObj.getTotalWorldTime() >= expiresAt) {
            setDead();
            return;
        }
        super.onLivingUpdate();
        if (!onGround && motionY < 0) motionY *= 0.72;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float range) {
        if (worldObj.isRemote) return;
        EntityLivingBase controller = getOwner();
        if (!(controller instanceof EntityPlayer) || !OccultElementalField.eligible((EntityPlayer) controller, target)) return;
        float damage = spiritLord ? 25 : getDistanceSqToEntity(target) < 9 ? 9 : 5;
        if (OccultCross.unholy(target)) damage *= 1.6F;
        if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, controller), damage)) {
            if (spiritLord || target.isEntityUndead()) target.setFire(5);
            if (spiritLord) target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
        }
        ((WorldServer) worldObj).func_147487_a("fireworksSpark", target.posX, target.posY + target.height * 0.5,
                target.posZ, 13, 0.25, 0.35, 0.25, 0.05);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("SacredHost", spiritLord);
        tag.setLong("ExpiresAt", expiresAt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        readKind(tag.getBoolean("SacredHost"));
        expiresAt = tag.getLong("ExpiresAt");
    }

    private void readKind(boolean host) {
        spiritLord = host;
        setSize(host ? 0.9F : 0.65F, host ? 2.75F : 1.9F);
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeBoolean(spiritLord); }
    @Override public void readSpawnData(ByteBuf data) { readKind(data.readBoolean()); }
}
