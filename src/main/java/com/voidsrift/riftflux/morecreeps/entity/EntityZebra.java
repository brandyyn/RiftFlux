package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageOpenGuiTamableEntityName;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityZebra extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    /** 1.2.5 {@code moveSpeed} while walking on its own. */
    private static final double LEGACY_SPEED = 0.45D;
    /** 1.2.5 rider eye height above the zebra's feet at model size 2; the player's eyes are 1.62 above its feet. */
    private static final double RIDER_EYE_HEIGHT = 3.1D;
    private static final double PLAYER_EYE_HEIGHT = 1.62D;

    /**
     * 1.2.5 zebras picked fights with nearby creatures (one chance in ten per tick when idle). The 1.2.5 filter left
     * out players, monsters and animals, which in 1.7.10 would make it attack villagers, golems and every creep; it
     * fights hostile mobs instead, never creepers or anybody's pet.
     */
    private static final IEntitySelector FIGHT_SELECTOR = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return entity instanceof IMob && !(entity instanceof EntityCreeper)
                    && !(entity instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) entity).isTamed());
        }
    };

    /** Server-only: cookies still needed to tame. */
    private int tamedCookies;

    private final CreepsPetHelper.MountGait gait = new CreepsPetHelper.MountGait(0.105D);

    public EntityZebra(World world) {
        super(world);

        tamedCookies = rand.nextInt(7) + 1;

        setModelSize(2.0F);

        setSize(width * 2.0F, height * 2.0F);

        baseHealth = 25.0F;

        baseAttackDamage = 2.0D;

        baseSpeed = CreepsPetHelper.legacyMoveSpeed(LEGACY_SPEED);

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/zebra.png");
    }

    @Override
    protected String[] getTamedNames() {
        return MoreCreepsConfig.zebraNames;
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y - 1, z);
        if (block == Blocks.leaves || block == Blocks.grass) {
            return 10.0F;
        }
        return super.getBlockPathWeight(x, y, z);
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.horseHeadSound;
    }

    /** 1.2.5 pitched the call up for smaller zebras. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), getSoundPitch() + (2.0F - getModelSize()));
        }
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.hippoHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.hippoDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }
        if (rand.nextInt(2) == 0) {
            dropItem(CreepsItems.zebraHide, 1);
        }
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 5;
    }

    /** 1.2.5: open-sky spawns on grass or dirt with light above 7. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 7, Blocks.grass, Blocks.dirt);
    }

    @Override
    public void onLivingUpdate() {
        ignoreFrustumCheck = true;

        super.onLivingUpdate();

        if (riddenByEntity instanceof EntityPlayer) {
            gait.updateFloat(this);
        }
    }

    @Override
    public boolean isTamable() {
        return true;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLiving.class, 10, true, false, FIGHT_SELECTOR));
    }

    /**
     * 1.2.5 owner protection: a tamed zebra ignores its owner's attacks entirely (1.2.5 ignored every player; the owner
     * check keeps other players able to fight it).
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (isTamed() && attacker instanceof EntityPlayer && isPlayerOwner((EntityPlayer) attacker)) {
            resetTarget();
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    /** 1.2.5 rider height with the gallop bob; {@code yOffset} converts to the rider's own posY convention. */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity instanceof EntityPlayer) {
            double y = posY + RIDER_EYE_HEIGHT - PLAYER_EYE_HEIGHT - (2.0F - getModelSize()) * 1.1F - gait.floatCycle;
            riddenByEntity.setPosition(posX, y + riddenByEntity.yOffset, posZ);
            return;
        }

        super.updateRiderPosition();
    }

    @Override
    public boolean isRideable() {
        return true;
    }

    /**
     * 1.7.10 mount steering in the vanilla horse style: the server moves the zebra from the rider's input (sent by
     * the client's C0CPacketInput) and the client follows position updates. 1.2.5 gallop: hop 0.061, jump 0.37,
     * leap x2.95.
     */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        CreepsPetHelper.updateMountStepHeight(this);

        if (isBeingRidden() && canBeSteered()) {
            EntityLivingBase rider = (EntityLivingBase) riddenByEntity;
            CreepsPetHelper.faceRider(this, rider);

            if (!worldObj.isRemote) {
                CreepsPetHelper.driveMount(this, rider, gait, 0.061000440269708633D, 0.37000000476837158D, 2.95D, 1.2F);
                super.moveEntityWithHeading(CreepsPetHelper.riddenInput(rider.moveStrafing),
                        CreepsPetHelper.riddenInput(rider.moveForward));
            }

            CreepsPetHelper.updateRiddenLimbSwing(this);
            return;
        }

        super.moveEntityWithHeading(strafe, forward);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (isTamed()) {
            if (player.isSneaking() && isPlayerOwner(player)) {
                if (!worldObj.isRemote && player instanceof EntityPlayerMP) {
                    CreepsNetwork.CHANNEL.sendTo(new MessageOpenGuiTamableEntityName(getEntityId()), (EntityPlayerMP) player);
                }
                return true;
            }
        } else if (!isBeingRidden()) {
            ItemStack itemStack = player.inventory.getCurrentItem();

            if (itemStack != null) {
                if (itemStack.getItem() == Items.cookie) {
                    itemStack.stackSize--;

                    EffectHelper.smoke(worldObj, this, rand, false);

                    if (worldObj.isRemote) {
                        return true;
                    }

                    playSound(CreepsSounds.hotdogEatSound, getSoundVolume(), getSoundPitch());

                    if (PetsConfig.MOUNT_COOKIES_RAISE_MAX_HEALTH) {
                        setHealthBoost(getHealthBoost() + 10);
                        updateHealth();
                    }
                    addHealth(10);

                    boolean tamedNow;
                    if (PetsConfig.CHANCE_TAMING) {
                        tamedNow = CreepsPetHelper.rollTaming(this);
                        if (!tamedNow) {
                            CreepsPetHelper.showTamingResult(this, false);
                        }
                    } else {
                        tamedCookies--;
                        tamedNow = tamedCookies <= 0;
                        if (!tamedNow) {
                            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.zebra.cookie", tamedCookies));
                        }
                    }

                    if (tamedNow) {
                        tame(player);
                        MoreCreepsAchievements.grant(player, MoreCreepsAchievements.zebra);
                    }

                    return true;
                }
            } else {
                if (!worldObj.isRemote) {
                    if (PetsConfig.CHANCE_TAMING) {
                        CreepsPetHelper.sendLikesHint(player, this, Items.cookie);
                    } else {
                        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.zebra.cookie", tamedCookies));
                    }
                }
                return true;
            }
        }

        return super.interact(player);
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (riddenByEntity != null) {
            return false;
        }
        return super.isEntityInsideOpaqueBlock();
    }

    @Override
    public boolean canPlayerRide(EntityPlayer player) {
        if (isPlayerOwner(player) && getModelSize() <= 1.0F) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.zebra.small"));
            }
            return false;
        }
        if (isPlayerOwner(player) && player.riddenByEntity != null) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.zebra.unmount"));
            }
            return false;
        }
        return super.canPlayerRide(player);
    }

    public int getTamedCookies() {
        return tamedCookies;
    }

    protected void setTamedCookies(int cookies) {
        tamedCookies = cookies;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsZebra");
        props.setInteger("TamedCookies", getTamedCookies());
        compound.setTag("MoreCreepsZebra", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsZebra");
        if (props.hasKey("TamedCookies")) {
            setTamedCookies(props.getInteger("TamedCookies"));
        }
    }

    @Override
    protected void doAttackJump(Entity entity) {
        rotationYaw = ((float) Math.toDegrees(Math.atan2(entity.posZ - posZ, entity.posX - posX))) - 90.0F;

        double d0 = entity.posX - posX;
        double d1 = entity.posZ - posZ;
        double f = MathHelper.sqrt_double(d0 * d0 + d1 * d1);

        motionX = (d0 / f) * 0.20000000000000001D * (0.850000011920929D + motionX * 0.20000000298023224D);
        motionZ = (d1 / f) * 0.20000000000000001D * (0.80000001192092896D + motionZ * 0.20000000298023224D);
        motionY = 0.10000000596246449D;
        fallDistance = -25.0F;
    }

    @Override
    protected String getTamedSound() {
        return CreepsSounds.guineaPigLevelUpSound;
    }

    @Override
    public float maxShrink() {
        return 0.3F;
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
