package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.CreepsSide;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.morecreeps.util.CreepsEntityScale;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Random;

/**
 * Shrink ray bolt (1.2.5 {@code CREEPSEntityShrink}): a short-lived bolt that shrinks the resizable creature it
 * hits and kills it once it is as small as it gets. While it flies, the shooter's view shakes as in 1.2.5
 * (option RayScreenShake).
 */
public class EntityShrink extends EntityThrowable implements IEntityAdditionalSpawnData {
    public EntityLivingBase lightValueOwn;
    protected int hitX = -1;
    protected int hitY = -1;
    protected int hitZ = -1;
    protected boolean aoLightValueZPos = false;
    protected int aoLightValueScratchXYZNNP;
    protected int aoLightValueScratchXYNN = 0;
    protected boolean playerFire = false;
    protected float shrinkSize = 1.0F;
    protected int vibrate = 1;
    protected Block blockHit;
    protected int blockHitMeta;
    /** Shooter entity id from the spawn data; the vanilla thrower is not sent to clients. */
    private int shooterId = -1;

    public EntityShrink(World world) {
        super(world);
        setSize(0.0325F, 0.01125F);
    }

    public EntityShrink(World world, EntityLivingBase entity) {
        // The vanilla constructor records the thrower (private in 1.7.10); position and motion are replaced below.
        super(world, entity);
        setSize(0.0325F, 0.01125F);

        setLocationAndAngles(entity.posX, entity.posY + (double) entity.getEyeHeight(), entity.posZ, entity.rotationYaw, entity.rotationPitch);

        posX -= MathHelper.cos((rotationYaw / 180.0F) * (float) Math.PI) * 0.16F;
        posY += 0.20000000149011612D;
        posZ -= MathHelper.sin((rotationYaw / 180.0F) * (float) Math.PI) * 0.16F;

        if (entity instanceof EntityPlayer) {
            posY -= 0.40000000596046448D;
        }

        setPosition(posX, posY, posZ);

        motionX = -MathHelper.sin((rotationYaw / 180.0F) * (float) Math.PI) * MathHelper.cos((rotationPitch / 180.0F) * (float) Math.PI);
        motionZ = MathHelper.cos((rotationYaw / 180.0F) * (float) Math.PI) * MathHelper.cos((rotationPitch / 180.0F) * (float) Math.PI);
        motionY = -MathHelper.sin((rotationPitch / 180.0F) * (float) Math.PI);

        float f1 = 1.0F;

        if (entity instanceof EntityPlayer) {
            playerFire = true;
            float f2 = 0.3333333F;
            float f3 = f2 / 0.1F;
            if (f3 > 0.0F) {
                f1 = (float) ((double) f1 * (1.0D + 2.0D / (double) f3));
            }
        }

        if (Math.abs(entity.motionX) > 0.10000000000000001D || Math.abs(entity.motionY) > 0.10000000000000001D
                || Math.abs(entity.motionZ) > 0.10000000000000001D) {
            f1 *= 2.0F;
        }

        if (entity instanceof EntityPlayer && ItemsConfig.RAYS_AIM_AT_CROSSHAIR) {
            // Straight at the crosshair without gravity (getGravityVelocity); spread only with PlayerShotSpread.
            double[] aim = EntityRay.aimAtCrosshair(entity, posX, posY, posZ);
            aimed = true;
            adjustMotion(aim[0], aim[1], aim[2], (float) (2.5D + ((double) worldObj.rand.nextFloat() - 0.5D)),
                    ItemsConfig.PLAYER_SHOT_SPREAD ? f1 : 0.0F);
            return;
        }

        adjustMotion(motionX, motionY, motionZ, (float) (2.5D + ((double) worldObj.rand.nextFloat() - 0.5D)), f1);
    }

    /** Server: fired at the crosshair (option ShotsAimAtCrosshair), so the bolt flies without gravity. */
    private boolean aimed;

    @Override
    protected float getGravityVelocity() {
        return aimed ? 0.0F : super.getGravityVelocity();
    }

    private void adjustMotion(double d, double d1, double d2, float f, float f1) {
        float f2 = MathHelper.sqrt_double(d * d + d1 * d1 + d2 * d2);

        d /= f2;
        d1 /= f2;
        d2 /= f2;

        d += rand.nextGaussian() * 0.0074999998323619366D * (double) f1;
        d1 += rand.nextGaussian() * 0.0074999998323619366D * (double) f1;
        d2 += rand.nextGaussian() * 0.0074999998323619366D * (double) f1;

        d *= f;
        d1 *= f;
        d2 *= f;

        motionX = d;
        motionY = d1;
        motionZ = d2;
        float f3 = MathHelper.sqrt_double(d * d + d2 * d2);

        prevRotationYaw = rotationYaw = (float) ((Math.atan2(d, d2) * 180.0D) / Math.PI);
        prevRotationPitch = rotationPitch = (float) ((Math.atan2(d1, f3) * 180.0D) / Math.PI);
        aoLightValueScratchXYZNNP = 0;
    }

