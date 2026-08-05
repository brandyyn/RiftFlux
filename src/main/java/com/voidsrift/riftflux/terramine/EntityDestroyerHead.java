package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.ModConfig;
import invmod.common.entity.EntityIMLiving;
import invmod.common.nexus.TileEntityNexus;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.List;

public class EntityDestroyerHead extends EntityDestroyerBase implements IBossDisplayData {
    private static final ResourceLocation DESTROYER_HEAD_TEXTURE = new ResourceLocation("riftflux:textures/entities/destroyer/head.png");
    private static final ResourceLocation DESTROYER_HEAD_GOLD_TEXTURE = new ResourceLocation("riftflux:textures/entities/destroyer/headGold.png");
    private static final double TARGET_SEARCH_RANGE = 192.0D;
    private static final double UNLOAD_GUARD_RANGE = 36.0D;
    private static final double SURFACE_CLEARANCE = 4.0D;
    private static final int SWOOP_PERIOD_TICKS = 100;
    private static final double SWOOP_HORIZONTAL_RADIUS = 14.0D;
    private static final double SWOOP_VERTICAL_RADIUS = 6.0D;

    private boolean bodySpawned;
    private int spawnX;
    private int spawnY;
    private int spawnZ;
    private int noPlayerDespawnTicks;
    private int deathTicks;
    private int deathXpDropped;
    private int probeCooldown;
    private int aggroCooldown;
    private int movementPhaseTicks;
    private boolean wasNearGround;
    private int surfaceY = 60;
    private double swoopAxisX;
    private double swoopAxisZ;
    private boolean invasionBoss;
    private boolean invasionCompletionNotified;
    private int invasionNexusX;
    private int invasionNexusY;
    private int invasionNexusZ;
    private int invasionRadius;

    public EntityDestroyerHead(World world) {
        super(world);
        this.setSize(3.0F, 3.0F);
        this.experienceValue = Math.max(0, ModConfig.destroyerExperience);
        this.aggroCooldown = 60;
    }

