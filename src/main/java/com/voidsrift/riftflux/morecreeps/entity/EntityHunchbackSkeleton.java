package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityHunchbackSkeleton extends EntityCreepBaseOwnable implements IRangedAttackMob, IEntityCanChangeSize {
    private static final String[] TEXTURES = {
            "textures/entity/hunchbackskeleton1.png",
            "textures/entity/hunchbackskeleton2.png",
            "textures/entity/hunchbackskeleton3.png",
            "textures/entity/hunchbackskeleton4.png",
            "textures/entity/hunchbackskeleton5.png"
    };

    /**
     * Server-only: ticks of life left. The client only sees its effect through the synced texture. Initialised
     * before the first {@link #updateTexture()} of this class's constructor.
     */
    private int timeLeft;

    /**
     * 1.2.5 targets: only creatures that are fighting a player, never players, pets, Hunchbacks or other skeletons
     * (1.12.2 shot any living thing, villagers, animals and other players included).
     */
    private static final IEntitySelector PLAYER_ENEMY_SELECTOR = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            if (!(entity instanceof EntityCreature) || !isAllowedTarget(entity)) {
                return false;
            }
            EntityCreature creature = (EntityCreature) entity;
            return creature.getAttackTarget() instanceof EntityPlayer || creature.getAITarget() instanceof EntityPlayer
                    || creature.getEntityToAttack() instanceof EntityPlayer;
        }
    };

    /** 1.12.2 {@code SWINGING_ARMS}; read by the model. Nothing sets it in 1.12.2 either. */
    private boolean swingingArms;

    public EntityHunchbackSkeleton(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        setSize(0.6F, 1.99F);

        // 1.2.5 lifetime.
        timeLeft = rand.nextInt(600) + 300;

        baseHealth = (float) rand.nextInt(10) + 10.0F;

        baseSpeed = 0.25F;

        setCurrentItemOrArmor(0, new ItemStack(Items.bow));

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("SwingingArms", swingingArms);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        swingingArms = tag.getBoolean("SwingingArms");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIArrowAttack(this, 1.0D, 25, 75, 15.0F));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityCreature.class, 0, true, false, PLAYER_ENEMY_SELECTOR));
    }

    /** Players, pets, Hunchbacks and Hunchback Skeletons are never shot. */
    private static boolean isAllowedTarget(Entity entity) {
        if (entity instanceof EntityPlayer || entity instanceof EntityHunchback || entity instanceof EntityHunchbackSkeleton) {
            return false;
        }
        if (entity instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) entity).isTamed()) {
            return false;
        }
        return !(entity instanceof IEntityOwnable && ((IEntityOwnable) entity).getOwner() != null);
    }

    @Override
    protected void updateTexture() {
        int iTimeLeft = getTimeLeft();

        int textureNum = 1;

        if (iTimeLeft < 500 && iTimeLeft > 300) {
            textureNum = 2;
        } else if (iTimeLeft < 300 && iTimeLeft > 200) {
            textureNum = 3;
        } else if (iTimeLeft < 200 && iTimeLeft > 100) {
            textureNum = 4;
        } else if (iTimeLeft < 100 && iTimeLeft > 1) {
            textureNum = 5;
        }

        setTexture(TEXTURES[textureNum - 1]);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            return;
        }

        EntityLivingBase target = getAttackTarget();

        if (target != null && !isAllowedTarget(target)) {
            setAttackTarget(null);
        }

        if (rand.nextInt(2) == 0) {
            setTimeLeft(getTimeLeft() - 1);
        }

        updateTexture();

        if (getTimeLeft() < 1) {
            EffectHelper.smoke(worldObj, this, rand, false);
            setDead();
        }
    }

    public int getTimeLeft() {
        return timeLeft;
    }

    private void setTimeLeft(int value) {
        timeLeft = value;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            if (rand.nextInt(2) == 0) {
                dropItem(Items.arrow, rand.nextInt(3));
            }

            if (rand.nextInt(2) == 0) {
                dropItem(Items.bone, rand.nextInt(2));
            }
        }
    }

    @Override
    protected String getLivingSound() {
        return "mob.skeleton.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.skeleton.hurt";
    }

    @Override
    protected String getDeathSound() {
        // 1.12.2 used the hurt sound here as well.
        return "mob.skeleton.hurt";
    }

    /** Vanilla 1.7.10 skeleton shot (the 1.12.2 tipped-arrow shot with the same aim, speed and enchantment effects). */
    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        EntityArrow arrow = new EntityArrow(worldObj, this, target, 1.6F, (float) (14 - worldObj.difficultySetting.getDifficultyId() * 4));
        ItemStack held = getHeldItem();
        int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, held);
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, held);

        arrow.setDamage((double) (distanceFactor * 2.0F) + rand.nextGaussian() * 0.25D + (double) ((float) worldObj.difficultySetting.getDifficultyId() * 0.11F));

        if (power > 0) {
            arrow.setDamage(arrow.getDamage() + (double) power * 0.5D + 0.5D);
        }

        if (punch > 0) {
            arrow.setKnockbackStrength(punch);
        }

        if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, held) > 0) {
            arrow.setFire(100);
        }

        playSound("random.bow", 1.0F, 1.0F / (getRNG().nextFloat() * 0.4F + 0.8F));
        worldObj.spawnEntityInWorld(arrow);
    }

    public boolean isSwingingArms() {
        return swingingArms;
    }

    public void setSwingingArms(boolean value) {
        if (swingingArms != value) {
            swingingArms = value;
            markSyncDirty();
        }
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
