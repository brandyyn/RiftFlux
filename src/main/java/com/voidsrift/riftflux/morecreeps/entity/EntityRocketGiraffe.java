package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageOpenGuiTamableEntityName;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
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
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;


/**
 * Rideable Rocket Giraffe.
 *
 * <p>Riding fixes: the giraffe now steps up full blocks while ridden (1.7.10's collision stopped the 1.2.5 gallop hops
 * from clearing a block, so it needed a jump for every step), and its hitbox is the fixed 1.2.5 1.5 x 4 box, which
 * matches the model's height (the name tag is drawn half a block above {@code height}).</p>
 */
public class EntityRocketGiraffe extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    /** 1.2.5 {@code moveSpeed} while walking on its own. */
    private static final double LEGACY_SPEED = 0.35D;
    /** 1.2.5 rider eye height above the giraffe's feet at model size 1; the player's eyes are 1.62 above its feet. */
    private static final double RIDER_EYE_HEIGHT = 3.35D;
    private static final double PLAYER_EYE_HEIGHT = 1.62D;

    /** Server-only: cookies still needed to tame. */
    private int tamedCookies;

    private final CreepsPetHelper.MountGait gait = new CreepsPetHelper.MountGait(0.105D);

    public EntityRocketGiraffe(World world) {
        super(world);

        // 1.2.5 needed 5-12 cookies; 1.12.2 lowered it to 1-7.
        tamedCookies = PetsConfig.ROCKET_GIRAFFE_EASY_TAMING ? rand.nextInt(7) + 1 : rand.nextInt(8) + 5;

        setSize(1.5F, 4.0F);

        baseSpeed = CreepsPetHelper.legacyMoveSpeed(LEGACY_SPEED);

        baseHealth = (float) rand.nextInt(50) + 30.0F;

        baseAttackDamage = 2.0D;

        updateAttributes();
    }

    @Override
    protected String[] getTamedNames() {
        return MoreCreepsConfig.rocketGiraffeNames;
    }

    @Override
    protected void updateTexture() {
        if (isTamed()) {
            setTexture("textures/entity/rocketgiraffetamed.png");
        } else {
            setTexture("textures/entity/rocketgiraffe.png");
        }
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

        // 1.2.5 giraffes retaliated against creatures that hurt them, never against players or their own rockets.
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected String getLivingSound() {
        if (rand.nextInt(10) == 0) {
            return CreepsSounds.giraffeSound;
        }
        return null;
    }

    /** 1.2.5 pitched the call by size. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), getSoundPitch() + (1.0F - getModelSize()) * 2.0F);
        }
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.giraffeHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.giraffeDeadSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5: open-sky spawns with light above 8, never on snow. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return worldObj.getBlock(x, y - 1, z) != Blocks.snow_layer && CreepsPetHelper.canSpawnOnSurface(this, 8);
    }

    @Override
    public void onLivingUpdate() {
        ignoreFrustumCheck = true;

        super.onLivingUpdate();

        if (riddenByEntity instanceof EntityPlayer) {
            gait.updateFloat(this);
        }

        if (!worldObj.isRemote && getAttackTarget() instanceof EntityPlayer) {
            resetTarget();
        }
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (riddenByEntity != null) {
            return false;
        }
        return super.isEntityInsideOpaqueBlock();
    }

    /** 1.2.5: rockets fired from its back never turn the giraffe against the shooter. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getSourceOfDamage() instanceof EntityRocket && source.getEntity() == riddenByEntity) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    /** 1.2.5: giraffes kick creatures, never players. */
    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return false;
        }
        return super.attackEntityAsMob(entity);
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.rocket, rand.nextInt(5) + 1);
        }
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        if (!worldObj.isRemote) {
            largeSmoke();
        }
        super.onDeath(damageSource);
    }

    @Override
    public boolean isTamable() {
        return true;
    }

    @Override
    public boolean isRideable() {
        return true;
    }

    /**
     * 1.2.5 rider seat: slightly forward of the centre, lifted for bigger giraffes and bobbing with the gallop;
     * {@code yOffset} converts the rider's feet to its own posY convention.
     */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity instanceof EntityPlayer) {
            double d = Math.cos(((double) rotationYaw * Math.PI) / 180D) * 0.2D;
            double d1 = Math.sin(((double) rotationYaw * Math.PI) / 180D) * 0.2D;

            float size = getModelSize();
            double eye = RIDER_EYE_HEIGHT - (1.0F - size) * 2.0F;
            if (size > 1.0F) {
                eye *= 1.1D;
            }

            riddenByEntity.setPosition(posX + d, posY + eye - PLAYER_EYE_HEIGHT - gait.floatCycle + riddenByEntity.yOffset, posZ + d1);
            return;
        }

        super.updateRiderPosition();
    }

    /**
     * 1.7.10 mount steering in the vanilla horse style: the server moves the giraffe from the rider's input (sent by
     * the client's C0CPacketInput) and the client follows position updates. 1.2.5 gallop: hop 0.161, jump 0.39,
     * leap x5.95.
     */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        CreepsPetHelper.updateMountStepHeight(this);

        if (isBeingRidden() && canBeSteered()) {
            EntityLivingBase rider = (EntityLivingBase) riddenByEntity;
            CreepsPetHelper.faceRider(this, rider);

            if (!worldObj.isRemote) {
                if (PetsConfig.ROCKET_GIRAFFE_SPRINT_GALLOP) {
                    CreepsPetHelper.driveSprintGallopMount(this, rider, gait, 0.16100040078163147D, 5.95D,
                            PetsConfig.ROCKET_GIRAFFE_JUMP_HEIGHT, PetsConfig.ROCKET_GIRAFFE_GALLOP_JUMP_HEIGHT,
                            PetsConfig.ROCKET_GIRAFFE_RIDE_SPEED, 1.0F);
                } else {
                    CreepsPetHelper.driveMount(this, rider, gait, 0.16100040078163147D, 0.38999998569488525D, 5.95D, 1.0F);
                }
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
            if (isPlayerOwner(player)) {
                if (isBeingRidden()) {
                    ItemStack itemStack = player.inventory.getCurrentItem();

                    if (itemStack != null && itemStack.getItem() == CreepsItems.rocket && riddenByEntity == player) {
                        itemStack.stackSize--;

                        if (!worldObj.isRemote) {
                            playSound(CreepsSounds.rocketFireSound, 1.0F, getSoundPitch());
                            worldObj.spawnEntityInWorld(new EntityRocket(worldObj, player, 0.0F));
                        }

                        return true;
                    }
                } else if (player.isSneaking()) {
                    if (!worldObj.isRemote && player instanceof EntityPlayerMP) {
                        CreepsNetwork.CHANNEL.sendTo(new MessageOpenGuiTamableEntityName(getEntityId()), (EntityPlayerMP) player);
                    }
                    return true;
                }
            }
        } else if (!isBeingRidden()) {
            ItemStack itemStack = player.inventory.getCurrentItem();

            if (itemStack != null) {
                if (itemStack.getItem() == Items.cookie) {
                    itemStack.stackSize--;

                    if (worldObj.isRemote) {
                        return true;
                    }

                    // 1.2.5 chewing: dirt crumbs at head height.
                    CreepsPetHelper.spawnChewDirt(this, 4.5D * getModelSize());

                    playSound(CreepsSounds.giraffeChewSound, getSoundVolume(), getSoundPitch());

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
                            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.rocket_giraffe.cookie", tamedCookies));
                        }
                    }

                    if (tamedNow) {
                        largeSmoke();
                        tame(player);
                        MoreCreepsAchievements.grant(player, MoreCreepsAchievements.rocketGiraffe);
                    }

                    return true;
                }
            } else {
                if (!worldObj.isRemote) {
                    if (PetsConfig.CHANCE_TAMING) {
                        CreepsPetHelper.sendLikesHint(player, this, Items.cookie);
                    } else {
                        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.rocket_giraffe.cookie", tamedCookies));
                    }
                }
                return true;
            }
        }

        return super.interact(player);
    }

    @Override
    public boolean canPlayerRide(EntityPlayer player) {
        // 1.2.5 let a giraffe shrunk down to half size still carry its rider.
        if (isPlayerOwner(player) && getModelSize() < 0.5F) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.rocket_giraffe.small"));
            }
            return false;
        }
        if (isPlayerOwner(player) && player.riddenByEntity != null) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.rocket_giraffe.unmount"));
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

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsRocketGiraffe");
        props.setInteger("TamedCookies", getTamedCookies());
        compound.setTag("MoreCreepsRocketGiraffe", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsRocketGiraffe");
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

        motionX = (d0 / f) * 0.4D * 0.10000000192092896D + motionX * 0.18000000098023225D;
        motionZ = (d1 / f) * 0.4D * 0.14000000192092896D + motionZ * 0.18000000098023225D;
        fallDistance = -25.0F;
    }

    @Override
    protected String getTamedSound() {
        return CreepsSounds.giraffeTamedSound;
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.15F;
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

    /** Server side: the 1.2.5 death and taming puff, 80 large smoke particles over the giraffe's height. */
    private void largeSmoke() {
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a("largesmoke", posX, boundingBox.minY + height * 0.5D + 3.5D, posZ,
                    80, width, height * 0.5D + 3.5D, width, 0.06D);
        }
    }
}
