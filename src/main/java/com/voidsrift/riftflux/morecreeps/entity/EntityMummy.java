package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class EntityMummy extends EntityCreepBase implements IMob {
    public EntityMummy(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;
        baseHealth = (float) rand.nextInt(10) + 20.0F;
        baseSpeed = 0.25D;
        baseAttackDamage = 2.0D;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        // 1.7.10 EntityAIBreakDoor requires the navigator to allow breaking doors (1.12.2 checked enterDoors).
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.mummyHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.mummyDeathSound;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.mummySound;
    }

    @Override
    protected boolean shouldBurnInDay() {
        return true;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(5) == 0) {
            dropItem(Item.getItemFromBlock(Blocks.sand), rand.nextInt(6) + 1);
            dropItem(Item.getItemFromBlock(Blocks.sandstone), rand.nextInt(3) + 1);
        } else if (rand.nextInt(5) == 0) {
            dropItem(CreepsItems.bandaid, rand.nextInt(8) + 1);
        } else {
            dropItem(Item.getItemFromBlock(Blocks.sand), rand.nextInt(2) + 1);
        }
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/mummy.png");
    }

    /** 1.2.5 EntityMob path weight: prefers dark places. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return 0.5F - worldObj.getLightBrightness(x, y, z);
    }

    /** 1.2.5 spawn rules: dark tomb floors with room, at most 15 mummies around. */
    @Override
    public boolean getCanSpawnHere() {
        Block ground = CreepsSpawnRules.groundBlock(this);
        return CreepsSpawnRules.isTombGround(ground)
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.fullLight(this) < 10
                && CreepsSpawnRules.belowCap(this, EntityMummy.class, 15);
    }

    /** 1.2.5 set a mummy in the sun on fire for 10 seconds. */
    @Override
    protected int getBurnInDayTime() {
        return 10;
    }
}
