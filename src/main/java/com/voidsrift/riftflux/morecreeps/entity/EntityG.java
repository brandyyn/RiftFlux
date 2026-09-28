package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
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
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityG extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    public EntityG(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        setSize(width * 2.0F, height * 2.5F);

        setModelSize(2.0F);

        baseHealth = (float) rand.nextInt(40) + 40.0F;

        baseSpeed = 0.3D;

        baseAttackDamage = 2.0D;

        experienceValue = 15;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/g.png");
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5: any light and depth, but never on sand or player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return worldObj.getBlock(x, y - 1, z) != Blocks.sand && Hostiles2Util.canSpawn(this, -1, false, true);
    }

    /** 1.2.5: a hit shoves the G one block along the attacker facing and makes it fight back. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!super.attackEntityFrom(source, amount)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker != null && !worldObj.isRemote) {
            motionX = -MathHelper.sin(attacker.rotationYaw * (float) Math.PI / 180.0F);
            motionZ = MathHelper.cos(attacker.rotationYaw * (float) Math.PI / 180.0F);
            velocityChanged = true;
        }
        return true;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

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
    protected String getLivingSound() {
        return CreepsSounds.gSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.gHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.gDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (Hostiles2Config.gMultipleDrops) {
            dropMultipleItems();
        } else {
            dropSingleItem();
        }
    }

    /** 1.2.5: one roll down a single chain, so a G drops at most one kind of item. */
    private void dropSingleItem() {
        if (rand.nextInt(200) == 98) {
            dropItem(Item.getItemFromBlock(Blocks.gold_block), 1);
        } else if (rand.nextInt(5) == 0) {
            dropItem(Items.gold_ingot, rand.nextInt(2) + 1);
        } else if (rand.nextInt(150) > 145) {
            dropItem(Items.golden_sword, 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Items.golden_pickaxe, 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Items.golden_shovel, 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Items.golden_axe, 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Items.golden_helmet, 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Items.golden_chestplate, 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Items.golden_boots, 1);
        } else if (rand.nextInt(100) > 80) {
            dropItem(Items.wheat, rand.nextInt(6) + 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Item.getItemFromBlock(Blocks.glass), rand.nextInt(6) + 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(CreepsItems.gooDonut, rand.nextInt(3) + 1);
        } else if (rand.nextInt(100) > 88) {
            dropItem(Item.getItemFromBlock(Blocks.grass), rand.nextInt(6) + 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Item.getItemFromBlock(Blocks.glowstone), rand.nextInt(2) + 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(Items.glowstone_dust, rand.nextInt(2) + 1);
        } else if (rand.nextInt(100) > 98) {
            dropItem(CreepsItems.growRay, 1);
        } else if (rand.nextInt(100) > 88) {
            dropItem(CreepsItems.gum, rand.nextInt(4) + 1);
        } else if (rand.nextInt(100) > 98) {
            // 1.2.5 dropped one stack of 1-4 guns; guns do not stack, so they drop one by one.
            for (int i = rand.nextInt(4) + 1; i > 0; i--) {
                dropItem(CreepsItems.gun, 1);
            }
        }
    }

    /** 1.12.2 revival: independent rolls, up to three drops ({@link Hostiles2Config#gMultipleDrops}). */
    private void dropMultipleItems() {
        int maxItems = 0;

        if (rand.nextInt(200) == 98) {
            dropItem(Item.getItemFromBlock(Blocks.gold_block), 1);
            maxItems++;
        }

        if (rand.nextInt(5) == 0) {
            dropItem(Items.gold_ingot, rand.nextInt(2) + 1);
            maxItems++;
        }

        if (rand.nextInt(150) > 145) {
            dropItem(Items.golden_sword, 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.golden_pickaxe, 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.golden_shovel, 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.golden_axe, 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.golden_helmet, 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.golden_chestplate, 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.golden_boots, 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 80) {
            dropItem(Items.wheat, rand.nextInt(6) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Item.getItemFromBlock(Blocks.glass), rand.nextInt(6) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(CreepsItems.gooDonut, rand.nextInt(3) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 88) {
            dropItem(Item.getItemFromBlock(Blocks.grass), rand.nextInt(6) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Item.getItemFromBlock(Blocks.glowstone), rand.nextInt(2) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.glowstone_dust, rand.nextInt(2) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.glass_bottle, rand.nextInt(2) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.gold_nugget, rand.nextInt(2) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) == 88) {
            dropItem(Items.golden_apple, rand.nextInt(2) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) > 98) {
            dropItem(Items.gunpowder, rand.nextInt(2) + 1);
            maxItems++;
        }

        if (maxItems < 3 && rand.nextInt(100) == 88) {
            dropItem(Items.ghast_tear, rand.nextInt(2) + 1);
        }
    }

    @Override
    public float maxShrink() {
        return 0.5F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 5.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
