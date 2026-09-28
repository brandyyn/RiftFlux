package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Rocket Giraffe rocket. Impacts, explosions and splash damage are resolved on the server only; the client
 * flies the rocket and draws its smoke trail until the server removes it.
 */
public class EntityRocket extends Entity implements IEntityAdditionalSpawnData {
    private int shootingEntity = -1;

    protected int hitX;
    protected int hitY;
    protected int hitZ;
    protected boolean aoLightValueZPos;
    protected int aoLightValueScratchXYNN;
    protected boolean playerFire;
    protected int explodeDelay;
    protected boolean aoLightValueScratchXYZNNN;
    protected float damage;
    protected int aoLightValueScratchXYZNNP;
    protected boolean playerAttack = false;

    public EntityRocket(World worldIn) {
        super(worldIn);
        hitX = -1;
        hitY = -1;
        hitZ = -1;
        aoLightValueZPos = false;
        aoLightValueScratchXYNN = 0;
        setSize(0.325F, 0.1425F);
        playerFire = false;
        explodeDelay = 30;
    }

    public EntityRocket(World worldIn, double x, double y, double z) {
        this(worldIn);
        setPosition(x, y, z);
        aoLightValueScratchXYZNNN = true;
    }

    public EntityRocket(World worldIn, EntityLivingBase entityLivingBase, float f) {
        this(worldIn);

        shootingEntity = entityLivingBase.getEntityId();
        damage = ItemsConfig.ROCKET_DAMAGE;

        setLocationAndAngles(entityLivingBase.posX, entityLivingBase.posY + (double) entityLivingBase.getEyeHeight(), entityLivingBase.posZ,
                entityLivingBase.rotationYaw, entityLivingBase.rotationPitch);

        posX -= MathHelper.cos((rotationYaw / 180F) * (float) Math.PI) * 0.16F;
        posY += 0.10000000149011612D;
        posZ -= MathHelper.sin((rotationYaw / 180F) * (float) Math.PI) * 0.66F;

        if (entityLivingBase instanceof EntityPlayer) {
            posY -= 1.3999999761581421D;
        }

        setPosition(posX, posY, posZ);

        motionX = -MathHelper.sin((rotationYaw / 180F) * (float) Math.PI) * MathHelper.cos((rotationPitch / 180F) * (float) Math.PI);
        motionZ = MathHelper.cos((rotationYaw / 180F) * (float) Math.PI) * MathHelper.cos((rotationPitch / 180F) * (float) Math.PI);
        motionY = -MathHelper.sin((rotationPitch / 180F) * (float) Math.PI);

        float f1 = 1.0F;

        if (entityLivingBase instanceof EntityPlayer) {
            playerFire = true;
            float f2 = 0.3333333F;
            float f3 = f2 / 0.1F;

            if (f3 > 0.0F) {
                f1 = (float) ((double) f1 * (1.0D + 2D / (double) f3));
            }
        }

        if (Math.abs(entityLivingBase.motionX) > 0.10000000000000001D || Math.abs(entityLivingBase.motionY) > 0.10000000000000001D
                || Math.abs(entityLivingBase.motionZ) > 0.10000000000000001D) {
            f1 *= 2.0F;
        }

        func_22374_a(motionX, motionY, motionZ, (float) (1.1499999761581421D + ((double) worldObj.rand.nextFloat() - 0.5D)), f1);
    }

    public void func_22374_a(double d, double d1, double d2, float f, float f1) {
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
        prevRotationYaw = rotationYaw = (float) ((Math.atan2(d, d2) * 180D) / Math.PI);
        prevRotationPitch = rotationPitch = (float) ((Math.atan2(d1, f3) * 180D) / Math.PI);
        aoLightValueScratchXYZNNP = 0;
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(shootingEntity);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        shootingEntity = buffer.readInt();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double d) {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return explodeDelay <= 0;
    }

    @Override
    protected void entityInit() {
    }

