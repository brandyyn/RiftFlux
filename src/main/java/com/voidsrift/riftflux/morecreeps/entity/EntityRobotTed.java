package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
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
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Robot Ted (1.2.5 {@code CREEPSEntityRobotTed}): a hovering robot on two smoke jets whose texture cycles through
 * {@code robotted1-3}, bobbing on a float cycle. He hunts players and Robot Todds, is shoved hard by hits and dies in
 * a spray of sparks (short-lived Evil Lights), always dropping 16K RAM and sometimes a chicken wing.
 *
 * <p>Texture frame and float bob are purely visual: both advance locally on the client every tick (so they stop while
 * the game is paused) and are never synced.</p>
 */
public class EntityRobotTed extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    private static final ResourceLocation[] FRAMES = {
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/robotted1.png"),
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/robotted2.png"),
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/robotted3.png")
    };

    /** 1.2.5 float cycle: rises by 0.018 per tick up to +0.122, sinks by 0.0095 per tick down to -0.122. */
    private static final double FLOAT_MAX_CYCLE = 0.122D;

    /** Jet smoke per jet per tick; 1.2.5 spawned 15, which the particle budget of a modern client cannot afford. */
    private static final int JET_PARTICLES = 3;

    public int floattimer;

    // Client-only animation state.
    private int texSwitch;
    private int texFrame;
    private int floatDir = 1;
    private double floatCycle;
    private float floatOffset;
    private float prevFloatOffset;

    public EntityRobotTed(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;
        setModelSize(2.5F);
        setSize(2.5F * 0.75F, 2.5F * 1.85F);
        baseHealth = (float) rand.nextInt(20) + 25.0F;
        baseSpeed = 0.25D;
        baseAttackDamage = 1.0D;
        experienceValue = 8;
        floattimer = 0;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/robotted1.png");
    }

    /** The current animation frame (robotted1, 2, 3 in turn, three ticks each). */
    @Override
    public ResourceLocation getTextureLocation() {
        return FRAMES[texFrame];
    }

    /** Visual hover offset in blocks, interpolated; for the renderer (1.2.5 raised the model by its float cycle). */
    public float getFloatOffset(float partialTicks) {
        return prevFloatOffset + (floatOffset - prevFloatOffset) * partialTicks;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        // 1.7.10 EntityAIBreakDoor requires the navigator to allow breaking doors (1.12.2 checked enterDoors).
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityRobotTodd.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityRobotTodd.class, 0, true));
    }

    @Override
    public float getEyeHeight() {
        return 2.0F;
    }

    /** 1.2.5: surface spawns in light above 8 under open sky, never on player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        return Hostiles2Util.canSpawnOnSurface(this, 8);
    }

    @Override
    protected void dropItemsOnDeath() {
        if (Hostiles2Config.robotRareDrops) {
            if (rand.nextInt(5) == 0) {
                dropItem(CreepsItems.ram16k, rand.nextInt(3) + 1);
            }
        } else {
            dropItem(CreepsItems.ram16k, rand.nextInt(4) + 1);
        }

        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.chickenWing, 1);
        }
    }

    /** 1.2.5 death sparks: four short-lived Evil Lights thrown out of the wreck. */
    @Override
    protected void handleDeathDrops(DamageSource cause) {
        super.handleDeathDrops(cause);

        for (int i = 0; i < 4; i++) {
            EntityEvilLight spark = new EntityEvilLight(worldObj);
            spark.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0.0F);
            spark.motionX = -(rand.nextFloat() * 2.0F);
            spark.motionZ = -(rand.nextFloat() * 2.0F);
            // 1.2.5 spark lifespan.
            spark.setLifespan(15);
            worldObj.spawnEntityInWorld(spark);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        fallDistance += -1.5F;

        if (!onGround && motionY < 0.0D) {
            motionY *= 0.6D;
        }

        if (worldObj.isRemote) {
            animate();
        } else if (isEntityInsideOpaqueBlock()) {
            // 1.2.5 popped a stuck robot 2.5 blocks up.
            setPosition(posX, posY + 2.5D, posZ);
        }
    }

    private void animate() {
        if (texSwitch++ > 2) {
            texSwitch = 0;
            texFrame = (texFrame + 1) % FRAMES.length;
        }

        if (floatDir > 0) {
            floatCycle += 0.018D;
            if (floatCycle > FLOAT_MAX_CYCLE) {
                floatDir = -1;
            }
        } else {
            floatCycle -= 0.0095D;
            if (floatCycle < -FLOAT_MAX_CYCLE) {
                floatDir = 1;
            }
        }
        prevFloatOffset = floatOffset;
        floatOffset = (float) Math.max(-1.0D, Math.min(1.0D, floatOffset + floatCycle));

        // Two jets under the feet, 0.4 blocks either side of the body (scaled with the model), sideways to the body yaw.
        float scale = getModelSize() / 2.5F;
        double yaw = renderYawOffset * Math.PI / 180.0D;
        double sideX = Math.cos(yaw) * 0.4D * scale;
        double sideZ = Math.sin(yaw) * 0.4D * scale;
        double jetY = boundingBox.minY - 0.5D + floatOffset;
        float particleScale = 0.4F - (0.51F - (float) getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
        if (particleScale < 0.1F) {
            particleScale = 0.1F;
        }
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX - sideX, jetY, posZ - sideZ,
                0.0D, -0.05D, 0.0D, Hostiles2Util.SMOKE_WHITE, particleScale, JET_PARTICLES, 0.05F, 0.01F);
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX + sideX, jetY, posZ + sideZ,
                0.0D, -0.05D, 0.0D, Hostiles2Util.SMOKE_WHITE, particleScale, JET_PARTICLES, 0.05F, 0.01F);
    }

    /** 1.2.5: every hit shoves Ted 1.25 blocks along the attacker's facing. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!super.attackEntityFrom(source, amount)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker != null && !worldObj.isRemote) {
            motionX = -MathHelper.sin(attacker.rotationYaw * (float) Math.PI / 180.0F) * 1.25D;
            motionZ = MathHelper.cos(attacker.rotationYaw * (float) Math.PI / 180.0F) * 1.25D;
            velocityChanged = true;
        }
        return true;
    }

    @Override
    protected void fall(float distance) {
    }

    @Override
    public boolean canBleed() {
        return false;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.tedInsultSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.robotHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.tedDeadSound;
    }

    /** Step sound hook; Ted floats and makes no footstep sounds. */
    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
    }

    @Override
    public float maxShrink() {
        return 0.6F;
    }

    @Override
    public float getRayAmount() {
        return 0.15F;
    }

    @Override
    public float maxGrowth() {
        return 6.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
        increaseMoveSpeed(0.15F);
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
