package com.voidsrift.riftflux.occultwhispers;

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
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class OccultSnowGuard extends OccultTameable implements IRangedAttackMob {
    public OccultSnowGuard(World world) {
        super(world);
        setSize(0.68F, 1.9F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIArrowAttack(this, 0.8, 24, 12));
        tasks.addTask(3, new EntityAIFollowOwner(this, 1, 8, 3));
        tasks.addTask(4, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override public EntityAgeable createChild(EntityAgeable other) { return null; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(12);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!func_152114_e(player) || player.getHeldItem() != null) return false;
        if (!worldObj.isRemote) {
            boolean stay = !isSitting();
            aiSit.setSitting(stay);
            setSitting(stay);
            getNavigator().clearPathEntity();
            setAttackTarget(null);
        }
        return true;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float range) {
        if (worldObj.isRemote || isSitting()) return;
        EntityLivingBase owner = getOwner();
        if (!(owner instanceof EntityPlayer) || !OccultElementalField.eligible((EntityPlayer) owner, target)) return;
        EntitySnowball snowball = new EntitySnowball(worldObj, this);
        double x = target.posX - posX, z = target.posZ - posZ;
        snowball.setThrowableHeading(x, target.posY + target.getEyeHeight() - 1.1 - snowball.posY
                + MathHelper.sqrt_double(x * x + z * z) * 0.2, z, 1.6F, 12);
        if (worldObj.spawnEntityInWorld(snowball)) worldObj.playSoundAtEntity(this, "random.bow", 0.5F, 1.2F);
    }
}