    @Override
    public ResourceLocation getTexture() {
        return this.isArmored() ? DESTROYER_HEAD_GOLD_TEXTURE : DESTROYER_HEAD_TEXTURE;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        setBaseAttribute(SharedMonsterAttributes.maxHealth, Math.max(1.0D, ModConfig.destroyerHealth));
        setBaseAttribute(SharedMonsterAttributes.movementSpeed, 0.15D);
        setBaseAttribute(SharedMonsterAttributes.attackDamage, this.getContactDamage());
        setBaseAttribute(SharedMonsterAttributes.followRange, 192.0D);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        this.setUniqueWormId(this.rand.nextInt(Integer.MAX_VALUE));
        this.spawnX = MathHelper.floor_double(this.posX);
        this.spawnY = MathHelper.floor_double(this.posY);
        this.spawnZ = MathHelper.floor_double(this.posZ);
        this.surfaceY = this.findSurfaceY(this.posX, this.posZ, this.posY);
        this.wasNearGround = true;
        this.waypointX = this.spawnX - 30 + this.rand.nextInt(60);
        this.waypointY = this.surfaceY + SURFACE_CLEARANCE;
        this.waypointZ = this.spawnZ - 30 + this.rand.nextInt(60);
        this.aggroCooldown = 60;
        if (!this.worldObj.isRemote) {
            this.broadcast("You feel vibrations from deep below...");
        }
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void onLivingUpdate() {
        if (!this.worldObj.isRemote && !this.bodySpawned && this.ticksExisted > 1) {
            this.spawnBodySegments();
        }

        super.onLivingUpdate();

        if (this.getHealth() <= 0.0F) {
            return;
        }

        if (!this.worldObj.isRemote) {
            if (this.probeCooldown > 0) {
                this.probeCooldown--;
            }

            if (!this.invasionBoss && this.shouldDespawnForNoPlayers()) {
                int despawnDelay = Math.max(0, ModConfig.destroyerDespawnNoPlayerDelaySeconds) * 20;
                if (despawnDelay <= 0 || ++this.noPlayerDespawnTicks >= despawnDelay) {
                    this.broadcast("The Destroyer burrows away.");
                    this.killSegments();
                    this.setDead();
                    return;
                }
            } else {
                this.noPlayerDespawnTicks = 0;
            }

            if (this.aggroCooldown == 21) {
                this.broadcast("The Destroyer has awoken!");
            }

            EntityLivingBase candidate = this.findDestroyerTarget();
            if (candidate != null && this.aggroCooldown <= 0) {
                this.destroyerTarget = candidate;
                this.aggroCooldown = 20;
            } else if (!this.isValidDestroyerTarget(this.destroyerTarget, -1.0D)) {
                this.destroyerTarget = null;
                this.setAttackTarget(null);
            }
            if (this.aggroCooldown > -1000000) {
                --this.aggroCooldown;
            }

            this.keepFightNearTarget();
            this.updateHeadWaypoint();
            this.constrainInvasionFight();
            boolean canFire = this.destroyerTarget != null
                    && this.getDistanceSqToEntity(this.destroyerTarget) < this.getLaserRange() * this.getLaserRange()
                    && this.canSeeTarget(this.destroyerTarget);
            if (this.updateLaserAttackCounter(canFire, 10, Math.max(0, ModConfig.destroyerHeadLaserCooldownTicks - 10))) {
                this.shootDestroyerLaser(
                        this.destroyerTarget,
                        Math.max(0.0F, ModConfig.destroyerHeadLaserDamage),
                        2.5F,
                        2.0F,
                        true
                );
                this.maybeSpawnProbe();
            }
        }

        this.steerHeadTowardWaypoint();
    }

    public void spawnBodySegments() {
        if (this.worldObj.isRemote || this.bodySpawned) {
            return;
        }
        this.bodySpawned = true;

        int count = MathHelper.clamp_int(ModConfig.destroyerSegmentCount, 1, 160);
        Entity previous = this;
        for (int i = 0; i < count; i++) {
            EntityDestroyerBody body = new EntityDestroyerBody(this.worldObj);
            body.setUniqueWormId(this.getUniqueWormId());
            body.setPartId(i);
            body.setFollowedEntity(previous);
            body.setLocationAndAngles(
                    this.posX,
                    this.posY,
                    this.posZ,
                    this.rotationYaw,
                    this.rotationPitch
            );
            body.motionX = this.motionX;
            body.motionY = this.motionY;
            body.motionZ = this.motionZ;
            this.worldObj.spawnEntityInWorld(body);
            previous = body;
        }
    }
    private void updateHeadWaypoint() {
        EntityLivingBase target = this.destroyerTarget;
        if (target != null && this.getDistanceSqToEntity(target) < TARGET_SEARCH_RANGE * TARGET_SEARCH_RANGE) {
            this.surfaceY = this.findSurfaceY(target.posX, target.posZ, target.posY);
            double diveDepth = Math.max(1.0D, ModConfig.destroyerDiveDepth);
            double burrowWaypointY = Math.max(2.0D, this.surfaceY - diveDepth);

            if (this.wasNearGround) {
                if (this.swoopAxisX * this.swoopAxisX + this.swoopAxisZ * this.swoopAxisZ < 0.5D) {
                    this.chooseSwoopAxis(target);
                }
                double phase = this.movementPhaseTicks * Math.PI * 2.0D / SWOOP_PERIOD_TICKS;
                double horizontalOffset = Math.cos(phase) * SWOOP_HORIZONTAL_RADIUS;
                double lowestArcY = Math.max(this.surfaceY + 3.0D, target.posY + 3.0D);
                this.waypointX = target.posX + this.swoopAxisX * horizontalOffset;
                this.waypointY = lowestArcY + SWOOP_VERTICAL_RADIUS
                        + Math.sin(phase) * SWOOP_VERTICAL_RADIUS;
                this.waypointZ = target.posZ + this.swoopAxisZ * horizontalOffset;
                ++this.movementPhaseTicks;
                if (this.movementPhaseTicks >= Math.max(40, ModConfig.destroyerDiveCycleTicks)) {
                    this.wasNearGround = false;
                    this.movementPhaseTicks = 0;
                    this.waypointX = target.posX;
                    this.waypointY = burrowWaypointY;
                    this.waypointZ = target.posZ;
                    this.motionY = Math.min(this.motionY, -0.2D);
                }
            } else {
                this.waypointX = target.posX;
                this.waypointY = burrowWaypointY;
                this.waypointZ = target.posZ;
                ++this.movementPhaseTicks;
                int maximumDiveTicks = Math.max(40, MathHelper.ceiling_double_int(diveDepth * 5.0D));
                if (this.posY <= burrowWaypointY + 2.0D || this.movementPhaseTicks >= maximumDiveTicks) {
                    this.wasNearGround = true;
                    this.movementPhaseTicks = 0;
                    this.chooseSwoopAxis(target);
                    this.waypointY = Math.max(this.surfaceY + 8.0D, target.posY + 8.0D);
                    this.motionY = Math.max(this.motionY, 0.4D);
                }
            }
            return;
        }

        // No nearby target: stop any dive and patrol above local terrain.
        this.wasNearGround = true;
        this.movementPhaseTicks = 0;
        if (target != null) {
            this.waypointX = target.posX;
            this.waypointZ = target.posZ;
            this.surfaceY = this.findSurfaceY(target.posX, target.posZ, target.posY);
            this.waypointY = Math.max(this.surfaceY + SURFACE_CLEARANCE, target.posY + 2.0D);
            return;
        }

        if (this.courseChangeCooldown <= 0 || this.getDistanceSq(this.waypointX, this.waypointY, this.waypointZ) < 16.0D) {
            int wanderRadius = this.invasionBoss ? Math.max(4, Math.min(30, this.invasionRadius - 2)) : 30;
            this.waypointX = this.spawnX - wanderRadius + this.rand.nextInt(wanderRadius * 2);
            this.waypointZ = this.spawnZ - wanderRadius + this.rand.nextInt(wanderRadius * 2);
            this.surfaceY = this.findSurfaceY(this.waypointX, this.waypointZ, this.spawnY);
            this.waypointY = this.surfaceY + SURFACE_CLEARANCE + this.rand.nextInt(5);
        }
        if (this.posY < this.surfaceY + 1.0D) {
            this.motionY = Math.max(this.motionY, 0.3D);
        }
    }

    private void chooseSwoopAxis(EntityLivingBase target) {
        double dx = this.posX - target.posX;
        double dz = this.posZ - target.posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (distance < 0.01D) {
            double angle = this.rand.nextDouble() * Math.PI * 2.0D;
            this.swoopAxisX = Math.cos(angle);
            this.swoopAxisZ = Math.sin(angle);
        } else {
            this.swoopAxisX = dx / distance;
            this.swoopAxisZ = dz / distance;
        }
    }

    private void steerHeadTowardWaypoint() {
        double dx = this.waypointX - this.posX;
        double dy = this.waypointY - this.posY;
        double dz = this.waypointZ - this.posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
        if (distance < 0.001D) {
            this.motionX *= 0.8D;
            this.motionY *= 0.8D;
            this.motionZ *= 0.8D;
        } else {
            double speed = this.wasNearGround ? 0.62D : 0.78D;
            double response = this.isCourseTraversable() ? 0.24D : 0.18D;
            if (this.destroyerTarget != null) {
                double targetDistanceSq = this.getDistanceSqToEntity(this.destroyerTarget);
                if (targetDistanceSq > UNLOAD_GUARD_RANGE * UNLOAD_GUARD_RANGE) {
                    dx = this.destroyerTarget.posX - this.posX;
                    dy = this.destroyerTarget.posY + 6.0D - this.posY;
                    dz = this.destroyerTarget.posZ - this.posZ;
                    distance = Math.max(0.001D, MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz));
                    speed = 0.9D;
                    response = 0.35D;
                }
            }
            double desiredX = dx / distance * speed;
            double desiredY = dy / distance * speed;
            double desiredZ = dz / distance * speed;
            this.motionX += (desiredX - this.motionX) * response;
            this.motionY += (desiredY - this.motionY) * response;
            this.motionZ += (desiredZ - this.motionZ) * response;
        }

        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.99D;
        this.motionY *= 0.99D;
        this.motionZ *= 0.99D;
        this.updateRotationFromMotion();
    }

