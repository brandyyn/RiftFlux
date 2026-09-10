package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pets.PetRosterService;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import java.util.List;
import java.util.UUID;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityMiniWorm
extends EntityLiving
implements IEntityAdditionalSpawnData {
    public int segNumber = 0;
    public EntityMiniWorm child = null;
    private int headEntityId = -1;
    private int parentEntityId = -1;
    private static final int BUFFER_SIZE = 6;
    Vec3[] positions = new Vec3[6];
    int bufferIndex = 0;
    int filledSlots = 0;
    Vec3 parentPos = null;
    private Vec3 smoothPos = null;
    private static final double SMOOTH_ALPHA = 0.4;
    static final float HITBOX = 0.5f;
    static final double SPACING = 0.25;
    private static final int MAX_SEGMENTS = 4;
    public static final double SPEED = 0.7;
    private static final double MAX_TURN = 0.35;
    private static final double SURFACE_SUBMERGE_FRAC = 0.3;
    public Vec3 velocity = null;
    public double horizAngle = 0.0;
    private Entity targetMob = null;
    private int targetCooldown = 0;
    private static final int TARGET_REFRESH = 15;
    private static final double TARGET_RANGE = 24.0;
    public float contactDamage = 15.0f;
    private static final float KB_HORIZONTAL = 0.6f;
    private static final float KB_VERTICAL = 0.3f;
    private static final int CONTACT_COOLDOWN = 10;
    private final IntOpenHashSet struckIds = new IntOpenHashSet();
    private static final int MAX_PIERCE = 5;
    private int pierceCount = 0;
    private final Int2IntOpenHashMap contactCooldowns = new Int2IntOpenHashMap();
    private int contactScanCooldown;
    private static final int LIFETIME = 100;
    private int lifetimeTicks = 100;
    public int launchTicks = 0;
    private static final int DEATH_TICKS_PER_SEG = 3;
    private int scheduledDeathTick = -1;
    private UUID shooterUuid;

    public int getSegNumber() {
        return this.segNumber;
    }

    public void initSegNumber(int n) {
        this.segNumber = n;
    }

    public void setShooter(EntityPlayer shooter) {
        this.shooterUuid = shooter.getUniqueID();
    }

    public EntityMiniWorm(World world) {
        super(world);
        this.setSize(0.5f, 0.5f);
        this.noClip = false;
        this.isImmuneToFire = true;
        this.ignoreFrustumCheck = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(1.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    private boolean isSolid(int x, int y, int z) {
        return this.worldObj.getBlock(x, y, z).getMaterial().isSolid();
    }

    private int getSurfaceY(int bx, int bz) {
        int startY;
        int hv = this.worldObj.getHeightValue(bx, bz);
        if (hv > 1) {
            return hv - 1;
        }
        for (int y = startY = Math.min(255, (int)Math.floor(this.posY) + 32); y >= 0; --y) {
            if (!this.isSolid(bx, y, bz)) continue;
            return y;
        }
        return (int)Math.floor(this.posY);
    }

    private double getBurrowTargetY() {
        int bx = (int)Math.floor(this.posX);
        int bz = (int)Math.floor(this.posZ);
        int surfaceTop = this.getSurfaceY(bx, bz);
        double surfaceBoundary = (double)surfaceTop + 1.0;
        double submergeDepth = 0.15;
        return surfaceBoundary - submergeDepth + 0.25;
    }

    private Vec3 findSlotAtSpacing() {
        if (this.filledSlots < 2) {
            return null;
        }
        int newestIdx = (this.bufferIndex - 1 + 6) % 6;
        if (this.positions[newestIdx] == null) {
            return null;
        }
        double cumDist = 0.0;
        int prev = newestIdx;
        int limit = Math.min(this.filledSlots - 1, 5);
        for (int step = 1; step <= limit; ++step) {
            int curr = (newestIdx - step + 6) % 6;
            Vec3 a = this.positions[prev];
            Vec3 b = this.positions[curr];
            if (a == null || b == null) break;
            double dx = a.xCoord - b.xCoord;
            double dy = a.yCoord - b.yCoord;
            double dz = a.zCoord - b.zCoord;
            if ((cumDist += Math.sqrt(dx * dx + dy * dy + dz * dz)) >= 0.25) {
                return b;
            }
            prev = curr;
        }
        return this.positions[this.bufferIndex % 6];
    }

    private void feedChild() {
        if (this.child == null) {
            return;
        }
        Vec3 target = this.findSlotAtSpacing();
        if (target == null) {
            return;
        }
        if (this.child.smoothPos == null) {
            this.child.smoothPos = target;
        } else {
            double a = 0.4;
            this.child.smoothPos = Vec3.createVectorHelper(this.child.smoothPos.xCoord + (target.xCoord - this.child.smoothPos.xCoord) * a, this.child.smoothPos.yCoord + (target.yCoord - this.child.smoothPos.yCoord) * a, this.child.smoothPos.zCoord + (target.zCoord - this.child.smoothPos.zCoord) * a);
        }
        if (this.child.isInvisible()) {
            this.child.setInvisible(false);
        }
        this.child.parentPos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        this.child.setPosition(this.child.smoothPos.xCoord, this.child.smoothPos.yCoord, this.child.smoothPos.zCoord);
        if (this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().func_151248_b(
                    this.child,
                    new S18PacketEntityTeleport(this.child));
        }
    }

    private void faceParent() {
        double dz;
        double dy;
        double dx;
        if (this.segNumber == 0 && this.velocity != null) {
            dx = this.velocity.xCoord;
            dy = this.velocity.yCoord;
            dz = this.velocity.zCoord;
        } else if (this.parentPos != null) {
            dx = this.parentPos.xCoord - this.posX;
            dy = this.parentPos.yCoord - this.posY;
            dz = this.parentPos.zCoord - this.posZ;
        } else {
            return;
        }
        double hd = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (hd < 1.0E-6 && Math.abs(dy) < 1.0E-6) {
            return;
        }
        this.rotationYaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        this.rotationPitch = (float)(-Math.atan2(dy, hd) * 180.0 / Math.PI);
        this.rotationYawHead = this.rotationYaw;
        this.renderYawOffset = this.rotationYaw;
    }

    @Override
    public void onUpdate() {
        Entity head;
        if (this.worldObj.isRemote && this.segNumber > 0) {
            this.lastTickPosX = this.posX;
            this.lastTickPosY = this.posY;
            this.lastTickPosZ = this.posZ;
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            this.prevRenderYawOffset = this.rotationYaw;
            this.renderYawOffset = this.rotationYaw;
            this.rotationYawHead = this.rotationYaw;
        }
        if (!this.worldObj.isRemote && this.segNumber > 0 && this.headEntityId != -1 && this.scheduledDeathTick == -1 && ((head = this.worldObj.getEntityByID(this.headEntityId)) == null || head.isDead)) {
            this.setDead();
            return;
        }
        if (!this.worldObj.isRemote && this.scheduledDeathTick != -1 && this.ticksExisted >= this.scheduledDeathTick) {
            this.worldObj.spawnParticle("smoke", this.posX, this.posY + (double)this.height * 0.5, this.posZ, 0.0, 0.05, 0.0);
            this.setDead();
            return;
        }
        if (!this.worldObj.isRemote && this.segNumber > 0 && this.scheduledDeathTick == -1 && this.ticksExisted % 20 == 0) {
            EntityMiniWorm parent = null;
            if (this.parentEntityId >= 0) {
                Entity entity = this.worldObj.getEntityByID(this.parentEntityId);
                if (entity instanceof EntityMiniWorm) {
                    parent = (EntityMiniWorm) entity;
                }
            }
            boolean hasLiveParent = parent != null
                    && !parent.isDead
                    && parent.child == this;
            if (!hasLiveParent) {
                List<EntityMiniWorm> nearbySegments = this.worldObj.getEntitiesWithinAABB(
                        EntityMiniWorm.class,
                        this.boundingBox.expand(32.0D, 32.0D, 32.0D)
                );
                for (EntityMiniWorm segment : nearbySegments) {
                    if (segment != this && !segment.isDead && segment.child == this) {
                        this.parentEntityId = segment.getEntityId();
                        hasLiveParent = true;
                        break;
                    }
                }
            }
            if (!hasLiveParent) {
                if (this.child != null) {
                    this.child.setDead();
                }
                this.setDead();
                return;
            }
        }
        super.onUpdate();
    }

    @Override
    public void onLivingUpdate() {
        this.fallDistance = 0.0f;
        this.motionY = 0.0;
        if (!this.worldObj.isRemote && this.segNumber == 0) {
            --this.lifetimeTicks;
            if (this.lifetimeTicks <= 0) {
                this.onDeath(DamageSource.generic);
                this.setDead();
                return;
            }
            if (this.launchTicks > 0) {
                --this.launchTicks;
                this.moveHead(this.velocity);
                this.horizAngle = Math.atan2(this.velocity.zCoord, this.velocity.xCoord);
            } else {
                if (this.targetCooldown <= 0) {
                    this.targetMob = this.findNearestTarget();
                    this.targetCooldown = 15;
                }
                --this.targetCooldown;
                if (this.velocity == null) {
                    this.velocity = Vec3.createVectorHelper(Math.cos(this.horizAngle) * 0.7, 0.0, Math.sin(this.horizAngle) * 0.7);
                }
                if (this.targetMob != null && !this.targetMob.isDead && this.canEntityBeSeen(this.targetMob)) {
                    double angleDiff;
                    double dx = this.targetMob.posX - this.posX;
                    double dz = this.targetMob.posZ - this.posZ;
                    double desiredAngle = Math.atan2(dz, dx);
                    for (angleDiff = desiredAngle - this.horizAngle; angleDiff > Math.PI; angleDiff -= Math.PI * 2) {
                    }
                    while (angleDiff < -Math.PI) {
                        angleDiff += Math.PI * 2;
                    }
                    this.horizAngle += Math.max(-0.35, Math.min(0.35, angleDiff));
                } else {
                    this.targetMob = null;
                    this.horizAngle += (Math.random() - 0.5) * 0.35;
                }
                double targetY = this.getBurrowTargetY();
                double dy = targetY - this.posY;
                double vertSpeed = Math.max(-0.7, Math.min(0.7, dy * 0.2));
                this.velocity = Vec3.createVectorHelper(Math.cos(this.horizAngle) * 0.7, vertSpeed, Math.sin(this.horizAngle) * 0.7);
                this.moveHead(this.velocity);
            }
        }
        if (!this.worldObj.isRemote) {
            this.positions[this.bufferIndex] = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
            this.bufferIndex = (this.bufferIndex + 1) % 6;
            if (this.filledSlots < 6) {
                ++this.filledSlots;
            }
            if (this.child != null && this.child.isDead) {
                this.child = null;
            }
            if (this.child == null && this.segNumber < 4) {
                Vec3 spawnPos = this.findSlotAtSpacing();
                if (spawnPos == null) {
                    spawnPos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
                }
                this.child = new EntityMiniWorm(this.worldObj);
                this.child.initSegNumber(this.segNumber + 1);
                this.child.headEntityId = this.segNumber == 0 ? this.getEntityId() : this.headEntityId;
                this.child.parentEntityId = this.getEntityId();
                this.child.shooterUuid = this.shooterUuid;
                for (int i = 0; i < 6; ++i) {
                    this.child.positions[i] = Vec3.createVectorHelper(spawnPos.xCoord, spawnPos.yCoord, spawnPos.zCoord);
                }
                this.child.bufferIndex = 0;
                this.child.filledSlots = 6;
                this.child.smoothPos = spawnPos;
                this.child.setPosition(spawnPos.xCoord, spawnPos.yCoord, spawnPos.zCoord);
                this.child.contactDamage = this.contactDamage;
                this.child.setInvisible(true);
                this.worldObj.spawnEntityInWorld(this.child);
            }
            this.faceParent();
            this.feedChild();
            ObjectIterator<Int2IntMap.Entry> it = this.contactCooldowns.int2IntEntrySet().fastIterator();
            while (it.hasNext()) {
                Int2IntMap.Entry e = it.next();
                if (e.getIntValue() <= 1) {
                    it.remove();
                    continue;
                }
                e.setValue(e.getIntValue() - 1);
            }
        }
        if (!this.worldObj.isRemote && this.contactScanCooldown <= 0) {
            double reach = (double)this.width * 0.8;
            List nearby = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(reach, reach, reach));
            for (Object obj : nearby) {
                Entity other = (Entity)obj;
                if (!this.isValidTarget(other)) continue;
                this.hitMob((EntityLivingBase)other);
            }
            this.contactScanCooldown = Math.max(1, ModConfig.invasionVoidWyrmContactScanIntervalTicks) - 1;
        } else if (!this.worldObj.isRemote) {
            --this.contactScanCooldown;
        }
        super.onLivingUpdate();
    }

    private void moveHead(Vec3 requestedVelocity) {
        this.moveEntity(requestedVelocity.xCoord, requestedVelocity.yCoord, requestedVelocity.zCoord);
        if (this.isCollidedHorizontally) {
            this.targetMob = null;
            this.targetCooldown = 0;
            this.horizAngle += Math.PI * (0.5 + this.rand.nextDouble());
        }
    }

    private void hitMob(EntityLivingBase other) {
        int id = other.getEntityId();
        if (this.contactCooldowns.containsKey(id)) {
            return;
        }
        if (this.segNumber == 0 && !this.struckIds.contains(id)) {
            this.struckIds.add(id);
            ++this.pierceCount;
        }
        other.attackEntityFrom(DamageSource.causeMobDamage(this), this.contactDamage);
        double dx = other.posX - this.posX;
        double dz = other.posZ - this.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist > 1.0E-6) {
            other.motionX += dx / dist * (double)0.6f;
            other.motionY += (double)0.3f;
            other.motionZ += dz / dist * (double)0.6f;
            other.velocityChanged = true;
        }
        this.contactCooldowns.put(id, 10);
        if (this.segNumber == 0 && this.pierceCount >= 5) {
            this.onDeath(DamageSource.generic);
            this.setDead();
        }
    }

    private Entity findNearestTarget() {
        double bestDist = 576.0;
        Entity best = null;
        List<EntityLivingBase> nearby = this.worldObj.getEntitiesWithinAABB(
                EntityLivingBase.class,
                this.boundingBox.expand(TARGET_RANGE, TARGET_RANGE, TARGET_RANGE)
        );
        for (EntityLivingBase e : nearby) {
            double d = this.getDistanceSqToEntity(e);
            if (!this.isValidTarget(e)
                    || d >= bestDist
                    || !this.canEntityBeSeen(e)) continue;
            bestDist = d;
            best = e;
        }
        return best;
    }

    private boolean isValidTarget(Entity e) {
        if (!(e instanceof EntityLivingBase)) {
            return false;
        }
        if (e.isDead) {
            return false;
        }
        if (e instanceof EntityPlayer) {
            return false;
        }
        if (e instanceof EntityMiniWorm) {
            return false;
        }
        return !this.isProtectedOwnedPet((EntityLivingBase)e);
    }

    private boolean isProtectedOwnedPet(EntityLivingBase entity) {
        if (!PetRosterService.isOwnedPet(entity)) {
            return false;
        }
        if (matchesEntityFilter(entity, ModConfig.invasionVoidSpitPetProtectionBlacklist)) {
            return false;
        }
        if (ModConfig.invasionVoidSpitPetProtectionWhitelist.length > 0
                && !matchesEntityFilter(entity, ModConfig.invasionVoidSpitPetProtectionWhitelist)) {
            return false;
        }
        if (ModConfig.invasionVoidSpitIgnoresAllOwnedPets) {
            return true;
        }
        return ModConfig.invasionVoidSpitIgnoresOwnerPets
                && this.shooterUuid != null
                && this.shooterUuid.equals(PetRosterService.getOwnerUuid(entity));
    }

    private static boolean matchesEntityFilter(Entity entity, String[] entries) {
        String registeredId = EntityList.getEntityString(entity);
        String simpleClassName = entity.getClass().getSimpleName();
        String fullClassName = entity.getClass().getName();
        for (String entry : entries) {
            if (CaseInsensitiveString.equals(entry, registeredId)
                    || CaseInsensitiveString.equals(entry, simpleClassName)
                    || CaseInsensitiveString.equals(entry, fullClassName)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void collideWithNearbyEntities() {
    }

    @Override
    protected void collideWithEntity(Entity other) {
    }

    @Override
    public void applyEntityCollision(Entity other) {
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean isInRangeToRenderDist(double distanceSq) {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void onDeath(DamageSource cause) {
        super.onDeath(cause);
        if (this.worldObj.isRemote || this.segNumber != 0) {
            return;
        }
        EntityMiniWorm seg = this.child;
        while (seg != null) {
            int delay = (4 - seg.segNumber) * 3;
            seg.scheduledDeathTick = seg.ticksExisted + delay;
            seg = seg.child;
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("segNumber", this.segNumber);
        tag.setInteger("headEntityId", this.headEntityId);
        tag.setInteger("parentEntityId", this.parentEntityId);
        tag.setInteger("lifetimeTicks", this.lifetimeTicks);
        tag.setInteger("launchTicks", this.launchTicks);
        tag.setFloat("contactDamage", this.contactDamage);
        tag.setInteger("pierceCount", this.pierceCount);
        tag.setDouble("horizAngle", this.horizAngle);
        if (this.shooterUuid != null) {
            tag.setString("shooterUuid", this.shooterUuid.toString());
        }
        if (this.velocity != null) {
            tag.setDouble("velX", this.velocity.xCoord);
            tag.setDouble("velY", this.velocity.yCoord);
            tag.setDouble("velZ", this.velocity.zCoord);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.segNumber = tag.getInteger("segNumber");
        this.headEntityId = tag.getInteger("headEntityId");
        this.parentEntityId = tag.hasKey("parentEntityId") ? tag.getInteger("parentEntityId") : -1;
        this.lifetimeTicks = tag.getInteger("lifetimeTicks");
        this.launchTicks = tag.getInteger("launchTicks");
        this.contactDamage = tag.getFloat("contactDamage");
        this.pierceCount = tag.getInteger("pierceCount");
        this.horizAngle = tag.getDouble("horizAngle");
        if (tag.hasKey("shooterUuid")) {
            try {
                this.shooterUuid = UUID.fromString(tag.getString("shooterUuid"));
            } catch (IllegalArgumentException ignored) {
                this.shooterUuid = null;
            }
        }
        if (tag.hasKey("velX")) {
            this.velocity = Vec3.createVectorHelper(tag.getDouble("velX"), tag.getDouble("velY"), tag.getDouble("velZ"));
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(this.segNumber);
        buffer.writeInt(this.headEntityId);
        buffer.writeFloat(this.contactDamage);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.segNumber = buffer.readUnsignedByte();
        this.headEntityId = buffer.readInt();
        this.contactDamage = buffer.readFloat();
    }
}
