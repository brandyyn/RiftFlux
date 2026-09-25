package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityDemonEye extends EntityMob implements IEntitySyncData {
    private static final double PLAYER_TARGET_RANGE = 32.0D;
    private static final double PLAYER_FLIGHT_SPEED = 0.52D;
    private static final int PLAYER_ATTACK_COOLDOWN_TICKS = 36;
    private static final int PLAYER_RETREAT_TICKS = 24;
    private ChunkCoordinates currentFlightTarget;
    private byte batFlags;
    private int playerAttackCooldown;
    private int playerRetreatTicks;
    private EntityPlayer orbitPlayer;
    private int playerOrbitTicks;
    private double orbitAngle;
    private double orbitRadius;
    private double orbitHeight;
    private double orbitAngularSpeed;
    private double orbitVerticalPhase;
    private double orbitVerticalSpeed;
    private double ambientAltitude;
    private boolean ambientFlightInitialized;

    public EntityDemonEye(World world) {
        super(world);
        this.setSize(0.75F, 0.75F);
        this.setIsBatHanging(true);
        this.experienceValue = 8;
        this.isImmuneToFire = false;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    @Override
    protected float getSoundVolume() {
        return 1.0F;
    }

    @Override
    protected float getSoundPitch() {
        return super.getSoundPitch() * 0.95F;
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return "mob.zombie.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.zombie.death";
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity entity) {
    }

    @Override
    protected void collideWithNearbyEntities() {
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(Math.max(1.0D, ModConfig.demonEyeHealth));
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
    }

    public boolean getIsBatHanging() {
        return (this.batFlags & 1) != 0;
    }

    public void setIsBatHanging(boolean hanging) {
        byte flags = this.batFlags;
        if (hanging) {
            flags = (byte) (flags | 1);
        } else {
            flags = (byte) (flags & 0xFFFFFFFE);
        }
        if (this.batFlags != flags) {
            this.batFlags = flags;
            EntitySyncHelper.sync(this);
        }
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote && this.worldObj.isDaytime() && !this.worldObj.isRaining()
                && this.worldObj.canBlockSeeTheSky(
                MathHelper.floor_double(this.posX),
                MathHelper.floor_double(this.posY),
                MathHelper.floor_double(this.posZ)
        )) {
            this.setFire(8);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.getIsBatHanging()) {
            this.motionZ = 0.0D;
            this.motionY = 0.0D;
            this.motionX = 0.0D;
            this.posY = MathHelper.floor_double(this.posY) + 1.0D - this.height;
        }
        DemonEyeFlightOrientation.update(this);
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        // Demon Eyes are airborne mobs.  Bypass vanilla ground travel/gravity so the
        // vertical steering from the flight AI is retained instead of being pulled down.
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.93D;
        this.motionY *= 0.93D;
        this.motionZ *= 0.93D;
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();

        if (this.playerAttackCooldown > 0) {
            this.playerAttackCooldown--;
        }
        if (this.playerRetreatTicks > 0) {
            this.playerRetreatTicks--;
        }

        if (this.getIsBatHanging()) {
            if (!this.worldObj.getBlock(MathHelper.floor_double(this.posX), (int) this.posY + 1, MathHelper.floor_double(this.posZ)).isNormalCube()) {
                this.setIsBatHanging(false);
                this.worldObj.playAuxSFXAtEntity(null, 1015, (int) this.posX, (int) this.posY, (int) this.posZ, 0);
            } else {
                if (this.rand.nextInt(200) == 0) {
                    this.rotationYawHead = this.rand.nextInt(360);
                }
                if (this.worldObj.getClosestPlayerToEntity(this, ModConfig.demonEyeUnhangRange) != null) {
                    this.setIsBatHanging(false);
                    this.worldObj.playAuxSFXAtEntity(null, 1015, (int) this.posX, (int) this.posY, (int) this.posZ, 0);
                }
            }
        } else {
            EntityLivingBase target = this.getAttackTarget();
            if (!isTargetablePlayer(target)
                    || this.getDistanceSqToEntity(target) > PLAYER_TARGET_RANGE * PLAYER_TARGET_RANGE) {
                target = this.worldObj.getClosestVulnerablePlayerToEntity(this, PLAYER_TARGET_RANGE);
                this.setAttackTarget(target);
            }

            if (isTargetablePlayer(target)) {
                EntityPlayer player = (EntityPlayer) target;
                if (this.orbitPlayer != player) {
                    this.beginPlayerOrbit(player);
                }

                if (this.playerAttackCooldown <= 0 && this.playerRetreatTicks <= 0) {
                    if (this.playerOrbitTicks > 0) {
                        this.playerOrbitTicks--;
                        this.flyAroundPlayer(player);
                        return;
                    }

                    this.flyToward(target);
                    return;
                }

                this.flyAwayFrom(target);
                return;
            }

            this.orbitPlayer = null;
            this.playerOrbitTicks = 0;
            if (!(this.currentFlightTarget == null || this.worldObj.isAirBlock(this.currentFlightTarget.posX, this.currentFlightTarget.posY, this.currentFlightTarget.posZ) && this.currentFlightTarget.posY >= 1)) {
                this.currentFlightTarget = null;
            }

            if (this.currentFlightTarget == null || this.rand.nextInt(30) == 0 || this.currentFlightTarget.getDistanceSquared((int) this.posX, (int) this.posY, (int) this.posZ) < 4.0F) {
                if (!this.ambientFlightInitialized) {
                    this.ambientAltitude = Math.max(8.0D, this.posY + 2.0D);
                    this.ambientFlightInitialized = true;
                }
                this.ambientAltitude += (this.rand.nextDouble() - 0.5D) * 0.8D;
                this.ambientAltitude = Math.max(8.0D, Math.min(240.0D, this.ambientAltitude));
                this.currentFlightTarget = new ChunkCoordinates(
                        (int) this.posX + this.rand.nextInt(7) - this.rand.nextInt(7),
                        MathHelper.floor_double(this.ambientAltitude + this.rand.nextInt(7) - 3.0D),
                        (int) this.posZ + this.rand.nextInt(7) - this.rand.nextInt(7)
                );
            }

            double d0 = this.currentFlightTarget.posX + 0.5D - this.posX;
            double d1 = this.currentFlightTarget.posY + 0.1D - this.posY;
            double d2 = this.currentFlightTarget.posZ + 0.5D - this.posZ;
            this.motionX += (Math.signum(d0) * 0.5D - this.motionX) * 0.1D;
            this.motionY += (Math.signum(d1) * 0.7D - this.motionY) * 0.1D;
            this.motionZ += (Math.signum(d2) * 0.5D - this.motionZ) * 0.1D;
            float f = (float) (Math.atan2(this.motionZ, this.motionX) * 180.0D / Math.PI) - 90.0F;
            float f1 = MathHelper.wrapAngleTo180_float(f - this.rotationYaw);
            this.moveForward = 0.5F;
            this.rotationYaw += f1;

            if (this.rand.nextInt(100) == 0 && this.worldObj.getBlock(MathHelper.floor_double(this.posX), (int) this.posY + 1, MathHelper.floor_double(this.posZ)).isNormalCube()) {
                this.setIsBatHanging(true);
            }
        }
    }

    private void beginPlayerOrbit(EntityPlayer player) {
        this.orbitPlayer = player;
        this.playerOrbitTicks = 30 + this.rand.nextInt(41);
        this.orbitAngle = this.rand.nextDouble() * Math.PI * 2.0D;
        this.orbitRadius = 6.0D + this.rand.nextDouble() * 5.0D;
        this.orbitHeight = 4.0D + this.rand.nextDouble() * 5.0D;
        this.orbitAngularSpeed = (0.035D + this.rand.nextDouble() * 0.045D) * (this.rand.nextBoolean() ? 1.0D : -1.0D);
        this.orbitVerticalPhase = this.rand.nextDouble() * Math.PI * 2.0D;
        this.orbitVerticalSpeed = 0.045D + this.rand.nextDouble() * 0.04D;
        this.currentFlightTarget = null;
    }

    private void flyAroundPlayer(EntityPlayer player) {
        this.orbitAngle += this.orbitAngularSpeed;
        this.orbitVerticalPhase += this.orbitVerticalSpeed;
        double radius = this.orbitRadius + Math.sin(this.orbitVerticalPhase * 0.7D) * 1.5D;
        double x = player.posX + Math.cos(this.orbitAngle) * radius;
        double z = player.posZ + Math.sin(this.orbitAngle) * radius;
        double y = player.posY + player.height * 0.5D + this.orbitHeight + Math.sin(this.orbitVerticalPhase) * 1.75D;
        this.flyToPoint(x, y, z, 0.12D);
    }

    private void flyToward(EntityLivingBase target) {
        double dx = target.posX - this.posX;
        double dy = target.posY + target.height * 0.5D - this.posY;
        double dz = target.posZ - this.posZ;
        this.flyToPoint(this.posX + dx, this.posY + dy, this.posZ + dz, 0.18D);
    }

    private void flyToPoint(double targetX, double targetY, double targetZ, double steeringFactor) {
        double dx = targetX - this.posX;
        double dy = targetY - this.posY;
        double dz = targetZ - this.posZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 0.001D) {
            return;
        }

        double desiredX = dx / distance * PLAYER_FLIGHT_SPEED;
        double desiredY = dy / distance * PLAYER_FLIGHT_SPEED;
        double desiredZ = dz / distance * PLAYER_FLIGHT_SPEED;
        this.motionX += (desiredX - this.motionX) * steeringFactor;
        this.motionY += (desiredY - this.motionY) * steeringFactor;
        this.motionZ += (desiredZ - this.motionZ) * steeringFactor;
        float yaw = (float) (Math.atan2(this.motionZ, this.motionX) * 180.0D / Math.PI) - 90.0F;
        this.rotationYaw += MathHelper.wrapAngleTo180_float(yaw - this.rotationYaw) * 0.35F;
        this.renderYawOffset = this.rotationYaw;
        double horizontalSpeed = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
        this.rotationPitch = (float) -(Math.atan2(this.motionY, horizontalSpeed) * 180.0D / Math.PI);
    }

    private void flyAwayFrom(EntityLivingBase target) {
        double dx = this.posX - target.posX;
        double dy = this.posY - (target.posY + target.height * 0.5D) + 0.35D;
        double dz = this.posZ - target.posZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 0.001D) {
            dx = this.rand.nextDouble() - 0.5D;
            dy = 0.25D;
            dz = this.rand.nextDouble() - 0.5D;
            distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

        double desiredX = dx / distance * PLAYER_FLIGHT_SPEED;
        double desiredY = dy / distance * PLAYER_FLIGHT_SPEED;
        double desiredZ = dz / distance * PLAYER_FLIGHT_SPEED;
        this.motionX += (desiredX - this.motionX) * 0.24D;
        this.motionY += (desiredY - this.motionY) * 0.24D;
        this.motionZ += (desiredZ - this.motionZ) * 0.24D;

        float yaw = (float) (Math.atan2(this.motionZ, this.motionX) * 180.0D / Math.PI) - 90.0F;
        double horizontalSpeed = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
        this.rotationYaw += MathHelper.wrapAngleTo180_float(yaw - this.rotationYaw) * 0.35F;
        this.renderYawOffset = this.rotationYaw;
        this.rotationPitch = (float) -(Math.atan2(this.motionY, horizontalSpeed) * 180.0D / Math.PI);
    }

    private static boolean isTargetablePlayer(EntityLivingBase target) {
        return target instanceof EntityPlayer
                && !target.isDead
                && target.isEntityAlive()
                && !((EntityPlayer) target).capabilities.disableDamage
                && !((EntityPlayer) target).capabilities.isCreativeMode;
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (canDamagePlayer()
                && !player.capabilities.disableDamage
                && !player.capabilities.isCreativeMode
                && this.playerAttackCooldown <= 0
                && this.playerRetreatTicks <= 0) {
            int attackStrength = 3;
            if (canEntityBeSeen(player)
                    && getDistanceSqToEntity(player) < 0.6D * attackStrength * 0.6D * attackStrength
                    ) {
                if (player.attackEntityFrom(DamageSource.causeMobDamage(this), getAttackStrength())) {
                    playSound("mob.attack", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
                }
                this.playerAttackCooldown = PLAYER_ATTACK_COOLDOWN_TICKS;
                this.playerRetreatTicks = PLAYER_RETREAT_TICKS;
                this.playerOrbitTicks = 30 + this.rand.nextInt(41);
                this.setAttackTarget(player);
                this.kickAwayFrom(player);
            }
        }
    }

    private void kickAwayFrom(EntityLivingBase target) {
        double dx = this.posX - target.posX;
        double dy = this.posY - (target.posY + target.height * 0.5D) + 0.35D;
        double dz = this.posZ - target.posZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 0.001D) {
            dx = this.rand.nextDouble() - 0.5D;
            dy = 0.25D;
            dz = this.rand.nextDouble() - 0.5D;
            distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

        double retreatSpeed = PLAYER_FLIGHT_SPEED * 1.35D;
        this.motionX = dx / distance * retreatSpeed;
        this.motionY = dy / distance * retreatSpeed;
        this.motionZ = dz / distance * retreatSpeed;
    }

    protected int getAttackStrength() {
        return 4;
    }

    protected boolean canDamagePlayer() {
        return true;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void fall(float distance) {
    }

    @Override
    protected void updateFallState(double y, boolean onGround) {
    }

    @Override
    public boolean doesEntityNotTriggerPressurePlate() {
        return true;
    }

    @Override
    protected Item getDropItem() {
        return TerrariaContent.lens;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (ModConfig.demonEyeDropsRequirePlayerKill && !recentlyHit) {
            return;
        }

        float lensChance = clampChance(ModConfig.lensDropChance);
        if (this.rand.nextFloat() <= lensChance) {
            this.dropItem(TerrariaContent.lens, 1);
        }

        float blackLensChance = clampChance(ModConfig.blackLensDropChance);
        if (this.rand.nextFloat() <= blackLensChance) {
            this.dropItem(TerrariaContent.blackLens, 1);
        }
    }

    private static float clampChance(float chance) {
        if (chance < 0.0F) {
            return 0.0F;
        }
        if (chance > 1.0F) {
            return 1.0F;
        }
        return chance;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.isEntityInvulnerable()) {
            return false;
        }
        if (!this.worldObj.isRemote && this.getIsBatHanging()) {
            this.setIsBatHanging(false);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.batFlags = nbt.getByte("BatFlags");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("BatFlags", this.batFlags);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (this.worldObj.isDaytime()) {
            return false;
        }
        return super.getCanSpawnHere();
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        tag.setByte("BatFlags", this.batFlags);
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        this.batFlags = tag.getByte("BatFlags");
    }
}