    @Override
    protected void onImpact(MovingObjectPosition rtr) {
        if (isDead || rtr.entityHit instanceof EntityPlayer || rtr.entityHit == getThrower() || worldObj.isRemote) {
            return;
        }

        // Blocks that are not full cubes (grass, flowers, slabs) let the ray pass. 1.12.2 also treated every block hit
        // as a possible near miss and shrank a creature up to 1.5 blocks away from it; 1.2.5 only shrank what the
        // bolt touched.
        if (rtr.entityHit == null && ItemsConfig.PROJECTILES_PASS_PLANTS && !isFullCube(rtr.blockX, rtr.blockY, rtr.blockZ)) {
            return;
        }

        if (rtr.entityHit != null) {
            Entity target = CreepsEntityScale.resolveTarget(rtr.entityHit);
            if (target instanceof EntityCreepBase && target instanceof IEntityCanChangeSize) {
                applyRay((EntityCreepBase) target);
            } else if (CreepsEntityScale.canScale(target) && !CreepsEntityScale.shrink(target)
                    && ItemsConfig.RAY_ALL_MOBS_SHRINK_KILLS) {
                finishOff((EntityLivingBase) target);
            }
        } else {
            hitX = rtr.blockX;
            hitY = rtr.blockY;
            hitZ = rtr.blockZ;

            blockHit = worldObj.getBlock(hitX, hitY, hitZ);
            blockHitMeta = worldObj.getBlockMetadata(hitX, hitY, hitZ);

            motionX = (float) (rtr.hitVec.xCoord - posX);
            motionY = (float) (rtr.hitVec.yCoord - posY);
            motionZ = (float) (rtr.hitVec.zCoord - posZ);

            float f1 = MathHelper.sqrt_double(motionX * motionX + motionY * motionY + motionZ * motionZ);

            posX -= (motionX / (double) f1) * 0.05000000074505806D;
            posY -= (motionY / (double) f1) * 0.05000000074505806D;
            posZ -= (motionZ / (double) f1) * 0.05000000074505806D;

            aoLightValueZPos = true;

            if (blockHit == Blocks.ice) {
                worldObj.setBlock(hitX, hitY, hitZ, Blocks.flowing_water);
            }
        }

        playSound(CreepsSounds.raygunSound, 0.2F, 1.0F / (rand.nextFloat() * 0.1F + 0.95F));

        setDead();
    }

