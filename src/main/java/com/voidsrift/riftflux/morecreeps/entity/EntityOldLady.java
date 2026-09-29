package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.2.5 Old Lady: wanders and babbles, can be carried piggy-back and thrown, climbs onto nearby Slot Machines (which
 * she then plays on her own), wears the Lucky Dress, and ages into her "dead" look after {@link NewMobsBConfig#OLD_LADY_DEAD_AGE}
 * ticks.
 */
public class EntityOldLady extends EntityCreepBase {
    private static final String TEXTURE_NORMAL = "textures/entity/oldlady.png";
    private static final String TEXTURE_LUCKY = "textures/entity/oldladylucky.png";
    private static final String TEXTURE_DEAD = "textures/entity/oldladydead.png";

    private static final String SOUND_LIVING = "morecreeps:old";
    private static final String SOUND_HURT = "morecreeps:oldhurt";
    private static final String SOUND_DEATH = "morecreeps:olddeath";
    private static final String SOUND_PICKUP = "morecreeps:oldpickup";
    private static final String SOUND_PUTDOWN = "morecreeps:oldputdown";

    /** Ticks before she may climb onto a slot machine again; server only. */
    private int mountDelay = 20;
    /** Age in ticks; server only (the client only needs the resulting texture). */
    private int ladyAge;
    private boolean lucky;

    public EntityOldLady(World world) {
        super(world);
        baseTexture = "textures/entity/oldlady";
        baseHealth = 15.0F;
        baseSpeed = 0.15D;
        experienceValue = 2;
        getNavigator().setAvoidsWater(true);
        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIPanic(this, 1.0D));
        tasks.addTask(2, new EntityAIMoveThroughVillage(this, 1.0D, false));
        tasks.addTask(3, new EntityAIWander(this, 1.0D));
        tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(4, new EntityAILookIdle(this));
    }

    @Override
    protected void updateTexture() {
        setTexture(isAged() ? TEXTURE_DEAD : lucky ? TEXTURE_LUCKY : TEXTURE_NORMAL);
    }

    /** True once she has reached her "dead" age. */
    public boolean isAged() {
        return ladyAge > NewMobsBConfig.OLD_LADY_DEAD_AGE;
    }

    public boolean isLucky() {
        return lucky;
    }

    public int getLadyAge() {
        return ladyAge;
    }

    /** Lets the lady climb onto a slot machine again only after {@code ticks}. */
    public void setMountDelay(int ticks) {
        mountDelay = ticks;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (ridingEntity instanceof EntitySlotMachine) {
            // Face the reels. The seat sits on the machine's front, so a seated rider looks back at the machine.
            // (1.2.5 forced yaw 0, which left her facing an arbitrary way.)
            float yaw = ((EntitySlotMachine) ridingEntity).renderYawOffset + 180.0F;
            rotationYaw = yaw;
            prevRotationYaw = yaw;
            renderYawOffset = yaw;
            prevRenderYawOffset = yaw;
            rotationYawHead = yaw;
            prevRotationYawHead = yaw;
        }

        if (worldObj.isRemote) {
            return;
        }

        boolean wasAged = isAged();
        ladyAge++;
        if (wasAged != isAged()) {
            updateTexture();
        }

        if (ridingEntity == null && mountDelay-- < 0 && ticksExisted % 5 == 0) {
            climbOntoSlotMachine();
        }
    }

    /** 1.2.5: with a player within 3 blocks (or wearing the Lucky Dress) she hops onto a free slot machine within 3 blocks. */
    private void climbOntoSlotMachine() {
        if (!lucky && worldObj.getClosestPlayerToEntity(this, 3.0D) == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<EntitySlotMachine> machines = worldObj.getEntitiesWithinAABB(EntitySlotMachine.class, boundingBox.expand(3.0D, 3.0D, 3.0D));
        for (EntitySlotMachine machine : machines) {
            if (machine.isEntityAlive() && machine.riddenByEntity == null && machine.getDistanceToEntity(this) < 3.0F) {
                mountEntity(machine);
                return;
            }
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        ignoreFrustumCheck = getModelSize() > 1.0F;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();

        if (stack != null && stack.getItem() == CreepsItems.luckyDress && !isAged()) {
            // Server only: age and luck are not synced, the slot change reaches the client with the inventory sync.
            if (!worldObj.isRemote && !lucky) {
                lucky = true;
                updateTexture();
                if (NewMobsBConfig.LUCKY_DRESS_CONSUMED && !player.capabilities.isCreativeMode) {
                    stack.stackSize--;
                    if (stack.stackSize <= 0) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                    }
                }
            }
            return true;
        }

        if (stack != null) {
            return super.interact(player);
        }

        if (player.ridingEntity != null) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.old_lady.get_off"));
            }
            return true;
        }

        if (worldObj.isRemote) {
            return true;
        }

        if (!isRidingStackOf(player)) {
            // Piggy-back ride on top of whatever already sits on the player.
            Entity top = getTopRider(player);
            rotationYaw = top.rotationYaw;
            mountEntity(top);
            worldObj.playSoundAtEntity(this, SOUND_PICKUP, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        } else {
            // Throw her where the player looks.
            rotationYaw = player.rotationYaw;
            mountEntity(null);
            fallDistance = -5.0F;
            float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
            float pitch = player.rotationPitch * (float) Math.PI / 180.0F;
            motionX = -MathHelper.sin(yaw);
            motionZ = MathHelper.cos(yaw);
            motionY = -MathHelper.sin(pitch);
            velocityChanged = true;
            worldObj.playSoundAtEntity(this, SOUND_PUTDOWN, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        }
        return true;
    }

    /** 1.2.5 offsets; the client player's posY is at eye level exactly as in 1.2.5. */
    @Override
    public double getYOffset() {
        if (ridingEntity instanceof EntityPlayer) {
            float bubbleOffset = 1.0F - getModelSize();
            if (getModelSize() > 1.0F) {
                bubbleOffset *= 0.55F;
            }
            return yOffset - 1.5F + bubbleOffset * 0.6F;
        }
        return yOffset;
    }

    @Override
    public double getMountedYOffset() {
        return 0.5D * com.voidsrift.riftflux.entity.EntityScale.get(this);
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return (below == Blocks.grass || below == Blocks.dirt)
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && !worldObj.isAnyLiquid(boundingBox)
                && worldObj.canBlockSeeTheSky(x, y, z)
                && worldObj.getFullBlockLightValue(x, y, z) > 7;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    /** Lucky ladies never despawn. */
    @Override
    protected boolean canDespawn() {
        return !lucky && super.canDespawn();
    }

    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (1.0F - getModelSize()) * 2.0F);
        }
    }

    @Override
    protected String getLivingSound() {
        return SOUND_LIVING;
    }

    @Override
    protected String getHurtSound() {
        return SOUND_HURT;
    }

    @Override
    protected String getDeathSound() {
        return SOUND_DEATH;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (rand.nextInt(30) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }
        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.hardCandy, lucky ? rand.nextInt(2) + 1 : rand.nextInt(5) + 2);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("LadyAge", ladyAge);
        compound.setBoolean("Lucky", lucky);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        ladyAge = compound.getInteger("LadyAge");
        lucky = compound.getBoolean("Lucky");
        super.readEntityFromNBT(compound);
    }
}
