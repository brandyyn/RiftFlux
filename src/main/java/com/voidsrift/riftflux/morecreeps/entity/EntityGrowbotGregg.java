package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.List;

/**
 * Growbot Gregg (1.2.5 {@code CREEPSEntityGrowbotGregg}): a robot that fires grow rays every three seconds at a random
 * player or modded creature near him, and at whoever hurts him.
 */
public class EntityGrowbotGregg extends EntityCreepBase {
    private static final ResourceLocation[] FRAMES = {
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/growbotgregg.png"),
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/growbotgregg1.png"),
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/growbotgregg2.png"),
            new ResourceLocation(MoreCreeps.MODID, "textures/entity/growbotgregg3.png")
    };

    /**
     * Light-flashing texture animation (1.2.5: plain texture for 60 ticks, then growbotgregg1-3 in turn every tick).
     * Purely visual, so it runs on the client only and is never synced.
     */
    private int texSwitch;
    private int texFrame;

    /** Server-only targeting state. */
    private EntityLivingBase targetedEntity;
    private int aggroCooldown;
    private static final int TARGET_SEARCH_TICKS = 10;
    private int attackCounter;

    public EntityGrowbotGregg(World world) {
        super(world);

        setModelSize(1.5F);
        baseHealth = (float) rand.nextInt(15) + 10.0F;
        baseSpeed = 0.3D;
        baseAttackDamage = 1.0D;
        experienceValue = 8;

        setCurrentItemOrArmor(0, new ItemStack(CreepsItems.growbotGrowRay));

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(3, new EntityAIMoveTowardsTarget(this, 0.2D, 16.0F));
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAILookIdle(this));
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/growbotgregg.png");
    }

    @Override
    public ResourceLocation getTextureLocation() {
        return FRAMES[texFrame];
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.greggSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.greggHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.greggDeathSound;
    }

    @Override
    public int getTalkInterval() {
        return 100;
    }

    /** 1.2.5: surface spawns in light above 10 under open sky, never on player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        return Hostiles2Util.canSpawnOnSurface(this, 10);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /**
     * 1.2.5 picked a random living thing within 16 blocks, skipping the vanilla animals and monsters: players and
     * modded creatures are fair game. With {@link Hostiles2Config#growbotShootsPlayers} off, only creatures that can
     * still grow are picked (1.12.2).
     */
    private boolean isGrowTarget(Entity entity) {
        if (!(entity instanceof EntityLivingBase) || entity instanceof EntityGrowbotGregg || !entity.isEntityAlive()) {
            return false;
        }
        if (entity instanceof EntityPlayer) {
            return Hostiles2Config.growbotShootsPlayers && !((EntityPlayer) entity).capabilities.disableDamage;
        }
        if (entity instanceof IEntityCanChangeSize && entity instanceof EntityCreepBase) {
            return ((EntityCreepBase) entity).getModelSize() < ((IEntityCanChangeSize) entity).maxGrowth();
        }
        return Hostiles2Config.growbotShootsPlayers && !entity.getClass().getName().startsWith("net.minecraft.");
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            if (texSwitch > 60) {
                texFrame = texFrame >= 3 ? 1 : texFrame + 1;
            } else {
                texSwitch++;
            }
            return;
        }

        if (targetedEntity != null && (targetedEntity.worldObj != worldObj || !isGrowTarget(targetedEntity))) {
            targetedEntity = null;
        }

        // 1.2.5 searched every tick without a target and tried one random entity. The search now runs every
        // TARGET_SEARCH_TICKS (staggered per Gregg) and tries that many random picks, keeping the same rate.
        if (targetedEntity == null ? (ticksExisted + getEntityId()) % TARGET_SEARCH_TICKS == 0 : aggroCooldown-- <= 0) {
            @SuppressWarnings("unchecked")
            List<Entity> list = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(16.0D, 16.0D, 16.0D));

            int picks = targetedEntity == null ? TARGET_SEARCH_TICKS : 1;
            for (int i = 0; i < picks && !list.isEmpty(); i++) {
                Entity candidate = list.get(rand.nextInt(list.size()));

                if (isGrowTarget(candidate)) {
                    targetedEntity = (EntityLivingBase) candidate;
                    break;
                }
            }

            if (targetedEntity != null) {
                aggroCooldown = 60;
            }
        }

        setAttackTarget(targetedEntity);

        // 1.2.5: Gregg stops walking once within about two blocks of his target.
        double speed = targetedEntity != null && targetedEntity.getDistanceSqToEntity(this) < 5.0D ? 0.0D : 0.3D;
        if (baseSpeed != speed) {
            baseSpeed = speed;
            updateMoveSpeed();
        }

        double range = 64.0D;

        if (targetedEntity != null && targetedEntity.getDistanceSqToEntity(this) < range * range) {
            faceEntity(targetedEntity, 360.0F, 360.0F);
            renderYawOffset = rotationYaw;

            if (canEntityBeSeen(targetedEntity)) {
                attackCounter++;

                if (attackCounter == 20) {
                    playSound(CreepsSounds.growRaySound, 0.5F, 0.4F / (rand.nextFloat() * 0.4F + 0.8F));

                    double dx = targetedEntity.posX - posX;
                    double dy = targetedEntity.boundingBox.minY + (double) (targetedEntity.height / 2.0F)
                            - (posY + (double) (height / 2.0F));
                    double dz = targetedEntity.posZ - posZ;

                    worldObj.spawnEntityInWorld(new EntityGrow(worldObj, this, dx, dy, dz));

                    attackCounter = -40;
                }
            } else if (attackCounter > 0) {
                attackCounter--;
            }
        } else if (attackCounter > 0) {
            attackCounter--;
        }
    }

    /** 1.2.5: players who hurt Gregg become his next target. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!super.attackEntityFrom(source, amount)) {
            return false;
        }
        if (!worldObj.isRemote && source.getEntity() instanceof EntityPlayer
                && !((EntityPlayer) source.getEntity()).capabilities.disableDamage) {
            targetedEntity = (EntityPlayer) source.getEntity();
            aggroCooldown = 60;
        }
        return true;
    }

    @Override
    protected void dropEquipment(boolean recentlyHit, int lootingModifier) {
    }

    /** 1.2.5: diodes 1 time in 5, his grow ray only 1 time in 40. */
    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(40) == 0) {
            dropItem(CreepsItems.growRay, 1);
        }

        if (rand.nextInt(5) == 0) {
            dropItem(CreepsItems.diodes, rand.nextInt(3) + 1);
        }
    }
}
