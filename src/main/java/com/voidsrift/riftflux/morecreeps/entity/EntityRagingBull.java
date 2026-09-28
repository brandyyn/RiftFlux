package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.2.5 Raging Bull. A calm bull fills its rage meter when hurt (more when a player hits it) or while a red flower is
 * within five blocks; at 100 it rages: red texture, lowered head, much faster, snorting smoke and cracking the ground,
 * charging and tossing any creature within 15 blocks (the closest player once a player has hit it). Every hit it lands
 * while raging burns off 15 rage.
 *
 * <p>Like 1.2.5 it uses the old (non task) creature AI: {@link #entityToAttack}, {@link #findPlayerToAttack()} and
 * {@link #attackEntity(Entity, float)}, with the 1.2.5 movement speeds 0.4 / 2.75.</p>
 */
public class EntityRagingBull extends EntityCreepBase {
    private static final String TEXTURE_CALM = "textures/entity/ragingbull.png";
    private static final String TEXTURE_RAGING = "textures/entity/ragingbullraging.png";
    private static final double CALM_SPEED = 0.4D;
    private static final double RAGING_SPEED = 2.75D;
    private static final double TARGET_RANGE = 15.0D;

    private boolean raging;
    /** Server only. */
    private int rageMeter;
    private int searchTimer = 30;
    private boolean playerHit;

    /** Client-side cache of the ground-crack particle name so it is not rebuilt every tick. */
    private Block crackBlock;
    private int crackMeta;
    private String crackParticle;

    public EntityRagingBull(World world) {
        super(world);
        baseTexture = "textures/entity/ragingbull";
        baseHealth = 30.0F;
        baseSpeed = CALM_SPEED;
        baseAttackDamage = 2.0D;
        experienceValue = 8;
        setSize(width * 1.55F, height * 1.9F);
        setModelSize(2.0F);
        updateAttributes();
    }

    @Override
    public boolean isAIEnabled() {
        return false;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    @Override
    protected void updateTexture() {
        setTexture(raging ? TEXTURE_RAGING : TEXTURE_CALM);
    }

    public boolean isRaging() {
        return raging;
    }

    private void setRaging(boolean value) {
        if (raging != value) {
            raging = value;
            baseSpeed = value ? RAGING_SPEED : CALM_SPEED;
            updateMoveSpeed();
            updateTexture();
            markSyncDirty();
        }
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("Raging", raging);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        raging = tag.getBoolean("Raging");
    }

    // ------------------------------------------------------------------------------------------------
    // Rage and targeting
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote) {
            if (rageMeter >= 100) {
                if (!raging) {
                    rageMeter += rand.nextInt(55);
                }
                setRaging(true);
                if (entityToAttack == null && ticksExisted % 4 == 0) {
                    entityToAttack = findTarget();
                }
            } else {
                setRaging(false);
                entityToAttack = null;
            }
        }
        super.onUpdate();
    }

    /** The closest player once one has hit it, otherwise the first creature (other than a raging bull) within 15 blocks. */
    private EntityLivingBase findTarget() {
        if (playerHit) {
            EntityPlayer player = worldObj.getClosestVulnerablePlayerToEntity(this, TARGET_RANGE);
            if (player != null) {
                return player;
            }
        }
        List<?> list = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(TARGET_RANGE, TARGET_RANGE, TARGET_RANGE));
        for (int i = 0; i < list.size(); i++) {
            Object entity = list.get(i);
            if (entity instanceof EntityLivingBase && !(entity instanceof EntityRagingBull)
                    && ((EntityLivingBase) entity).isEntityAlive()
                    && !(entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.disableDamage)) {
                return (EntityLivingBase) entity;
            }
        }
        return null;
    }

    @Override
    protected Entity findPlayerToAttack() {
        if (raging && playerHit) {
            EntityPlayer player = worldObj.getClosestVulnerablePlayerToEntity(this, TARGET_RANGE);
            if (player != null) {
                return player;
            }
        }
        return entityToAttack;
    }

    /** 1.2.5 charge: lunges at the target every tick on the ground and tosses whatever it reaches while raging. */
    @Override
    protected void attackEntity(Entity entity, float distance) {
        if (onGround) {
            double dx = entity.posX - posX;
            double dz = entity.posZ - posZ;
            float horizontal = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (horizontal > 0.0F) {
                motionX = dx / horizontal * 0.2D * (0.85D + motionX * 0.2D);
                motionZ = dz / horizontal * 0.2D * (0.8D + motionZ * 0.2D);
            }
            fallDistance = -25.0F;
        }

        if (distance < 3.0F - (2.0F - getModelSize())
                && entity.boundingBox.maxY > boundingBox.minY && entity.boundingBox.minY < boundingBox.maxY) {
            attackTime = 20;
            entity.attackEntityFrom(DamageSource.causeMobDamage(this),
                    (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
            if (raging) {
                rageMeter -= 15;
                entity.motionY += (float) (Math.random() * 2.0D - 1.0D) * 0.55F + 0.25D;
                entity.motionX += (float) (Math.random() * 2.0D - 1.0D) * 0.74F;
                entity.motionZ += (float) (Math.random() * 2.0D - 1.0D) * 0.74F;
                entity.velocityChanged = true;
                motionX += motionX;
                motionZ += motionZ;
            }
        }
    }

    /**
     * Every hit adds 50 rage, a player's hit 40 more. 1.2.5 then damaged the bull with a mob-damage source naming the
     * bull itself, which lost the attacker, armor rules and player-kill credit; the real source is passed on here.
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable()) {
            return false;
        }
        if (!worldObj.isRemote) {
            rageMeter += 50;
            if (source.getEntity() instanceof EntityPlayer) {
                playerHit = true;
                rageMeter += 40;
            }
        }
        return super.attackEntityFrom(source, amount);
    }

    // ------------------------------------------------------------------------------------------------
    // Living update and effects
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        ignoreFrustumCheck = getModelSize() > 1.0F;

        if (!worldObj.isRemote) {
            if (searchTimer-- < 0) {
                searchTimer = 10;
                if (!raging && isRedFlowerNearby(5.0D)) {
                    rageMeter += NewMobsBConfig.RAGING_BULL_FLOWER_RAGE;
                }
            }
        } else if (raging) {
            spawnRageEffects();
        }
    }

    private boolean isRedFlowerNearby(double range) {
        AxisAlignedBB box = boundingBox.expand(range, range, range);
        int minX = MathHelper.floor_double(box.minX);
        int maxX = MathHelper.floor_double(box.maxX + 1.0D);
        int minY = MathHelper.floor_double(box.minY);
        int maxY = MathHelper.floor_double(box.maxY + 1.0D);
        int minZ = MathHelper.floor_double(box.minZ);
        int maxZ = MathHelper.floor_double(box.maxZ + 1.0D);
        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    if (worldObj.getBlock(x, y, z) == Blocks.red_flower) {
                        int meta = worldObj.getBlockMetadata(x, y, z);
                        // Poppy (the 1.2.5 rose) and red tulip.
                        if (meta == 0 || meta == 4) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /** Client: ground cracks under the hooves and smoke from both nostrils (1.2.5 offsets, turned with the body). */
    private void spawnRageEffects() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY - 0.2D);
        int z = MathHelper.floor_double(posZ);
        Block block = worldObj.getBlock(x, y, z);
        if (block.getMaterial() != Material.air) {
            int meta = worldObj.getBlockMetadata(x, y, z);
            if (block != crackBlock || meta != crackMeta || crackParticle == null) {
                crackBlock = block;
                crackMeta = meta;
                crackParticle = "blockcrack_" + Block.getIdFromBlock(block) + "_" + meta;
            }
            worldObj.spawnParticle(crackParticle,
                    posX + (rand.nextFloat() - 0.5D) * width, boundingBox.minY + 0.1D, posZ + (rand.nextFloat() - 0.5D) * width,
                    -motionX * 4.0D, 1.5D, -motionZ * 4.0D);
        }

        float scale = getModelSize() / 2.0F;
        float yaw = renderYawOffset * (float) Math.PI / 180.0F;
        double forwardX = -MathHelper.sin(yaw);
        double forwardZ = MathHelper.cos(yaw);
        double noseX = posX + forwardX * 2.5D * scale;
        double noseY = posY + 1.25D * scale;
        double noseZ = posZ + forwardZ * 2.5D * scale;
        double side = 0.24D * scale;
        // The side axis is the forward axis turned a quarter turn: (cos, sin).
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, noseX - forwardZ * side, noseY, noseZ + forwardX * side,
                0.0D, 0.0D, 0.0D, 13, 0.4F, 2, 0.0F, 0.0F);
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, noseX + forwardZ * side, noseY, noseZ - forwardX * side,
                0.0D, 0.0D, 0.0D, 13, 0.4F, 2, 0.0F, 0.0F);
    }

    // ------------------------------------------------------------------------------------------------
    // Spawning, sounds, drops, NBT
    // ------------------------------------------------------------------------------------------------

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return !EntitySlotMachine.isManMade(worldObj.getBlock(x, y - 1, z))
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && !worldObj.isAnyLiquid(boundingBox)
                && worldObj.canBlockSeeTheSky(x, y, z)
                && worldObj.getFullBlockLightValue(x, y, z) > 6
                && countNearbyBulls() < NewMobsBConfig.RAGING_BULL_SPAWN_CAP;
    }

    /** 1.2.5 capped bulls at five per world but counted Camels; this counts Raging Bulls in a bounded area. */
    private int countNearbyBulls() {
        double r = NewMobsBConfig.RAGING_BULL_SPAWN_CAP_RADIUS;
        return worldObj.getEntitiesWithinAABB(EntityRagingBull.class,
                AxisAlignedBB.getBoundingBox(posX - r, 0.0D, posZ - r, posX + r, worldObj.getHeight(), posZ + r)).size();
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 4;
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return worldObj.getBlock(x, y - 1, z) == Blocks.grass ? 10.0F : worldObj.getLightBrightness(x, y, z) - 0.5F;
    }

    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (2.0F - getModelSize()));
        }
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.camelSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.camelHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.camelDeathSound;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (rand.nextInt(5) == 0) {
            dropItem(CreepsItems.bullRoast, rand.nextInt(2) + 1);
        }
        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.ragingBullHide, 1);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("searchtimer", searchTimer);
        compound.setBoolean("Raging", raging);
        compound.setInteger("RageMeter", rageMeter);
        compound.setBoolean("PlayerHit", playerHit);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        searchTimer = compound.getInteger("searchtimer");
        rageMeter = compound.getInteger("RageMeter");
        playerHit = compound.getBoolean("PlayerHit");
        boolean savedRaging = compound.getBoolean("Raging");
        super.readEntityFromNBT(compound);
        setRaging(savedRaging);
    }
}
