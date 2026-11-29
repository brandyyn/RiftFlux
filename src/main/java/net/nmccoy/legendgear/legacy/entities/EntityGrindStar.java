package net.nmccoy.legendgear.legacy.entities;

import com.voidsrift.riftflux.mixinhooks.EntityLivingBaseJumpAccessor;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.ArrayList;
import java.util.List;

public class EntityGrindStar extends Entity implements IEntityAdditionalSpawnData {

    public static final double min_grind_speed = 0.02D;
    public static final double max_grind_speed = 1.0D;
    public static final double start_grind_speed = 0.3D;
    public static final double drag = 0.002D;
    public static final double YOFF = 1.0D / 16.0D;
    public static final int NODE_LINK_DISTANCE = 6;
    private static final int MAX_NODE_HOPS_PER_TICK = 4;
    private static final double NODE_SELECTION_EPSILON = 1.0E-6D;
    private static final double NODE_ALIGNMENT_EPSILON = 1.0E-6D;
    private static final double LOOK_SAFE_ZONE_RADIUS = 1.25D;
    private static final double LOOK_SAFE_ZONE_RADIUS_SQ = LOOK_SAFE_ZONE_RADIUS * LOOK_SAFE_ZONE_RADIUS;
    private static final int JUMP_DISMOUNT_GRACE_TICKS = 5;
    private static final int RECENT_NODE_HISTORY_SIZE = 10;
    private static final String STARBEAM_WAS_JUMPING = "legendgearStarbeamWasJumping";
    public static final String STARBEAM_LAUNCH_PARTICLES = "legendgearStarbeamLaunchParticles";
    public static final String STARBEAM_LAUNCH_PARTICLE_START = "legendgearStarbeamLaunchParticleStart";
    public static final String STARBEAM_NO_FALL_DAMAGE = "legendgearStarbeamNoFallDamage";
    public static final String STARBEAM_NO_FALL_DAMAGE_START_TICK = "legendgearStarbeamNoFallDamageStartTick";

    public double fromX;
    public double fromY;
    public double fromZ;
    public double toX;
    public double toY;
    public double toZ;
    public Vec3 nextNode;
    public double speed;
    private final long[] recentNodeKeys = new long[RECENT_NODE_HISTORY_SIZE];
    private int recentNodeHead;
    private int recentNodeCount;

    public EntityGrindStar(World world) {
        super(world);
        this.noClip = true;
        this.setSize(0.25F, 0.25F);
        this.speed = start_grind_speed;
    }

    public EntityGrindStar(World world, Vec3 startNode, Vec3 towardNode, double initialSpeed) {
        this(world);
        this.fromX = startNode.xCoord;
        this.fromY = startNode.yCoord;
        this.fromZ = startNode.zCoord;
        this.toX = towardNode.xCoord;
        this.toY = towardNode.yCoord;
        this.toZ = towardNode.zCoord;
        this.setPosition(this.fromX, this.fromY, this.fromZ);
        this.speed = Math.max(start_grind_speed, initialSpeed);
        Vec3 direction = this.getLineDirection();
        this.motionX = direction.xCoord * this.speed;
        this.motionY = direction.yCoord * this.speed;
        this.motionZ = direction.zCoord * this.speed;
        this.clearRecentNodeHistory();
        this.rememberRecentNode((int)Math.floor(this.fromX), (int)Math.floor(this.fromY), (int)Math.floor(this.fromZ));
        this.saveCoordsToData();
    }

    private static Vec3 vec(double x, double y, double z) {
        return Vec3.createVectorHelper(x, y, z);
    }

    public boolean isPast(Vec3 node) {
        Vec3 velocity = vec(this.motionX, this.motionY, this.motionZ);
        Vec3 toNode = node.addVector(-this.posX, -this.posY, -this.posZ);
        return velocity.dotProduct(toNode) <= 0.0D;
    }