    private int findSurfaceY(double x, double z, double fallbackY) {
        int blockX = MathHelper.floor_double(x);
        int blockZ = MathHelper.floor_double(z);
        int height = this.worldObj.getHeightValue(blockX, blockZ);
        int maximum = Math.max(3, this.worldObj.getActualHeight() - 4);
        if (height <= 1 || height >= maximum) {
            height = MathHelper.floor_double(fallbackY);
        }
        return MathHelper.clamp_int(height, 2, maximum);
    }

    private EntityLivingBase findDestroyerTarget() {
        EntityPlayer player = this.findNearestPlayerIncludingCreative(TARGET_SEARCH_RANGE);
        if (player != null) {
            this.setAttackTarget(player);
            return player;
        }

        EntityLivingBase current = this.getAttackTarget();
        if (this.isValidDestroyerTarget(current, -1.0D)) {
            return current;
        }

        if (this.isValidDestroyerTarget(this.destroyerTarget, -1.0D)) {
            return this.destroyerTarget;
        }

        return null;
    }

    private boolean isValidDestroyerTarget(EntityLivingBase target, double range) {
        return target != null
                && !target.isDead
                && target.getHealth() > 0.0F
                && !(target instanceof EntityDestroyerBase)
                && !(target instanceof EntityDestroyerProbe)
                && (!this.invasionBoss || target instanceof EntityPlayer && this.isInsideInvasionArea(target))
                && (range <= 0.0D || this.getDistanceSqToEntity(target) <= range * range);
    }

