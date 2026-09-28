package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Flight state runs on both sides like 1.12.2 so client motion prediction and thruster particles stay close
 * to the server. The flags and explicitly set values are synced; the per-tick bump decay and floob countdown
 * advance locally on both sides. The lifespan only matters to the server.
 */
public class EntityFloobShip extends EntityCreepBase implements IMob {
    private int lifespan;
    private int floobCounter;
    private boolean landed;
    private float bump = 2.0F;
    private boolean firstReset;

    public EntityFloobShip(World world) {
        super(world);

        lifespan = rand.nextInt(10000) + 1500;

        floobCounter = rand.nextInt(500) + 400;

        creatureType = EnumCreatureType.monster;

        baseHealth = (float) rand.nextInt(100) + 50.0F;

        baseSpeed = 0.0D;

        setSize(4.0F, 3.0F);

        motionX = rand.nextFloat() * 0.8F;

        motionZ = rand.nextFloat() * 0.8F;

        experienceValue = 15;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("FloobCounter", floobCounter);
        tag.setBoolean("Landed", landed);
        tag.setFloat("Bump", bump);
        tag.setBoolean("FirstReset", firstReset);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        floobCounter = tag.getInteger("FloobCounter");
        landed = tag.getBoolean("Landed");
        bump = tag.getFloat("Bump");
        firstReset = tag.getBoolean("FirstReset");
    }

    @Override
    protected void fall(float distance) {
    }

    @Override
    protected void updateFallState(double distanceFallenThisTick, boolean onGroundIn) {
    }

