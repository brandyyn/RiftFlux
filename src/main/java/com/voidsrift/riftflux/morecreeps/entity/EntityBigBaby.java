package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIAttackMelee;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Giant baby (1.2.5 behaviour): hops after its target, reaches further the bigger it is, shows the "bop" face when
 * hurt and drops Super Baby Food. Shrink it below size 1 and catch it in a baby jar to raise a Schlump. The skin
 * cycle runs on the server; the resulting texture string is synced by {@link EntityCreepBase#setTexture(String)}.
 */
public class EntityBigBaby extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    private static final String[] SKIN_TEXTURES = {
            "textures/entity/bigbaby0.png",
            "textures/entity/bigbaby1.png",
            "textures/entity/bigbaby2.png",
            "textures/entity/bigbaby3.png",
            "textures/entity/bigbaby4.png"
    };
    private static final String BOP_TEXTURE = "textures/entity/bigbabybop.png";

    /** 1.2.5 hitbox: the default 0.6 x 1.8 scaled by 3.25 x 3.55. */
    private static final float BASE_WIDTH = 0.6F * 3.25F;
    private static final float BASE_HEIGHT = 1.8F * 3.55F;
    private static final float START_SIZE = 6.5F;

    private int skin;
    private int skinTimer;
    private boolean skinDirection = true;

    public EntityBigBaby(World worldIn) {
        super(worldIn);

        creatureType = EnumCreatureType.monster;
        setSize(BASE_WIDTH, BASE_HEIGHT);
        setModelSize(START_SIZE);
        baseHealth = (float) rand.nextInt(40) + 40.0F;
        baseSpeed = 0.25D;
        baseAttackDamage = 1.0D;

        updateAttributes();
    }

    @Override
    protected void updateModelSize() {
        widthActual = BASE_WIDTH;
        heightActual = BASE_HEIGHT;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        // 1.2.5 reach: size * 0.7 + 1 blocks.
        tasks.addTask(3, new EntityCreepAIAttackMelee(this, 1.0D, 4.0D, true) {
            @Override
            protected double getAttackReachSqr(EntityLivingBase target) {
                double reach = getModelSize() * 0.7D + 1.0D;
                return reach * reach;
            }
        });
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void updateTexture() {
        // Called from the base constructor before this class's fields are initialised, when skin is still 0.
        setTexture(SKIN_TEXTURES[skin]);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5 spawn rules: open ground under the sky that is not a built floor, at most 3 babies around. */
    @Override
    public boolean getCanSpawnHere() {
        return !CreepsSpawnRules.isBuiltGround(CreepsSpawnRules.groundBlock(this))
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.seesSky(this)
                && CreepsSpawnRules.belowCap(this, EntityBigBaby.class, 3);
    }

    /** 1.2.5 drops: Super Baby Food (1 in 4) and a raw porkchop (1 in 10). */
    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(4) == 0) {
            dropItem(CreepsItems.babyFood, rand.nextInt(2) + 1);
        }

        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, 1);
        }
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.bigBabySound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.bigBabyHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.bigBabyHurtSound;
    }

    /** 1.2.5: the smaller the baby, the higher its voice. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (START_SIZE - getModelSize()) * 2.0F);
        }
    }

    @Override
    public float getEyeHeight() {
        return height * 0.15F;
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote && onGround) {
            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive() && getEntitySenses().canSee(target)) {
                hopToward(target);
            }
        }

        super.onLivingUpdate();

        if (worldObj.isRemote) {
            return;
        }

        skinTimer++;

        if (skinTimer > 60) {
            skinTimer = 0;

            int iSkin = skin + (skinDirection ? 1 : -1);

            if (getAttackTarget() != null) {
                iSkin = 0;
            }

            if (iSkin < 0 || iSkin > 4) {
                iSkin = 0;
            }

            if (iSkin == 0 || iSkin == 4) {
                skinDirection = !skinDirection;
            }

            skin = iSkin;
            updateTexture();
        }
    }

    /** 1.2.5 attackEntity: small hops toward the target, with an extra leap now and then at 3 to 5 blocks. */
    private void hopToward(Entity entity) {
        double d2 = entity.posX - posX;
        double d1 = entity.posZ - posZ;
        float f2 = MathHelper.sqrt_double(d2 * d2 + d1 * d1);
        if (f2 < 1.0E-4F) {
            return;
        }

        motionX = d2 / (double) f2 * 0.2D * (0.850000011920929D + motionX * 0.2D);
        motionZ = d1 / (double) f2 * 0.2D * (0.8D + motionZ * 0.2D);
        motionY = 0.14400000596246448D;
        fallDistance = -25.0F;

        float dist = getDistanceToEntity(entity);
        if (dist < 5.0F && dist > 3.0F && rand.nextInt(5) == 0) {
            double xHeading = -MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F);
            double zHeading = MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F);
            motionX += xHeading * 0.25D;
            motionZ += zHeading * 0.25D;
            motionY += 0.15D;
        }
    }

    /** 1.2.5 showed the "bop" face for a moment after every hit. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);

        if (hurt && !worldObj.isRemote) {
            setTexture(BOP_TEXTURE);
            skinTimer = 45;
        }

        return hurt;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (itemStack != null && itemStack.getItem() == CreepsItems.babyJarEmpty) {
            if (getModelSize() < 1.0F) {
                if (!worldObj.isRemote) {
                    setDead();
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(CreepsItems.babyJarFull));
                    playSound(CreepsSounds.babyTakeHomeSound, 1.0F, 1.0F);
                    player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.bigbaby.schlump"));
                }
            } else if (!worldObj.isRemote) {
                playSound(CreepsSounds.babyShrinkSound, 1.0F, 1.0F);
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.bigbaby.large"));
            }

            return true;
        }

        return super.interact(player);
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (getHammerSwing() == 0.0F) {
            setHammerSwing(-1.1F);
        }

        return super.attackEntityAsMob(entity);
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.25F;
    }

    @Override
    public float maxGrowth() {
        return 8.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