    public void snapOn() {
        Vec3 fromToPos = vec(this.posX - this.fromX, this.posY - this.fromY, this.posZ - this.fromZ);
        Vec3 snapDir = vec(this.toX - this.fromX, this.toY - this.fromY, this.toZ - this.fromZ).normalize();
        double snapDistance = snapDir.dotProduct(fromToPos);
        this.posX = this.fromX + snapDir.xCoord * snapDistance;
        this.posY = this.fromY + snapDir.yCoord * snapDistance;
        this.posZ = this.fromZ + snapDir.zCoord * snapDistance;
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    public static List<Vec3> getNodesNearButNotAt(World world, int x, int y, int z, int radius) {
        return getNodesNearButNotAt(world, x, y, z, radius, world.getBlock(x, y, z));
    }

    public static List<Vec3> getNodesNearButNotAt(World world, int x, int y, int z, int radius, net.minecraft.block.Block originBlock) {
        ArrayList<Vec3> nodes = new ArrayList<Vec3>();
        int originGlint = StarNodeGlint.get(world, x, y, z, originBlock);
        for (int ix = x - radius; ix <= x + radius; ix++) {
            for (int iy = y - radius; iy <= y + radius; iy++) {
                for (int iz = z - radius; iz <= z + radius; iz++) {
                    net.minecraft.block.Block candidateBlock = world.getBlock(ix, iy, iz);
                    if (!(ix == x && iy == y && iz == z)
                            && canConnectNodeBlocks(originBlock, originGlint, candidateBlock, world, ix, iy, iz)) {
                        nodes.add(vec(ix + 0.5D, iy + 0.5D + YOFF, iz + 0.5D));
                    }
                }
            }
        }
        return nodes;
    }

    private static int getLinkDistance() {
        return Math.max(1, LegendGear.starbeamRailConnectionRange);
    }

    public boolean nodeHop() {
        int newOldX = (int) Math.floor(this.toX);
        int newOldY = (int) Math.floor(this.toY);
        int newOldZ = (int) Math.floor(this.toZ);
        net.minecraft.block.Block currentNodeBlock = this.worldObj.getBlock(newOldX, newOldY, newOldZ);
        Vec3 currentDir = this.getLineDirection();
        Vec3 selectionDir = this.getRiderLookDirection(currentDir);
        this.rememberRecentNode(newOldX, newOldY, newOldZ);
        this.fromX = this.toX;
        this.fromY = this.toY;
        this.fromZ = this.toZ;
        this.posX = this.fromX;
        this.posY = this.fromY;
        this.posZ = this.fromZ;
        this.setPosition(this.posX, this.posY, this.posZ);

        Vec3 from = vec(this.fromX, this.fromY, this.fromZ);
        Vec3 toNode = findLookTargetNode(this.worldObj, newOldX, newOldY, newOldZ, currentNodeBlock, from, this.riddenByEntity, selectionDir, this, false);
        if (toNode == null) {
            this.boot();
            return false;
        }

        this.toX = toNode.xCoord;
        this.toY = toNode.yCoord;
        this.toZ = toNode.zCoord;
        return true;
    }

    public void boot() {
        this.bootWithMotion(this.motionX, this.motionY, this.motionZ, false, true);
    }

    private void bootWithMotion(double launchX, double launchY, double launchZ) {
        this.bootWithMotion(launchX, launchY, launchZ, false, false);
    }

    private void bootWithMotion(double launchX, double launchY, double launchZ, boolean spawnLaunchParticles) {
        this.bootWithMotion(launchX, launchY, launchZ, spawnLaunchParticles, false);
    }

    private void bootWithMotion(
            double launchX,
            double launchY,
            double launchZ,
            boolean spawnLaunchParticles,
            boolean projectForwardOnDismount
    ) {
        Entity rider = this.riddenByEntity;
        if (rider != null) {
            rider.mountEntity(null);
            this.riddenByEntity = null;
            rider.ridingEntity = null;
            if (!this.worldObj.isRemote && rider instanceof EntityPlayerMP) {
                EntityPlayerMP player = (EntityPlayerMP) rider;
                player.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, rider, null));
            }
        }

        this.clearRecentNodeHistory();

        this.setDead();