    /** 1.12.2 {@code travel}: vanilla movement without gravity or ladder handling. */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (isInWater()) {
            moveFlying(strafe, forward, 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.800000011920929D;
            motionY *= 0.800000011920929D;
            motionZ *= 0.800000011920929D;
        } else if (handleLavaMovement()) {
            moveFlying(strafe, forward, 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.5D;
            motionY *= 0.5D;
            motionZ *= 0.5D;
        } else {
            float f = 0.91F;

            if (onGround) {
                f = getBlockBelow().slipperiness * 0.91F;
            }

            float f1 = 0.16277136F / (f * f * f);
            moveFlying(strafe, forward, onGround ? 0.1F * f1 : 0.02F);
            f = 0.91F;

            if (onGround) {
                f = getBlockBelow().slipperiness * 0.91F;
            }

            moveEntity(motionX, motionY, motionZ);
            motionX *= f;
            motionY *= f;
            motionZ *= f;
        }

        prevLimbSwingAmount = limbSwingAmount;
        double d1 = posX - prevPosX;
        double d0 = posZ - prevPosZ;
        float f2 = MathHelper.sqrt_double(d1 * d1 + d0 * d0) * 4.0F;

        if (f2 > 1.0F) {
            f2 = 1.0F;
        }

        limbSwingAmount += (f2 - limbSwingAmount) * 0.4F;
        limbSwing += limbSwingAmount;
    }

    private Block getBlockBelow() {
        return worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ));
    }

    private static boolean isBounceBlock(Block block) {
        return block == Blocks.flowing_water || block == Blocks.water || block == Blocks.leaves || block == Blocks.cactus;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/floobship.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    /** 1.2.5 ships could not be removed before their lifespan ran out. */
    @Override
    protected boolean canDespawn() {
        return false;
    }

    /** 1.2.5: hits never knock the ship around (only its own bump logic moves it). */
    @Override
    public void knockBack(Entity entity, float strength, double xRatio, double zRatio) {
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean isOnLadder() {
        return false;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.floobShipSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.floobShipSound;
    }

    @Override
    protected String getDeathSound() {
        if (lifespan > 0) {
            return CreepsSounds.floobShipDeathSound;
        }

        return null;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (floobCounter > 0) {
            floobCounter--;
        }

        if (!worldObj.isRemote) {
            if (lifespan > 0) {
                lifespan--;
            }

            if (lifespan < 1) {
                setDead();
            }
        }

        if (handleWaterMovement()) {
            motionY += 0.2800000011920929D;

            motionX += 0.97999999999999998D;

            // 1.12.2 (and 1.2.5) added this push to motionX twice; the second one was meant for Z.
            motionZ += 0.97999999999999998D;
        }

        if (getLanded()) {
            motionY = 0.0D;

            setBump(0.0F);
        }

        if (!getLanded() || !onGround) {
            if (posY < 100.0D && !getFirstReset()) {
                motionY = 4.0D;

                setBump(4.0F);

                setFirstReset(true);
            }

            motionY = -0.2F + bump;

            // Decays identically on both sides, so it is not re-synced.
            bump *= 0.95999999999999996F;

            motionX *= 0.97999999999999998D;

            motionZ *= 0.97999999999999998D;

            if (onGround) {
                if (isBounceBlock(getBlockBelow())) {
                    thrusters();

                    setBump(3.0F);

                    motionX = rand.nextFloat() * 2.8F;

                    motionY = rand.nextFloat() * 0.6F;

                    motionZ = rand.nextFloat() * 2.8F;
                } else {
                    setLanded(true);
                }
            }
        } else if (floobCounter < 1) {
            thrusters();

            setFloobCounter(rand.nextInt(300) + 400);

            if (!worldObj.isRemote) {
                playSound(CreepsSounds.floobShipSpawnSound, getSoundVolume(), getSoundPitch());

                // 1.2.5 re-rolled the bound on every pass (3 to 6 Floobs).
                for (int i = 0; i < rand.nextInt(4) + 3; i++) {
                    EntityFloob floob = new EntityFloob(worldObj);

                    floob.setInitialHealth();

                    floob.setLocationAndAngles(posX + 3.0D + (double) i, posY + 1.0D, posZ + (double) i, rotationYaw, 0.0F);

                    floob.motionX = rand.nextFloat() * 1.5F;

                    floob.motionY = rand.nextFloat() * 2.0F;

                    floob.fallDistance = -25.0F;

                    floob.motionZ = rand.nextFloat() * 1.5F;

                    worldObj.spawnEntityInWorld(floob);
                }
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amt) {
        if (damageSource.getEntity() instanceof EntityPlayer) {
            thrusters();

            playSound(CreepsSounds.floobShipClangSound, 1.0F, getSoundPitch());
        }

        if (!worldObj.isRemote) {
            if (rand.nextInt(10) == 0) {
                setBump((float) rand.nextInt(3));

                motionX = rand.nextFloat() * 0.8F;

                motionZ = rand.nextFloat() * 0.8F;
            }

            if (isBounceBlock(getBlockBelow())) {
                thrusters();

                setBump(3.0F);

                motionX = rand.nextFloat() * 0.8F;

                motionY = rand.nextFloat() * 0.8F;

                motionZ = rand.nextFloat() * 0.8F;
            }
        }

        return super.attackEntityFrom(damageSource, amt);
    }

    private void thrusters() {
        if (!worldObj.isRemote) {
            return;
        }

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 2; j++) {
                double d = rand.nextGaussian() * 0.02D;
                double d1 = rand.nextGaussian() * 0.02D;
                double d2 = rand.nextGaussian() * 0.02D;

                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
            }
        }
    }

    @Override
    public void onDeath(DamageSource cause) {
        super.onDeath(cause);

        if (!worldObj.isRemote && lifespan > 0 && MoreCreepsConfig.floobShipExplode) {
            worldObj.createExplosion(null, posX, posY, posZ, 8.0F, true);
        }
    }

    public boolean getLanded() {
        return landed;
    }

    private void setLanded(boolean b) {
        if (landed != b) {
            landed = b;
            markSyncDirty();
        }
    }

    public boolean getFirstReset() {
        return firstReset;
    }

    private void setFirstReset(boolean b) {
        if (firstReset != b) {
            firstReset = b;
            markSyncDirty();
        }
    }

    private void setBump(float value) {
        if (bump != value) {
            bump = value;
            markSyncDirty();
        }
    }

    private void setFloobCounter(int value) {
        if (floobCounter != value) {
            floobCounter = value;
            markSyncDirty();
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsFloobShip");

        props.setBoolean("Landed", getLanded());

        props.setInteger("FloobCounter", floobCounter);

        props.setBoolean("FirstReset", getFirstReset());

        props.setInteger("Lifespan", lifespan);

        compound.setTag("MoreCreepsFloobShip", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsFloobShip");

        if (props.hasKey("Landed")) {
            setLanded(props.getBoolean("Landed"));
        }

        if (props.hasKey("FloobCounter")) {
            setFloobCounter(props.getInteger("FloobCounter"));
        }

        if (props.hasKey("FirstReset")) {
            setFirstReset(props.getBoolean("FirstReset"));
        }

        if (props.hasKey("Lifespan")) {
            lifespan = props.getInteger("Lifespan");
        }
    }
}
