package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageOpenGuiTamableEntityName;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityCamel extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    private static final String[] textures = {
            "textures/entity/camel",
            "textures/entity/camel",
            "textures/entity/camel",
            "textures/entity/camel",
            "textures/entity/camelwhite",
            "textures/entity/camelblack",
            "textures/entity/camelbrown",
            "textures/entity/camelgrey",
            "textures/entity/camel",
            "textures/entity/camel",
            "textures/entity/camel",
            "textures/entity/camel",
            "textures/entity/camelwhite"
    };

    /** 1.2.5 {@code moveSpeed} while walking on its own. */
    private static final double LEGACY_SPEED = 0.35D;
    /** 1.2.5 rider eye height above the camel's feet at model size 1.75; the player's eyes are 1.62 above its feet. */
    private static final double RIDER_EYE_HEIGHT = 4.5D;
    private static final double PLAYER_EYE_HEIGHT = 1.62D;
    private static final String SPIT_SOUND = "morecreeps:camelspits";

    /** Cookies still needed to tame; synced so the client picks the right feeding effect. */
    private int tamedCookies;

    /** Server only: ticks (while a player is in range) until the next spit of a jockey-ridden camel. */
    private int spitTimer = 30;

    private final CreepsPetHelper.MountGait gait = new CreepsPetHelper.MountGait(0.0D);

    public EntityCamel(World world) {
        super(world);

        tamedCookies = rand.nextInt(7) + 1;

        // 1.2.5 size; 1.12.2 made the hitbox 7.2 blocks tall, far above the model (and its name tag with it).
        setSize(width * 1.25F, height * 2.0F);

        setModelSize(1.75F);

        baseAttackDamage = 2.0D;

        baseHealth = 30.0F;

        baseSpeed = CreepsPetHelper.legacyMoveSpeed(LEGACY_SPEED);

        updateAttributes();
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

        // 1.2.5 camels fought back against whatever hurt them (a tamed camel never against a player).
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    /** 1.12.2 tested {@code canPassengerSteer()}, which is false on the server, so ridden camels still suffocated. */
    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (riddenByEntity != null) {
            return false;
        }
        return super.isEntityInsideOpaqueBlock();
    }

    @Override
    public void onLivingUpdate() {
        ignoreFrustumCheck = getModelSize() > 1.0F;

        super.onLivingUpdate();

        if (worldObj.isRemote) {
            return;
        }

        EntityLivingBase target = getAttackTarget();
        if (isTamed() && target instanceof EntityPlayer) {
            resetTarget();
        } else if (riddenByEntity instanceof EntityCamelJockey && !isTamed()
                && worldObj.difficultySetting != EnumDifficulty.PEACEFUL) {
            if (target == null) {
                EntityPlayer player = worldObj.getClosestVulnerablePlayerToEntity(this, 16.0D);
                if (player != null) {
                    setAttackTarget(player);
                }
            } else if (target instanceof EntityPlayer) {
                updateSpit((EntityPlayer) target);
            }
        }
    }

    /**
     * 1.2.5 camel spit: while a Camel Jockey rides it, the camel spits at a player 2-7 blocks away every 30 ticks for
     * one point of damage.
     */
    private void updateSpit(EntityPlayer target) {
        float distance = getDistanceToEntity(target);
        if (distance <= 2.0F || distance >= 7.0F || spitTimer-- >= 0) {
            return;
        }
        spitTimer = 30;

        playSound(SPIT_SOUND, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        faceEntity(target, 360.0F, 0.0F);

        float size = getModelSize();
        double xHeading = -MathHelper.sin((rotationYaw * (float) Math.PI) / 180.0F);
        double zHeading = MathHelper.cos((rotationYaw * (float) Math.PI) / 180.0F);
        double reach = 4.5D - (2.0D - size);
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SPIT,
                posX + xHeading * reach, boundingBox.minY + 2.4D - (2.0D - size), posZ + zHeading * reach,
                xHeading * 0.3D, 0.0D, zHeading * 0.3D, CreepsParticleParts.BUBBLE, 1.0F, 40, 0.1F, 0.05F);

        target.attackEntityFrom(DamageSource.causeMobDamage(this), 1.0F);
    }

    /** 1.2.5: a tamed camel leaves nothing behind. */
    @Override
    protected void dropItemsOnDeath() {
        if (isTamed()) {
            return;
        }
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }
        if (rand.nextInt(10) == 0) {
            dropItem(Items.reeds, rand.nextInt(3) + 1);
        }
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 4;
    }

    /** 1.2.5: open-sky spawns on sand, dirt or gravel with light above 6. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 6, Blocks.sand, Blocks.dirt, Blocks.gravel);
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.camelSound;
    }

    /** 1.2.5 pitched the call up for smaller camels. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), getSoundPitch() + (2.0F - getModelSize()));
        }
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.camelHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.camelDeathSound;
    }

    @Override
    protected String[] getTamedNames() {
        return MoreCreepsConfig.camelNames;
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y - 1, z);
        if (block == Blocks.sand || block == Blocks.gravel) {
            return 10.0F;
        }
        return super.getBlockPathWeight(x, y, z);
    }

    @Override
    public boolean isTamable() {
        return true;
    }

    /** A Camel Jockey rides along but does not steer (1.12.2 {@code getControllingPassenger}). */
    @Override
    public boolean canBeSteered() {
        return super.canBeSteered() && !(riddenByEntity instanceof EntityCamelJockey);
    }

    /** 1.2.5 rider heights; {@code yOffset} converts the rider's feet to its own posY convention. */
    @Override
    public void updateRiderPosition() {
        double sizeDrop = (1.75F - getModelSize()) * 2.0F;
        if (riddenByEntity instanceof EntityPlayer) {
            riddenByEntity.setPosition(posX, posY + RIDER_EYE_HEIGHT - PLAYER_EYE_HEIGHT - sizeDrop + riddenByEntity.yOffset, posZ);
            return;
        } else if (riddenByEntity instanceof EntityCamelJockey) {
            riddenByEntity.setPosition(posX, posY + 3.15D - sizeDrop + riddenByEntity.yOffset, posZ);
            return;
        }

        super.updateRiderPosition();
    }

    @Override
    public boolean isRideable() {
        return true;
    }

    /**
     * 1.7.10 mount steering in the vanilla horse style: the server moves the camel from the rider's input (sent by
     * the client's C0CPacketInput) and the client follows position updates. 1.2.5 gallop: hop 0.161, jump 0.37,
     * leap x2.95.
     */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        CreepsPetHelper.updateMountStepHeight(this);

        if (isBeingRidden() && canBeSteered()) {
            EntityLivingBase rider = (EntityLivingBase) riddenByEntity;
            CreepsPetHelper.faceRider(this, rider);

            if (!worldObj.isRemote) {
                CreepsPetHelper.driveMount(this, rider, gait, 0.16100040078163147D, 0.37000000476837158D, 2.95D, 1.2F);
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

                    if (worldObj.isRemote) {
                        EffectHelper.smoke(worldObj, this, rand, tamedCookies > 1);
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
                        setTamedCookies(tamedCookies - 1);
                        tamedNow = tamedCookies <= 0;
                        if (!tamedNow) {
                            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.camel.cookie", tamedCookies));
                        }
                    }

                    if (tamedNow) {
                        tame(player);
                        MoreCreepsAchievements.grant(player, MoreCreepsAchievements.camel);
                    }

                    return true;
                }
            } else {
                if (!worldObj.isRemote) {
                    if (PetsConfig.CHANCE_TAMING) {
                        CreepsPetHelper.sendLikesHint(player, this, Items.cookie);
                    } else {
                        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.camel.cookie", tamedCookies));
                    }
                }
                return true;
            }
        }

        return super.interact(player);
    }

    @Override
    public boolean canPlayerRide(EntityPlayer player) {
        if (isPlayerOwner(player) && getModelSize() <= 1.0F) {
            if (!worldObj.isRemote) {
                // 1.12.2 used the missing key "entity.morecreeps.camel.small!".
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.camel.small"));
            }
            return false;
        }
        if (isPlayerOwner(player) && player.riddenByEntity != null) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.camel.unmount"));
            }
            return false;
        }
        return super.canPlayerRide(player);
    }

    public int getTamedCookies() {
        return tamedCookies;
    }

    protected void setTamedCookies(int cookies) {
        if (tamedCookies != cookies) {
            tamedCookies = cookies;
            markSyncDirty();
        }
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("TamedCookies", tamedCookies);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        tamedCookies = tag.getInteger("TamedCookies");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsCamel");
        props.setInteger("TamedCookies", getTamedCookies());
        props.setInteger("SpitTimer", spitTimer);
        compound.setTag("MoreCreepsCamel", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsCamel");
        if (props.hasKey("TamedCookies")) {
            setTamedCookies(props.getInteger("TamedCookies"));
        }
        if (props.hasKey("SpitTimer")) {
            spitTimer = props.getInteger("SpitTimer");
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
