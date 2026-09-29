package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * 1.2.5 Slot Machine, placed with the Slot Machine item. A player sits on it and pays one Money per spin (taken from
 * the inventory, satchels, pouches or rucksack); an Old Lady sitting on it plays on her own every few seconds. Three
 * matching reels pay out cash with confetti, and three reels on the second symbol add a special prize.
 *
 * <p>The reel state (results, per-reel countdowns, spinning flag) lives on the entity and is synced when a spin
 * starts or ends; both sides count the reels down each tick, so the model animates from entity state only. Like
 * 1.2.5 the machine never moves: {@link #onLivingUpdate()} skips living movement and AI.</p>
 */
public class EntitySlotMachine extends EntityCreepBase {
    private static final String SOUND_SPIN = "morecreeps:slotmachinespin";

    private int spinRow1;
    private int spinRow2;
    private int spinRow3;
    private int spin1;
    private int spin2;
    private int spin3;
    private boolean spinning;

    /** Ticks until a seated Old Lady spins again; server only. */
    private int oldLadyTimer = 50;

    public EntitySlotMachine(World world) {
        super(world);
        baseTexture = "textures/entity/slotmachine";
        // 1.2.5 gave it 50 max health but placed it with 20; it now simply has 20.
        baseHealth = 20.0F;
        experienceValue = 0;
        baseSpeed = 0.0D;
        setSize(width * 1.8F, height * 1.8F);
        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    // ------------------------------------------------------------------------------------------------
    // Sync and NBT
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("Spinning", spinning);
        tag.setInteger("Spin1", spin1);
        tag.setInteger("Spin2", spin2);
        tag.setInteger("Spin3", spin3);
        tag.setByte("Row1", (byte) spinRow1);
        tag.setByte("Row2", (byte) spinRow2);
        tag.setByte("Row3", (byte) spinRow3);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        spinning = tag.getBoolean("Spinning");
        spin1 = tag.getInteger("Spin1");
        spin2 = tag.getInteger("Spin2");
        spin3 = tag.getInteger("Spin3");
        spinRow1 = tag.getByte("Row1");
        spinRow2 = tag.getByte("Row2");
        spinRow3 = tag.getByte("Row3");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("OldLadyTimer", oldLadyTimer);
        compound.setByte("Row1", (byte) spinRow1);
        compound.setByte("Row2", (byte) spinRow2);
        compound.setByte("Row3", (byte) spinRow3);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("OldLadyTimer")) {
            oldLadyTimer = compound.getInteger("OldLadyTimer");
        }
        spinRow1 = compound.getByte("Row1");
        spinRow2 = compound.getByte("Row2");
        spinRow3 = compound.getByte("Row3");
    }

    // ------------------------------------------------------------------------------------------------
    // Reel state read by the model
    // ------------------------------------------------------------------------------------------------

    public boolean isSpinning() {
        return spinning;
    }

    /** Whether reel {@code reel} (1..3) is still turning. */
    public boolean isReelTurning(int reel) {
        if (!spinning) {
            return false;
        }
        switch (reel) {
            case 1:
                return spin1 > 0;
            case 2:
                return spin2 > 0;
            default:
                return spin3 > 0;
        }
    }

    /** Resting X rotation of reel {@code reel} (1..3), showing its result symbol. */
    public float getEndRotation(int reel) {
        int row = reel == 1 ? spinRow1 : reel == 2 ? spinRow2 : spinRow3;
        switch (row) {
            case 1:
                return (float) Math.PI / 2.0F;
            case 2:
                return (float) Math.PI;
            case 3:
                return -(float) Math.PI / 2.0F;
            default:
                return 0.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onUpdate() {
        ignoreFrustumCheck = true;
        if (!worldObj.isRemote && riddenByEntity instanceof EntityOldLady && oldLadyTimer-- < 0 && !spinning) {
            oldLadySpin((EntityOldLady) riddenByEntity);
        }
        super.onUpdate();
    }

    /**
     * 1.2.5 skipped living movement and AI entirely, so a machine never moves, falls or turns. Only the reel countdown,
     * the water check and client position interpolation run here.
     */
    @Override
    public void onLivingUpdate() {
        if (newPosRotationIncrements > 0) {
            double x = posX + (newPosX - posX) / newPosRotationIncrements;
            double y = posY + (newPosY - posY) / newPosRotationIncrements;
            double z = posZ + (newPosZ - posZ) / newPosRotationIncrements;
            rotationYaw = (float) (rotationYaw + MathHelper.wrapAngleTo180_double(newRotationYaw - rotationYaw) / newPosRotationIncrements);
            --newPosRotationIncrements;
            setPosition(x, y, z);
            setRotation(rotationYaw, rotationPitch);
        }

        // Reels stop one after another: the second only counts down once the first has stopped, and so on (1.2.5).
        if (spinning && spin1-- < 0 && spin2-- < 0 && spin3-- < 0) {
            spinning = false;
            if (!worldObj.isRemote) {
                markSyncDirty();
                payout();
            }
        }

        if (!worldObj.isRemote && NewMobsBConfig.SLOT_MACHINE_BREAKS_IN_WATER && isInWater() && !isDead) {
            breakMachine();
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Interaction
    // ------------------------------------------------------------------------------------------------

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();

        if (stack == null) {
            EntityOldLady carried = findCarriedOldLady(player);
            if (carried != null && riddenByEntity == null) {
                // Put the carried Old Lady on the seat.
                if (!worldObj.isRemote) {
                    carried.mountEntity(this);
                }
                return true;
            }

            if (riddenByEntity instanceof EntityOldLady && player.riddenByEntity == null) {
                // Take her back for a piggy-back ride.
                if (!worldObj.isRemote) {
                    EntityOldLady lady = (EntityOldLady) riddenByEntity;
                    lady.setMountDelay(20);
                    lady.mountEntity(player);
                }
                return true;
            }

            if (player.riddenByEntity == null) {
                if (!worldObj.isRemote) {
                    if (riddenByEntity == null) {
                        player.mountEntity(this);
                    } else if (!(riddenByEntity instanceof EntityPlayer) || riddenByEntity == player) {
                        // 1.2.5 let anyone kick anybody off; other players may no longer be pushed off the seat.
                        worldObj.playSoundAtEntity(this, CreepsSounds.hotdogPutDownSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                        riddenByEntity.mountEntity(null);
                    }
                }
                return true;
            }
            return false;
        }

        if (riddenByEntity == player) {
            // Any click with a full hand from the seat pulls the lever; an empty hand gets off (above).
            if (!worldObj.isRemote && !spinning) {
                if (InventoryHelper.takeItem(player.inventory, CreepsItems.money, 1)) {
                    startSpin();
                    spinRow1 = rand.nextInt(4);
                    spinRow2 = rand.nextInt(4);
                    spinRow3 = rand.nextInt(4);
                } else {
                    player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.slot_machine.no_money"));
                }
            }
            return true;
        }
        return false;
    }

    private static EntityOldLady findCarriedOldLady(EntityPlayer player) {
        for (Entity rider = player.riddenByEntity; rider != null && rider != player; rider = rider.riddenByEntity) {
            if (rider instanceof EntityOldLady) {
                return (EntityOldLady) rider;
            }
        }
        return null;
    }

    private void startSpin() {
        worldObj.playSoundAtEntity(this, SOUND_SPIN, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        spin1 = rand.nextInt(20) + 10;
        spin2 = rand.nextInt(20) + 20;
        spin3 = rand.nextInt(20) + 30;
        spinning = true;
        markSyncDirty();
    }

    /** A seated Old Lady pulls the lever; a lucky lady gets a second try at three of a kind. */
    private void oldLadySpin(EntityOldLady lady) {
        startSpin();
        oldLadyTimer = lady.isAged() ? rand.nextInt(3500) + 100 : rand.nextInt(500) + 100;
        int tries = lady.isLucky() ? 2 : 1;
        for (int i = 0; i < tries; i++) {
            spinRow1 = rand.nextInt(4);
            spinRow2 = rand.nextInt(4);
            spinRow3 = rand.nextInt(4);
            if (spinRow1 == spinRow2 && spinRow2 == spinRow3) {
                break;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Prizes
    // ------------------------------------------------------------------------------------------------

    private void payout() {
        if (spinRow1 != spinRow2 || spinRow2 != spinRow3) {
            return;
        }
        winCash();
        if (spinRow1 == 1) {
            winSpecial();
        }
    }

    private void winCash() {
        // 1.2.5: 190 confetti bits 6-9 blocks above the machine within 4 blocks; each burst gets its own colour.
        for (int i = 0; i < 10; i++) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.CONFETTI, posX, posY + 7.5D, posZ,
                    0.0D, 0.0D, 0.0D, rand.nextInt(99), 1.0F, 19, 4.0F, 0.0F);
        }

        int amount = riddenByEntity instanceof EntityPlayer ? rand.nextInt(85) + 15 : rand.nextInt(40) + 10;
        for (int i = 0; i < amount; i++) {
            worldObj.playSoundAtEntity(this, "random.pop", 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            EntityItem item = entityDropItem(new ItemStack(CreepsItems.money, 1, 0), 1.0F);
            if (item != null) {
                item.setPosition(item.posX, item.posY + 1.0D, item.posZ);
                item.motionY += rand.nextFloat() * 0.5F + 0.25F;
                item.motionX += (rand.nextFloat() - rand.nextFloat()) * 0.25F;
                item.motionZ += (rand.nextFloat() - rand.nextFloat()) * 0.25F;
            }
        }
    }

    /**
     * 1.2.5 switched on the winning symbol, which is always 1 here, so only the Life Gem could ever be won. The random
     * {@code reward} it rolled (and ignored) now picks the prize, with the unreachable Cupcake case included.
     */
    private void winSpecial() {
        switch (rand.nextInt(6)) {
            case 0:
                dropItem(CreepsItems.fireGem, 1);
                break;
            case 1:
                dropItem(CreepsItems.lifeGem, 1);
                break;
            case 2:
                dropItem(CreepsItems.skyGem, 1);
                break;
            case 3:
                dropItem(CreepsItems.earthGem, 1);
                break;
            case 4:
                dropItem(CreepsItems.bomb, rand.nextInt(5) + 1);
                break;
            default:
                dropItem(CreepsItems.cupcake, rand.nextInt(3) + 1);
                break;
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Breaking
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onDeath(DamageSource cause) {
        // A machine breaks, it does not die: the living death (death event, other mods' drops such as LegendGear
        // emerald pieces or Actually Additions solidified experience, XP, kill credit) is skipped, so machines cannot
        // be farmed. It only turns back into its item.
        if (!worldObj.isRemote && !isDead) {
            breakMachine();
        }
    }

    /** Throws off the rider, puffs smoke and turns back into the Slot Machine item (1.2.5 {@code setDead}). */
    public void breakMachine() {
        if (riddenByEntity != null) {
            riddenByEntity.mountEntity(null);
        }
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a("explode", posX, posY + height * 0.5D, posZ, 80,
                    width + 2.0D, height * 0.5D, width + 2.0D, 0.02D);
        }
        dropItem(CreepsItems.slotMachine, 1);
        setDead();
    }

    // ------------------------------------------------------------------------------------------------
    // Riding, physics, spawning
    // ------------------------------------------------------------------------------------------------

    /** 1.2.5 seat heights: a player's eyes at +2.1 (feet +0.48), an Old Lady's feet at +0.75. */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity instanceof EntityPlayer) {
            riddenByEntity.setPosition(posX, posY + 0.98D + riddenByEntity.getYOffset(), posZ);
        } else if (riddenByEntity instanceof EntityOldLady) {
            riddenByEntity.setPosition(posX, posY + 0.75D + riddenByEntity.getYOffset(), posZ);
        } else {
            super.updateRiderPosition();
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isDead;
    }

    @Override
    public boolean canBePushed() {
        return getHealth() <= 0.0F;
    }

    @Override
    protected boolean canDespawn() {
        return getHealth() < 1.0F;
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return below.getMaterial() != Material.water
                && !isManMade(below)
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && worldObj.getFullBlockLightValue(x, y, z) > 10;
    }

    /** Blocks 1.2.5 creatures refused to spawn on: cobblestone, logs, slabs, planks and wool. */
    static boolean isManMade(Block block) {
        return block == Blocks.cobblestone || block == Blocks.log
                || block == Blocks.log2 || block == Blocks.double_stone_slab
                || block == Blocks.stone_slab || block == Blocks.planks
                || block == Blocks.wool;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public int getTalkInterval() {
        return 180;
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    public boolean canBleed() {
        return false;
    }

    /**
     * Client: faces the placing direction at once. The body rotation starts at 0 on a new client entity and vanilla
     * would swing it round to the spawn yaw over the next ticks, so the machine visibly turned after being placed.
     */
    @Override
    public void readSpawnData(io.netty.buffer.ByteBuf buffer) {
        super.readSpawnData(buffer);
        renderYawOffset = prevRenderYawOffset = rotationYaw;
        rotationYawHead = prevRotationYawHead = rotationYaw;
    }
}