    public Entity getShootingEntity() {
        return shootingEntity < 0 ? null : worldObj.getEntityByID(shootingEntity);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (explodeDelay > 0) {
            explodeDelay--;
        }

        if (worldObj.isRemote) {
            // 1.2.5 exhaust: three large coloured CREEPSFxSmoke puffs (texture indices 13, 14 and 24) every tick.
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D, 13, 3.0F);
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D, 14, 3.0F);
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D, 24, 3.0F);
        }

        worldObj.spawnParticle("smoke",
                (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width,
                posY + 0.5D + (double) (rand.nextFloat() * height),
                (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width,
                rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);

        if (aoLightValueScratchXYNN == 100) {
            setDead();
        }

        if (prevRotationPitch == 0.0F && prevRotationYaw == 0.0F) {
            float f = MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ);
            prevRotationYaw = rotationYaw = (float) ((Math.atan2(motionX, motionZ) * 180D) / Math.PI);
            prevRotationPitch = rotationPitch = (float) ((Math.atan2(motionY, f) * 180D) / Math.PI);
        }

        if (aoLightValueZPos) {
            if (worldObj.checkBlockCollision(boundingBox)) {
                aoLightValueZPos = false;
                motionX *= rand.nextFloat() * 0.2F;
                motionY *= rand.nextFloat() * 0.2F;
                motionZ *= rand.nextFloat() * 0.2F;
                aoLightValueScratchXYZNNP = 0;
                aoLightValueScratchXYNN = 0;
            }

            aoLightValueScratchXYZNNP++;

            if (aoLightValueScratchXYZNNP == 100) {
                setDead();
            }

            return;
        } else {
            aoLightValueScratchXYNN++;
        }

        if (!worldObj.isRemote) {
            checkImpact();
        }

        posX += motionX;
        posY += motionY;
        posZ += motionZ;

        float f2 = MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ);
        rotationYaw = (float) ((Math.atan2(motionX, motionZ) * 180D) / Math.PI);

        for (rotationPitch = (float) ((Math.atan2(motionY, f2) * 180D) / Math.PI); rotationPitch - prevRotationPitch < -180F; prevRotationPitch -= 360F) {
        }

        while (rotationPitch - prevRotationPitch >= 180F) {
            prevRotationPitch += 360F;
        }

        while (rotationYaw - prevRotationYaw < -180F) {
            prevRotationYaw -= 360F;
        }

        while (rotationYaw - prevRotationYaw >= 180F) {
            prevRotationYaw += 360F;
        }

        rotationPitch = prevRotationPitch + (rotationPitch - prevRotationPitch) * 0.2F;
        rotationYaw = prevRotationYaw + (rotationYaw - prevRotationYaw) * 0.2F;

        float f3 = 0.99F;

        if (handleWaterMovement()) {
            for (int i = 0; i < 4; i++) {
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

    /** Server-side block/entity impact test for this tick's movement (1.12.2 inline logic). */
    private void checkImpact() {
        Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
        Vec3 end = Vec3.createVectorHelper(posX + motionX, posY + motionY, posZ + motionZ);
        MovingObjectPosition rtr = worldObj.rayTraceBlocks(start, end);
        start = Vec3.createVectorHelper(posX, posY, posZ);
        end = Vec3.createVectorHelper(posX + motionX, posY + motionY, posZ + motionZ);

        if (rtr != null) {
            end = Vec3.createVectorHelper(rtr.hitVec.xCoord, rtr.hitVec.yCoord, rtr.hitVec.zCoord);
        }

        double closest = 0.0D;
        Entity entityToUse = null;
        Entity shooter = getShootingEntity();

        @SuppressWarnings("unchecked")
        List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this,
                boundingBox.addCoord(motionX, motionY, motionZ).expand(1.0D, 1.0D, 1.0D));
        for (Entity entity : entities) {
            if (!entity.canBeCollidedWith()
                    || ((entity == shooter || (shooter != null && entity == shooter.ridingEntity)) && aoLightValueScratchXYNN < 5)
                    || aoLightValueScratchXYZNNN) {
                if (motionZ != 0.0D || !(motionX == 0.0D && motionY == 0.0D)) {
                    continue;
                }

                setDead();
                break;
            }

            float f4 = 0.3F;
            AxisAlignedBB box = entity.boundingBox.expand(f4, f4, f4);
            MovingObjectPosition intercept = box.calculateIntercept(start, end);

            // Passing close to an entity without a direct hit detonates the rocket (proximity fuse, as in 1.2.5).
            if (intercept == null) {
                worldObj.createExplosion(null, posX, posY, posZ, ItemsConfig.ROCKET_PROXIMITY_EXPLOSION, true);
                checkSplashDamage();
                setDead();
                continue;
            }

            double distance = start.distanceTo(intercept.hitVec);

            if (distance < closest || closest == 0.0D) {
                worldObj.createExplosion(null, posX, posY, posZ, ItemsConfig.ROCKET_PROXIMITY_EXPLOSION, true);
                checkSplashDamage();
                setDead();
                entityToUse = entity;
                closest = distance;
            }
        }

        if (entityToUse != null) {
            rtr = new MovingObjectPosition(entityToUse);
        }

        if (rtr == null) {
            return;
        }

        if (rtr.entityHit != null) {
            if (rtr.entityHit instanceof EntityLiving && !(rtr.entityHit instanceof EntityRocketGiraffe)) {
                // 1.12.2 credited the damage to the victim itself; the shooter is the indirect attacker.
                hurt(rtr.entityHit, DamageSource.causeThrownDamage(this, shooter), damage, shooter);
                playSound(CreepsSounds.rocketExplodeSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                worldObj.createExplosion(null, posX, posY, posZ, ItemsConfig.ROCKET_EXPLOSION, true);
            }

            setDead();
        } else {
            hitX = rtr.blockX;
            hitY = rtr.blockY;
            hitZ = rtr.blockZ;

            motionX = (float) (rtr.hitVec.xCoord - posX);
            motionY = (float) (rtr.hitVec.yCoord - posY);
            motionZ = (float) (rtr.hitVec.zCoord - posZ);

            float f1 = MathHelper.sqrt_double(motionX * motionX + motionY * motionY + motionZ * motionZ);

            posX -= (motionX / (double) f1) * 0.05000000074505806D;
            posY -= (motionY / (double) f1) * 0.05000000074505806D;
            posZ -= (motionZ / (double) f1) * 0.05000000074505806D;
            aoLightValueZPos = true;

            playSound(CreepsSounds.rocketExplodeSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
            worldObj.createExplosion(null, posX, posY, posZ, ItemsConfig.ROCKET_EXPLOSION, true);
            checkSplashDamage();
            setDead();
        }

        playSound(CreepsSounds.raygunSound, 0.2F, 1.0F / (rand.nextFloat() * 0.1F + 0.95F));
        setDead();
    }

    private static final int[] RAMPAGE_TIERS = {50};

    /** Damages {@code target}; a creature killed by a player's rocket counts toward Rocket Rampage (50 kills). */
    private void hurt(Entity target, DamageSource source, float amount, Entity shooter) {
        boolean wasAlive = target instanceof EntityLivingBase && ((EntityLivingBase) target).getHealth() > 0.0F;
        target.attackEntityFrom(source, amount);
        if (wasAlive && shooter instanceof EntityPlayer && !(target instanceof EntityPlayer)
                && ((EntityLivingBase) target).getHealth() <= 0.0F) {
            MoreCreepsAchievements.progress((EntityPlayer) shooter, MoreCreepsAchievements.COUNT_ROCKET_KILLS, RAMPAGE_TIERS,
                    MoreCreepsAchievements.rocketRampage);
        }
    }

    /** 1.2.5 {@code goBoom()}: every removal bursts into twenty yellow and red puffs. */
    @Override
    public void setDead() {
        if (!isDead && !worldObj.isRemote) {
            int red = 0;
            for (int i = 0; i < 20; i++) {
                if (rand.nextInt(3) == 0) {
                    red++;
                }
            }
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D,
                    CreepsParticleParts.YELLOW, 1.0F, 20 - red, 0.0F, 0.05F);
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D,
                    CreepsParticleParts.RED, 1.0F, red, 0.0F, 0.05F);
        }
        super.setDead();
    }

    private void checkSplashDamage() {
        Entity shooter = getShootingEntity();

        @SuppressWarnings("unchecked")
        List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(5.0D, 5.0D, 5.0D));
        for (Entity entity : entities) {
            if (!(entity instanceof EntityCreature) || entity instanceof EntityRocketGiraffe) {
                continue;
            } else if (shooter instanceof EntityPlayer) {
                ((EntityCreature) entity).setRevengeTarget((EntityPlayer) shooter);
            }

            playerAttack = true;
            entity.velocityChanged = true;
            entity.motionY += 0.20000000298023224D;
            // 1.2.5 used an unattributed mob damage source; the shooter is credited so kills count.
            hurt(entity, shooter == null ? DamageSource.generic : DamageSource.causeThrownDamage(this, shooter),
                    ItemsConfig.ROCKET_SPLASH_DAMAGE, shooter);
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("xTile", hitX);
        compound.setInteger("yTile", hitY);
        compound.setInteger("zTile", hitZ);
        compound.setBoolean("inGround", aoLightValueZPos);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        hitX = compound.getInteger("xTile");
        hitY = compound.getInteger("yTile");
        hitZ = compound.getInteger("zTile");
        aoLightValueZPos = compound.getBoolean("inGround");
    }
}
