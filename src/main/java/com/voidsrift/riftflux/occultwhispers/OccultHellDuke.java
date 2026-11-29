package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class OccultHellDuke extends EntityMob implements OccultDemon {
    boolean carriesBook;
    private long nextFire;

    public OccultHellDuke(World world) {
        super(world);
        setSize(1.0F, 3.5F);
        isImmuneToFire = true;
        experienceValue = 14;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0, false));
        tasks.addTask(5, new EntityAIWander(this, 1.0));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(250.0);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(16.0);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public int getTotalArmorValue() {
        return 3;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (target instanceof OccultDemon || !super.attackEntityAsMob(target)) {
            return false;
        }
        target.setFire(5);
        target.addVelocity(0, 0.2, 0);
        return true;
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        EntityLivingBase target = getAttackTarget();
        if (target == null) {
            nextFire = 0;
            return;
        }
        long now = worldObj.getTotalWorldTime();
        if (nextFire == 0) {
            nextFire = now + 75 + (getEntityId() & 7);
        } else if (now >= nextFire) {
            nextFire = now + 75;
            if (!worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
                return;
            }
            int x = MathHelper.floor_double(posX) + rand.nextInt(7) - 3;
            int y = MathHelper.floor_double(boundingBox.minY);
            int z = MathHelper.floor_double(posZ) + rand.nextInt(7) - 3;
            if (worldObj.blockExists(x, y, z) && worldObj.isAirBlock(x, y, z)
                    && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)) {
                worldObj.setBlock(x, y, z, Blocks.fire, 0, 3);
            }
        }
    }

    @Override
    protected boolean canDespawn() {
        return !carriesBook && super.canDespawn();
    }

    @Override
    protected void fall(float distance) {}

    @Override
    protected String getLivingSound() {
        return "mob.blaze.breathe";
    }

    @Override
    protected String getHurtSound() {
        return "mob.wither.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.wither.death";
    }

    @Override
    protected void dropRareDrop(int looting) {
        if (rand.nextInt(3) == 0) {
            entityDropItem(new net.minecraft.item.ItemStack(OccultMunich.graveDirt), 0);
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!worldObj.isRemote && carriesBook && worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            carriesBook = false;
            entityDropItem(new net.minecraft.item.ItemStack(OccultMunich.restored), 0);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("CarriesMunich", carriesBook);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        carriesBook = tag.getBoolean("CarriesMunich");
    }
}