        if (rider != null) {
            rider.motionX = launchX;
            rider.motionY = launchY;
            rider.motionZ = launchZ;
            double targetX = this.posX;
            double targetY = this.posY + this.getMountedYOffset() + 0.1D;
            double targetZ = this.posZ;
            if (projectForwardOnDismount) {
                targetX += launchX;
                targetY += Math.max(0.0D, launchY);
                targetZ += launchZ;
            }
            if (!this.worldObj.isRemote && rider instanceof EntityPlayerMP) {
                ((EntityPlayerMP) rider).setPositionAndUpdate(targetX, targetY, targetZ);
            } else {
                rider.setPosition(targetX, targetY, targetZ);
            }
            rider.fallDistance = 0.0F;
            rider.isAirBorne = true;
            rider.velocityChanged = true;
            rider.getEntityData().setBoolean(STARBEAM_WAS_JUMPING, false);
            if (spawnLaunchParticles) {
                rider.getEntityData().setBoolean(STARBEAM_LAUNCH_PARTICLES, true);
                rider.getEntityData().setInteger(STARBEAM_LAUNCH_PARTICLE_START, rider.ticksExisted);
                if (LegendGear.starbeamRailNoFallDamage) {
                    rider.getEntityData().setBoolean(STARBEAM_NO_FALL_DAMAGE, true);
                    rider.getEntityData().setInteger(STARBEAM_NO_FALL_DAMAGE_START_TICK, rider.ticksExisted);
                }
            }
            if (!this.worldObj.isRemote && rider instanceof EntityPlayerMP) {
                EntityPlayerMP player = (EntityPlayerMP) rider;
                player.playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(rider));
            }
        }
    }

    private void launchRider(Entity rider) {
        Vec3 look = rider.getLookVec();
        if (look == null || look.lengthVector() < 1.0E-4D) {
            look = this.getLineDirection();
        } else {
            look = look.normalize();
        }

        double strength = Math.max(0.0D, LegendGear.starbeamRailLaunchStrength);
        this.bootWithMotion(look.xCoord * strength, look.yCoord * strength, look.zCoord * strength, true);
    }

    public boolean handleServerJumpInput(Entity rider) {
        if (this.worldObj.isRemote || rider == null || rider != this.riddenByEntity) {
            return false;
        }
        if (this.ticksExisted <= JUMP_DISMOUNT_GRACE_TICKS) {
            return false;
        }

        this.launchRider(rider);
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        this.loadCoordsFromData();

        if (this.riddenByEntity == null) {
            if (this.worldObj.isRemote) {
                return;
            }
            this.setDead();
            return;
        }

        if (!isStarbeamNode(this.worldObj.getBlock((int) Math.floor(this.fromX), (int) Math.floor(this.fromY), (int) Math.floor(this.fromZ)))) {
            this.boot();
            return;
        }

        if (!isStarbeamNode(this.worldObj.getBlock((int) Math.floor(this.toX), (int) Math.floor(this.toY), (int) Math.floor(this.toZ)))) {
            this.boot();
            return;
        }

        if (this.worldObj.isRemote) {
            this.updateClientLaunchParticles(this.riddenByEntity);
        } else if (this.shouldLaunchFromJump(this.riddenByEntity)) {
            Entity rider = this.riddenByEntity;
            this.launchRider(rider);
            return;
        }

        Vec3 dir = this.getLineDirection();
        this.speed = vec(this.motionX, this.motionY, this.motionZ).lengthVector();
        if (!LegendGear.starbeamRailNoSlowdown) {
            this.speed += dir.yCoord * -0.02D;
            if (this.riddenByEntity.isSneaking()) {
                this.speed += dir.yCoord * -0.04D;
            }
            this.speed -= drag;
        }

        if (this.speed < min_grind_speed && !this.worldObj.isRemote) {
            this.boot();
            return;
        }

        if (this.speed > max_grind_speed) {
            this.speed = max_grind_speed;
        }

        this.motionX = this.speed * dir.xCoord;
        this.motionY = this.speed * dir.yCoord;
        this.motionZ = this.speed * dir.zCoord;

        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;

        this.posX += this.motionX;
        this.posY += this.motionY;
        this.posZ += this.motionZ;
        this.snapOn();
        this.setPosition(this.posX, this.posY, this.posZ);

        if (this.isPast(vec(this.toX, this.toY, this.toZ))) {
            if (!this.advancePastNode()) {
                return;
            }
        }

        if (this.worldObj.isRemote) {
            LegendGear.proxy.addSparkleParticle(this.worldObj, this.posX, this.posY, this.posZ, this.rand.nextGaussian() * 0.1D, this.rand.nextGaussian() * 0.1D, this.rand.nextGaussian() * 0.1D, 3.0F);
            LegendGear.proxy.addRuneParticle(this.worldObj, this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D, 2.0F);
        }

        if (!this.worldObj.isRemote && this.ticksExisted % 5 == 0) {
            float speedLevel = (float) ((this.speed - min_grind_speed) / (max_grind_speed - min_grind_speed));
            this.worldObj.playSoundAtEntity(this, "legendgear:whirlwind", 0.15F, 0.5F + speedLevel * 0.75F);
        }

        this.saveCoordsToData();
    }

    public void loadCoordsFromData() {
        String encoded = this.dataWatcher.getWatchableObjectString(25);
        if (encoded == null || encoded.isEmpty()) {
            return;
        }
        String[] parts = encoded.split(",");
        if (parts.length == 6) {
            this.fromX = Integer.parseInt(parts[0]) + 0.5D;
            this.fromY = Integer.parseInt(parts[1]) + 0.5D + YOFF;
            this.fromZ = Integer.parseInt(parts[2]) + 0.5D;
            this.toX = Integer.parseInt(parts[3]) + 0.5D;
            this.toY = Integer.parseInt(parts[4]) + 0.5D + YOFF;
            this.toZ = Integer.parseInt(parts[5]) + 0.5D;
        }
    }

    public void saveCoordsToData() {
        String out = (int) Math.floor(this.fromX) + ","
                + (int) Math.floor(this.fromY) + ","
                + (int) Math.floor(this.fromZ) + ","
                + (int) Math.floor(this.toX) + ","
                + (int) Math.floor(this.toY) + ","
                + (int) Math.floor(this.toZ);
        this.dataWatcher.updateObject(25, out);
    }

    public static Vec3 findBestAlignedNode(World world, List<Vec3> nodes, Vec3 pos, Vec3 dir) {
        return findBestAlignedNode(world, nodes, pos, dir, 0.0D);
    }

    public static Vec3 findBestAlignedNode(World world, List<Vec3> nodes, Vec3 pos, Vec3 dir, double minimumDot) {
        return selectBestAlignedReachableNode(world, nodes, pos, dir, minimumDot);
    }

    private static Vec3 findClosestAlignedNodeNear(World world, int x, int y, int z, net.minecraft.block.Block originBlock, Vec3 pos, Vec3 dir, double minimumDot) {
        List<Vec3> candidates = getNodesNearButNotAt(world, x, y, z, getLinkDistance(), originBlock);
        return selectBestAlignedReachableNode(world, candidates, pos, dir, minimumDot);
    }

    private static Vec3 selectBestAlignedReachableNode(World world, List<Vec3> nodes, Vec3 pos, Vec3 dir, double minimumDot) {
        if (nodes == null || nodes.isEmpty()) {
            return null;
        }

        ArrayList<Vec3> remaining = new ArrayList<Vec3>(nodes);
        Vec3 normDir = dir == null ? vec(0.0D, 0.0D, 0.0D) : dir.normalize();

        while (!remaining.isEmpty()) {
            int bestIndex = -1;
            double bestDistanceSq = Double.MAX_VALUE;
            double bestRayDistanceSq = Double.MAX_VALUE;
            double bestDot = -Double.MAX_VALUE;

            for (int i = 0; i < remaining.size(); i++) {
                Vec3 test = remaining.get(i);
                double dx = test.xCoord - pos.xCoord;
                double dy = test.yCoord - pos.yCoord;
                double dz = test.zCoord - pos.zCoord;
                double distanceSq = dx * dx + dy * dy + dz * dz;
                if (distanceSq <= NODE_SELECTION_EPSILON) {
                    continue;
                }

                Vec3 posToTest = vec(dx, dy, dz).normalize();
                double dot = normDir.dotProduct(posToTest);
                if (dot <= minimumDot) {
                    continue;
                }

                double rayDistanceSq = getRayDistanceSq(distanceSq, dot);
                if (!isBetterAlignedCandidate(distanceSq, rayDistanceSq, dot, bestDistanceSq, bestRayDistanceSq, bestDot)) {
                    continue;
                }

                bestDistanceSq = distanceSq;
                bestRayDistanceSq = rayDistanceSq;
                bestDot = dot;
                bestIndex = i;
            }

            if (bestIndex < 0) {
                return null;
            }

            Vec3 best = remaining.remove(bestIndex);
            if (hasClearPathBetweenNodes(world, pos, best)) {
                return best;
            }
        }

        return null;
    }

    private static boolean isBetterAlignedCandidate(
            double distanceSq,
            double rayDistanceSq,
            double dot,
            double bestDistanceSq,
            double bestRayDistanceSq,
            double bestDot
    ) {
        if (dot > bestDot + NODE_ALIGNMENT_EPSILON) {
            return true;
        }
        if (dot < bestDot - NODE_ALIGNMENT_EPSILON) {
            return false;
        }
        if (rayDistanceSq < bestRayDistanceSq - NODE_SELECTION_EPSILON) {
            return true;
        }
        if (rayDistanceSq > bestRayDistanceSq + NODE_SELECTION_EPSILON) {
            return false;
        }
        return distanceSq < bestDistanceSq - NODE_SELECTION_EPSILON;
    }

    private static double getRayDistanceSq(double distanceSq, double dot) {
        return distanceSq * Math.max(0.0D, 1.0D - dot * dot);
    }

    private boolean advancePastNode() {
        int hops = 0;
        while (this.isPast(vec(this.toX, this.toY, this.toZ))) {
            Vec3 target = vec(this.toX, this.toY, this.toZ);
            double overshoot = vec(this.posX, this.posY, this.posZ).distanceTo(target);
            if (!this.nodeHop()) {
                return false;
            }

            Vec3 newDir = this.getLineDirection();
            if (overshoot > NODE_SELECTION_EPSILON) {
                this.posX += newDir.xCoord * overshoot;
                this.posY += newDir.yCoord * overshoot;
                this.posZ += newDir.zCoord * overshoot;
                this.snapOn();
                this.setPosition(this.posX, this.posY, this.posZ);
            }

            this.motionX = this.speed * newDir.xCoord;
            this.motionY = this.speed * newDir.yCoord;
            this.motionZ = this.speed * newDir.zCoord;

            hops++;
            if (hops >= MAX_NODE_HOPS_PER_TICK) {
                break;
            }
        }
        return true;
    }

    public Vec3 getLineDirection() {
        return vec(this.toX - this.fromX, this.toY - this.fromY, this.toZ - this.fromZ).normalize();
    }

    private Vec3 getRiderLookDirection(Vec3 fallback) {
        if (this.riddenByEntity == null) {
            return fallback;
        }

        Vec3 look = this.riddenByEntity.getLookVec();
        return look == null || look.lengthVector() < 1.0E-4D ? fallback : look.normalize();
    }

    public static EntityGrindStar tryMakingStar(World world, int x, int y, int z, EntityLivingBase rider) {
        return tryMakingStar(world, x, y, z, rider, false);
    }

    public static EntityGrindStar tryMakingStar(World world, int x, int y, int z, EntityLivingBase rider, boolean allowAnyDirection) {
        Vec3 from = vec(x + 0.5D, y + 0.5D + YOFF, z + 0.5D);
        Vec3 dir = rider.getLookVec();
        net.minecraft.block.Block originBlock = world.getBlock(x, y, z);
        Vec3 to = findLookTargetNode(world, x, y, z, originBlock, from, rider, dir, null, true);
        if (to == null) {
            return null;
        }
        Vec3 lineDir = to.addVector(-from.xCoord, -from.yCoord, -from.zCoord).normalize();
        double speed = rider.motionX * lineDir.xCoord + rider.motionY * lineDir.yCoord + rider.motionZ * lineDir.zCoord;
        return new EntityGrindStar(world, from, to, speed);
    }

    private void updateClientLaunchParticles(Entity rider) {
        if (!this.worldObj.isRemote || rider == null) {
            return;
        }
        if (!this.shouldLaunchFromJump(rider)) {
            return;
        }

        rider.getEntityData().setBoolean(STARBEAM_LAUNCH_PARTICLES, true);
        rider.getEntityData().setInteger(STARBEAM_LAUNCH_PARTICLE_START, rider.ticksExisted);
    }

    private boolean shouldLaunchFromJump(Entity rider) {
        boolean jumping = rider.getEntityData().getBoolean("justJumped") || isRiderJumping(rider);
        boolean wasJumping = rider.getEntityData().getBoolean(STARBEAM_WAS_JUMPING);
        rider.getEntityData().setBoolean(STARBEAM_WAS_JUMPING, jumping);
        return this.ticksExisted > JUMP_DISMOUNT_GRACE_TICKS && jumping && !wasJumping;
    }

    /** The accessor mixin is applied whenever legacy Legend Gear is enabled, which is the only time this runs. */
    private static boolean isRiderJumping(Entity rider) {
        return rider instanceof EntityLivingBaseJumpAccessor && ((EntityLivingBaseJumpAccessor) rider).riftflux$isJumping();
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        return 0.5D;
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(24, Integer.valueOf((int) (this.speed * 1000000.0D)));
        this.dataWatcher.addObject(25, "");
    }

    private static Vec3 findLookTargetNode(
            World world,
            int originX,
            int originY,
            int originZ,
            net.minecraft.block.Block originBlock,
            Vec3 from,
            Entity rider,
            Vec3 fallbackDir,
            EntityGrindStar recentHistoryOwner,
            boolean allowRecentFallback
    ) {
        if (rider == null) {
            return null;
        }

        Vec3 look = rider.getLookVec();
        if (look == null || look.lengthVector() < 1.0E-4D) {
            look = fallbackDir;
        }
        if (look == null || look.lengthVector() < 1.0E-4D) {
            return null;
        }

        return findNextNodeNear(world, originX, originY, originZ, originBlock, from, getEyePosition(rider), look.normalize(), recentHistoryOwner, allowRecentFallback);
    }

    private static Vec3 getEyePosition(Entity rider) {
        double eyeY = rider.posY + rider.height * 0.5D;
        if (rider instanceof EntityLivingBase) {
            eyeY = rider.posY + ((EntityLivingBase) rider).getEyeHeight();
        }
        return vec(rider.posX, eyeY, rider.posZ);
    }

    private static Vec3 findNextNodeNear(
            World world,
            int originX,
            int originY,
            int originZ,
            net.minecraft.block.Block originBlock,
            Vec3 from,
            Vec3 eye,
            Vec3 lookDir,
            EntityGrindStar recentHistoryOwner,
            boolean allowRecentFallback
    ) {
        if (lookDir == null || lookDir.lengthVector() < 1.0E-4D) {
            return null;
        }

        int maxRadius = getLinkDistance();
        int originGlint = StarNodeGlint.get(world, originX, originY, originZ, originBlock);
        Vec3 bestSafeZone = null;
        int bestSafeZoneRadius = Integer.MAX_VALUE;
        double bestSafeZoneLateralSq = Double.MAX_VALUE;
        double bestSafeZoneNodeDistanceSq = Double.MAX_VALUE;
        double bestSafeZoneProjection = Double.MAX_VALUE;
        Vec3 bestFallback = null;
        int bestFallbackRadius = Integer.MAX_VALUE;
        double bestFallbackNodeDistanceSq = Double.MAX_VALUE;
        double bestFallbackLateralSq = Double.MAX_VALUE;
        double bestFallbackProjection = Double.MAX_VALUE;

        for (int radius = 1; radius <= maxRadius; radius++) {
            if (bestSafeZone != null && radius > bestSafeZoneRadius) {
                break;
            }

            for (int ix = originX - radius; ix <= originX + radius; ix++) {
                for (int iy = originY - radius; iy <= originY + radius; iy++) {
                    for (int iz = originZ - radius; iz <= originZ + radius; iz++) {
                        if (Math.max(Math.max(Math.abs(ix - originX), Math.abs(iy - originY)), Math.abs(iz - originZ)) != radius) {
                            continue;
                        }
                        if (ix == originX && iy == originY && iz == originZ) {
                            continue;
                        }

                        net.minecraft.block.Block candidateBlock = world.getBlock(ix, iy, iz);
                        if (!canConnectNodeBlocks(originBlock, originGlint, candidateBlock, world, ix, iy, iz)) {
                            continue;
                        }

                        Vec3 test = vec(ix + 0.5D, iy + 0.5D + YOFF, iz + 0.5D);
                        double nodeDx = test.xCoord - from.xCoord;
                        double nodeDy = test.yCoord - from.yCoord;
                        double nodeDz = test.zCoord - from.zCoord;
                        double nodeDistanceSq = nodeDx * nodeDx + nodeDy * nodeDy + nodeDz * nodeDz;
                        if (nodeDistanceSq <= NODE_SELECTION_EPSILON) {
                            continue;
                        }

                        double viewDx = test.xCoord - eye.xCoord;
                        double viewDy = test.yCoord - eye.yCoord;
                        double viewDz = test.zCoord - eye.zCoord;
                        double projection = viewDx * lookDir.xCoord + viewDy * lookDir.yCoord + viewDz * lookDir.zCoord;
                        double viewDistanceSq = viewDx * viewDx + viewDy * viewDy + viewDz * viewDz;
                        boolean isRecent = recentHistoryOwner != null && recentHistoryOwner.isRecentNode(ix, iy, iz);
                        double lateralSq = projection <= NODE_SELECTION_EPSILON
                                ? Double.MAX_VALUE
                                : Math.max(0.0D, viewDistanceSq - projection * projection);
                        boolean inSafeZone = projection > NODE_SELECTION_EPSILON
                                && lateralSq <= LOOK_SAFE_ZONE_RADIUS_SQ + NODE_SELECTION_EPSILON;
                        if (!inSafeZone && !allowRecentFallback && isRecent) {
                            continue;
                        }
                        if (!hasClearPathBetweenNodes(world, from, test)) {
                            continue;
                        }

                        if (inSafeZone) {
                            boolean betterSafeZone = radius < bestSafeZoneRadius
                                    || (radius == bestSafeZoneRadius
                                    && isBetterSafeZoneCandidate(
                                            nodeDistanceSq,
                                            lateralSq,
                                            projection,
                                            bestSafeZoneNodeDistanceSq,
                                            bestSafeZoneLateralSq,
                                            bestSafeZoneProjection));
                            if (!betterSafeZone) {
                                continue;
                            }

                            bestSafeZone = test;
                            bestSafeZoneRadius = radius;
                            bestSafeZoneLateralSq = lateralSq;
                            bestSafeZoneNodeDistanceSq = nodeDistanceSq;
                            bestSafeZoneProjection = projection;
                            continue;
                        }
                        boolean betterFallback = radius < bestFallbackRadius
                                || (radius == bestFallbackRadius
                                && isBetterFallbackCandidate(
                                        nodeDistanceSq,
                                        lateralSq,
                                        projection,
                                        bestFallbackNodeDistanceSq,
                                        bestFallbackLateralSq,
                                        bestFallbackProjection));
                        if (!betterFallback) {
                            continue;
                        }

                        bestFallback = test;
                        bestFallbackRadius = radius;
                        bestFallbackNodeDistanceSq = nodeDistanceSq;
                        bestFallbackLateralSq = lateralSq;
                        bestFallbackProjection = projection;
                    }
                }
            }
        }

        return bestSafeZone != null ? bestSafeZone : bestFallback;
    }

    private static boolean isBetterFallbackCandidate(
            double nodeDistanceSq,
            double lateralSq,
            double projection,
            double bestNodeDistanceSq,
            double bestLateralSq,
            double bestProjection
    ) {
        if (nodeDistanceSq < bestNodeDistanceSq - NODE_SELECTION_EPSILON) {
            return true;
        }
        if (nodeDistanceSq > bestNodeDistanceSq + NODE_SELECTION_EPSILON) {
            return false;
        }
        if (lateralSq < bestLateralSq - NODE_SELECTION_EPSILON) {
            return true;
        }
        if (lateralSq > bestLateralSq + NODE_SELECTION_EPSILON) {
            return false;
        }
        return projection > bestProjection + NODE_SELECTION_EPSILON;
    }

    private static boolean isBetterSafeZoneCandidate(
            double nodeDistanceSq,
            double lateralSq,
            double projection,
            double bestNodeDistanceSq,
            double bestLateralSq,
            double bestProjection
    ) {
        if (nodeDistanceSq < bestNodeDistanceSq - NODE_SELECTION_EPSILON) {
            return true;
        }
        if (nodeDistanceSq > bestNodeDistanceSq + NODE_SELECTION_EPSILON) {
            return false;
        }
        if (lateralSq < bestLateralSq - NODE_SELECTION_EPSILON) {
            return true;
        }
        if (lateralSq > bestLateralSq + NODE_SELECTION_EPSILON) {
            return false;
        }
        return projection < bestProjection - NODE_SELECTION_EPSILON;
    }

    private void clearRecentNodeHistory() {
        this.recentNodeHead = 0;
        this.recentNodeCount = 0;
    }

    private void rememberRecentNode(int x, int y, int z) {
        long key = packNodeKey(x, y, z);
        if (this.isRecentNodeKey(key)) {
            return;
        }
        if (this.recentNodeCount < RECENT_NODE_HISTORY_SIZE) {
            this.recentNodeKeys[(this.recentNodeHead + this.recentNodeCount) % RECENT_NODE_HISTORY_SIZE] = key;
            this.recentNodeCount++;
            return;
        }
        this.recentNodeKeys[this.recentNodeHead] = key;
        this.recentNodeHead = (this.recentNodeHead + 1) % RECENT_NODE_HISTORY_SIZE;
    }

    private boolean isRecentNode(int x, int y, int z) {
        return this.isRecentNodeKey(packNodeKey(x, y, z));
    }

    private boolean isRecentNodeKey(long key) {
        for (int i = 0; i < this.recentNodeCount; i++) {
            if (this.recentNodeKeys[(this.recentNodeHead + i) % RECENT_NODE_HISTORY_SIZE] == key) {
                return true;
            }
        }
        return false;
    }

    private static long packNodeKey(int x, int y, int z) {
        return (((long) x) & 67108863L) << 38
                | ((((long) z) & 67108863L) << 12)
                | (((long) y) & 4095L);
    }

    private static boolean hasClearPathBetweenNodes(World world, Vec3 from, Vec3 to) {
        double distance = from.distanceTo(to);
        int steps = Math.max(1, (int) Math.ceil(distance * 8.0D));
        for (int i = 1; i < steps; i++) {
            double progress = (double) i / (double) steps;
            int x = (int) Math.floor(from.xCoord + (to.xCoord - from.xCoord) * progress);
            int y = (int) Math.floor(from.yCoord + (to.yCoord - from.yCoord) * progress);
            int z = (int) Math.floor(from.zCoord + (to.zCoord - from.zCoord) * progress);
            net.minecraft.block.Block block = world.getBlock(x, y, z);
            if (block != null && !isStarbeamNode(block) && block.getMaterial().blocksMovement()) {
                return false;
            }
        }
        return true;
    }

    private static Vec3 findClosestReachableNode(World world, List<Vec3> nodes, Vec3 from) {
        Vec3 closest = null;
        double closestDistanceSq = Double.MAX_VALUE;
        for (Vec3 test : nodes) {
            if (!hasClearPathBetweenNodes(world, from, test)) {
                continue;
            }
            double dx = test.xCoord - from.xCoord;
            double dy = test.yCoord - from.yCoord;
            double dz = test.zCoord - from.zCoord;
            double distanceSq = dx * dx + dy * dy + dz * dz;
            if (distanceSq < closestDistanceSq) {
                closestDistanceSq = distanceSq;
                closest = test;
            }
        }
        return closest;
    }

    static boolean isStarbeamNode(net.minecraft.block.Block block) {
        return block instanceof net.nmccoy.legendgear.legacy.blocks.BlockGrindNode
                || (LegendGear.infusedStarPiecesActAsStarbeamRails && block == LegendGear2.infusedStarPieceBlock);
    }

    /** Glint Rune coloured nodes link only to nodes of the same colour; uncoloured nodes link only to uncoloured ones. */
    private static boolean canConnectNodeBlocks(net.minecraft.block.Block originBlock, int originGlint,
            net.minecraft.block.Block candidateBlock, World world, int x, int y, int z) {
        if (!isStarbeamNode(candidateBlock)) {
            return false;
        }
        if (!isStarbeamNode(originBlock)) {
            return true;
        }
        // Rail colours are separate blocks, so "same type" compares rail vs star piece, not block identity.
        if (!LegendGear.starbeamRailConnectAcrossTypes
                && (originBlock instanceof net.nmccoy.legendgear.legacy.blocks.BlockGrindNode)
                        != (candidateBlock instanceof net.nmccoy.legendgear.legacy.blocks.BlockGrindNode)) {
            return false;
        }
        return StarNodeGlint.get(world, x, y, z, candidateBlock) == originGlint;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.fromX = tag.getDouble("fromX");
        this.fromY = tag.getDouble("fromY");
        this.fromZ = tag.getDouble("fromZ");
        this.toX = tag.getDouble("toX");
        this.toY = tag.getDouble("toY");
        this.toZ = tag.getDouble("toZ");
        this.speed = tag.getDouble("speed");
        this.clearRecentNodeHistory();
        this.rememberRecentNode((int)Math.floor(this.fromX), (int)Math.floor(this.fromY), (int)Math.floor(this.fromZ));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setDouble("fromX", this.fromX);
        tag.setDouble("fromY", this.fromY);
        tag.setDouble("fromZ", this.fromZ);
        tag.setDouble("toX", this.toX);
        tag.setDouble("toY", this.toY);
        tag.setDouble("toZ", this.toZ);
        tag.setDouble("speed", this.speed);
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeDouble(this.fromX);
        data.writeDouble(this.fromY);
        data.writeDouble(this.fromZ);
        data.writeDouble(this.toX);
        data.writeDouble(this.toY);
        data.writeDouble(this.toZ);
        data.writeDouble(this.speed);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        this.fromX = data.readDouble();
        this.fromY = data.readDouble();
        this.fromZ = data.readDouble();
        this.toX = data.readDouble();
        this.toY = data.readDouble();
        this.toZ = data.readDouble();
        this.speed = data.readDouble();
        this.clearRecentNodeHistory();
        this.rememberRecentNode((int)Math.floor(this.fromX), (int)Math.floor(this.fromY), (int)Math.floor(this.fromZ));
        this.saveCoordsToData();
    }
}
