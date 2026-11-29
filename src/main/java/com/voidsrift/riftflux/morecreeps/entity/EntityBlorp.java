package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIAttackMelee;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Blorp (1.2.5 behaviour): a tree-eating giant that grows by 0.3 and gains a level each time it has eaten its fill of
 * leaves (and logs past level 3). Hitting it as a player makes it permanently angry at players; otherwise it only
 * picks fights with other Blorps, which it hits harder the higher its level. It bounces toward whatever it chases.
 */
public class EntityBlorp extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    private static final float BASE_WIDTH = 1.0F;
    private static final float BASE_HEIGHT = 1.5F;
    /** Eating growth stops at this size in 1.2.5; grow rays go up to {@link HostilesConfig#blorpMaxSize}. */
    private static final float EATING_MAX_SIZE = 6.0F;
    private static final float EATING_GROWTH = 0.3F;

    private boolean hungry;
    private int hungryTime;
    private static final int TREE_RETRY_TICKS = 10;
    /** Server-only: the world tick of the next tree search after one that found nothing. */
    private long nextTreeSearch;
    private boolean angry;

    public EntityBlorp(World worldIn) {
        super(worldIn);

        setModelSize(1.0F);
        setSize(BASE_WIDTH, BASE_HEIGHT);

        baseAttackDamage = 2.0D;
        baseSpeed = 0.25D;

        hungryTime = rand.nextInt(20) + 20;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/blorp.png");
    }

    /** Fixed base hitbox scaled by the size (the base class would re-read the already scaled size). */
    @Override
    protected void updateModelSize() {
        widthActual = BASE_WIDTH;
        heightActual = BASE_HEIGHT;
    }

    /** 1.2.5: 25 health at level 1, then {@code 10 * level + 25}. */
    @Override
    protected float getBaseHealth() {
        return getLevel() <= 1 ? 25.0F : 35.0F;
    }

    @Override
    protected float getLevelHealthMultiplier() {
        return 10.0F;
    }

    /** 1.2.5 hit everything but Blorps for a flat 2; the level only counts against other Blorps. */
    @Override
    protected double getLevelDamageMultiplier() {
        return 0.0D;
    }

    @Override
    public void onLivingUpdate() {
        if (getModelSize() > 2.0F) {
            ignoreFrustumCheck = true;
        }

        if (!worldObj.isRemote && onGround) {
            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive() && getEntitySenses().canSee(target)) {
                bounceToward(target);
            }
        }

        super.onLivingUpdate();

        if (worldObj.isRemote) {
            return;
        }

        if (getAttackTarget() != null) {
            hungry = false;
            hungryTime = 100;
        }

        if (hungry) {
            // The 5x5x5 block scan runs every tick while leaves are in reach (1.2.5 ate one block per tick); with nothing
            // to eat it waits TREE_RETRY_TICKS before looking again.
            long now = worldObj.getTotalWorldTime();
            int[] tree = GriefingConfig.blorpEatsTrees && now >= nextTreeSearch
                    && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") ? findTree(2.0D) : null;
            if (tree == null && now >= nextTreeSearch) {
                nextTreeSearch = now + TREE_RETRY_TICKS;
            }

            if (tree != null) {
                playSound(CreepsSounds.blorpEatSound, getSoundVolume(), getSoundPitch());
                worldObj.setBlockToAir(tree[0], tree[1], tree[2]);
                hungryTime += rand.nextInt(100) + 25;

                if (hungryTime > 1000) {
                    hungry = false;

                    if (getModelSize() < EATING_MAX_SIZE) {
                        setModelSize(getModelSize() + EATING_GROWTH);
                        putSizeNBT(getModelSize());
                    }

                    setLevel(getLevel() + 1);
                    updateAttributes();
                    // 1.2.5 set the health straight to the new level's value.
                    setHealth(getMaxHealth());

                    playSound(CreepsSounds.blorpGrowSound, getSoundVolume(), getSoundPitch());
                }

                // 1.2.5 nudged itself toward the tree it was eating.
                motionX += posX < tree[0] ? 0.05D : -0.05D;
                motionZ += posZ < tree[2] ? 0.05D : -0.05D;
                faceTreeTop();
            }
        } else {
            hungryTime--;

            if (hungryTime < 1) {
                hungry = true;

                hungryTime = 1;
            }
        }
    }

    /** 1.2.5 attackEntity: on the ground a chasing Blorp keeps bouncing toward its target. */
    private void bounceToward(Entity entity) {
        playSound(CreepsSounds.blorpBounceSound, getSoundVolume(), getSoundPitch());

        double d = entity.posX - posX;
        double d2 = entity.posZ - posZ;
        float f1 = MathHelper.sqrt_double(d * d + d2 * d2);
        if (f1 < 1.0E-4F) {
            return;
        }

        motionX = (d / (double) f1) * 0.20000000000000001D * 0.80000001192092896D + motionX * 0.20000000298023224D;
        motionZ = (d2 / (double) f1) * 0.20000000000000001D * 0.80000001192092896D + motionZ * 0.20000000298023224D;
        motionY = 0.70000000596246448D + (double) getModelSize() * 0.050000004559D;

        fallDistance = -25.0F + (getModelSize() * -5.0F);
    }

    /** 1.2.5 reach: {@code 2.5 + (size - 1.5) * 0.8}, at most 3.5. */
    private double getAttackRange() {
        return Math.min(3.5D, 2.5D + (getModelSize() - 1.5D) * 0.8D);
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (!(entity instanceof EntityBlorp)) {
            return super.attackEntityAsMob(entity);
        }

        // 1.2.5: fights between Blorps add the attacker's level.
        float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue() + getLevel();
        boolean hit = entity.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        if (hit) {
            applyMeleeHitEffects(entity);
        }
        return hit;
    }

    public boolean getHungry() {
        return hungry;
    }

    public int getHungryTime() {
        return hungryTime;
    }

    public boolean getAngry() {
        return angry;
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return false;
    }

    @Override
    protected void dropItemsOnDeath() {
        dropItem(CreepsItems.blorpCola, getLevel());
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 3;
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.blorpSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.blorpHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.blorpDeathSound;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(3, new EntityCreepAIAttackMelee(this, 1.0D, 1.0D, true) {
            @Override
            protected double getAttackReachSqr(EntityLivingBase target) {
                double range = getAttackRange();
                return range * range;
            }
        });
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        // 1.2.5 findPlayerToAttack: players only once angered by one (no line of sight needed)...
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false, false, new IEntitySelector() {
            @Override
            public boolean isEntityApplicable(Entity entity) {
                return angry;
            }
        }));
        // ...otherwise now and then a visible Blorp within 6 blocks.
        targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityBlorp.class, 25, true, false, new IEntitySelector() {
            @Override
            public boolean isEntityApplicable(Entity entity) {
                return getDistanceSqToEntity(entity) < 36.0D;
            }
        }));
    }

    /** Returns the first edible block {x, y, z} within {@code d1} blocks, or null. */
    private int[] findTree(double d1) {
        AxisAlignedBB axisalignedbb = boundingBox.expand(d1, d1, d1);

        int i = MathHelper.floor_double(axisalignedbb.minX);
        int j = MathHelper.floor_double(axisalignedbb.maxX + 1.0D);
        int k = MathHelper.floor_double(axisalignedbb.minY);
        int l = MathHelper.floor_double(axisalignedbb.maxY + 1.0D);
        int i1 = MathHelper.floor_double(axisalignedbb.minZ);
        int j1 = MathHelper.floor_double(axisalignedbb.maxZ + 1.0D);

        for (int k1 = i; k1 < j; k1++) {
            for (int l1 = k; l1 < l; l1++) {
                for (int i2 = i1; i2 < j1; i2++) {
                    Block block = worldObj.getBlock(k1, l1, i2);

                    if (block == Blocks.leaves || block == Blocks.leaves2
                            || (getLevel() > 3 && (block == Blocks.log || block == Blocks.log2))) {
                        return new int[]{k1, l1, i2};
                    }
                }
            }
        }

        return null;
    }

    /** 1.2.5: prefers standing on leaves or logs, otherwise lower ground. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block below = worldObj.getBlock(x, y - 1, z);

        if (below == Blocks.leaves || below == Blocks.leaves2 || below == Blocks.log || below == Blocks.log2) {
            return 10.0F;
        }

        return -((float) y);
    }

    private void faceTreeTop() {
        rotationYaw = (float) (Math.atan2(motionX, motionZ) / Math.PI);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amt) {
        boolean flag = super.attackEntityFrom(damageSource, amt);

        if (flag) {
            // 1.2.5: a player's hit makes the Blorp angry at players for good.
            if (damageSource.getEntity() instanceof EntityPlayer) {
                angry = true;
            }

            hungry = false;

            hungryTime = 100;
        }

        return flag;
    }

    /** 1.2.5 spawn rules: lit grass or dirt under the open sky. */
    @Override
    public boolean getCanSpawnHere() {
        Block ground = CreepsSpawnRules.groundBlock(this);
        return (ground == Blocks.grass || ground == Blocks.dirt)
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.seesSky(this)
                && CreepsSpawnRules.fullLight(this) > 10;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsBlorp");
        props.setBoolean("Hungry", hungry);
        props.setInteger("HungryTime", hungryTime);
        props.setBoolean("Angry", angry);
        compound.setTag("MoreCreepsBlorp", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsBlorp");
        hungry = props.getBoolean("Hungry");
        if (props.hasKey("HungryTime")) {
            hungryTime = props.getInteger("HungryTime");
        }
        angry = props.getBoolean("Angry");

        super.readEntityFromNBT(compound);
    }

    @Override
    public float maxShrink() {
        return 0.3F;
    }

    @Override
    public float getRayAmount() {
        return 0.25F;
    }

    /** 1.2.5 BlorpMaxSize. */
    @Override
    public float maxGrowth() {
        return HostilesConfig.blorpMaxSize;
    }

    @Override
    public void onGrow(EntityGrow source) {
        putSizeNBT(getModelSize());
    }

    @Override
    public void onShrink(EntityShrink source) {
        putSizeNBT(getModelSize());
    }
}