    private EntityPlayer findNearestPlayerIncludingCreative(double range) {
        double bestDistance = range * range;
        EntityPlayer best = null;
        for (Object obj : this.worldObj.playerEntities) {
            if (!(obj instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) obj;
            if (player.isDead || player.getHealth() <= 0.0F) {
                continue;
            }
            if (this.invasionBoss && !this.isInsideInvasionArea(player)) {
                continue;
            }
            double distance = this.getDistanceSqToEntity(player);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }

    private void keepFightNearTarget() {
        EntityLivingBase target = this.destroyerTarget;
        if (!this.isValidDestroyerTarget(target, -1.0D)) {
            return;
        }

        double guardRange = Math.max(32.0D, UNLOAD_GUARD_RANGE);
        if (this.getDistanceSqToEntity(target) <= guardRange * guardRange) {
            return;
        }

        this.wasNearGround = true;
        this.movementPhaseTicks = 0;
        this.waypointX = target.posX;
        this.waypointY = target.posY;
        this.waypointZ = target.posZ;
        double dx = target.posX - this.posX;
        double dy = target.posY - this.posY;
        double dz = target.posZ - this.posZ;
        double distance = Math.max(1.0D, MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz));
        this.motionX += dx / distance * 0.18D;
        this.motionY += dy / distance * 0.18D;
        this.motionZ += dz / distance * 0.18D;
    }

    private void constrainInvasionFight() {
        if (!this.invasionBoss) {
            return;
        }

        double radius = Math.max(16.0D, this.invasionRadius);
        double minY = Math.max(3.0D, this.invasionNexusY - 40.0D);
        double maxY = this.invasionNexusY + 40.0D;
        this.waypointY = Math.max(minY, Math.min(maxY, this.waypointY));

        double waypointDx = this.waypointX - (this.invasionNexusX + 0.5D);
        double waypointDz = this.waypointZ - (this.invasionNexusZ + 0.5D);
        double waypointDistance = MathHelper.sqrt_double(waypointDx * waypointDx + waypointDz * waypointDz);
        if (waypointDistance > radius) {
            this.waypointX = this.invasionNexusX + 0.5D + waypointDx / waypointDistance * radius;
            this.waypointZ = this.invasionNexusZ + 0.5D + waypointDz / waypointDistance * radius;
        }

        double dx = this.posX - (this.invasionNexusX + 0.5D);
        double dz = this.posZ - (this.invasionNexusZ + 0.5D);
        double distance = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (distance > radius || this.posY < minY || this.posY > maxY) {
            double clampedRadius = Math.max(1.0D, radius - 2.0D);
            double horizontalScale = distance > radius ? clampedRadius / distance : 1.0D;
            this.setPosition(
                    this.invasionNexusX + 0.5D + dx * horizontalScale,
                    Math.max(minY, Math.min(maxY, this.posY)),
                    this.invasionNexusZ + 0.5D + dz * horizontalScale
            );
            this.motionX *= 0.25D;
            this.motionZ *= 0.25D;
        }
    }

    private boolean isInsideInvasionArea(EntityLivingBase entity) {
        double dx = entity.posX - (this.invasionNexusX + 0.5D);
        double dz = entity.posZ - (this.invasionNexusZ + 0.5D);
        double radius = Math.max(16.0D, this.invasionRadius);
        return dx * dx + dz * dz <= radius * radius
                && entity.posY >= this.invasionNexusY - 40.0D
                && entity.posY <= this.invasionNexusY + 40.0D;
    }

    private void maybeSpawnProbe() {
        if (!ModConfig.destroyerProbesEnabled || this.probeCooldown > 0 || this.rand.nextInt(Math.max(1, ModConfig.destroyerProbeChance)) != 0) {
            return;
        }

        EntityDestroyerProbe probe = new EntityDestroyerProbe(this.worldObj);
        probe.setSpawnerWormId(this.getUniqueWormId());
        probe.setTarget(this.destroyerTarget);
        probe.setLocationAndAngles(this.posX, this.posY + 1.0D, this.posZ, this.rotationYaw, this.rotationPitch);
        this.worldObj.spawnEntityInWorld(probe);
        this.probeCooldown = Math.max(0, ModConfig.destroyerProbeCooldownTicks);
    }


    public void startSpawnEggFight(EntityLivingBase target) {
        this.wasNearGround = true;
        this.surfaceY = this.findSurfaceY(
                target == null ? this.posX : target.posX,
                target == null ? this.posZ : target.posZ,
                target == null ? this.posY : target.posY
        );
        this.movementPhaseTicks = 0;
        this.aggroCooldown = 0;
        if (target != null && !target.isDead) {
            this.destroyerTarget = target;
            this.setAttackTarget(target);
            this.chooseSwoopAxis(target);
            this.waypointX = target.posX;
            this.waypointY = Math.max(this.surfaceY + SURFACE_CLEARANCE, target.posY + 2.0D);
            this.waypointZ = target.posZ;
        } else {
            this.waypointX = this.posX;
            this.waypointY = this.surfaceY + SURFACE_CLEARANCE;
            this.waypointZ = this.posZ;
        }
        if (this.posY < this.surfaceY + 1.0D) {
            this.motionY = Math.max(this.motionY, 0.4D);
        }
    }

    public EntityLivingBase getDestroyerTarget() {
        return this.destroyerTarget;
    }

    public void bindToInvasionNexus(int nexusX, int nexusY, int nexusZ, int radius) {
        this.invasionBoss = true;
        this.invasionNexusX = nexusX;
        this.invasionNexusY = nexusY;
        this.invasionNexusZ = nexusZ;
        this.invasionRadius = Math.max(16, radius);
        this.spawnX = nexusX;
        this.spawnY = nexusY;
        this.spawnZ = nexusZ;
        this.surfaceY = this.findSurfaceY(nexusX + 0.5D, nexusZ + 0.5D, nexusY);
        this.wasNearGround = true;
        this.movementPhaseTicks = 0;
        this.waypointY = this.surfaceY + SURFACE_CLEARANCE;
        if (this.posY < this.surfaceY + 1.0D) {
            this.motionY = Math.max(this.motionY, 0.4D);
        }
    }

    public boolean isInvasionBossFor(int nexusX, int nexusY, int nexusZ) {
        return this.invasionBoss
                && this.invasionNexusX == nexusX
                && this.invasionNexusY == nexusY
                && this.invasionNexusZ == nexusZ;
    }

    public boolean isInvasionBoss() {
        return this.invasionBoss;
    }

    public boolean isWithinInvasionArea(EntityLivingBase entity) {
        return !this.invasionBoss || this.isInsideInvasionArea(entity);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == null || this.isEntityInvulnerable()) {
            return false;
        }
        Entity direct = source.getSourceOfDamage();
        Entity attacker = source.getEntity();
        if (direct instanceof EntityDestroyerBase || attacker instanceof EntityDestroyerBase || direct instanceof EntityDestroyerProbe) {
            return false;
        }
        if (this.invasionBoss && (direct instanceof EntityIMLiving || attacker instanceof EntityIMLiving)) {
            return false;
        }
        if (source.isProjectile()) {
            amount *= this.isArmored() ? 0.35F : 0.6F;
            this.hurtResistantTime = 0;
        }
        return super.attackEntityFrom(source, amount);
    }

