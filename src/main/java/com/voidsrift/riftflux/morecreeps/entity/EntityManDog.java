package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;



/**
 * Frisbee-fetching man-dog. The fetch game only moves the dog, so it runs on the server; none of its state is
 * read on the client (the tamed texture reaches the client through the base texture sync).
 */
public class EntityManDog extends EntityCreepBaseOwnable {
    private boolean superDog;
    private int tamedFood;
    private boolean chase;
    private boolean fetch;
    /** 1.2.5 waited 20 ticks after a chase before looking for the next frisbee; kept as a deadline. */
    private static final int CHASE_COOLDOWN_TICKS = 20;
    private long chaseCooldownUntil;
    private int frisbeeEnt;
    private int attempts;
    private boolean frisbeeHold;

    private double dist = 0.0D;

    private double prevDist = 0.0D;

    public EntityManDog(World world) {
        super(world);

        tamedFood = rand.nextInt(3) + 1;

        // 1.2.5: 25-44 health, moveSpeed 0.666.
        baseHealth = (float) rand.nextInt(20) + 25.0F;

        baseSpeed = CreepsPetHelper.legacyMoveSpeed(0.666D);

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void updateTexture() {
        if (isTamed()) {
            setTexture("textures/entity/mandogtamed.png");
        } else {
            setTexture("textures/entity/mandog.png");
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (itemStack == null) {
            if (!isTamed() && PetsConfig.CHANCE_TAMING) {
                if (!worldObj.isRemote) {
                    CreepsPetHelper.sendLikesHint(player, this, Items.cooked_porkchop);
                }
                return true;
            }
            if (isTamed()) {
                setChase(false);

                setFetch(false);

                setFrisbeeEntity(null);

                // Called off while carrying it: put the frisbee down rather than lose it.
                if (getFrisbeeHold() && !worldObj.isRemote) {
                    dropItem(CreepsItems.frisbee, 1);
                    setFrisbeeHold(false);
                }
            }
        } else if (itemStack.getItem() == Items.bone) {
            // 1.2.5: a bone heals the Man Dog fully.
            if (!worldObj.isRemote) {
                setHealth(getMaxHealth());
                playSound(CreepsSounds.hotdogEatSound, getSoundVolume(), getSoundPitch());
            }
            if (--itemStack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            return true;
        } else if (itemStack.getItem() == Items.cooked_porkchop && !isTamed()) {
            if (--itemStack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }

            if (worldObj.isRemote) {
                return true;
            }

            boolean tamedNow;
            if (PetsConfig.CHANCE_TAMING) {
                tamedNow = CreepsPetHelper.rollTaming(this);
                CreepsPetHelper.showTamingResult(this, tamedNow);
            } else {
                setTamedFood(getTamedFood() - 1);
                tamedNow = getTamedFood() < 1;
                EffectHelper.smoke(worldObj, this, rand, false);
            }
            if (tamedNow) {
                tame(player);
            }

            return true;
        }

        return super.interact(player);
    }

    @Override
    protected String getTamedSound() {
        return CreepsSounds.manDogTamedSound;
    }

    @Override
    protected String getLivingSound() {
        if (getSuperDog()) {
            return CreepsSounds.superDogNameSound;
        }

        return CreepsSounds.manDogSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.manDogHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.manDogDeathSound;
    }

    public boolean getSuperDog() {
        return superDog;
    }

    protected void setSuperDog(boolean value) {
        superDog = value;
    }

    public int getTamedFood() {
        return tamedFood;
    }

    protected void setTamedFood(int value) {
        tamedFood = value;
    }

    public boolean getChase() {
        return chase;
    }

    protected void setChase(boolean value) {
        chase = value;
    }

    public boolean getFetch() {
        return fetch;
    }

    protected void setFetch(boolean value) {
        fetch = value;
    }

    /**
     * Called by {@link com.voidsrift.riftflux.pets.EntityAIFetchFrisbee#onThrown} when a frisbee is thrown nearby. 1.2.5 scanned 25 blocks around every
     * tamed Man Dog each tick for frisbees; the throw is the only moment one appears, so it starts the chase instead.
     */
    public void startChase(EntityFrisbee frisbee) {
        if (!isTamed() || getChase() || getFetch() || worldObj.getTotalWorldTime() < chaseCooldownUntil) {
            return;
        }
        faceEntity(frisbee, 360.0F, 0.0F);
        setFrisbeeEntity(frisbee);
        setChase(true);
        setAttempts(0);
    }

    public Entity getFrisbeeEntity() {
        if (frisbeeEnt == 0) {
            return null;
        }

        return worldObj.getEntityByID(frisbeeEnt);
    }

    protected void setFrisbeeEntity(Entity entity) {
        frisbeeEnt = entity == null ? 0 : entity.getEntityId();
    }

    public int getAttempts() {
        return attempts;
    }

    protected void setAttempts(int value) {
        attempts = value;
    }

    public boolean getFrisbeeHold() {
        return frisbeeHold;
    }

    /** The carried frisbee is also the held item, which vanilla syncs to clients for the mouth render. */
    protected void setFrisbeeHold(boolean value) {
        frisbeeHold = value;
        if (!worldObj.isRemote) {
            setCurrentItemOrArmor(0, value ? new ItemStack(CreepsItems.frisbee) : null);
            // A Man Dog killed while carrying it always drops it.
            setEquipmentDropChance(0, 2.0F);
        }
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a("largesmoke", posX, boundingBox.minY + height * 0.5D + 3.5D, posZ,
                    80, width, height * 0.5D + 3.5D, width, 0.06D);
        }
        dropItem(Items.bone, 1);
    }

    /** 1.2.5: a tamed Man Dog never fights players. */
    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (isTamed() && entity instanceof EntityPlayer) {
            resetTarget();
            return false;
        }
        return super.attackEntityAsMob(entity);
    }

    /** 1.2.5: open-sky spawns on non-player-made ground other than sand, with light above 10. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return worldObj.getBlock(x, y - 1, z) != Blocks.sand && CreepsPetHelper.canSpawnOnSurface(this, 10);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote || !isTamed()) {
            return;
        }

        Entity frisbeeEntity = getFrisbeeEntity();

        if (getChase()) {
            if (frisbeeEntity == null || frisbeeEntity.isDead) {
                setChase(false);

                chaseCooldownUntil = worldObj.getTotalWorldTime() + CHASE_COOLDOWN_TICKS;
            } else {
                if (Math.abs(posY - frisbeeEntity.posY) < 2.0D) {
                    faceEntity(frisbeeEntity, 360.0F, 0.0F);
                }

                fallDistance = -25.0F;

                prevDist = dist;

                dist = frisbeeEntity.posX - posX;

                if (dist == prevDist) {
                    if (rand.nextInt(2) == 0) {
                        motionX += 0.75D;

                        motionZ += 0.75D;
                    } else {
                        motionX -= 0.75D;

                        motionZ -= 0.75D;
                    }
                }

                if (Math.abs(frisbeeEntity.posX - posX) < 1.0D && Math.abs(frisbeeEntity.posY - posY) < 1.0D && Math.abs(frisbeeEntity.posZ - posZ) < 1.0D) {
                    playSound("liquid.lavapop", 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);

                    frisbeeEntity.setDead();

                    setChase(false);

                    setFetch(true);

                    setFrisbeeHold(true);

                    EntityPlayer player = getOwnerPlayer();

                    if (player != null) {
                        setFrisbeeEntity(player);

                        faceEntity(player, 360.0F, 0.0F);
                    }
                }

                double d = frisbeeEntity.posX - posX;

                double d2 = frisbeeEntity.posZ - posZ;

                float f = MathHelper.sqrt_double(d * d + d2 * d2);

                motionX = (d / (double) f) * 0.40000000000000002D * 0.50000000192092897D + motionX * 0.18000000098023225D;

                motionZ = (d2 / (double) f) * 0.40000000000000002D * 0.40000000192092894D + motionZ * 0.18000000098023225D;

                if (onGround) {
                    double d4 = (frisbeeEntity.posY - posY) * 0.18000000098023225D;

                    if (d4 > 0.5D) {
                        d4 = 0.5D;
                    }

                    motionY = d4;
                }

                if (Math.abs(frisbeeEntity.posX - posX) < 5.0D && Math.abs(frisbeeEntity.posZ - posZ) < 5.0D && frisbeeEntity.motionX == 0.0D) {
                    setAttempts(getAttempts() + 1);

                    if (getAttempts() > 100) {
                        setChase(false);

                        chaseCooldownUntil = worldObj.getTotalWorldTime() + CHASE_COOLDOWN_TICKS;

                        setFrisbeeEntity(null);

                        setFetch(true);

                        setFrisbeeHold(false);

                        EntityPlayer player = getOwnerPlayer();

                        if (player != null) {
                            setFrisbeeEntity(player);

                            faceEntity(player, 360.0F, 0.0F);
                        }
                    }
                }
            }
        }

        if (getFetch()) {
            frisbeeEntity = getFrisbeeEntity();

            if (frisbeeEntity != null) {
                if (Math.abs(frisbeeEntity.posX - posX) < 2.0D && Math.abs(frisbeeEntity.posY - posY) < 2.0D && Math.abs(frisbeeEntity.posZ - posZ) < 2.0D) {
                    playSound("liquid.lavapop", 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.07F + 1.0F) * 2.0F);

                    if (getFrisbeeHold()) {
                        dropItem(CreepsItems.frisbee, 1);
                        setFrisbeeHold(false);
                    }

                    setChase(false);

                    setFetch(false);
                }

                fallDistance = -25.0F;

                double d1 = frisbeeEntity.posX - posX;

                double d3 = frisbeeEntity.posZ - posZ;

                float f1 = MathHelper.sqrt_double(d1 * d1 + d3 * d3);

                motionX = (d1 / (double) f1) * 0.40000000000000002D * 0.50000000192092897D + motionX * 0.18000000098023225D;

                motionZ = (d3 / (double) f1) * 0.40000000000000002D * 0.40000000192092894D + motionZ * 0.18000000098023225D;

                if (onGround) {
                    double d5 = (frisbeeEntity.posY - posY) * 0.18000000098023225D;

                    if (d5 > 0.5D) {
                        d5 = 0.5D;
                    }

                    motionY = d5;
                }
            }
        }
    }

    @Override
    public boolean isTamable() {
        return true;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsManDog");

        props.setInteger("Attempts", getAttempts());

        props.setBoolean("FrisbeeHold", getFrisbeeHold());

        props.setBoolean("Chase", getChase());

        props.setBoolean("Fetch", getFetch());

        props.setInteger("TamedFood", getTamedFood());

        compound.setTag("MoreCreepsManDog", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsManDog");

        if (props.hasKey("Attempts")) {
            setAttempts(props.getInteger("Attempts"));
        }

        if (props.hasKey("FrisbeeHold")) {
            setFrisbeeHold(props.getBoolean("FrisbeeHold"));
        }

        if (props.hasKey("Chase")) {
            setChase(props.getBoolean("Chase"));
        }

        if (props.hasKey("Fetch")) {
            setFetch(props.getBoolean("Fetch"));
        }

        if (props.hasKey("TamedFood")) {
            setTamedFood(props.getInteger("TamedFood"));
        }
    }
}
