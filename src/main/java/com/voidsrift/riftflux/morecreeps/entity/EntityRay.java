package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Ray gun shot, ported from 1.2.5 {@code CREEPSEntityRay}: a gravity-free bolt that starts at the shooter's look
 * speed and keeps accelerating along its heading (drag 0.95, 0.8 in water), lives 75 ticks and bursts into smoke.
 * Floobs are immune to rays not fired by a player. Hits melt and ignite blocks as the RayGunMelt / RayGunFire
 * options allow. {@link EntityBullet} and {@link EntityGrow} reuse the flight with their own hit effects.
 *
 * <p>Hits are resolved on the server; the client flies the bolt from the spawn data (shooter id, motion and
 * acceleration) until the server removes it.</p>
 */
public class EntityRay extends Entity implements IProjectile, IEntityAdditionalSpawnData {
    private static final int MAX_AGE = 75;

    /** The owner of this ray. */
    public Entity shootingEntity;
    protected int xTile = -1;
    protected int yTile = -1;
    protected int zTile = -1;
    protected Block inTile;
    protected int inData;
    protected boolean inGround;
    protected int ticksInAir;
    protected double damage;
    public double accelerationX;
    public double accelerationY;
    public double accelerationZ;

    public EntityRay(World worldIn) {
        super(worldIn);
        setSize(0.5F, 0.5F);
        damage = baseDamage(null);
    }

    public EntityRay(World worldIn, double x, double y, double z) {
        this(worldIn);
        setPosition(x, y, z);
    }

