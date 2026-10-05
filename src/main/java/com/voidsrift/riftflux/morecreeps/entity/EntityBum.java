package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.util.CreepsItemList;
import com.voidsrift.riftflux.morecreeps.CreepsSide;
import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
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
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Bum: begs for iron, gold or diamonds and pays back with random items, and (with public urination enabled)
 * relieves himself now and then, leaving flowers behind.
 *
 * <p>{@code timeToPee} counts down locally on both sides so the client can show the pee particles; the server
 * syncs it only when it restarts the countdown. {@code bumGave} is synced for the same client check.</p>
 */
public class EntityBum extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    /** First vanilla item id; 1.2.5 gifted {@code Item.shovelSteel.shiftedIndex + rand.nextInt(95)}. */
    private static final int FIRST_ITEM_ID = 256;
    private static final int GIFT_ITEM_RANGE = 95;

    private int timeToPee;
    private boolean bumGave;
    private int angerLevel;

    private float bumRotation = 999.0F;
    private boolean peeing;

    public EntityBum(World worldIn) {
        super(worldIn);

        creatureType = EnumCreatureType.monster;

        baseSpeed = 0.25D;

        baseHealth = 50.0F;

        baseAttackDamage = 5.0D;

        timeToPee = rand.nextInt(900) + 500;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("TimeToPee", timeToPee);
        tag.setBoolean("BumGave", bumGave);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        timeToPee = tag.getInteger("TimeToPee");
        bumGave = tag.getBoolean("BumGave");
    }

    @Override
    protected void updateTexture() {
        if (getBumGave()) {
            setTexture("textures/entity/bumdressed.png");
        } else {
            setTexture("textures/entity/bum.png");
        }
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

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
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5 spawn rules: lit open ground under the sky that is not a built floor. */
    @Override
    public boolean getCanSpawnHere() {
        return !CreepsSpawnRules.isBuiltGround(CreepsSpawnRules.groundBlock(this))
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.seesSky(this)
                && CreepsSpawnRules.fullLight(this) > 8;
    }

    @Override
    protected String getLivingSound() {
        if (getTimeToPee() > 0 || getBumGave() || !MoreCreepsConfig.publicUrination) {
            return CreepsSounds.bumSound;
        }

        return CreepsSounds.bumLivingPeeSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.bumHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.bumDeathSound;
    }

    @Override
    protected double getMoveSpeed() {
        // 1.12.2 set baseSpeed to 0 while peeing and never restored it; the pause now ends with the pee.
        if (peeing) {
            return 0.0D;
        }

        return super.getMoveSpeed();
    }

    public boolean getBumGave() {
        return bumGave;
    }

    private void setBumGave(boolean b) {
        if (bumGave != b) {
            bumGave = b;
            markSyncDirty();
        }
    }

    public int getTimeToPee() {
        return timeToPee;
    }

    /** Restarts the countdown; both sides then count down locally. */
    private void setTimeToPee(int i) {
        timeToPee = i;
        markSyncDirty();
    }

    public int getAngerLevel() {
        return angerLevel;
    }

    private void setAngerLevel(int i) {
        angerLevel = i;
    }

    @Override
    protected void dropItemsOnDeath() {
        dropItem(Items.cooked_porkchop, 1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (!getBumGave() && getAngerLevel() == 0) {
            if (itemStack != null) {
                Item item = itemStack.getItem();

                CreepsItemList.Entry payment = MoreCreepsConfig.bumPayments.find(itemStack);
                if (payment != null) {
                    if (!worldObj.isRemote) {
                        acceptPayment(itemStack, payment.value);
                    }

                    // The payment was consumed; returning true lets EntityPlayer clear an emptied stack.
                    return true;
                } else if (getTimeToPee() > 0) {
                    if (!worldObj.isRemote) {
                        playSound(CreepsSounds.bumDontWantSound, getSoundVolume(), getSoundPitch());
                    }

                    return true;
                } else if (isFlower(itemStack)) {
                    if (!worldObj.isRemote) {
                        MoreCreepsAchievements.grant(player, MoreCreepsAchievements.bumFlower);

                        playSound(CreepsSounds.bumThanksSound, getSoundVolume(), getSoundPitch());

                        setTimeToPee(rand.nextInt(1900) + 1500);

                        itemStack.stackSize--;
                    }

                    return true;
                } else if (item == Items.bucket) {
                    if (!worldObj.isRemote) {
                        fillPeeBucket(player, itemStack);

                        MoreCreepsAchievements.grant(player, MoreCreepsAchievements.bumPot);

                        playSound(CreepsSounds.bumThanksSound, getSoundVolume(), getSoundPitch());

                        setTimeToPee(rand.nextInt(1900) + 1500);
                    }

                    return true;
                } else if (item == Items.lava_bucket) {
                    if (!worldObj.isRemote) {
                        acceptLava(player, itemStack);
                    }

                    return true;
                } else {
                    if (!worldObj.isRemote) {
                        playSound(CreepsSounds.bumPeeSound, getSoundVolume(), getSoundPitch());
                    }

                    return true;
                }
            }
        } else {
            if (!worldObj.isRemote) {
                playSound(CreepsSounds.bumLeaveMeAloneSound, getSoundVolume(), getSoundPitch());
            }

            return true;
        }

        return super.interact(player);
    }

    /**
     * 1.2.5 swapped the held (single) bucket for a pee bucket. 1.7.10 buckets stack, so a stack loses one bucket and
     * the pee bucket goes to the inventory (or the ground when it is full).
     */
    private void fillPeeBucket(EntityPlayer player, ItemStack itemStack) {
        ItemStack peeBucket = new ItemStack(CreepsItems.peeBucket);

        if (itemStack.stackSize <= 1) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, peeBucket);
            return;
        }

        itemStack.stackSize--;
        if (!player.inventory.addItemStackToInventory(peeBucket)) {
            player.dropPlayerItemWithRandomChoice(peeBucket, false);
        }
    }

    /** Takes one payment item and gives back 1 to {@code maxGifts} gifts (1.2.5: iron 2, gold 5, diamond 10). */
    private void acceptPayment(ItemStack itemStack, int maxGifts) {
        int value = rand.nextInt(maxGifts) + 1;

        itemStack.stackSize--;

        // 1.12.2 spawned 4 rows of 10 poofs stacked over the bum's height.
        for (int i = 0; i < 4; i++) {
            spawnServerParticles("explode", posX, posY + height * 0.5D + i, posZ, 10, width, height * 0.5D, width, 0.02D);
        }

        setBumGave(true);

        setAngerLevel(0);

        resetTarget();

        updateAttributes();

        if (rand.nextInt(5) == 0) {
            playSound(CreepsSounds.bumSuckerSound, getSoundVolume(), getSoundPitch());
        } else {
            playSound(CreepsSounds.bumThankYouSound, getSoundVolume(), getSoundPitch());

            spawnServerParticles("explode", posX, posY + height * 0.5D, posZ, 10, width, height * 0.5D, width, 0.02D);

            for (int k = 0; k < value; k++) {
                CreepsItemList.Entry configured = MoreCreepsConfig.bumGifts.pickWeighted(rand);
                if (configured != null) {
                    entityDropItem(configured.createStack(1), 0.0F);
                    continue;
                }
                // Empty BumGifts: 1.2.5 gifted from the first 95 item ids, all vanilla items in 1.7.10 (1.12.2 used
                // Item.getItemById(rand.nextInt(95)), which picks block ids such as air, bedrock and spawners).
                Item gift = Item.getItemById(FIRST_ITEM_ID + rand.nextInt(GIFT_ITEM_RANGE));
                if (gift != null) {
                    dropItem(gift, 1);
                }
            }
        }
    }

    /**
     * Any flower, modded ones included: blocks built on {@code BlockFlower} and the flowering double plants (sunflower,
     * lilac, rose bush, peony). 1.2.5 took only dandelions and roses.
     */
    private static boolean isFlower(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block instanceof BlockFlower) {
            return true;
        }
        int meta = stack.getItemDamage();
        return block == Blocks.double_plant && (meta == 0 || meta == 1 || meta == 4 || meta == 5);
    }

    private void acceptLava(EntityPlayer player, ItemStack itemStack) {
        MoreCreepsAchievements.grant(player, MoreCreepsAchievements.bumLava);

        playSound(CreepsSounds.bumThanksSound, getSoundVolume(), getSoundPitch());

        setTimeToPee(rand.nextInt(1900) + 1500);

        itemStack.stackSize--;

        if (rand.nextInt(4) == 0) {
            int x = MathHelper.floor_double(posX);
            int y = MathHelper.floor_double(posY);
            int z = MathHelper.floor_double(posZ);

            int randInt = rand.nextInt(3) + 1;

            for (int i = 0; i < randInt; i++) {
                Blocks.obsidian.dropBlockAsItem(worldObj, x, y, z, 0, 0);
            }
        }

        for (int i = 0; i < 15; i++) {
            double d4 = (float) posX + worldObj.rand.nextFloat();
            double d7 = (float) posY + worldObj.rand.nextFloat();
            double d8 = (float) posZ + worldObj.rand.nextFloat();
            double d9 = d4 - posX;
            double d10 = d7 - posY;
            double d11 = d8 - posZ;
            double d12 = MathHelper.sqrt_double(d9 * d9 + d10 * d10 + d11 * d11);
            d9 /= d12;
            d10 /= d12;
            d11 /= d12;
            double d13 = 0.5D / (d12 / 10D + 0.10000000000000001D);
            d13 *= worldObj.rand.nextFloat() * worldObj.rand.nextFloat() + 0.3F;
            d9 *= d13;
            d10 *= d13;
            d11 *= d13;
            // count 0 sends a single particle whose velocity is the offset vector times the speed.
            spawnServerParticles("smoke", (d4 + posX * 1.0D) / 2D, (d7 + posY * 1.0D) / 2D + 2D, (d8 + posZ * 1.0D) / 2D, 0, d9, d10, d11, 1.0D);
            spawnServerParticles("smoke", d4, d7, d8, 0, d9, d10, d11, 1.0D);
        }

        if (rand.nextInt(4) == 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.bucket));
        }
    }

    /** Sends particles to nearby clients; interaction effects are decided on the server. */
    private void spawnServerParticles(String name, double x, double y, double z, int count,
                                      double spreadX, double spreadY, double spreadZ, double speed) {
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a(name, x, y, z, count, spreadX, spreadY, spreadZ, speed);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        timeToPee--;

        boolean peeingNow = getAttackTarget() == null && getTimeToPee() < 0 && !getBumGave() && MoreCreepsConfig.publicUrination;

        if (peeingNow) {
            isJumping = false;

            if (bumRotation == 999.0F) {
                bumRotation = rotationYaw;
            }

            rotationYaw = bumRotation;

            if (!onGround) {
                motionY -= 0.5D;
            }

            CreepsSide.pee(this);

            if (!worldObj.isRemote && getTimeToPee() < -200) {
                finishPeeing();

                peeingNow = false;
            }
        }

        if (peeing != peeingNow) {
            peeing = peeingNow;

            // The pee sound was only a random idle sound, often heard seconds after the pee began.
            if (peeing && !worldObj.isRemote) {
                playSound(CreepsSounds.bumLivingPeeSound, getSoundVolume(), getSoundPitch());
                livingSoundTime = -getTalkInterval();
            }

            updateMoveSpeed();
        }
    }

    private void finishPeeing() {
        setTimeToPee(rand.nextInt(600) + 600);

        bumRotation = 999.0F;

        if (!GriefingConfig.bumPlantsFlowers || !worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            return;
        }

        int j = MathHelper.floor_double(posX);

        int k = MathHelper.floor_double(boundingBox.minY);

        int l = MathHelper.floor_double(posZ);

        for (int i1 = -1; i1 < 2; i1++) {
            for (int j1 = -1; j1 < 2; j1++) {
                if (rand.nextInt(3) != 0) {
                    continue;
                }

                Block k1 = worldObj.getBlock(j + j1, k - 1, l - i1);

                Block l1 = worldObj.getBlock(j + j1, k, l - i1);

                if (rand.nextInt(2) == 0) {
                    if ((k1 == Blocks.grass || k1 == Blocks.dirt) && l1 == Blocks.air) {
                        worldObj.setBlock(j + j1, k, l - i1, Blocks.yellow_flower);
                    }

                    continue;
                }

                if ((k1 == Blocks.grass || k1 == Blocks.dirt) && l1 == Blocks.air) {
                    worldObj.setBlock(j + j1, k, l - i1, Blocks.red_flower);
                }
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsBum");

        props.setBoolean("BumGave", getBumGave());
        props.setInteger("AngerLevel", getAngerLevel());
        props.setInteger("TimeToPee", getTimeToPee());

        compound.setTag("MoreCreepsBum", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsBum");

        if (props.hasKey("BumGave")) {
            setBumGave(props.getBoolean("BumGave"));
        }

        if (props.hasKey("AngerLevel")) {
            setAngerLevel(props.getInteger("AngerLevel"));
        }

        if (props.hasKey("TimeToPee")) {
            setTimeToPee(props.getInteger("TimeToPee"));
        }

        // The base class re-applies the texture from bumGave.
        super.readEntityFromNBT(compound);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean flag = super.attackEntityFrom(source, amount);

        if (flag) {
            setTimeToPee(rand.nextInt(900) + 500);

            bumRotation = 999.0F;
        }

        return flag;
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
}