    public boolean isArmored() {
        return this.getHealth() <= Math.max(0.0F, ModConfig.destroyerArmoredHealthThreshold);
    }

    @Override
    protected void updateArmoredFlag() {
        this.setArmoredFlag(this.isArmored());
    }

    @Override
    protected boolean attackDestroyerTarget(EntityLivingBase target, float damage) {
        float scaledDamage = Math.max(0.0F, ModConfig.destroyerHeadContactDamage)
                + target.getHealth() * Math.max(0.0F, ModConfig.destroyerHeadContactHealthPercent);
        return super.attackDestroyerTarget(target, scaledDamage);
    }

    @Override
    protected float getContactDamage() {
        return Math.max(0.0F, ModConfig.destroyerHeadContactDamage);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        TerrariaContent.dropConfiguredDestroyerLoot(this, this.rand);
        if (this.rand.nextBoolean()) {
            this.entityDropItem(new ItemStack(Items.redstone, 8 + this.rand.nextInt(9)), 0.0F);
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.worldObj.isRemote && this.invasionBoss && !this.invasionCompletionNotified) {
            this.invasionCompletionNotified = true;
            if (this.worldObj.getTileEntity(this.invasionNexusX, this.invasionNexusY, this.invasionNexusZ) instanceof TileEntityNexus) {
                ((TileEntityNexus) this.worldObj.getTileEntity(
                        this.invasionNexusX,
                        this.invasionNexusY,
                        this.invasionNexusZ
                )).onFinalBossKilled(this);
            }
        }
    }