    /** 1.2.5 {@code (world, shooter, float)}: fired along the shooter's look direction from just below its eyes. */
    public EntityRay(World worldIn, EntityLivingBase shooter) {
        this(worldIn);
        shootingEntity = shooter;
        damage = baseDamage(shooter);

        setLocationAndAngles(shooter.posX, shooter.posY + (double) shooter.getEyeHeight(), shooter.posZ,
                shooter.rotationYaw, shooter.rotationPitch);
        posX -= MathHelper.cos(rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
        // Aimed player shots leave just under the eyes like the shrink bolt; from the 1.2.5 muzzle (half a block
        // down) a shot converging on the crosshair still ran visibly below it for most of its flight.
        posY += shooter instanceof EntityPlayer && ItemsConfig.RAYS_AIM_AT_CROSSHAIR ? AIMED_MUZZLE_Y_OFFSET : spawnYOffset();
        posZ -= MathHelper.sin(rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
        setPosition(posX, posY, posZ);
        yOffset = 0.0F;

        motionX = -MathHelper.sin(rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotationPitch / 180.0F * (float) Math.PI);
        motionZ = MathHelper.cos(rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotationPitch / 180.0F * (float) Math.PI);
        motionY = -MathHelper.sin(rotationPitch / 180.0F * (float) Math.PI);
        if (shooter instanceof EntityPlayer && ItemsConfig.RAYS_AIM_AT_CROSSHAIR) {
            double[] aim = aimAtCrosshair(shooter, posX, posY, posZ);
            motionX = aim[0];
            motionY = aim[1];
            motionZ = aim[2];
        }
        if (shooter instanceof EntityPlayer && ItemsConfig.PLAYER_SHOT_SPREAD) {
            double spread = playerSpread(shooter);
            motionX += rand.nextGaussian() * spread;
            motionY += rand.nextGaussian() * spread;
            motionZ += rand.nextGaussian() * spread;
            double length = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
            motionX /= length;
            motionY /= length;
            motionZ /= length;
        }
        // 1.2.5 normalised (heading * 0.5, pitch in degrees, heading * 0.5) here, so only level shots
        // accelerated; the acceleration now follows the look direction.
        double factor = accelerationFactor();
        accelerationX = motionX * factor;
        accelerationY = motionY * factor;
        accelerationZ = motionZ * factor;
    }

    /** 1.2.5 {@code (world, shooter, dx, dy, dz)}: aimed along a direction with 0.4 spread, starting at rest. */
    public EntityRay(World worldIn, EntityLivingBase shooter, double dx, double dy, double dz) {
        this(worldIn);
        shootingEntity = shooter;
        damage = baseDamage(shooter);
        setLocationAndAngles(shooter.posX, shooter.posY, shooter.posZ, shooter.rotationYaw, shooter.rotationPitch);
        setPosition(posX, posY, posZ);
        yOffset = 0.0F;
        motionX = motionY = motionZ = 0.0D;
        dx += rand.nextGaussian() * 0.4D;
        dy += rand.nextGaussian() * 0.4D;
        dz += rand.nextGaussian() * 0.4D;
        double length = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
        double factor = accelerationFactor();
        accelerationX = dx / length * factor;
        accelerationY = dy / length * factor;
        accelerationZ = dz / length * factor;
    }

    /**
     * Option PlayerShotSpread: the 1.2.5 shrink ray spread per heading component (0.0075 x 1.6, doubled while the
     * player moves faster than 0.1 blocks per tick).
     */
    static double playerSpread(EntityLivingBase shooter) {
        double spread = 0.0075D * 1.6D;
        if (Math.abs(shooter.motionX) > 0.1D || Math.abs(shooter.motionY) > 0.1D || Math.abs(shooter.motionZ) > 0.1D) {
            spread *= 2.0D;
        }
        return spread;
    }

    /** Muzzle height below the eyes for crosshair-aimed player shots, the shrink bolt's height. */
    private static final double AIMED_MUZZLE_Y_OFFSET = -0.2D;

    /** Distance to the aimed point when the view hits nothing closer. */
    private static final double AIM_RANGE = 64.0D;

    /**
     * Unit direction from the muzzle (fromX, fromY, fromZ) to what the shooter looks at: the first block along the view
     * within {@link #AIM_RANGE}, or the point that far along it. The muzzle sits below and beside the eyes, so flying
     * parallel to the view missed the crosshair; converging on the aimed point hits it.
     */
    static double[] aimAtCrosshair(EntityLivingBase shooter, double fromX, double fromY, double fromZ) {
        // Server side (shots spawn there), where a player's eye height is 1.62 above posY.
        Vec3 eye = Vec3.createVectorHelper(shooter.posX, shooter.posY + shooter.getEyeHeight(), shooter.posZ);
        Vec3 look = shooter.getLookVec();
        Vec3 end = eye.addVector(look.xCoord * AIM_RANGE, look.yCoord * AIM_RANGE, look.zCoord * AIM_RANGE);
        MovingObjectPosition hit = shooter.worldObj.func_147447_a(
                Vec3.createVectorHelper(eye.xCoord, eye.yCoord, eye.zCoord), end, false, ItemsConfig.PROJECTILES_PASS_PLANTS, false);
        Vec3 target = hit != null && hit.hitVec != null ? hit.hitVec : end;
        double dx = target.xCoord - fromX;
        double dy = target.yCoord - fromY;
        double dz = target.zCoord - fromZ;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-4D) {
            return new double[]{look.xCoord, look.yCoord, look.zCoord};
        }
        return new double[]{dx / length, dy / length, dz / length};
    }

    /** Acceleration per tick along the heading (1.2.5: 0.2 for rays). */
    protected double accelerationFactor() {
        return 0.2D;
    }

    /** Height of the muzzle relative to the shooter's eyes (1.2.5: half a block below). */
    protected double spawnYOffset() {
        return -0.5D;
    }

    /** Damage dealt on a hit; {@code shooter} is null for rays loaded from disk. */
    protected double baseDamage(Entity shooter) {
        return ItemsConfig.RAY_DAMAGE;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(shootingEntity == null ? -1 : shootingEntity.getEntityId());
        buffer.writeDouble(motionX);
        buffer.writeDouble(motionY);
        buffer.writeDouble(motionZ);
        buffer.writeDouble(accelerationX);
        buffer.writeDouble(accelerationY);
        buffer.writeDouble(accelerationZ);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        int shooterId = buffer.readInt();
        shootingEntity = shooterId < 0 ? null : worldObj.getEntityByID(shooterId);
        motionX = buffer.readDouble();
        motionY = buffer.readDouble();
        motionZ = buffer.readDouble();
        accelerationX = buffer.readDouble();
        accelerationY = buffer.readDouble();
        accelerationZ = buffer.readDouble();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        double d0 = boundingBox.getAverageEdgeLength() * 4.0D * 64.0D;
        return distance < d0 * d0;
    }

    /** Aims along {@code shooter}'s look direction (1.12.2 {@code shoot(Entity, pitch, yaw, velocity, inaccuracy)}). */
    public void shoot(Entity shooter, float pitch, float yaw, float velocity, float inaccuracy) {
        float f = -MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F);
        float f1 = -MathHelper.sin(pitch * 0.017453292F);
        float f2 = MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F);
        setThrowableHeading(f, f1, f2, velocity, inaccuracy);
    }

    /**
     * Points the shot along {@code (x, y, z)}: the motion becomes the unit heading times {@code velocity} and the
     * acceleration follows the same heading. Used by creatures aiming at a target.
     */
    @Override
    public void setThrowableHeading(double x, double y, double z, float velocity, float inaccuracy) {
        float f = MathHelper.sqrt_double(x * x + y * y + z * z);
        if (f < 1.0E-4F) {
            return;
        }
        x = x / (double) f + rand.nextGaussian() * 0.007499999832361937D * (double) inaccuracy;
        y = y / (double) f + rand.nextGaussian() * 0.007499999832361937D * (double) inaccuracy;
        z = z / (double) f + rand.nextGaussian() * 0.007499999832361937D * (double) inaccuracy;
        double factor = accelerationFactor();
        accelerationX = x * factor;
        accelerationY = y * factor;
        accelerationZ = z * factor;
        motionX = x * velocity;
        motionY = y * velocity;
        motionZ = z * velocity;
        float f1 = MathHelper.sqrt_double(x * x + z * z);
        prevRotationYaw = rotationYaw = (float) (Math.atan2(x, z) * (180D / Math.PI));
        prevRotationPitch = rotationPitch = (float) (Math.atan2(y, f1) * (180D / Math.PI));
    }

    /**
     * Client: the flight is simulated from the exact motion and acceleration in the spawn data, so tracker corrections
     * are ignored. They are quantised, lag a tick behind the local simulation and cap the velocity at 3.9 blocks per
     * tick (bullets reach about 20), which made shots jump back and forth and drift off the path the server tests hits
     * along.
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

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && ticksExisted > MAX_AGE) {
            setDead();
            return;
        }

        super.onUpdate();

        if (!worldObj.isRemote && ((shootingEntity != null && shootingEntity.isDead)
                || !worldObj.blockExists(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)))) {
            setDead();
            return;
        }

        ticksInAir++;
        if (!worldObj.isRemote) {
            MovingObjectPosition hit = findHit();
            if (hit != null) {
                onHit(hit);
                if (isDead) {
                    return;
                }
            }
        }

        posX += motionX;
        posY += motionY;
        posZ += motionZ;
        float horizontal = MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ);
        rotationYaw = (float) (Math.atan2(motionX, motionZ) * (180D / Math.PI));
        rotationPitch = (float) (Math.atan2(motionY, horizontal) * (180D / Math.PI));
        while (rotationPitch - prevRotationPitch < -180.0F) {
            prevRotationPitch -= 360.0F;
        }
        while (rotationPitch - prevRotationPitch >= 180.0F) {
            prevRotationPitch += 360.0F;
        }
        while (rotationYaw - prevRotationYaw < -180.0F) {
            prevRotationYaw -= 360.0F;
        }
        while (rotationYaw - prevRotationYaw >= 180.0F) {
            prevRotationYaw += 360.0F;
        }
        rotationPitch = prevRotationPitch + (rotationPitch - prevRotationPitch) * 0.2F;
        rotationYaw = prevRotationYaw + (rotationYaw - prevRotationYaw) * 0.2F;

        float drag = 0.95F;
        if (isInWater()) {
            if (worldObj.isRemote) {
                for (int i = 0; i < 4; i++) {
                    worldObj.spawnParticle("bubble", posX - motionX * 0.25D, posY - motionY * 0.25D, posZ - motionZ * 0.25D,
                            motionX, motionY, motionZ);
                }
            }
            drag = 0.8F;
        }
        motionX = (motionX + accelerationX) * drag;
        motionY = (motionY + accelerationY) * drag;
        motionZ = (motionZ + accelerationZ) * drag;
        setPosition(posX, posY, posZ);

        if (worldObj.isRemote) {
            spawnTrail();
        }
    }

    /** Client-side particles drawn every tick of flight; rays have none. */
    protected void spawnTrail() {
    }

    /** The block or entity this tick's movement runs into, the shooter excluded. Server side. */
    protected MovingObjectPosition findHit() {
        Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
        Vec3 end = Vec3.createVectorHelper(posX + motionX, posY + motionY, posZ + motionZ);
        MovingObjectPosition hit = worldObj.func_147447_a(start, end, false, ItemsConfig.PROJECTILES_PASS_PLANTS, false);
        // The block ray trace walks its start vector, so rebuild both ends.
        start = Vec3.createVectorHelper(posX, posY, posZ);
        end = hit != null ? Vec3.createVectorHelper(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord)
                : Vec3.createVectorHelper(posX + motionX, posY + motionY, posZ + motionZ);

        Entity found = null;
        double closest = 0.0D;
        @SuppressWarnings("unchecked")
        List<Entity> candidates = worldObj.getEntitiesWithinAABBExcludingEntity(this,
                boundingBox.addCoord(motionX, motionY, motionZ).expand(1.0D, 1.0D, 1.0D));
        for (Entity candidate : candidates) {
            if (!candidate.canBeCollidedWith() || candidate == shootingEntity) {
                continue;
            }
            AxisAlignedBB box = candidate.boundingBox.expand(0.3D, 0.3D, 0.3D);
            MovingObjectPosition intercept = box.calculateIntercept(start, end);
            if (intercept != null) {
                double distance = start.squareDistanceTo(intercept.hitVec);
                if (distance < closest || closest == 0.0D) {
                    found = candidate;
                    closest = distance;
                }
            }
        }
        if (found != null) {
            hit = new MovingObjectPosition(found);
        }

        if (hit != null && hit.entityHit instanceof EntityPlayer && shootingEntity instanceof EntityPlayer
                && !((EntityPlayer) shootingEntity).canAttackPlayer((EntityPlayer) hit.entityHit)) {
            return null;
        }
        return hit;
    }

    /** 1.2.5 {@code func_40071_a}: damage the entity (Floobs shrug off creature fire), affect the block, burst. */
    protected void onHit(MovingObjectPosition hit) {
        Entity entity = hit.entityHit;
        if (entity != null && !(entity instanceof EntityFloob && !(shootingEntity instanceof EntityPlayer))) {
            entity.attackEntityFrom(DamageSource.causeThrownDamage(this, shootingEntity), (float) damage);
        }

        affectBlock(hit);
        playSound(CreepsSounds.raygunSound, 0.2F, 1.0F / (rand.nextFloat() * 0.1F + 0.95F));
        setDead();
    }

    /** The block a hit lands on: the traced block, or for entity hits the cell the ray was about to enter. */
    protected void setHitBlock(MovingObjectPosition hit) {
        if (hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            xTile = hit.blockX;
            yTile = hit.blockY;
            zTile = hit.blockZ;
        } else {
            xTile = MathHelper.floor_double(posX + motionX);
            yTile = MathHelper.floor_double(boundingBox.minY + motionY);
            zTile = MathHelper.floor_double(posZ + motionZ);
        }
        inTile = worldObj.getBlock(xTile, yTile, zTile);
        inData = worldObj.getBlockMetadata(xTile, yTile, zTile);
    }

    /** True when a creature-fired shot may change blocks (the mobGriefing rule; players always may). */
    protected boolean mayGrief() {
        return shootingEntity instanceof EntityPlayer || GriefingConfig.creatureShots && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
    }

    /**
     * 1.2.5 ray block effects: ice melts (RayGunMelt), glass shatters and drops (RayGunFire), then the block has a
     * 1 in 5 chance to vanish (RayGunMelt) or else a 1 in 2 chance to burst into flame (RayGunFire).
     */
    protected void affectBlock(MovingObjectPosition hit) {
        setHitBlock(hit);
        Block block = inTile;
        if (block.getMaterial() == Material.air || block.getBlockHardness(worldObj, xTile, yTile, zTile) < 0.0F || !mayGrief()) {
            return;
        }

        if (block == Blocks.ice) {
            if (MoreCreepsConfig.rayGunMelt) {
                worldObj.setBlock(xTile, yTile, zTile, Blocks.flowing_water);
            }
            return;
        }
        if (block == Blocks.glass && MoreCreepsConfig.rayGunFire) {
            worldObj.func_147480_a(xTile, yTile, zTile, true);
            return;
        }
        if (MoreCreepsConfig.rayGunMelt && rand.nextInt(5) == 0) {
            worldObj.func_147480_a(xTile, yTile, zTile, MoreCreepsConfig.rayGunDropsBlocks);
        } else if (MoreCreepsConfig.rayGunFire && rand.nextInt(2) == 0) {
            if (MoreCreepsConfig.rayGunDropsBlocks) {
                block.dropBlockAsItem(worldObj, xTile, yTile, zTile, inData, 0);
            }
            worldObj.setBlock(xTile, yTile, zTile, Blocks.fire);
        }
    }

    /** 1.2.5 {@code blast()}: eight smoke puffs, a quarter of them in the second colour. Server side. */
    protected void blast() {
        int second = 0;
        for (int i = 0; i < 8; i++) {
            if (rand.nextInt(4) == 0) {
                second++;
            }
        }
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D, 7, 0.5F, 8 - second, 0.0F, 0.02F);
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D, 11, 0.5F, second, 0.0F, 0.02F);
    }

    /** Like 1.2.5 {@code A()}: every removal bursts ({@link #blast()}); the shooter reference is dropped. */
    @Override
    public void setDead() {
        if (!isDead && !worldObj.isRemote) {
            blast();
        }
        super.setDead();
        shootingEntity = null;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("xTile", xTile);
        compound.setInteger("yTile", yTile);
        compound.setInteger("zTile", zTile);
        String tileName = inTile == null ? null : Block.blockRegistry.getNameForObject(inTile);
        compound.setString("inTile", tileName == null ? "" : tileName);
        compound.setByte("inData", (byte) inData);
        compound.setByte("inGround", (byte) (inGround ? 1 : 0));
        compound.setDouble("damage", damage);
        compound.setDouble("AccelX", accelerationX);
        compound.setDouble("AccelY", accelerationY);
        compound.setDouble("AccelZ", accelerationZ);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        xTile = compound.getInteger("xTile");
        yTile = compound.getInteger("yTile");
        zTile = compound.getInteger("zTile");
        if (compound.hasKey("inTile", 8)) {
            inTile = Block.getBlockFromName(compound.getString("inTile"));
        } else {
            inTile = Block.getBlockById(compound.getByte("inTile") & 255);
        }
        inData = compound.getByte("inData") & 255;
        inGround = compound.getByte("inGround") == 1;
        if (compound.hasKey("damage", 99)) {
            damage = compound.getDouble("damage");
        }
        accelerationX = compound.getDouble("AccelX");
        accelerationY = compound.getDouble("AccelY");
        accelerationZ = compound.getDouble("AccelZ");
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    public double getDamage() {
        return damage;
    }

    public void setDamage(double damageIn) {
        damage = damageIn;
    }

    @Override
    public boolean canAttackWithItem() {
        return false;
    }

    @Override
    public float getShadowSize() {
        return 0.0F;
    }

    /** 1.2.5 rays glow: always drawn at full brightness. */
    @Override
    public float getBrightness(float partialTicks) {
        return 1.0F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partialTicks) {
        return 0xF000F0;
    }
}
