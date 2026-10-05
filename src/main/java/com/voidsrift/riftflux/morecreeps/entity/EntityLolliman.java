package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class EntityLolliman extends EntityCreepBase implements IEntityCanChangeSize {
    /** Read by the model; synced. */
    private boolean kidMounted;

    // Server-only counters (1.12.2 DataParameters that only drove server logic).
    private int kidCheck;
    private int rocketTime;
    private int treats;

    public EntityLolliman(World world) {
        super(world);

        setSize(0.9F, 3.0F);

        setModelSize(2.0F);

        baseHealth = 25.0F;

        // 1.2.5 moveSpeed 0.45.
        baseSpeed = CreepsPetHelper.legacyMoveSpeed(0.45D);

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("KidMounted", kidMounted);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        kidMounted = tag.getBoolean("KidMounted");
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/lolliman.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        if (!getKidMounted()) {
            getNavigator().setBreakDoors(true);

            tasks.addTask(1, new EntityAISwimming(this));
            tasks.addTask(2, new EntityAIBreakDoor(this));
            tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
            tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
            tasks.addTask(5, new EntityAIWander(this, 1.0D));
            tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
            tasks.addTask(6, new EntityAILookIdle(this));

            targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        }
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (getKidMounted()) {
            return false;
        }

        return super.isEntityInsideOpaqueBlock();
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void dropItemsOnDeath() {
        // 1.2.5 dropped porkchops and sundaes.
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }

        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.sundae, rand.nextInt(3) + 1);
        }
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.lollimanSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.lollimanHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.lollimanDeathSound;
    }

    public boolean getKidMounted() {
        return kidMounted;
    }

    protected void setKidMounted(boolean value) {
        if (kidMounted != value) {
            kidMounted = value;
            markSyncDirty();
        }
    }

    @Override
    protected boolean shouldJumpWhileAttacking(Entity entity) {
        return true;
    }

    @Override
    protected void doAttackJump(Entity entity) {
        rotationYaw = ((float) Math.toDegrees(Math.atan2(entity.posZ - posZ, entity.posX - posX))) - 90.0F;

        double d0 = entity.posX - posX;

        double d1 = entity.posZ - posZ;

        double f = MathHelper.sqrt_double(d0 * d0 + d1 * d1);

        motionX = (d0 / f) * 0.20000000000000001D * (0.850000011920929D + motionX * 0.20000000298023224D);

        motionZ = (d1 / f) * 0.20000000000000001D * (0.80000001192092896D + motionZ * 0.20000000298023224D);

        motionY = 0.10000000596246449D;

        fallDistance = -25.0F;
    }

    /** The reunited pair floats up without fall damage (1.2.5). */
    @Override
    protected void fall(float distance) {
        if (!getKidMounted()) {
            super.fall(distance);
        }
    }

    /** 1.2.5: open-sky spawns on grass or dirt with light above 7. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 7, Blocks.grass, Blocks.dirt);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!getKidMounted()) {
            if (worldObj.isRemote) {
                return;
            }

            // A reloaded pair keeps flying (the flight flag is not saved).
            if (riddenByEntity instanceof EntityKid) {
                setKidMounted(true);
                initEntityAI();
                return;
            }

            kidCheck++;

            if (kidCheck > 25) {
                kidCheck = 0;

                List<?> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(2.0D, 2.0D, 2.0D));
                for (int i = 0; i < entities.size(); i++) {
                    Object entity = entities.get(i);
                    if (entity instanceof EntityKid && tryReunite((EntityKid) entity)) {
                        break;
                    }
                }
            }
        } else {
            motionY = 0.25D;

            if (worldObj.isRemote) {
                // 1.2.5 rocket trail under the rising Lolliman, on every client from the synced flight flag.
                for (int i = 0; i < 5; i++) {
                    CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE,
                            posX, (posY - 0.5D) + rand.nextGaussian() * 0.2D, posZ,
                            rand.nextGaussian() * 0.02D, -0.05D, rand.nextGaussian() * 0.02D,
                            CreepsParticleParts.WHITE, 0.65F);
                }
                return;
            }

            rocketTime++;

            if (rocketTime > 5) {
                rocketTime = 0;

                int randInt = rand.nextInt(2) + 1;

                for (int i = 0; i < randInt; i++) {
                    treats++;

                    if (treats == 30) {
                        playSound(CreepsSounds.lollimanExplodeSound, getSoundVolume(), getSoundPitch());
                    }

                    if (rand.nextInt(3) == 0) {
                        EntityItem entityItem;

                        // 1.12.2 rolled nextInt(4) with a "case 4" sundae branch, so the sundae never dropped.
                        switch (rand.nextInt(5)) {
                            case 1:
                                entityItem = entityDropItem(new ItemStack(Items.cookie, 1), 1.0F);
                                break;
                            case 2:
                                entityItem = entityDropItem(new ItemStack(Items.cake, 1), 1.0F);
                                break;
                            case 4:
                                entityItem = entityDropItem(new ItemStack(CreepsItems.sundae, 1), 1.0F);
                                break;
                            case 3:
                                entityItem = entityDropItem(new ItemStack(CreepsItems.lolly, 1), 1.0F);
                                break;

                            default:
                                entityItem = entityDropItem(new ItemStack(CreepsItems.lolly, 1), 1.0F);
                                break;
                        }

                        if (entityItem != null) {
                            entityItem.motionX += (rand.nextFloat() - rand.nextFloat()) * 0.2F;

                            entityItem.motionZ += (rand.nextFloat() - rand.nextFloat()) * 0.2F;
                        }
                    }

                    if (posY > 100.0D || treats > 55) {
                        if (riddenByEntity != null) {
                            riddenByEntity.setDead();
                        }

                        setDead();

                        if (treats > 50) {
                            worldObj.createExplosion(this, posX, posY + 2.0D, posZ, 2.5F, GriefingConfig.lollimanExplosion && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));
                        }
                    }
                }
            }
        }
    }

    /**
     * Mounts {@code kid} and takes off. 1.2.5 only accepted a Kid carried on a player's shoulders, and that player
     * earned the Lolliman achievement; 1.12.2 accepted any nearby Kid (see {@link PetsConfig#LOLLIMAN_REQUIRES_CARRIED_KID}).
     * 1.12.2 also took off when the kid refused to mount; the launch waits until the kid is actually aboard.
     */
    private boolean tryReunite(EntityKid kid) {
        EntityPlayer carrier = kid.ridingEntity instanceof EntityPlayer ? (EntityPlayer) kid.ridingEntity : null;
        if (carrier == null && PetsConfig.LOLLIMAN_REQUIRES_CARRIED_KID) {
            return false;
        }
        if (carrier == null && kid.getAttackTarget() instanceof EntityPlayer) {
            return false;
        }

        if (kid.isRiding()) {
            kid.dismountRidingEntity();
        }
        if (!kid.startRiding(this, true)) {
            return false;
        }

        playSound(CreepsSounds.lollimanTakeOffSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        spawnTakeOffConfetti();
        if (carrier != null) {
            if (PetsConfig.LOLLIMAN_TROPHY_EVERY_TIME
                    && MoreCreepsAchievements.hasAchievement(carrier, MoreCreepsAchievements.lolliman)) {
                MoreCreepsAchievements.spawnTrophy(carrier);
            } else {
                MoreCreepsAchievements.grant(carrier, MoreCreepsAchievements.lolliman);
            }
        }

        baseSpeed = 0.0D;
        updateMoveSpeed();
        motionY = 0.6000000238418579D;
        setKidMounted(true);
        initEntityAI();
        return true;
    }

    /** 1.2.5 take-off confetti: 380 bits 6-9 blocks up within 8 blocks, one colour per burst. Server side. */
    private void spawnTakeOffConfetti() {
        for (int i = 0; i < 19; i++) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.CONFETTI, posX, posY + 7.5D, posZ,
                    0.0D, 0.0D, 0.0D, rand.nextInt(99), 1.0F, 20, 8.0F, 0.05F);
        }
    }

    @Override
    public float maxShrink() {
        return 0.5F;
    }

    @Override
    public float getRayAmount() {
        return 0.25F;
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
