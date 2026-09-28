package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.entity.ai.EntityAIThief;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityAIThiefAvoidPlayer;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Arrays;

/**
 * The stolen stack is the thief's held item, which vanilla equipment tracking already sends to clients, so
 * {@link #getStolen()} works on both sides.
 */
public class EntityThief extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    private Entity closestEntity;

    public EntityThief(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        baseHealth = (float) rand.nextInt(20) + 10.0F;

        baseSpeed = 0.35D;

        Arrays.fill(equipmentDropChances, 1.0F);

        experienceValue = 5;

        updateAttributes();
    }

    @Override
    protected boolean canDespawn() {
        return !getStolen();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/thief.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIThiefAvoidPlayer(this, 25.0F, 1.0D, 1.2D));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIThief(this));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        EntityPlayer closestPlayer = worldObj.getClosestPlayerToEntity(this, 25.0D);

        if (getStolen()) {
            closestEntity = closestPlayer;
        } else {
            closestEntity = null;
        }

        // Targeting and stealing are server decisions; the client only needs closestEntity for the renderer.
        if (worldObj.isRemote) {
            return;
        }

        if (closestPlayer != null && !getStolen()) {
            findThiefTarget();
        } else {
            setAttackTarget(null);
        }

        if (getStolen()) {
            setAttackTarget(null);
            return;
        }

        EntityLivingBase target = getAttackTarget();

        if (target instanceof EntityPlayer && getDistanceSqToEntity(target) < 16.0D && canEntityBeSeen(target) && getHealth() > 0) {
            EntityPlayer player = (EntityPlayer) target;
            ItemStack[] mainInventory = player.inventory.mainInventory;

            int slot = -1;

            for (int i = 0; i < mainInventory.length; i++) {
                if (mainInventory[i] != null) {
                    slot = i;

                    if (rand.nextInt(4) == 0) {
                        break;
                    }
                }
            }

            if (slot < 0) {
                setAttackTarget(null);
            } else {
                ItemStack itemStack = mainInventory[slot];

                playSound("liquid.lavapop", getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 6.2F + 1.0F);

                int count = itemStack.stackSize;

                int stolenAmount = Math.min(rand.nextInt(count) + 1, count);

                ItemStack copy = itemStack.copy();

                copy.stackSize = stolenAmount;

                setCurrentItemOrArmor(0, copy);

                itemStack.stackSize -= stolenAmount;

                if (itemStack.stackSize <= 0) {
                    mainInventory[slot] = null;
                }

                player.inventory.markDirty();

                playSound(CreepsSounds.thiefStealSound, getSoundVolume(), getSoundPitch());

                setAttackTarget(null);

                for (int i = 0; i < 10; i++) {
                    worldObj.spawnParticle("largesmoke", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
                }
            }
        }
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.thiefSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.thiefHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.thiefDeathSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5: anywhere below y 50; higher up only under open sky in light above 7, off cobblestone, logs and slabs. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        if (y < 50) {
            return Hostiles2Util.isSpaceClear(this);
        }
        Block below = worldObj.getBlock(x, y - 1, z);
        if (below == Blocks.cobblestone || below == Blocks.log || below == Blocks.log2
                || below == Blocks.double_stone_slab || below == Blocks.stone_slab) {
            return false;
        }
        return Hostiles2Util.canSpawn(this, 7, true, false);
    }

    public boolean getStolen() {
        return getHeldItem() != null;
    }

    public void findThiefTarget() {
        if (getStolen() || getAttackTarget() != null) {
            return;
        }

        EntityPlayer player = worldObj.getClosestVulnerablePlayerToEntity(this, 16.0D);

        if (player != null) {
            for (ItemStack itemStack : player.inventory.mainInventory) {
                if (itemStack != null) {
                    if (rand.nextInt(2) == 0) {
                        playSound(CreepsSounds.thiefFindPlayerSound, getSoundVolume(), getSoundPitch());
                    }

                    setAttackTarget(player);

                    return;
                }
            }
        }
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 4.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }

    public Entity getClosestEntity() {
        return closestEntity;
    }
}
