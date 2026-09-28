package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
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
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Robot Todd (1.2.5 {@code CREEPSEntityRobotTodd}): hops at players and Robot Teds, flickers between two textures and
 * always drops batteries (1 in 15 also a chicken wing). The texture frame is client-only animation state.
 */
public class EntityRobotTodd extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    private static final ResourceLocation[] FRAMES = {
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/robottodd1.png"),
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/robottodd2.png")
    };

    // Client-only animation state.
    private int texSwitch;
    private int texFrame;

    public EntityRobotTodd(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;
        setSize(1.5F, 2.5F);
        setModelSize(2.5F);
        baseSpeed = 0.25D;
        baseHealth = (float) rand.nextInt(20) + 25.0F;
        baseAttackDamage = 2.0D;
        experienceValue = 6;

        updateAttributes();
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/robottodd1.png");
    }

    /** The current animation frame: robottodd1 and 2 alternate every three ticks (1.2.5). */
    @Override
    public ResourceLocation getTextureLocation() {
        return FRAMES[texFrame];
    }

    /** 1.2.5: surface spawns in light above 8 under open sky, never on player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        return Hostiles2Util.canSpawnOnSurface(this, 8);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            if (texSwitch++ > 2) {
                texSwitch = 0;
                texFrame = (texFrame + 1) % FRAMES.length;
            }
            return;
        }

        // 1.2.5: Todd hops at his target whenever he is on the ground.
        EntityLivingBase target = getAttackTarget();
        if (target != null && onGround && ticksExisted % 10 == 0 && canEntityBeSeen(target)) {
            double dx = target.posX - posX;
            double dz = target.posZ - posZ;
            float distance = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (distance > 0.0F) {
                motionX = dx / distance * 0.5D * 0.4D + motionX * 0.2D;
                motionZ = dz / distance * 0.5D * 0.4D + motionZ * 0.2D;
                motionY = 0.35D;
            }
        }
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
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityRobotTed.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityRobotTed.class, 0, true));
    }

    @Override
    public boolean canBleed() {
        return false;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (!Hostiles2Config.robotRareDrops || rand.nextInt(5) == 0) {
            dropItem(CreepsItems.battery, rand.nextInt(2) + 1);
        }

        if (rand.nextInt(15) == 0) {
            dropItem(CreepsItems.chickenWing, 1);
        }
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.toddInsultSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.robotHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.toddDeadSound;
    }

    @Override
    public float maxShrink() {
        return 0.3F;
    }

    @Override
    public float getRayAmount() {
        return 0.25F;
    }

    @Override
    public float maxGrowth() {
        return 4.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
        increaseMoveSpeed(0.05F);
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
