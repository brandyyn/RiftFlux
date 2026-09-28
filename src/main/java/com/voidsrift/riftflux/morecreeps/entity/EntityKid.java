package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class EntityKid extends EntityCreepBase implements IEntityCanChangeSize {
    /** Server-only: ticks until the next look-out for a Lolliman while riding. */
    private int checkTimer;

    /** 1.2.5 natural size, to which a grow-rayed Kid shrinks back 0.05 every 200 ticks. */
    private static final float BASE_MODEL_SIZE = 0.6F;

    /** Server-only: ticks until the next shrink step. */
    private int shrinkTimer = 200;

    public EntityKid(World world) {
        super(world);

        setModelSize(0.6F);

        setSize(width * 0.6F, height * 0.6F);

        baseHealth = 25.0F;

        // 1.2.5 moveSpeed 0.55.
        baseSpeed = CreepsPetHelper.legacyMoveSpeed(0.55D);

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        if (!isRiding()) {
            getNavigator().setBreakDoors(true);

            tasks.addTask(1, new EntityAISwimming(this));
            tasks.addTask(2, new EntityAIBreakDoor(this));
            tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
            tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
            tasks.addTask(5, new EntityAIWander(this, 1.0D));
            tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
            tasks.addTask(6, new EntityAILookIdle(this));

            targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        }
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/kid.png");
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            return;
        }

        if (checkTimer > 0) {
            checkTimer--;
        }

        if (getModelSize() > BASE_MODEL_SIZE && shrinkTimer-- < 0) {
            shrinkTimer = 200;
            setModelSize(Math.max(BASE_MODEL_SIZE, getModelSize() - 0.05F));
        }

        if (isRiding() && checkTimer < 1) {
            checkTimer = 60;

            List<?> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(8.0D, 8.0D, 8.0D));
            for (int i = 0; i < entities.size(); i++) {
                if (entities.get(i) instanceof EntityLolliman) {
                    playSound(CreepsSounds.kidFindSound, getSoundVolume(), getSoundPitch());
                }
            }
        }
    }

    /**
     * On a player this uses the 1.2.5 offset ({@code yOffset - 1.5 + kidoffset}): 1.7.10, like 1.2.5, puts the
     * client player's posY at eye level, which the 1.12.2 value did not account for.
     */
    @Override
    public double getYOffset() {
        Entity entity = ridingEntity;

        if (entity instanceof EntityPlayer) {
            double size = (double) getModelSize();

            double d = 0.6D - size;

            if (size > 1.0D) {
                d *= 0.55D;
            }

            return (double) yOffset - 1.5D + d;
        } else if (entity instanceof EntityLolliman) {
            return ((2.6D + (0.6D - (double) getModelSize())) - (2.0D - ((EntityLolliman) entity).getModelSize()) * 2.75D);
        }

        return 1.0D;
    }

    @Override
    protected String getLivingSound() {
        if (!(getAttackTarget() instanceof EntityPlayer)) {
            if (rand.nextInt(5) == 0) {
                int x = MathHelper.floor_double(posX);

                int y = MathHelper.floor_double(boundingBox.minY);

                int z = MathHelper.floor_double(posZ);

                Block block = worldObj.getBlock(x, y - 1, z);

                if (block == Blocks.snow || block == Blocks.ice || worldObj.getBlock(x, y, z) == Blocks.snow) {
                    return CreepsSounds.kidColdSound;
                }
            }

            if (isRiding()) {
                return CreepsSounds.kidRideSound;
            }

            return CreepsSounds.kidSound;
        }

        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.kidHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.kidDeathSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }

    @Override
    protected String getMountSound() {
        return CreepsSounds.kidMountSound;
    }

    @Override
    protected String getUnmountSound() {
        return CreepsSounds.kidUnmountSound;
    }

    @Override
    public boolean canMount(Entity entity) {
        if (getAttackTarget() instanceof EntityPlayer) {
            playSound(CreepsSounds.kidNoPickupSound, getSoundVolume(), getSoundPitch());

            return false;
        }

        return super.canMount(entity);
    }

    @Override
    protected float getSoundPitch() {
        return ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (0.6F - getModelSize()) * 2.0F);
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }

        // 1.2.5 dropped sundaes (1.12.2 wheat).
        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.sundae, rand.nextInt(3) + 1);
        }
    }

    /** 1.2.5: a player who already carries something must drop it before picking up the Kid. */
    @Override
    protected boolean interact(EntityPlayer player) {
        if (player.inventory.getCurrentItem() == null && !isRidingStackOf(player) && player.riddenByEntity != null
                && !(getAttackTarget() instanceof EntityPlayer)) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.kid.passengers"));
            }
            return true;
        }
        return super.interact(player);
    }

    /** 1.2.5 put the Kid down in front of the player. */
    @Override
    protected void onDismount(Entity entity) {
        super.onDismount(entity);
        if (entity instanceof EntityPlayer) {
            motionX = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F) * 0.6D;
            motionZ = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F) * 0.6D;
        }
    }

    /** 1.2.5: open-sky spawns on grass, sand, dirt or gravel with light above 6. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 6, Blocks.grass, Blocks.sand, Blocks.dirt, Blocks.gravel);
    }


    @Override
    public float maxShrink() {
        return 0.5F;
    }

    @Override
    public float getRayAmount() {
        return 0.15F;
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
