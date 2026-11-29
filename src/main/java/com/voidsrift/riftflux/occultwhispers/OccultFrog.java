package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public final class OccultFrog extends EntityAnimal {
    public OccultFrog(World world) {
        super(world);
        setSize(0.6F, 0.8F);
        stepHeight = 1.5F;
        getNavigator().setCanSwim(true);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIPanic(this, 1.25));
        tasks.addTask(2, new EntityAIMate(this, 1.0));
        tasks.addTask(3, new EntityAITempt(this, 1.2, Items.spider_eye, false));
        tasks.addTask(4, new EntityAIFollowParent(this, 1.1));
        tasks.addTask(5, new EntityAIWander(this, 1.0));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(4.0);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        // Vanilla movement AI has no frog hop callback. Check only while moving on the ground.
        if (!worldObj.isRemote && onGround && moveForward != 0.0F && (ticksExisted + getEntityId()) % 20 == 0) {
            jump();
        }
    }

    @Override
    protected String getLivingSound() {
        return "riftflux:occultwhispers.frog.idle";
    }

    @Override
    protected String getHurtSound() {
        return "riftflux:occultwhispers.frog.hurt";
    }

    @Override
    protected String getDeathSound() {
        return getHurtSound();
    }

    @Override
    public EntityAgeable createChild(EntityAgeable mate) {
        return new OccultFrog(worldObj);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Items.spider_eye;
    }
}
