package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIAttackMelee;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Desert Lizard (1.2.5 behaviour): every 250 to 550 ticks it spits a fireball at the nearest visible player within
 * 30 blocks, whether or not it is hunting, and while hunting it lunges at its target from 2 to 6 blocks.
 * {@link HostilesConfig#desertLizardRevivalFireball} restores the 1.12.2 variant that only fires at its target.
 */
public class EntityDesertLizard extends EntityCreepBase implements IEntityCanChangeSize {
    private static final String[] textures = {
            "textures/entity/desertlizard1",
            "textures/entity/desertlizard2",
            "textures/entity/desertlizard3",
            "textures/entity/desertlizard4",
            "textures/entity/desertlizard5"
    };

    private int fireballTime;

    public EntityDesertLizard(World worldin) {
        super(worldin);

        creatureType = EnumCreatureType.monster;
        // 1.2.5 health and attack strength.
        baseHealth = (float) rand.nextInt(25) + 15.0F;
        setSize(1.75F, 0.75F);
        baseSpeed = 0.25D;
        baseAttackDamage = 1.0D;
        experienceValue = 10;
        fireballTime = rand.nextInt(300) + 250;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(false);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIMoveTowardsRestriction(this, 0.8D));
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAILookIdle(this));
        if (HostilesConfig.desertLizardRevivalFireball) {
            tasks.addTask(6, new AILizardFireballAttack(this));
        }
        // 1.2.5 bit whatever was closer than 2.2 blocks.
        tasks.addTask(6, new EntityCreepAIAttackMelee(this, 1.0D, 1.0D, false) {
            @Override
            protected double getAttackReachSqr(EntityLivingBase target) {
                return 2.2D * 2.2D;
            }
        });

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            if (!HostilesConfig.desertLizardRevivalFireball && fireballTime-- < 1) {
                fireballTime = rand.nextInt(300) + 250;

                EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 30.0D);
                if (player != null && canEntityBeSeen(player)) {
                    double distSq = player.getDistanceSqToEntity(this);
                    if (distSq < 64.0D * 64.0D && distSq > 10.0D) {
                        shootFireball(this, player, 4.0D);
                    }
                }
            }

            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive() && getEntitySenses().canSee(target)) {
                huntTarget(target);
            }
        }

        super.onLivingUpdate();
    }

    /** 1.2.5 attackEntity: loses interest in the dark now and then, and lunges from 2 to 6 blocks. */
    private void huntTarget(Entity entity) {
        if (getBrightness(1.0F) < 0.5F && rand.nextInt(100) == 0) {
            setAttackTarget(null);
            return;
        }

        float dist = getDistanceToEntity(entity);
        if (dist > 2.0F && dist < 6.0F && rand.nextInt(10) == 0 && onGround) {
            double d = entity.posX - posX;
            double d1 = entity.posZ - posZ;
            float f2 = MathHelper.sqrt_double(d * d + d1 * d1);
            motionX = d / (double) f2 * 0.5D * 0.8000000019209289D + motionX * 0.20000000098023224D;
            motionZ = d1 / (double) f2 * 0.5D * 0.7000000019209289D + motionZ * 0.20000000098023224D;
            motionY = 0.4000000019604645D;
        }
    }

    /** Fires at {@code player} from {@code offset} blocks along the lizard's look direction. */
    static void shootFireball(EntityDesertLizard lizard, EntityPlayer player, double offset) {
        double d2 = player.posX - lizard.posX;
        double d3 = (player.boundingBox.minY + (double) (player.height / 2.0F)) - (lizard.posY + (double) (lizard.height / 2.0F));
        double d4 = (player.posZ - lizard.posZ) + 0.5D;
        lizard.renderYawOffset = lizard.rotationYaw = (-(float) Math.atan2(d2, d4) * 180F) / (float) Math.PI;

        EntityDesertLizardFireball fireball = new EntityDesertLizardFireball(lizard.worldObj, lizard, d2, d3, d4);
        Vec3 look = lizard.getLook(1.0F);
        fireball.setPosition(lizard.posX + look.xCoord * offset,
                lizard.posY + (double) (lizard.height / 2.0F) + 0.5D,
                lizard.posZ + look.zCoord * offset);
        lizard.playSound(CreepsSounds.desertLizardFireball, lizard.getSoundVolume(),
                (lizard.rand.nextFloat() - lizard.rand.nextFloat()) * 0.2F + 1.0F);
        lizard.worldObj.spawnEntityInWorld(fireball);
    }

    @Override
    public float getEyeHeight() {
        return 0.1F;
    }

    /** 1.2.5 drops: cooked porkchops (1 in 5) or sand. */
    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(5) == 0) {
            dropItem(Items.cooked_porkchop, rand.nextInt(3) + 1);
        } else {
            dropItem(Item.getItemFromBlock(Blocks.sand), rand.nextInt(3) + 1);
        }
    }

    /** 1.2.5 spawn rules: bright sand or gravel under the open sky. */
    @Override
    public boolean getCanSpawnHere() {
        Block ground = CreepsSpawnRules.groundBlock(this);
        return (ground == Blocks.sand || ground == Blocks.gravel)
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.seesSky(this)
                && CreepsSpawnRules.fullLight(this) > 10;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 3;
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.desertLizardHurt;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.desertLizardDeath;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.desertLizard;
    }

    /** 1.2.5: smaller lizards hiss higher. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (1.0F - getModelSize()) * 2.0F);
        }
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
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

    /** 1.12.2 variant: spits a fireball at the nearest visible player every 180 ticks while the lizard has a target. */
    public static class AILizardFireballAttack extends EntityAIBase {
        private final EntityDesertLizard parentEntity;
        public int fireballTime;

        public AILizardFireballAttack(EntityDesertLizard lizard) {
            parentEntity = lizard;
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = parentEntity.getAttackTarget();
            return target != null && target.isEntityAlive();
        }

        @Override
        public void startExecuting() {
            fireballTime = 0;
        }

        @Override
        public void updateTask() {
            --fireballTime;
            EntityPlayer player = parentEntity.worldObj.getClosestPlayerToEntity(parentEntity, 30.0D);
            double d = 64.0D;

            if (player != null && parentEntity.canEntityBeSeen(player)) {
                double d1 = player.getDistanceSqToEntity(parentEntity);
                if (d1 < d * d && d1 > 10.0D && fireballTime <= 0) {
                    shootFireball(parentEntity, player, 2.0D);
                    fireballTime = 180;
                }
            }
        }
    }
}
