package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import invmod.common.mod_Invasion;
import invmod.common.nexus.TileEntityNexus;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ForgeChunkManager;

public class EntityWormSegment
extends EntityLiving
implements IBossDisplayData, IEntityAdditionalSpawnData {
    public int segNumber;
    public EntityWormSegment child;
    EntityWormSegment parent;
    private int spitCooldown = 0;
    private int biteCooldown = 0;
    private int biteStreamTicks = 0;
    private static final float LASER_FIRE_CHANCE = 0.15f;
    private static final double EYE_MODEL_X = 0.0;
    private static final double EYE_MODEL_Y = 16.0;
    private static final double EYE_MODEL_Z_POS = 11.0;
    private static final double EYE_MODEL_Z_NEG = -9.0;
    private EntityWormLaser activeLaser = null;
    private int groundedStreak = 10;
    private static final int LAUNCH_EDGE_GROUNDED_TICKS = 10;
    private int blinkTimer = 0;
    private int blinkHoldTimer = 0;
    private boolean blinking;
    private static final int BLINK_INTERVAL_MIN = 40;
    private static final int BLINK_INTERVAL_MAX = 120;
    private static final int BLINK_HOLD_TICKS = 10;
    public float roll = 0.0f;
    public float prevRoll = 0.0f;
    private static final float MAX_ROLL = 35.0f;
    private static final float FULL_BANK_YAW_RATE_DEG = (float)Math.toDegrees(0.02333333333333333);
    private static final float ROLL_SMOOTHING = 0.15f;
    private static final int BUFFER_SIZE = 64;
    Vec3[] positions = new Vec3[64];
    int bufferIndex = 0;
    int filledSlots = 0;
    Vec3 parentPos = null;
    private Vec3 smoothPos = null;
    private static final double SMOOTH_ALPHA = 0.35;
    public Vec3 velocity = null;
    public double horizAngle = 0.0;
    public EntityPlayer targetPlayer = null;
    private HopState hopState = HopState.BURROWING;
    private int airTicks = 0;
    private int diveTicks = 0;
    private int hopCooldown = 100;
    public static final float HITBOX_HEIGHT = 10.0f;
    public static final double SURFACE_SUBMERGE_FRAC = 0.5;
    static final double SEGMENT_SPACING = 10.0;
    private static final double REBUILD_SPIRAL_RADIUS = 20.0;
    private static final double REBUILD_SPIRAL_DESCENT = 2.5;
    private static final double REBUILD_MIN_Y = 10.0;
    private static final double BURROW_SPEED = 0.35;
    private static final double LAUNCH_SPEED = 1.2;
    private static final double HORIZ_BOOST = 0.9;
    private static final double GRAVITY = 0.04;
    private static final double DIVE_SPEED = 0.55;
    private static final double MIN_TURN_RADIUS = 15.0;
    private static final double MAX_TURN = 0.02333333333333333;
    private static final double AIR_TURN_RADIUS_MULT = 2.0;
    private static final double LAUNCH_RANGE = 6.0;
    private static final int HOP_COOLDOWN = 240;
    private static final int AIR_TIMEOUT = 80;
    private static final int DIVE_DURATION = 40;
    private static final double BITE_RANGE = 8.0;
    private static final double BITE_ANGLE = 35.0;
    private static final int BITE_PER_TICK = 2;
    private static final int BITE_STREAM_MIN = 5;
    private static final int BITE_STREAM_MAX = 20;
    private static final float BITE_SPREAD_DEG = 30.0f;
    private static final int BITE_COOLDOWN = 120;
    private static final int SPIT_FIRE_CHANCE = 5;
    private static final int SPIT_COOLDOWN_MIN = 20;
    private static final int SPIT_COOLDOWN_RANGE = 40;
    private static final double BITE_SPIT_SPEED_MIN = 1.4;
    private static final double BITE_SPIT_SPEED_RANGE = 0.3;
    private static final float BODY_CONTACT_DAMAGE = 30.5f;
    private static final float HEAD_CONTACT_DAMAGE = 60.0f;
    private static final int CONTACT_COOLDOWN = 20;
    private static final float BODY_CONTACT_KB = 0.8f;
    private static final float HEAD_CONTACT_KB = 3.6f;
    private static final float CONTACT_KB_VERTICAL = 0.95f;
    private static final int SURFACE_CLEARANCE = 16;
    private static final int DEATH_TICKS_PER_SEG = 1;
    private int scheduledDeathTick = -1;
    private static final int TARGET_REFRESH = 20;
    private int targetCooldown = 0;
    static final int MAX_SEGMENTS = 45;
    private final Int2IntOpenHashMap contactCooldowns = new Int2IntOpenHashMap();
    private boolean invasionBoss;
    private boolean invasionCompletionNotified;
    private int invasionNexusX;
    private int invasionNexusY;
    private int invasionNexusZ;
    private static String voidGodBossBarName;
    private static WeakReference<World> clientHeadsWorld;
    private static final ArrayList<EntityWormSegment> CLIENT_ACTIVE_HEADS = new ArrayList<EntityWormSegment>(2);
    private final List<ForgeChunkManager.Ticket> voidWyrmChunkTickets = new ArrayList<ForgeChunkManager.Ticket>();

    private static void syncClientHeadWorld(World world) {
        World tracked = clientHeadsWorld == null ? null : clientHeadsWorld.get();
        if (tracked != world) {
            CLIENT_ACTIVE_HEADS.clear();
            clientHeadsWorld = world == null ? null : new WeakReference<World>(world);
        }
    }

    private void registerClientHeadIfNeeded() {
        if (this.worldObj == null || !this.worldObj.isRemote || this.segNumber != 0 || this.isDead) {
            return;
        }
        syncClientHeadWorld(this.worldObj);
        for (int i = 0, n = CLIENT_ACTIVE_HEADS.size(); i < n; i++) {
            if (CLIENT_ACTIVE_HEADS.get(i) == this) {
                return;
            }
        }
        CLIENT_ACTIVE_HEADS.add(this);
    }

    private void unregisterClientHead() {
        for (int i = CLIENT_ACTIVE_HEADS.size() - 1; i >= 0; i--) {
            if (CLIENT_ACTIVE_HEADS.get(i) == this) {
                CLIENT_ACTIVE_HEADS.remove(i);
            }
        }
    }

    public static EntityWormSegment findClosestClientHead(World world, Entity player, double maxRange, double maxYDelta) {
        if (world == null || player == null || !world.isRemote) {
            return null;
        }
        World tracked = clientHeadsWorld == null ? null : clientHeadsWorld.get();
        if (tracked != world) {
            if (tracked != null) {
                CLIENT_ACTIVE_HEADS.clear();
                clientHeadsWorld = null;
            }
            return null;
        }
        if (CLIENT_ACTIVE_HEADS.isEmpty()) {
            return null;
        }
        double maxDistSq = maxRange * maxRange;
        EntityWormSegment closest = null;
        double closestDist = Double.MAX_VALUE;
        for (int i = CLIENT_ACTIVE_HEADS.size() - 1; i >= 0; i--) {
            EntityWormSegment seg = CLIENT_ACTIVE_HEADS.get(i);
            if (seg == null || seg.isDead || seg.worldObj != world || seg.segNumber != 0) {
                CLIENT_ACTIVE_HEADS.remove(i);
                continue;
            }
            if (seg.getHealth() <= 0.0F || Math.abs(seg.posY - player.posY) > maxYDelta) {
                continue;
            }
            double distSq = seg.getDistanceSqToEntity(player);
            if (distSq <= maxDistSq && distSq < closestDist) {
                closestDist = distSq;
                closest = seg;
            }
        }
        return closest;
    }

    private boolean isMouthSegment() {
        return this.segNumber > 0 && this.segNumber % 2 == 1;
    }

    private boolean isEyeSegment() {
        return this.segNumber > 0 && this.segNumber % 2 == 0;
    }

    public boolean isMouthSegmentPublic() {
        return this.isMouthSegment();
    }

    public boolean isEyeSegmentPublic() {
        return this.isEyeSegment();
    }

    public Vec3 getEyeSocketOffset(boolean positiveZEye, float yawDeg, float pitchDeg, float rollDeg) {
        double[] offset = new double[3];
        this.getEyeSocketOffset(positiveZEye, yawDeg, pitchDeg, rollDeg, offset);
        return Vec3.createVectorHelper(offset[0], offset[1], offset[2]);
    }

    /** Fills a caller-owned buffer so renderers can avoid a Vec3 allocation per laser frame. */
    public void getEyeSocketOffset(boolean positiveZEye, float yawDeg, float pitchDeg, float rollDeg, double[] output) {
        double s = 0.0625 * (double)this.width;
        double px = 0.0 * s;
        double py = 16.0 * s;
        double pz = (positiveZEye ? 11.0 : -9.0) * s;
        double a = Math.toRadians(180.0 - (double)MathHelper.wrapAngleTo180_float(yawDeg) + 90.0);
        double b = Math.toRadians(-pitchDeg);
        double c = Math.toRadians((double)(-rollDeg) * 0.5);
        double cosC = Math.cos(c);
        double sinC = Math.sin(c);
        double x1 = px;
        double y1 = py * cosC - pz * sinC;
        double z1 = py * sinC + pz * cosC;
        double cosB = Math.cos(b);
        double sinB = Math.sin(b);
        double x2 = x1 * cosB - y1 * sinB;
        double y2 = x1 * sinB + y1 * cosB;
        double z2 = z1;
        double cosA = Math.cos(a);
        double sinA = Math.sin(a);
        double x3 = x2 * cosA + z2 * sinA;
        double y3 = y2;
        double z3 = -x2 * sinA + z2 * cosA;
        output[0] = x3;
        output[1] = y3 - 5.0;
        output[2] = z3;
    }

    public void setBlinking(boolean val) {
        this.blinking = val;
    }

    public boolean isBlinking() {
        return this.blinking;
    }

    public EntityWormSegment(World world) {
        this(world, null);
    }

    public EntityWormSegment(World world, EntityWormSegment parentSegment) {
        super(world);
        this.parent = parentSegment;
        this.setSize(10.0f, 10.0f);
        this.noClip = true;
        this.isImmuneToFire = true;
        this.setHealth(ModConfig.invasionVoidWyrmHealth);
    }

    @Override
    public String getCommandSenderName() {
        return this.segNumber == 0 ? getVoidGodBossBarName() : super.getCommandSenderName();
    }

    private static String getVoidGodBossBarName() {
        if (voidGodBossBarName == null) {
            voidGodBossBarName = EnumChatFormatting.GOLD
                    + StatCollector.translateToLocal("entity.riftflux.VoidGodCosmicWish.name");
        }
        return voidGodBossBarName;
    }

    public static void invalidateBossBarName() {
        voidGodBossBarName = null;
    }

    public static boolean isVoidGodBossBarName(String name) {
        return getVoidGodBossBarName().equals(name);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
                .setBaseValue(ModConfig.invasionVoidWyrmHealth);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    public void initAirborne() {
        this.hopState = HopState.AIRBORNE;
        this.airTicks = 80;
    }

    private boolean tickBodyLifecycle() {
        if (this.worldObj.isRemote || this.segNumber == 0) {
            return false;
        }
        if (this.scheduledDeathTick != -1) {
            if (this.ticksExisted >= this.scheduledDeathTick) {
                this.worldObj.newExplosion(this, this.posX, this.posY + (double)this.height * 0.5, this.posZ, 0.0f, false, false);
                this.setDead();
                return true;
            }
            return false;
        }
        if (this.parent == null || this.parent.isDead) {
            this.setDead();
            return true;
        }
        return false;
    }

    private void rebuildChainIfNeeded() {
        if (this.scheduledDeathTick != -1) {
            return;
        }
        if (this.child != null && this.child.isDead) {
            this.child = null;
        }
        if (this.child != null || this.segNumber >= 45) {
            return;
        }
        Vec3 anchor = this.findSlotAtSpacing();
        if (anchor == null) {
            anchor = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        }
        double theta = this.rand.nextDouble() * Math.PI * 2.0;
        double winding = this.rand.nextBoolean() ? 1.0 : -1.0;
        double centreX = anchor.xCoord - 20.0 * Math.cos(theta);
        double centreZ = anchor.zCoord - 20.0 * Math.sin(theta);
        double curY = Math.max(10.0, anchor.yCoord);
        Vec3 lastValid = anchor;
        EntityWormSegment prev = this;
        EntityWormSegment firstNewSeg = null;
        for (int s = this.segNumber + 1; s <= 45; ++s) {
            Vec3 spawnAt;
            double targetY = Math.max(10.0, curY - 2.5);
            double stepDy = curY - targetY;
            double chord = Math.sqrt(Math.max(1.0, 100.0 - stepDy * stepDy));
            curY = targetY;
            double candX = centreX + 20.0 * Math.cos(theta += winding * 2.0 * Math.asin(Math.min(1.0, chord / 40.0)));
            double candZ = centreZ + 20.0 * Math.sin(theta);
            double candY = curY;
            int bx = MathHelper.floor_double(candX);
            int bz = MathHelper.floor_double(candZ);
            if (!this.worldObj.getChunkProvider().chunkExists(bx >> 4, bz >> 4) || candY - 5.0 < 0.0) {
                spawnAt = lastValid;
            } else {
                int surfaceTop = this.getSurfaceY(bx, bz);
                double surfaceCap = (double)surfaceTop + 1.0 - 5.0 + 5.0;
                candY = Math.min(candY, surfaceCap);
                candY = Math.max(candY, 10.0);
                lastValid = spawnAt = Vec3.createVectorHelper(candX, candY, candZ);
            }
            EntityWormSegment seg = new EntityWormSegment(this.worldObj, prev);
            seg.segNumber = s;
            for (int i = 0; i < 64; ++i) {
                seg.positions[i] = Vec3.createVectorHelper(spawnAt.xCoord, spawnAt.yCoord, spawnAt.zCoord);
            }
            seg.bufferIndex = 0;
            seg.filledSlots = 64;
            seg.smoothPos = spawnAt;
            seg.setPosition(spawnAt.xCoord, spawnAt.yCoord, spawnAt.zCoord);
            prev.child = seg;
            if (firstNewSeg == null) {
                firstNewSeg = seg;
            }
            prev = seg;
        }
        EntityWormSegment cur = firstNewSeg;
        EntityWormSegment lastSpawned = this;
        while (cur != null) {
            if (this.worldObj.spawnEntityInWorld(cur)) {
                lastSpawned = cur;
                cur = cur.child;
                continue;
            }
            lastSpawned.child = null;
            break;
        }
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        if (this.segNumber > 0) {
            return false;
        }
        return super.writeToNBTOptional(tag);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    private boolean isSolid(int x, int y, int z) {
        return this.worldObj.getBlock(x, y, z).getMaterial().isSolid();
    }

    boolean isSegmentAirborne() {
        int bz;
        int by;
        int bx = (int)Math.floor(this.posX);
        return !this.isSolid(bx, by = (int)Math.floor(this.posY), bz = (int)Math.floor(this.posZ)) && !this.isSolid(bx, by - 1, bz);
    }

    private boolean isNearSurface() {
        int bx = (int)Math.floor(this.posX);
        int by = (int)Math.floor(this.posY);
        int bz = (int)Math.floor(this.posZ);
        for (int i = 10; i <= 16; ++i) {
            if (!this.isSolid(bx, by + i, bz)) continue;
            return false;
        }
        return true;
    }

    private boolean hasReEnteredGround() {
        return this.isSolid((int)Math.floor(this.posX), (int)Math.floor(this.posY), (int)Math.floor(this.posZ));
    }

    private int getSurfaceY(int bx, int bz) {
        int startY;
        int hv = this.worldObj.getHeightValue(bx, bz);
        if (hv > 1) {
            return hv - 1;
        }
        for (int y = startY = Math.min(255, (int)Math.floor(this.posY) + 64); y >= 0; --y) {
            if (!this.isSolid(bx, y, bz)) continue;
            return y;
        }
        return (int)Math.floor(this.posY);
    }

    private double getBurrowTargetY() {
        int bx = (int)Math.floor(this.posX);
        int bz = (int)Math.floor(this.posZ);
        int surfaceTopBlock = this.getSurfaceY(bx, bz);
        double surfaceBoundary = (double)surfaceTopBlock + 1.0;
        double submergeDepth = 5.0;
        return surfaceBoundary - submergeDepth + 5.0;
    }

    private Vec3 findSlotAtSpacing() {
        if (this.filledSlots < 2) {
            return null;
        }
        int newestIdx = (this.bufferIndex - 1 + 64) % 64;
        if (this.positions[newestIdx] == null) {
            return null;
        }
        double cumDist = 0.0;
        int prev = newestIdx;
        int limit = Math.min(this.filledSlots - 1, 63);
        for (int step = 1; step <= limit; ++step) {
            int curr = (newestIdx - step + 64) % 64;
            Vec3 a = this.positions[prev];
            Vec3 b = this.positions[curr];
            if (a == null || b == null) break;
            double ddx = a.xCoord - b.xCoord;
            double ddy = a.yCoord - b.yCoord;
            double ddz = a.zCoord - b.zCoord;
            if ((cumDist += Math.sqrt(ddx * ddx + ddy * ddy + ddz * ddz)) >= 10.0) {
                return b;
            }
            prev = curr;
        }
        return this.positions[this.bufferIndex % 64];
    }

    private void feedChild() {
        if (this.child == null || this.child.isDead) {
            return;
        }
        Vec3 target = this.findSlotAtSpacing();
        if (target == null) {
            return;
        }
        if (this.child.smoothPos == null) {
            this.child.smoothPos = target;
        } else {
            double a = 0.35;
            this.child.smoothPos = Vec3.createVectorHelper(this.child.smoothPos.xCoord + (target.xCoord - this.child.smoothPos.xCoord) * a, this.child.smoothPos.yCoord + (target.yCoord - this.child.smoothPos.yCoord) * a, this.child.smoothPos.zCoord + (target.zCoord - this.child.smoothPos.zCoord) * a);
        }
        this.child.parentPos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        this.child.setPosition(this.child.smoothPos.xCoord, this.child.smoothPos.yCoord, this.child.smoothPos.zCoord);
        if (this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().func_151248_b(this.child, new S18PacketEntityTeleport(this.child));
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
        float yawDelta = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
        float rollTarget = -35.0f * (yawDelta / FULL_BANK_YAW_RATE_DEG);
        rollTarget = Math.max(-35.0f, Math.min(35.0f, rollTarget));
        this.roll += (rollTarget - this.roll) * 0.15f;
    }

    private void normalizeRotation() {
        while (this.rotationYaw - this.prevRotationYaw < -180.0f) {
            this.prevRotationYaw -= 360.0f;
        }
        while (this.rotationYaw - this.prevRotationYaw >= 180.0f) {
            this.prevRotationYaw += 360.0f;
        }
        while (this.rotationPitch - this.prevRotationPitch < -180.0f) {
            this.prevRotationPitch -= 360.0f;
        }
        while (this.rotationPitch - this.prevRotationPitch >= 180.0f) {
            this.prevRotationPitch += 360.0f;
        }
    }

    @Override
    public void onUpdate() {
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
        this.prevRoll = this.roll;
        if (this.tickBodyLifecycle()) {
            return;
        }
        if (this.worldObj.isRemote && this.segNumber == 0) {
            BossStatus.setBossStatus(this, false);
        }
        super.onUpdate();
        if (this.worldObj.isRemote) {
            float yawDelta = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
            float rollTarget = Math.max(-MAX_ROLL, Math.min(MAX_ROLL,
                    -MAX_ROLL * yawDelta / FULL_BANK_YAW_RATE_DEG));
            this.roll += (rollTarget - this.roll) * ROLL_SMOOTHING;
        }
        this.normalizeRotation();
    }

    @Override
    public void onLivingUpdate() {
        this.fallDistance = 0.0f;
        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
        if (this.worldObj.isRemote) {
            if (this.segNumber == 0) {
                BossStatus.setBossStatus(this, false);
            }
        }
        if (!this.worldObj.isRemote && this.segNumber == 0) {
            double dz;
            if (this.invasionBoss && this.ticksExisted % 5 == 0) {
                VoidWyrmChunkLoader.refresh(this);
            }
            if (this.targetCooldown <= 0) {
                this.targetPlayer = this.findPursuitTarget();
                this.targetCooldown = 20;
            }
            --this.targetCooldown;
            if (this.velocity == null) {
                if (this.targetPlayer != null) {
                    double dx = this.targetPlayer.posX - this.posX;
                    dz = this.targetPlayer.posZ - this.posZ;
                    this.horizAngle = Math.atan2(dz, dx);
                }
                this.velocity = Vec3.createVectorHelper(Math.cos(this.horizAngle) * 0.35, 0.0, Math.sin(this.horizAngle) * 0.35);
            }
            switch (this.hopState) {
                case BURROWING: {
                    if (this.targetPlayer != null) {
                        double angleDiff;
                        double dx = this.targetPlayer.posX - this.posX;
                        dz = this.targetPlayer.posZ - this.posZ;
                        double desiredAngle = Math.atan2(dz, dx);
                        for (angleDiff = desiredAngle - this.horizAngle; angleDiff > Math.PI; angleDiff -= Math.PI * 2) {
                        }
                        while (angleDiff < -Math.PI) {
                            angleDiff += Math.PI * 2;
                        }
                        this.horizAngle += Math.max(-0.02333333333333333, Math.min(0.02333333333333333, angleDiff));
                        double targetY = this.getBurrowTargetY();
                        double dy = targetY - this.posY;
                        double vertSpeed = Math.max(-0.35, Math.min(0.35, dy * 0.15));
                        this.velocity = Vec3.createVectorHelper(Math.cos(this.horizAngle) * 0.35, vertSpeed, Math.sin(this.horizAngle) * 0.35);
                        double horizDist = Math.sqrt(dx * dx + dz * dz);
                        if (this.hopCooldown <= 0 && horizDist < 6.0 && this.isNearSurface()) {
                            this.velocity = Vec3.createVectorHelper(Math.cos(this.horizAngle) * 0.9, 1.2, Math.sin(this.horizAngle) * 0.9);
                            this.airTicks = 80;
                            this.hopState = HopState.AIRBORNE;
                            break;
                        }
                        double bearingDiff = Math.toDegrees(Math.abs(desiredAngle - this.horizAngle));
                        if (bearingDiff > 180.0) {
                            bearingDiff = 360.0 - bearingDiff;
                        }
                        if (this.biteCooldown <= 0 && this.biteStreamTicks <= 0 && horizDist < 8.0 && bearingDiff < 35.0) {
                            this.biteStreamTicks = 5 + this.rand.nextInt(16);
                            this.worldObj.playSoundAtEntity(this, "mob.slime.attack", 1.5f, 0.7f + this.rand.nextFloat() * 0.3f);
                        }
                        if (this.biteStreamTicks > 0) {
                            int scanY;
                            --this.biteStreamTicks;
                            int bx = (int)Math.floor(this.posX);
                            int bz = (int)Math.floor(this.posZ);
                            for (scanY = (int)Math.floor(this.posY); scanY < 255 && this.isSolid(bx, scanY, bz); ++scanY) {
                            }
                            double originY = Math.max(this.posY + (double)this.height * 0.5, (double)scanY + 0.2);
                            double lateralOffset = (this.rand.nextDouble() * 2.0 - 1.0) * ((double)this.width * 0.5);
                            double perpX = -Math.sin(this.horizAngle) * lateralOffset;
                            double perpZ = Math.cos(this.horizAngle) * lateralOffset;
                            double originX = this.posX + Math.cos(this.horizAngle) * ((double)this.width * 0.5) + perpX;
                            double originZ = this.posZ + Math.sin(this.horizAngle) * ((double)this.width * 0.5) + perpZ;
                            for (int i = 0; i < 2; ++i) {
                                EntityWyrmSpit spit = new EntityWyrmSpit(this.worldObj, this);
                                double jitterX = (this.rand.nextDouble() * 2.0 - 1.0) * (double)this.width * 0.3;
                                double jitterZ = (this.rand.nextDouble() * 2.0 - 1.0) * (double)this.width * 0.3;
                                spit.setPosition(originX + jitterX, originY, originZ + jitterZ);
                                double ddx = this.targetPlayer.posX - (originX + jitterX);
                                double ddz = this.targetPlayer.posZ - (originZ + jitterZ);
                                double flatDist = Math.sqrt(ddx * ddx + ddz * ddz);
                                double basePitch = Math.atan2(this.targetPlayer.posY + (double)this.targetPlayer.getEyeHeight() - originY, flatDist);
                                double spreadYaw = (this.rand.nextFloat() * 2.0f - 1.0f) * 30.0f;
                                double spreadPitch = (this.rand.nextFloat() * 2.0f - 1.0f) * 30.0f;
                                double yawRad = this.horizAngle + Math.toRadians(spreadYaw);
                                double pitchRad = basePitch + Math.toRadians(spreadPitch);
                                double cosP = Math.cos(pitchRad);
                                double spitDx = Math.cos(yawRad) * cosP;
                                double spitDy = Math.sin(pitchRad);
                                double spitDz = Math.sin(yawRad) * cosP;
                                double len = Math.sqrt(spitDx * spitDx + spitDy * spitDy + spitDz * spitDz);
                                double spd = 1.4 + this.rand.nextDouble() * 0.3;
                                spit.motionX = spitDx / len * spd;
                                spit.motionY = spitDy / len * spd;
                                spit.motionZ = spitDz / len * spd;
                                this.worldObj.spawnEntityInWorld(spit);
                            }
                            if (this.biteStreamTicks % 20 == 0) {
                                this.worldObj.playSoundAtEntity(this, "mob.slime.attack", 1.0f, 0.7f + this.rand.nextFloat() * 0.3f);
                            }
                            if (this.biteStreamTicks <= 0) {
                                this.biteCooldown = 120;
                            }
                        }
                        this.biteCooldown = Math.max(0, this.biteCooldown - 1);
                    } else {
                        this.horizAngle += (Math.random() - 0.5) * 0.02333333333333333;
                        double targetY = this.getBurrowTargetY();
                        double dy = targetY - this.posY;
                        double vertSpeed = Math.max(-0.35, Math.min(0.35, dy * 0.15));
                        this.velocity = Vec3.createVectorHelper(Math.cos(this.horizAngle) * 0.35, vertSpeed, Math.sin(this.horizAngle) * 0.35);
                    }
                    this.hopCooldown = Math.max(0, this.hopCooldown - 1);
                    break;
                }
                case AIRBORNE: {
                    boolean pastApex;
                    double horizSpeed;
                    double vy = this.velocity.yCoord - 0.04;
                    double vx = this.velocity.xCoord;
                    double vz = this.velocity.zCoord;
                    if (this.targetPlayer != null && (horizSpeed = Math.sqrt(vx * vx + vz * vz)) > 1.0E-6) {
                        double angleDiff;
                        double desiredAngle = Math.atan2(this.targetPlayer.posZ - this.posZ, this.targetPlayer.posX - this.posX);
                        for (angleDiff = desiredAngle - this.horizAngle; angleDiff > Math.PI; angleDiff -= Math.PI * 2) {
                        }
                        while (angleDiff < -Math.PI) {
                            angleDiff += Math.PI * 2;
                        }
                        double maxTurnAir = horizSpeed / 30.0;
                        this.horizAngle += Math.max(-maxTurnAir, Math.min(maxTurnAir, angleDiff));
                        vx = Math.cos(this.horizAngle) * horizSpeed;
                        vz = Math.sin(this.horizAngle) * horizSpeed;
                    }
                    this.velocity = Vec3.createVectorHelper(vx, vy, vz);
                    --this.airTicks;
                    boolean bl = pastApex = this.velocity.yCoord < 0.0;
                    if ((!pastApex || !this.hasReEnteredGround()) && this.airTicks > 0) break;
                    this.diveTicks = 40;
                    this.hopState = HopState.DIVING;
                    break;
                }
                case DIVING: {
                    double progress = 1.0 - (double)this.diveTicks / 40.0;
                    double targetY = this.getBurrowTargetY() - 3.0;
                    double dy = targetY - this.posY;
                    double diveVert = -0.55 * (1.0 - progress);
                    double trackVert = Math.max(-0.35, Math.min(0.35, dy * 0.15));
                    double vertSpeed = diveVert + trackVert * progress;
                    this.velocity = Vec3.createVectorHelper(Math.cos(this.horizAngle) * 0.35, vertSpeed, Math.sin(this.horizAngle) * 0.35);
                    --this.diveTicks;
                    if (this.diveTicks > 0) break;
                    this.hopState = HopState.BURROWING;
                    this.hopCooldown = 240 + (int)(Math.random() * 60.0);
                    break;
                }
            }
            this.setPosition(this.posX + this.velocity.xCoord, this.posY + this.velocity.yCoord, this.posZ + this.velocity.zCoord);
            this.noClip = true;
        }
        if (!this.worldObj.isRemote) {
            this.positions[this.bufferIndex] = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
            this.bufferIndex = (this.bufferIndex + 1) % 64;
            if (this.filledSlots < 64) {
                ++this.filledSlots;
            }
            this.rebuildChainIfNeeded();
            if (this.segNumber == 0 || this.isEyeSegment()) {
                boolean firingLaser;
                boolean bl = firingLaser = this.isEyeSegment() && this.activeLaser != null && !this.activeLaser.isDead;
                if (firingLaser) {
                    if (this.isBlinking() || this.blinkHoldTimer > 0) {
                        this.setBlinking(false);
                        this.blinkHoldTimer = 0;
                    }
                    this.blinkTimer = Math.max(this.blinkTimer, 40);
                } else if (this.blinkHoldTimer > 0) {
                    --this.blinkHoldTimer;
                    if (this.blinkHoldTimer == 0) {
                        this.setBlinking(false);
                        this.blinkTimer = 40 + this.rand.nextInt(81);
                    }
                } else if (this.blinkTimer > 0) {
                    --this.blinkTimer;
                } else {
                    this.setBlinking(true);
                    this.blinkHoldTimer = 10;
                }
            }
        }
        if (this.worldObj.isRemote && this.segNumber == 0) {
            this.registerClientHeadIfNeeded();
        }
        if (this.worldObj.isRemote && (this.segNumber == 0 || this.isEyeSegment())) {
            if (this.blinkHoldTimer > 0) {
                --this.blinkHoldTimer;
                if (this.blinkHoldTimer == 0) {
                    this.setBlinking(false);
                    this.blinkTimer = 40 + this.rand.nextInt(81);
                }
            } else if (this.blinkTimer > 0) {
                --this.blinkTimer;
            } else {
                this.setBlinking(true);
                this.blinkHoldTimer = 10;
            }
        }
        if (this.isMouthSegment()) {
            if (this.worldObj.isRemote) {
                for (int i = 0; i < 2; ++i) {
                    mod_Invasion.proxy.spawnVoidWyrmDust(this.worldObj, this.posX + (this.rand.nextDouble() - 0.5) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height, this.posZ + (this.rand.nextDouble() - 0.5) * (double)this.width, 0.0f, 1.0f, 0.0f);
                }
            }
            if (!this.worldObj.isRemote && this.isSegmentAirborne()) {
                EntityPlayer nearest;
                if (this.spitCooldown > 0) {
                    --this.spitCooldown;
                } else if (this.rand.nextInt(5) == 0 && (nearest = this.worldObj.getClosestPlayerToEntity(this, 48.0)) != null) {
                    EntityWyrmSpit spit = new EntityWyrmSpit(this.worldObj, this);
                    spit.setPosition(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
                    spit.aimAt(nearest);
                    this.worldObj.spawnEntityInWorld(spit);
                    this.spitCooldown = 20 + this.rand.nextInt(40);
                }
            }
        }
        if (this.isEyeSegment() && !this.worldObj.isRemote) {
            if (this.activeLaser != null && this.activeLaser.isDead) {
                this.activeLaser = null;
            }
            if (this.isSegmentAirborne()) {
                EntityWormLaser laser;
                boolean genuineLaunch = this.groundedStreak >= 10;
                this.groundedStreak = 0;
                if (genuineLaunch && this.activeLaser == null && this.rand.nextFloat() < 0.15f && this.worldObj.spawnEntityInWorld(laser = new EntityWormLaser(this.worldObj, this))) {
                    this.activeLaser = laser;
                }
            } else {
                ++this.groundedStreak;
            }
        }
        super.onLivingUpdate();
        if (!this.worldObj.isRemote) {
            this.faceParent();
            this.normalizeRotation();
            this.feedChild();
        }
    }


    private EntityPlayer findPursuitTarget() {
        if (!this.invasionBoss) {
            return this.worldObj.getClosestPlayerToEntity(this, 128.0D);
        }
        TileEntity tile = this.worldObj.getTileEntity(
                this.invasionNexusX,
                this.invasionNexusY,
                this.invasionNexusZ);
        if (tile instanceof TileEntityNexus) {
            EntityPlayer boundTarget = ((TileEntityNexus)tile).findNearestLivingBoundPlayer(this);
            if (boundTarget != null) {
                return boundTarget;
            }
        }
        return this.targetPlayer != null
                && !this.targetPlayer.isDead
                && this.targetPlayer.getHealth() > 0.0F
                && this.targetPlayer.worldObj == this.worldObj
                ? this.targetPlayer
                : null;
    }
    @Override
    public void applyEntityCollision(Entity other) {
    }

    @Override
    protected void collideWithEntity(Entity other) {
    }

    @Override
    protected void collideWithNearbyEntities() {
    }

    @Override
    protected String getLivingSound() {
        return "riftflux:void_wyrm_ambient";
    }

    @Override
    protected String getHurtSound() {
        return "riftflux:void_wyrm_hurt";
    }

    @Override
    protected String getDeathSound() {
        return "riftflux:void_wyrm_roar";
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        int cooldown;
        if (this.worldObj.isRemote) {
            return;
        }
        int id = player.getEntityId();
        cooldown = this.contactCooldowns.get(id);
        if (cooldown > 0) {
            this.contactCooldowns.put(id, cooldown - 1);
            return;
        }
        float damage = this.segNumber == 0 ? 60.0f : 30.5f;
        float kbStrength = this.segNumber == 0 ? 3.6f : 0.8f;
        player.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        double dx = player.posX - this.posX;
        double dz = player.posZ - this.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist > 1.0E-6) {
            player.motionX += dx / dist * (double)kbStrength;
            player.motionY += (double)0.95f;
            player.motionZ += dz / dist * (double)kbStrength;
            player.velocityChanged = true;
        }
        this.contactCooldowns.put(id, 20);
    }

    @Override
    public void knockBack(Entity attacker, float strength, double xRatio, double zRatio) {
    }

    @Override
    public void addVelocity(double x, double y, double z) {
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amount) {
        if (damageSource == DamageSource.inWall) {
            return false;
        }
        if (this.segNumber > 0) {
            float damageRes = this.isMouthSegmentPublic() ? 3.0f : 2.0f;
            EntityWormSegment apex = this;
            while (apex.parent != null && !apex.parent.isDead) {
                apex = apex.parent;
            }
            if (apex.segNumber != 0 || apex.isDead) {
                return false;
            }
            this.worldObj.playSoundAtEntity(this, this.getHurtSound(), 2.0f, 0.2f + this.rand.nextFloat() * 0.2f);
            super.attackEntityFrom(damageSource, 0.0f);
            return apex.attackEntityFrom(damageSource, amount / damageRes);
        }
        return super.attackEntityFrom(damageSource, amount);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        this.segNumber = 0;
        this.setHealth(ModConfig.invasionVoidWyrmHealth);
        return data;
    }

    @Override
    public void onDeath(DamageSource cause) {
        int rawY;
        super.onDeath(cause);
        if (this.worldObj.isRemote || this.segNumber != 0) {
            return;
        }
        EntityWormSegment seg = this.child;
        while (seg != null) {
            int delay = (45 - seg.segNumber) * 1;
            seg.scheduledDeathTick = seg.ticksExisted + delay;
            seg = seg.child;
        }
        int cx = MathHelper.floor_double(this.posX);
        int cz = MathHelper.floor_double(this.posZ);
        int surfaceY = rawY = MathHelper.floor_double(this.posY) - 1;
        if (!this.worldObj.isAirBlock(cx, rawY + 1, cz)) {
            for (int scanY = rawY + 1; scanY < this.worldObj.getHeight(); ++scanY) {
                if (!this.worldObj.isAirBlock(cx, scanY, cz) || !this.worldObj.isAirBlock(cx, scanY + 1, cz)) continue;
                surfaceY = scanY - 1;
                break;
            }
        }
        int cy = surfaceY;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                this.worldObj.setBlock(cx + dx, cy, cz + dz, Blocks.glowstone);
            }
        }
        VoidWyrmContent.dropConfiguredLoot(this, cx + 0.5D, cy + 1.5D, cz + 0.5D);
        if (this.invasionBoss && !this.invasionCompletionNotified) {
            this.invasionCompletionNotified = true;
            VoidWyrmContent.notifyNexusOfDeath(this);
        }
    }

    public void bindToInvasionNexus(int nexusX, int nexusY, int nexusZ) {
        this.invasionBoss = true;
        this.invasionNexusX = nexusX;
        this.invasionNexusY = nexusY;
        this.invasionNexusZ = nexusZ;
    }

    public boolean isInvasionBossFor(int nexusX, int nexusY, int nexusZ) {
        return this.segNumber == 0
                && this.invasionBoss
                && this.invasionNexusX == nexusX
                && this.invasionNexusY == nexusY
                && this.invasionNexusZ == nexusZ;
    }

    public boolean isInvasionBoss() {
        return this.segNumber == 0 && this.invasionBoss;
    }

    List<ForgeChunkManager.Ticket> getVoidWyrmChunkTickets() {
        return this.voidWyrmChunkTickets;
    }

    void attachVoidWyrmChunkTicket(ForgeChunkManager.Ticket ticket) {
        if (ticket != null && !this.voidWyrmChunkTickets.contains(ticket)) {
            this.voidWyrmChunkTickets.add(ticket);
        }
    }

    @Override
    public void setDead() {
        if (this.worldObj != null && this.worldObj.isRemote) {
            this.unregisterClientHead();
        } else if (this.worldObj != null && !this.worldObj.isRemote && this.segNumber == 0) {
            VoidWyrmChunkLoader.release(this);
        }
        super.setDead();
    }

    public boolean belongsToInvasionNexus(int nexusX, int nexusY, int nexusZ) {
        EntityWormSegment head = this;
        while (head.parent != null && !head.parent.isDead) {
            head = head.parent;
        }
        return head.isInvasionBossFor(nexusX, nexusY, nexusZ);
    }

    public int getInvasionNexusX() {
        return this.invasionNexusX;
    }

    public int getInvasionNexusY() {
        return this.invasionNexusY;
    }

    public int getInvasionNexusZ() {
        return this.invasionNexusZ;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("SegNumber", this.segNumber);
        tag.setBoolean("InvasionBoss", this.invasionBoss);
        tag.setInteger("InvasionNexusX", this.invasionNexusX);
        tag.setInteger("InvasionNexusY", this.invasionNexusY);
        tag.setInteger("InvasionNexusZ", this.invasionNexusZ);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.segNumber = tag.getInteger("SegNumber");
        this.invasionBoss = tag.getBoolean("InvasionBoss");
        this.invasionNexusX = tag.getInteger("InvasionNexusX");
        this.invasionNexusY = tag.getInteger("InvasionNexusY");
        this.invasionNexusZ = tag.getInteger("InvasionNexusZ");
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(this.segNumber);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.segNumber = buffer.readUnsignedByte();
        if (this.segNumber == 0) {
            this.registerClientHeadIfNeeded();
        }
    }

    private static enum HopState {
        BURROWING,
        AIRBORNE,
        DIVING;

    }
}
