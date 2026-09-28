package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.CreepsSide;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Rideable rocket horse head.
 *
 * <p>Steering follows vanilla 1.7.10 {@code EntityHorse}: the mount moves on the server from the rider's
 * {@code moveForward}/{@code moveStrafing} (sent by the client input packet) and the client follows the
 * tracked position. The rider's jump key comes from {@link CreepsSide#isJumpKeyDown(EntityPlayer)}; 1.12.2
 * read the private {@code isJumping} field by reflection.</p>
 *
 * <p>The 1.2.5 code nudged {@code posY} directly (out of blocks, and down while idling over air); in 1.7.10 that
 * leaves the bounding box behind, so the server sent a position the box did not have and clients drew the head sunk
 * into the ground or floating. Those moves go through {@code setPosition} here.</p>
 */
public class EntityHorseHead extends EntityCreepBase {
    private int floatDir;

    private double floatCycle;

    private double floatMaxCycle;

    /** Ticks until the head blasts off on its own. Synced so the client shows the blast-off smoke in step. */
    private int blastOff;

    private int gallopTime;

    private int blastOffTimer;

    /** 1.2.5 rider eye height above the head's feet; the player's eyes are 1.62 above its feet. */
    private static final double RIDER_EYE_HEIGHT = 2.5D;
    private static final double PLAYER_EYE_HEIGHT = 1.62D;

    public EntityHorseHead(World world) {
        super(world);

        setSize(0.6F, 2.0F);

        setModelSize(1.6F);

        floatDir = 1;

        floatCycle = 0.0D;

        floatMaxCycle = 0.10499999672174454D;

        gallopTime = 0;

        blastOff = rand.nextInt(500) + 400;

        blastOffTimer = 0;

        baseHealth = 25.0F;

        baseSpeed = 0.0D;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("BlastOff", blastOff);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        blastOff = tag.getInteger("BlastOff");
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }

        // 1.2.5 dropped sugar cane, not seeds.
        if (rand.nextInt(10) == 0) {
            dropItem(Items.reeds, rand.nextInt(3) + 1);
        }
    }

    /** 1.2.5: open-sky spawns on sand, grass or dirt with light above 7. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 7, Blocks.sand, Blocks.grass, Blocks.dirt);
    }

    /** 1.2.5 rider seat, bobbing with the float cycle; {@code yOffset} converts to the rider's own posY convention. */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity instanceof EntityPlayer) {
            riddenByEntity.setPosition(posX, posY + RIDER_EYE_HEIGHT - PLAYER_EYE_HEIGHT - floatCycle + riddenByEntity.yOffset, posZ);
            return;
        }
        super.updateRiderPosition();
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.horseHeadSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.hippoHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.hippoDeathSound;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/horsehead.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        tasks.addTask(1, new EntityAISwimming(this));
    }

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) {
            spawnSmoke(2);
        }

        if (isEntityInsideOpaqueBlock()) {
            setPosition(posX, posY + 2.5D, posZ);

            floatDir = 1;

            floatCycle = 0.0D;
        }

        fallDistance = -100.0F;

        if (!isBeingRidden() && blastOff-- < 0) {
            motionY += 0.15049999952316284D;

            double d = -MathHelper.sin((rotationYaw * (float) Math.PI) / 180.0F);

            double d1 = MathHelper.cos((rotationYaw * (float) Math.PI) / 180.0F);

            motionX += d * 0.10999999940395355D;

            motionZ += d1 * 0.10999999940395355D;

            if (worldObj.isRemote) {
                spawnSmoke(5);
            }

            if (!worldObj.isRemote && posY > 100.0D) {
                setDead();
            }
        }

        if (!isBeingRidden() && blastOff > 0 && worldObj.isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY) - 1, MathHelper.floor_double(posZ))) {
            setPosition(posX, posY - 0.25D, posZ);
        }

        ignoreFrustumCheck = true;

        if (floatDir > 0) {
            floatCycle += 0.017999999225139618D;

            if (floatCycle > floatMaxCycle) {
                floatDir *= -1;

                fallDistance -= 1.5F;
            }
        } else {
            floatCycle -= 0.0094999996945261955D;

            if (floatCycle < -floatMaxCycle) {
                floatDir *= -1;

                fallDistance -= 1.5F;
            }
        }

        if (riddenByEntity instanceof EntityPlayer) {
            blastOff++;

            if (blastOff > 50000) {
                blastOff = 50000;
            }
        }

        super.onUpdate();
    }

    /** Client: the 1.2.5 white jet smoke under the head (bigger puffs while blasting off). */
    private void spawnSmoke(int count) {
        float scale = count > 2 ? 0.5F : 0.25F;
        for (int i = 0; i < count; i++) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, (posY - 0.5D) + rand.nextGaussian() * 0.2D, posZ,
                    rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D,
                    CreepsParticleParts.WHITE, scale);
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (player.riddenByEntity != null) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.horse_head.unmount"));
            }

            return false;
        }

        rotationYaw = player.rotationYaw;

        rotationPitch = player.rotationPitch;

        player.fallDistance = -15.0F;

        if (!worldObj.isRemote) {
            player.mountEntity(this);

            blastOff += rand.nextInt(500) + 200;

            markSyncDirty();
        }

        motionX = 0.0D;

        motionY = 0.0D;

        motionZ = 0.0D;

        return true;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        motionY *= 0.80000001192092896D;
        CreepsPetHelper.updateMountStepHeight(this);

        if (riddenByEntity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) riddenByEntity;

            if (worldObj.isRemote) {
                // The server moves the mount; the rider's client only shows the jet smoke.
                if (CreepsSide.isJumpKeyDown(player) && posY < 120.0D) {
                    spawnSmoke(5);
                }
                return;
            }

            // 1.12.2 also zeroed player.lastTickPosY here; the rider's own tick resets it right after, so it had no effect.

            prevRotationYaw = rotationYaw = player.rotationYaw;

            prevRotationPitch = rotationPitch = 0.0F;

            // 1.2.5: rider input far above one, so the head always moves at the 1.2.5 walking ground speed; the
            // jets and leaps do the rest.
            forward = CreepsPetHelper.riddenInput(player.moveForward);

            strafe = CreepsPetHelper.riddenInput(player.moveStrafing);

            setAIMoveSpeed(0.1F);

            if (onGround && (forward != 0.0F || strafe != 0.0F)) {
                motionY += 0.16100040078163147D;
            }

            if (forward == 0.0F && strafe == 0.0F) {
                isJumping = false;

                gallopTime = 0;
            }

            if (forward != 0.0F && gallopTime++ > 10) {
                gallopTime = 0;

                if (handleWaterMovement()) {
                    playSound(CreepsSounds.giraffeSplashSound, getSoundVolume(), 1.2F);
                } else {
                    playSound(CreepsSounds.giraffeGallopSound, getSoundVolume(), 1.2F);
                }
            }

            boolean jumpKeyDown = CreepsSide.isJumpKeyDown(player);

            if (onGround && !isJumping) {
                isJumping = jumpKeyDown;

                if (isJumping) {
                    motionY += 0.37000000476837158D;
                }
            }

            if (onGround && isJumping) {
                double d = Math.abs(Math.sqrt(motionX * motionX + motionZ * motionZ));

                if (d > 0.13D) {
                    double d2 = 0.13D / d;

                    motionX = motionX * d2;

                    motionZ = motionZ * d2;
                }

                motionX *= 6.9500000000000002D;
                motionZ *= 6.9500000000000002D;
            }

            if (jumpKeyDown && posY < 120.0D) {
                motionY += 0.15049999952316284D;

                double d1 = -MathHelper.sin((player.rotationYaw * (float) Math.PI) / 180.0F);

                double d3 = MathHelper.cos((player.rotationYaw * (float) Math.PI) / 180.0F);

                motionX += d1 * 0.15999999642372131D;

                motionZ += d3 * 0.15999999642372131D;

                if (blastOffTimer-- < 0) {
                    playSound(CreepsSounds.horseHeadBlastOffSound, 1.0F, 1.0F);

                    blastOffTimer = 10;
                }
            }
        }


        super.moveEntityWithHeading(strafe, forward);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        // 1.12.2 did not save the blast-off countdown, so reloaded heads restarted it from a fresh random value.
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsHorseHead");

        props.setInteger("BlastOff", blastOff);

        compound.setTag("MoreCreepsHorseHead", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsHorseHead");

        if (props.hasKey("BlastOff")) {
            blastOff = props.getInteger("BlastOff");

            markSyncDirty();
        }
    }
}