    @Override
    protected void onDeathUpdate() {
        ++this.deathTicks;
        if (this.deathTicks >= 20 && this.deathTicks <= 80 && this.deathTicks % 5 == 0) {
            this.worldObj.spawnParticle(
                    "hugeexplosion",
                    this.posX + (this.rand.nextDouble() - 0.5D) * 5.0D,
                    this.posY + this.rand.nextDouble() * 3.0D,
                    this.posZ + (this.rand.nextDouble() - 0.5D) * 5.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );
            if (!this.worldObj.isRemote) {
                this.worldObj.playAuxSFX(1018, (int) this.posX, (int) this.posY, (int) this.posZ, 0);
                int totalXp = Math.max(0, ModConfig.destroyerExperience);
                int targetDropped = totalXp * Math.min(this.deathTicks, 80) / 80;
                int toDrop = targetDropped - this.deathXpDropped;
                if (toDrop > 0) {
                    this.deathXpDropped += toDrop;
                    this.dropXp(toDrop);
                }
            }
        }

        this.moveEntity(0.0D, 0.08D, 0.0D);
        this.rotationYaw += 30.0F;
        this.renderYawOffset = this.rotationYaw;

        if (this.deathTicks == 80 && !this.worldObj.isRemote) {
            this.killSegments();
            int remainingXp = Math.max(0, ModConfig.destroyerExperience) - this.deathXpDropped;
            if (remainingXp > 0) {
                this.dropXp(remainingXp);
            }
            this.setDead();
        }
    }

