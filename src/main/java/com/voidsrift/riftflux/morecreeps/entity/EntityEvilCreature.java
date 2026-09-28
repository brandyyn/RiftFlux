package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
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
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class EntityEvilCreature extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    /** Server-only: set by a hop, cleared by the ground pound on landing. */
    private boolean jumping;

    public EntityEvilCreature(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        setSize(width * 3.0F, height * 3.0F);

        setModelSize(3.0F);

        baseHealth = (float) rand.nextInt(75) + 35.0F;

        baseSpeed = 0.2D;

        baseAttackDamage = 3.0D;

        isImmuneToFire = true;

        updateAttributes();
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
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/evilcreature.png");
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.evilCreatureSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.evilCreatureHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.evilCreatureDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(5) == 0) {
            dropItem(Items.bread, rand.nextInt(3) + 1);
        } else {
            dropItem(Items.fish, rand.nextInt(3) + 1);
        }
    }

    /**
     * 1.2.5 attackEntity ran every tick while the creature saw its target: on the ground it hopped toward it, and
     * the landing after a hop threw every grounded living thing within 18 blocks into the air. The AI melee task
     * only moves and hits, so the hopping runs here on the server.
     */
    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote && onGround) {
            if (jumping) {
                groundPound();
            }

            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive() && getEntitySenses().canSee(target)) {
                hopToward(target);
            }
        }

        super.onLivingUpdate();
    }

    private void groundPound() {
        jumping = false;

        playSound(CreepsSounds.evilCreatureJumpSound, getSoundVolume(), getSoundPitch());

        @SuppressWarnings("unchecked")
        List<Entity> nearby = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(18.0D, 18.0D, 18.0D));
        for (Entity ent : nearby) {
            if (ent instanceof EntityLivingBase && !ent.isInWater() && ent.onGround) {
                double dist = getDistanceToEntity(ent);

                ent.motionY += (17.0D - dist) * 0.067057996988296509D * (double) (getModelSize() / 3.0F);
                ent.velocityChanged = true;
            }
        }
    }

    private void hopToward(Entity entity) {
        double d0 = entity.posX - posX;

        double d1 = entity.posZ - posZ;

        double f = MathHelper.sqrt_double(d0 * d0 + d1 * d1);
        if (f < 1.0E-4D) {
            return;
        }

        motionX = (d0 / f) * 0.5D * 0.40000000192092894D + motionX * 0.20000000098023224D;

        motionZ = (d1 / f) * 0.5D * 0.30000000192092896D + motionZ * 0.20000000098023224D;

        motionY = 0.35000000196046449D;

        jumping = true;
    }

    @Override
    protected float getSoundVolume() {
        return (1.0F * (getModelSize() / 3.0F));
    }

    @Override
    protected float getSoundPitch() {
        return ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (3.0F - getModelSize()) * 2.0F);
    }

    /** 1.2.5: no fall damage. */
    @Override
    protected void fall(float distance) {
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        AxisAlignedBB myBB = boundingBox;

        AxisAlignedBB theirBB = entity.boundingBox;

        if (theirBB.maxY > myBB.minY && theirBB.minY < myBB.maxY) {
            entity.motionY += 0.76999998092651367D;
        }

        return super.attackEntityAsMob(entity);
    }

    public boolean getJumping() {
        return jumping;
    }

    /** 1.12.2 {@code isImmuneToExplosions()}, now optional: 1.2.5 creatures took explosion damage. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.isExplosion() && HostilesConfig.evilCreatureExplosionImmune) {
            return false;
        }

        return super.attackEntityFrom(source, amount);
    }

    @Override
    public float maxShrink() {
        return 0.7F;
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
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
