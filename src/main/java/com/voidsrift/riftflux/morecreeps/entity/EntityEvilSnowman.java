package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIAttackMelee;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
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
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Evil Snowman (1.2.5 behaviour): grows while standing on snow, ice or a snow layer, melts everywhere else (fast in
 * water) and dies once it has melted below size 0.05. It hits for {@code size + 1} with a reach of {@code size}, and
 * killing it grants the snowman achievements.
 *
 * <p>The snow size is the synced model size; the hitbox follows it. 1.2.5 changed the size by 0.001 or 0.002 every
 * tick on both sides; the server applies the same rate in 10-tick steps (one sync per step) while the client keeps
 * advancing every tick for smooth scaling until the next sync corrects it.</p>
 */
public class EntityEvilSnowman extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    private static final int SERVER_SIZE_INTERVAL = 10;
    private static final float GROW_STEP = 0.001F;
    private static final float MELT_STEP = 0.002F;
    private static final float WATER_MELT_STEP = 0.02F;
    private static final float HURT_MELT = 0.02F;
    /** Largest size reached by standing on snow (1.2.5); grow rays go up to {@link #maxGrowth()}. */
    private static final float NATURAL_MAX_SIZE = 6.0F;
    private static final float MELT_DEATH_SIZE = 0.05F;

    private static final float BASE_WIDTH = 0.7F;
    private static final float BASE_HEIGHT = 1.5F;

    private int appliedAttackDamage = -1;

    public EntityEvilSnowman(World worldIn) {
        super(worldIn);

        creatureType = EnumCreatureType.monster;

        setSize(BASE_WIDTH, BASE_HEIGHT);

        baseHealth = 25.0F;

        baseSpeed = 0.3D;

        isImmuneToFire = true;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/evilsnowman.png");
    }

    /**
     * The hitbox is always the fixed base size scaled by the snow size. The base class re-read the current (already
     * scaled) size here, which compounded the scale every time the size changed after loading.
     */
    @Override
    protected void updateModelSize() {
        widthActual = BASE_WIDTH;
        heightActual = BASE_HEIGHT;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.snowmanSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.snowmanHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.snowmanDeathSound;
    }

    /** 1.2.5: the voice gets higher as the snowman melts. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (1.0F - getModelSize()) * 2.0F);
        }
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Item.getItemFromBlock(Blocks.ice), rand.nextInt(3) + 1);

            dropItem(Item.getItemFromBlock(Blocks.snow), rand.nextInt(10) + 1);
        } else {
            dropItem(Item.getItemFromBlock(Blocks.snow), rand.nextInt(5) + 2);
        }
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        // 1.2.5 hit whatever was closer than the snow size.
        tasks.addTask(3, new EntityCreepAIAttackMelee(this, 1.0D, 1.0D, true) {
            @Override
            protected double getAttackReachSqr(EntityLivingBase target) {
                float size = getModelSize();
                return size * size;
            }
        });
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    /** 1.2.5 attack strength: the whole part of the snow size plus one. */
    @Override
    protected double getAttackDamage() {
        return (int) getModelSize() + 1;
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote && onGround) {
            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive() && getEntitySenses().canSee(target)) {
                bounceToward(target);
            }
        }

        super.onLivingUpdate();

        if (!onGround && !isJumping) {
            motionY -= 0.0020000000949949026D;
        }

        float grow;
        float melt;
        float waterMelt;
        if (worldObj.isRemote) {
            grow = GROW_STEP;
            melt = MELT_STEP;
            waterMelt = WATER_MELT_STEP;
        } else if (ticksExisted % SERVER_SIZE_INTERVAL == 0) {
            grow = GROW_STEP * SERVER_SIZE_INTERVAL;
            melt = MELT_STEP * SERVER_SIZE_INTERVAL;
            waterMelt = WATER_MELT_STEP * SERVER_SIZE_INTERVAL;
        } else {
            return;
        }

        float size = getModelSize();
        if (standsOnSnow()) {
            if (size < NATURAL_MAX_SIZE) {
                size = Math.min(NATURAL_MAX_SIZE, size + grow);
            }
        } else {
            size -= melt;
        }

        if (inWater) {
            size -= waterMelt;
        }

        setSnowSize(size);

        if (!worldObj.isRemote && getModelSize() < MELT_DEATH_SIZE) {
            // Melted away: 1.2.5 removed it without a death, so no drops or achievements.
            setDead();
        }
    }

    /** 1.2.5 grew on a snow layer, ice or snow block below, or a snow layer at the feet. */
    private boolean standsOnSnow() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return below == Blocks.snow_layer || below == Blocks.ice || below == Blocks.snow
                || worldObj.getBlock(x, y, z) == Blocks.snow_layer;
    }

    private void setSnowSize(float size) {
        setModelSize(Math.max(0.0F, size));
        applySnowSize();
    }

    /** Keeps the hitbox and attack strength in step with the snow size. */
    private void applySnowSize() {
        putSizeNBT(getModelSize());

        int damage = (int) getAttackDamage();
        if (damage != appliedAttackDamage) {
            appliedAttackDamage = damage;
            updateAttackStrength();
        }
    }

    /** 1.2.5 attackEntity: while chasing on the ground the snowman keeps bouncing toward its target. */
    private void bounceToward(Entity entity) {
        playSound(CreepsSounds.snowmanBounceSound, 1.0F, 2.0F - getModelSize());

        spawnServerParticles("snowballpoof", posX, posY, posZ, 8);

        double d = entity.posX - posX;

        double d1 = entity.posZ - posZ;

        float f1 = MathHelper.sqrt_double(d * d + d1 * d1);
        if (f1 < 1.0E-4F) {
            return;
        }

        motionX = (d / (double) f1) * 0.5D * 0.30000000192092896D + motionX * 0.20000000098023224D;

        motionZ = (d1 / (double) f1) * 0.5D * 0.25000000192092897D + motionZ * 0.20000000098023224D;

        motionY = 0.35000000196046449D;

        // The random side hops were based on the (single-player) player's facing; the target's facing replaces it.
        if (rand.nextInt(20) == 0) {
            double d2 = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180F);
            double d5 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180F);
            motionX -= d2 * 0.40000000596046448D;
            motionZ -= d5 * 0.40000000596046448D;
        }

        if (rand.nextInt(20) == 0) {
            double d3 = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180F);
            motionX -= d3 * 1.0D;
            motionY += 0.16599999368190765D;
        }

        if (rand.nextInt(40) == 0) {
            double d4 = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180F);
            double d7 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180F);
            motionX -= d4 * 0.30000001192092896D;
            motionZ -= d7 * 0.30000001192092896D;
            motionY += 0.76599997282028198D;
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!worldObj.isRemote && !isEntityInvulnerable() && !isRiding()) {
            Entity attacker = source.getEntity();
            if (attacker != null) {
                CreepsSpawnRules.fling(this, attacker, 2.0D, true);
            }

            // 1.2.5: every hit knocks some snow off.
            setSnowSize(getModelSize() - HURT_MELT);
        }

        return super.attackEntityFrom(source, amount);
    }

    /** 1.2.5 snowman achievements for the player who killed it. */
    @Override
    public void onDeath(DamageSource cause) {
        if (!worldObj.isRemote && !dead && cause.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) cause.getEntity();
            float size = getModelSize();
            boolean special = false;

            if (size < 0.1F && !MoreCreepsAchievements.hasAchievement(player, MoreCreepsAchievements.snowTiny)) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.snowTiny);
                special = true;
            }

            if (size > 5.0F && !MoreCreepsAchievements.hasAchievement(player, MoreCreepsAchievements.snowTall)) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.snowTall);
                special = true;
            }

            if (!special) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.snow);
            }
        }

        super.onDeath(cause);
    }

    @Override
    protected void fall(float dist) {
    }

    @Override
    public void knockBack(Entity entity, float strength, double xRatio, double zRatio) {
        float f = getModelSize();

        spawnServerParticles("snowballpoof", posX, posY + (double) f, posZ, 8 + (int) (f * 20F));

        strength *= strength;

        motionY += 0.33300000429153442D;

        xRatio *= 8.1999998092651367D;

        zRatio *= 8.3000001907348633D;

        super.knockBack(entity, strength, xRatio, zRatio);
    }

    private void spawnServerParticles(String name, double x, double y, double z, int count) {
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a(name, x, y, z, count, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** 1.2.5 shrink ray: a snowman at 0.3 or smaller is destroyed by the next shot. */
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
        return 7.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
        applySnowSize();
    }

    @Override
    public void onShrink(EntityShrink source) {
        applySnowSize();
    }
}