    private void dropXp(int amount) {
        int xp = amount;
        while (xp > 0) {
            int split = EntityXPOrb.getXPSplit(xp);
            xp -= split;
            this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, split));
        }
    }

    private void killSegments() {
        List parts = this.worldObj.getEntitiesWithinAABB(EntityDestroyerBase.class, this.boundingBox.expand(256.0D, 256.0D, 256.0D));
        for (Object obj : parts) {
            EntityDestroyerBase part = (EntityDestroyerBase) obj;
            if (part != this && part.getUniqueWormId() == this.getUniqueWormId()) {
                part.setDead();
            }
        }
    }

    private boolean shouldDespawnForNoPlayers() {
        double radius = Math.max(16.0D, Math.max(1, ModConfig.destroyerDespawnNoPlayerChunkRadius) * 16.0D);
        if (this.isValidDestroyerTarget(this.destroyerTarget, radius)) {
            return false;
        }
        return this.findNearestPlayerIncludingCreative(radius) == null;
    }

    private void broadcast(String message) {
        for (Object obj : this.worldObj.playerEntities) {
            if (obj instanceof EntityPlayer) {
                ((EntityPlayer) obj).addChatMessage(new ChatComponentText(message));
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("BodySpawned", this.bodySpawned);
        tag.setInteger("WormID", this.getUniqueWormId());
        tag.setInteger("SpawnX", this.spawnX);
        tag.setInteger("SpawnY", this.spawnY);
        tag.setInteger("SpawnZ", this.spawnZ);
        tag.setInteger("AggroCD", this.aggroCooldown);
        tag.setBoolean("WasNearGround", this.wasNearGround);
        tag.setInteger("SurfaceY", this.surfaceY);
        tag.setInteger("MovementPhaseTicks", this.movementPhaseTicks);
        tag.setBoolean("InvasionBoss", this.invasionBoss);
        tag.setInteger("InvasionNexusX", this.invasionNexusX);
        tag.setInteger("InvasionNexusY", this.invasionNexusY);
        tag.setInteger("InvasionNexusZ", this.invasionNexusZ);
        tag.setInteger("InvasionRadius", this.invasionRadius);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.bodySpawned = tag.getBoolean("BodySpawned");
        this.setUniqueWormId(tag.getInteger("WormID"));
        this.spawnX = tag.getInteger("SpawnX");
        this.spawnY = tag.getInteger("SpawnY");
        this.spawnZ = tag.getInteger("SpawnZ");
        this.aggroCooldown = tag.getInteger("AggroCD");
        this.wasNearGround = tag.getBoolean("WasNearGround");
        this.surfaceY = tag.hasKey("SurfaceY") ? tag.getInteger("SurfaceY") : 60;
        this.movementPhaseTicks = tag.getInteger("MovementPhaseTicks");
        this.invasionBoss = tag.getBoolean("InvasionBoss");
        this.invasionNexusX = tag.getInteger("InvasionNexusX");
        this.invasionNexusY = tag.getInteger("InvasionNexusY");
        this.invasionNexusZ = tag.getInteger("InvasionNexusZ");
        this.invasionRadius = tag.getInteger("InvasionRadius");
    }

    @Override
    protected void despawnEntity() {
    }
}
