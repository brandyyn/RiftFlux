package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIFollowOwner;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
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
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityHunchback extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    /** Server-only: remaining cake-happiness before the hunchback turns on its owner again. */
    private int cakeTimer;

    /** Cake-tamed Hunchbacks are pets even though they are not tamable through the shared interest system. */
    @Override
    public boolean advertisesOwner() {
        return true;
    }

    public EntityHunchback(World world) {
        super(world);

        // 1.2.5 moveSpeed 0.51.
        baseSpeed = CreepsPetHelper.legacyMoveSpeed(0.51D);

        baseHealth = (float) rand.nextInt(30) + 10.0F;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));

        if (isTamed()) {
            tasks.addTask(4, new EntityCreepAIFollowOwner(this, 1.0D, 6.0F, 2.0F));
        } else {
            tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        }

        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void updateTexture() {
        if (isTamed()) {
            setTexture("textures/entity/hunchbackcake.png");
        } else {
            setTexture("textures/entity/hunchback.png");
        }
    }

    public int getCakeTimer() {
        return cakeTimer;
    }

    private void setCakeTimer(int value) {
        cakeTimer = value;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (isEntityAlive() && itemStack != null) {
            if (isTamed()) {
                if (itemStack.getItem() == Items.bone) {
                    EffectHelper.smoke(worldObj, this, rand, false);
                    EffectHelper.smoke(worldObj, this, rand, false);

                    playSound(CreepsSounds.guineaPigArmorSound, getSoundVolume(), getSoundPitch());

                    playSound(CreepsSounds.hunchArmySound, 2.0F, getSoundPitch());

                    if (!worldObj.isRemote) {
                        for (int i = 0; i < 5; i++) {
                            EntityHunchbackSkeleton skeleton = new EntityHunchbackSkeleton(worldObj);

                            skeleton.setLocationAndAngles(posX + 3.0D, posY, posZ + (double) i, rotationYaw, 0.0F);

                            skeleton.setModelSize(getModelSize());

                            skeleton.determineBaseTexture();

                            skeleton.setInitialHealth();

                            skeleton.tame(player);

                            worldObj.spawnEntityInWorld(skeleton);
                        }
                    }

                    consumeHeldItem(player, itemStack);

                    return true;
                }
            }

            // 1.2.5: every cake keeps the Hunchback loyal for longer, tamed or not (1.12.2 refused cake once tamed).
            // 1.12.2 also accepted item id 92, the cake block, which has no item form.
            if (itemStack.getItem() == Items.cake && (!isTamed() || isPlayerOwner(player))) {
                EffectHelper.smoke(worldObj, this, rand, false);

                if (!worldObj.isRemote) {
                    if (!isTamed()) {
                        tame(player);
                        initEntityAI();
                    } else {
                        playSound(CreepsSounds.hunchThankYouSound, 2.0F, getSoundPitch());
                    }
                    addHealth(2.0F);
                    MoreCreepsAchievements.grant(player, MoreCreepsAchievements.hunchback);
                }

                if (getCakeTimer() < 4000) {
                    setCakeTimer(getCakeTimer() + rand.nextInt(500) + 250);
                }

                consumeHeldItem(player, itemStack);

                return true;
            }
        }

        return super.interact(player);
    }

    private static void consumeHeldItem(EntityPlayer player, ItemStack itemStack) {
        if (--itemStack.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity entity = source.getEntity();

        if (entity != null) {
            double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F);

            double d1 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F);

            if (entity instanceof EntityPlayer && isTamed()) {
                motionY = rand.nextFloat() * 0.9F;

                motionZ = d1 * 0.40000000596046448D;

                motionX = d * 0.5D;

                playSound(CreepsSounds.hunchThankYouSound, 2.0F, getSoundPitch());

                return super.attackEntityFrom(source, amount / 6);
            } else if (amount > 0 && entity instanceof EntityLivingBase) {
                motionY = (rand.nextFloat() - rand.nextFloat()) * 0.3F;

                motionZ = d1 * 0.40000000596046448D;

                motionX = d * 0.5D;

                playSound(CreepsSounds.hunchHurtSound, 2.0F, getSoundPitch());

                setAttackTarget((EntityLivingBase) entity);
            }
        }

        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (getAttackTarget() instanceof EntityHunchbackSkeleton) {
            setAttackTarget(null);
        }

        if (!worldObj.isRemote && isTamed() && getCakeTimer() > 0 && rand.nextInt(10) == 0) {
            setCakeTimer(getCakeTimer() - 1);

            if (getCakeTimer() == 0) {
                // 1.12.2 only cleared the owner, leaving the follow-owner AI and the tamed texture and health behind.
                setUntamed();

                setCakeTimer(rand.nextInt(700) + 300);
            }
        }
    }

    @Override
    protected void dropItemsOnDeath() {
        if (!isTamed()) {
            // 1.2.5 cupcakes (1.12.2 had no cupcake item and dropped porkchops).
            if (rand.nextInt(5) == 0) {
                dropItem(CreepsItems.cupcake, rand.nextInt(8) + 1);
            } else {
                dropItem(Item.getItemFromBlock(Blocks.sand), rand.nextInt(3) + 1);
            }
        }
    }

    @Override
    protected String getLivingSound() {
        if (isTamed()) {
            return CreepsSounds.hunchQuietSound;
        } else if (rand.nextInt(3) == 0) {
            return CreepsSounds.hunchCakeSound;
        }

        return CreepsSounds.hunchQuietSound;
    }

    /** 1.2.5 pitched the voice by size. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), getSoundPitch() + (1.0F - getModelSize()) * 2.0F);
        }
    }

    /** 1.2.5: open-sky spawns on non-player-made ground with light above 10. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 10);
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.hunchHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.hunchDeathSound;
    }

    @Override
    protected String getTamedSound() {
        return CreepsSounds.hunchThankYouSound;
    }

    @Override
    protected float getBaseHealth() {
        float health = super.getBaseHealth();

        if (isTamed()) {
            health += 2.0F;
        }

        return health;
    }

    /**
     * 1.12.2 left this as a TODO. Untames through the base {@link #untame()} (owner, name, interest), then
     * returns to the untamed wander state so the follow-owner task is dropped, and refreshes the texture and
     * the tamed health bonus.
     */
    private void setUntamed() {
        untame();

        setWanderState(0);

        updateAttributes();

        resetTarget();

        initEntityAI();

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
        if (isTamed()) {
            setUntamed();
        }
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