    /** 1.12.2 {@code IBlockState.isFullCube()}: the block's bounds fill the whole cell. */
    private boolean isFullCube(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y, z);
        block.setBlockBoundsBasedOnState(worldObj, x, y, z);
        return block.getBlockBoundsMinX() <= 0.0D && block.getBlockBoundsMinY() <= 0.0D && block.getBlockBoundsMinZ() <= 0.0D
                && block.getBlockBoundsMaxX() >= 1.0D && block.getBlockBoundsMaxY() >= 1.0D && block.getBlockBoundsMaxZ() >= 1.0D;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double d) {
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (worldObj.isRemote) {
            // 1.2.5 drew eight shrink puffs along the bolt every tick and shook the shooter's view.
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D,
                    CreepsParticleParts.SHRINK, 0.25F, 8, 0.0F, 0.02F);
            if (ItemsConfig.SHRINK_RAY_SCREEN_SHAKE) {
                vibrate = shakeShooter(getShooter(), vibrate, rand);
            }
        }

        if (aoLightValueScratchXYNN == 5) {
            setDead();
        }

        if (prevRotationPitch == 0.0F && prevRotationYaw == 0.0F) {
            float f = MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ);
            prevRotationYaw = rotationYaw = (float) ((Math.atan2(motionX, motionZ) * 180.0D) / Math.PI);
            prevRotationPitch = rotationPitch = (float) ((Math.atan2(motionY, f) * 180.0D) / Math.PI);
        }

        if (aoLightValueZPos) {
            if (worldObj.getBlock(hitX, hitY, hitZ) != blockHit || worldObj.getBlockMetadata(hitX, hitY, hitZ) != blockHitMeta) {
                aoLightValueZPos = false;
                motionX *= rand.nextFloat() * 0.2F;
                motionZ *= rand.nextFloat() * 0.2F;
                aoLightValueScratchXYZNNP = 0;
                aoLightValueScratchXYNN = 0;
            } else {
                aoLightValueScratchXYZNNP++;
                if (aoLightValueScratchXYZNNP == 5) {
                    setDead();
                }
                return;
            }
        } else {
            aoLightValueScratchXYNN++;
        }

        posX += motionX;
        posY += motionY;
        posZ += motionZ;

        float f2 = MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ);
        rotationYaw = (float) ((Math.atan2(motionX, motionZ) * 180.0D) / Math.PI);

        for (rotationPitch = (float) ((Math.atan2(motionY, f2) * 180.0D) / Math.PI); (rotationPitch - prevRotationPitch) < -180.0F; prevRotationPitch -= 360.0F) {
        }

        while ((rotationPitch - prevRotationPitch) >= 180.0F) {
            prevRotationPitch += 360.0F;
        }

        while ((rotationYaw - prevRotationYaw) < -180.0F) {
            prevRotationYaw -= 360.0F;
        }

        while ((rotationYaw - prevRotationYaw) >= 180.0F) {
            prevRotationYaw += 360.0F;
        }

        rotationPitch = prevRotationPitch + (rotationPitch - prevRotationPitch) * 0.2F;
        rotationYaw = prevRotationYaw + (rotationYaw - prevRotationYaw) * 0.2F;

        float f3 = 0.99F;

        if (handleWaterMovement()) {
            for (int l = 0; l < 4; l++) {
                float f7 = 0.25F;
                worldObj.spawnParticle("bubble", posX - motionX * (double) f7, posY - motionY * (double) f7, posZ - motionZ * (double) f7,
                        motionX, motionY, motionZ);
            }

            f3 = 0.8F;
            setDead();
        }

        motionX *= f3;
        motionZ *= f3;

        setPosition(posX, posY, posZ);
    }

    @Override
    public void setDead() {
        if (!isDead && !worldObj.isRemote) {
            // 1.2.5 blast(): eight shrink-coloured puffs where the bolt ends.
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D,
                    CreepsParticleParts.SHRINK, 0.5F, 8, 0.0F, 0.02F);
        }
        super.setDead();
        lightValueOwn = null;
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        EntityLivingBase thrower = getThrower();
        buffer.writeInt(thrower == null ? -1 : thrower.getEntityId());
        buffer.writeDouble(motionX);
        buffer.writeDouble(motionY);
        buffer.writeDouble(motionZ);
        buffer.writeBoolean(aimed);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        shooterId = buffer.readInt();
        motionX = buffer.readDouble();
        motionY = buffer.readDouble();
        motionZ = buffer.readDouble();
        aimed = buffer.readBoolean();
    }

    /**
     * Client: the bolt is simulated from the exact motion in the spawn data, so tracker corrections are ignored. They
     * are quantised and lag a tick behind the local simulation, which made the bolt jitter and drift off the path the
     * server tests hits along.
     */
    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int posRotationIncrements) {
    }

    /** Client: ignored like {@link #setPositionAndRotation2}. */
    @Override
    @SideOnly(Side.CLIENT)
    public void setVelocity(double x, double y, double z) {
    }

    /** The shooter on either side (the thrower on the server, the spawn-data entity on the client). */
    protected Entity getShooter() {
        if (!worldObj.isRemote) {
            return getThrower();
        }
        return shooterId < 0 ? null : worldObj.getEntityByID(shooterId);
    }

    /**
     * 1.2.5 screen shake: while a player's shrink or grow bolt flies, that player's view is jolted up or down and
     * back and forth every tick. Only the local shooter's camera shakes ({@link CreepsSide#shakeCamera}); the player
     * itself is never moved. Returns the next direction.
     */
    static int shakeShooter(Entity shooter, int vibrate, Random rand) {
        if (!(shooter instanceof EntityPlayer) || !((EntityPlayer) shooter).isClientWorld()) {
            return vibrate;
        }
        CreepsSide.shakeCamera(vibrate, rand);
        return -vibrate;
    }

    private void smoke() {
        ((WorldServer) worldObj).func_147487_a("explode", posX, posY, posZ, 140, 0.2D, 0.2D, 0.2D, 0.12D);
    }

    /** Shrinks {@code entityCreep}, or kills it once it is already at its minimum size. Server side. */
    public void applyRay(EntityCreepBase entityCreep) {
        if (!(entityCreep instanceof IEntityCanChangeSize)) {
            return;
        }
        IEntityCanChangeSize entitySizable = (IEntityCanChangeSize) entityCreep;

        float currentSize = entityCreep.getModelSize();
        if (currentSize > entitySizable.maxShrink()) {
            float shrink = entitySizable.getRayAmount();
            entityCreep.shrinkModelSize(shrink, entitySizable.maxShrink());

            // Apply the relative model-size change to the hitbox as well.
            float shrinkDifference = 100 - (entityCreep.getModelSize() * 100.0F / currentSize);
            entityCreep.shrinkHitboxSize(entityCreep.currentSize / 100.0F * shrinkDifference);

            entitySizable.onShrink(this);
            if (entityCreep instanceof EntitySneakySal && rand.nextInt(2) == 0) {
                playSound(CreepsSounds.salNobodyShrinksSound, 0.5F, 1.0F);
            }
        } else {
            finishOff(entityCreep);
        }
    }

    /**
     * Kills a creature shot at its smallest size, with the 1.2.5 smoke puff. Tamed pets and mobs from other mods die
     * properly (owner rosters, tombstones, drops) instead of vanishing. Server side.
     */
    private void finishOff(EntityLivingBase target) {
        if (target instanceof EntityCreepBase
                && !(target instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) target).isTamed())) {
            target.setDead();
        } else {
            target.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
        }
        smoke();
        playSound(CreepsSounds.shrinkKillSound, 1.0F, 1.0F / (rand.nextFloat() * 0.1F + 0.95F));
    }
}
