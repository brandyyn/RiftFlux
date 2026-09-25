package net.nmccoy.legendgear.legacy.entities;

import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.items.ItemHookshot;

import java.util.Arrays;

public class EntityShotHook extends EntityThrowable implements IEntityAdditionalSpawnData, IEntitySyncData {

    private static final int MAX_FLIGHT_TICKS = 60;
    private static final double PULL_BASE_STRENGTH = 0.045D;
    private static final double PULL_DISTANCE_STRENGTH = 0.012D;
    private static final double PULL_MAX_STRENGTH = 0.18D;
    private static final double RETURN_SPEED = 1.8D;
    private static final double CLOSE_DISTANCE_SQ = 1.35D;

    public int travelTime = 15;
    public EntityPlayer shooter;
    public boolean anchored;
    public int anchorSide = -1;
    private int shooterId = -1;
    private int anchorX;
    private int anchorY;
    private int anchorZ;
    private double anchorExactX;
    private double anchorExactY;
    private double anchorExactZ;
    private int flightTicks;
    private boolean returning;

    public EntityShotHook(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.yOffset = 0.0F;
        this.noClip = true;
    }

    public EntityShotHook(World world, EntityLivingBase player) {
        super(world, player);
        if (player instanceof EntityPlayer) {
            this.shooter = (EntityPlayer) player;
            this.shooterId = player.getEntityId();
        }
        this.setSize(0.25F, 0.25F);
        this.yOffset = 0.0F;
        this.noClip = true;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.0F;
    }

    private boolean isValidMaterial(int x, int y, int z) {
        Block block = this.worldObj.getBlock(x, y, z);
        if (block == null || block.getMaterial() == Material.air) {
            return false;
        }
        // Hookshot's "any block" option means any block that behaves as a
        // movement-blocking solid. Decorative plants and other non-solid
        // blocks can expose a small collision shape, but they must not become
        // accidental anchors; users can still opt those blocks in explicitly.
        if (LegendGear.hookshotAnyBlock && block.getMaterial().blocksMovement()) {
            return true;
        }
        if (block.getMaterial() == Material.wood) {
            return true;
        }
        return LegendGear.extraHookshotBlocks != null
                && Arrays.binarySearch(LegendGear.extraHookshotBlocks, Block.getIdFromBlock(block)) >= 0;
    }

    /**
     * Decorative plants and other non-solid blocks should not make the
     * hookshot reel back. They are not valid anchors, even when a mod gives
     * them a small collision shape.
     */
    private boolean isPassThroughBlock(Block block, int x, int y, int z) {
        return block != null
                && block.getMaterial() != Material.air
                && !this.isValidMaterial(x, y, z)
                && !block.getMaterial().blocksMovement();
    }

    /**
     * EntityThrowable stops its ray trace at the first selection shape, even
     * when that shape belongs to a non-solid plant. Continue the same flight
     * segment past each such shape so a solid block immediately behind it can
     * still receive the hook.
     */
    private MovingObjectPosition findNextSolidImpact(MovingObjectPosition firstHit, Vec3 end) {
        if (firstHit == null || firstHit.hitVec == null || end == null) {
            return null;
        }

        Vec3 direction = Vec3.createVectorHelper(
                end.xCoord - this.posX,
                end.yCoord - this.posY,
                end.zCoord - this.posZ
        );
        double length = direction.lengthVector();
        if (length <= 1.0e-7D) {
            return null;
        }
        direction = direction.normalize();
        Vec3 traceStart = firstHit.hitVec.addVector(
                direction.xCoord * 1.0e-4D,
                direction.yCoord * 1.0e-4D,
                direction.zCoord * 1.0e-4D
        );

        for (int attempts = 0; attempts < 16; attempts++) {
            MovingObjectPosition next = this.worldObj.rayTraceBlocks(traceStart, end, false);
            if (next == null || next.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
                return next;
            }
            Block nextBlock = this.worldObj.getBlock(next.blockX, next.blockY, next.blockZ);
            if (!this.isPassThroughBlock(nextBlock, next.blockX, next.blockY, next.blockZ)
                    || next.hitVec == null) {
                return next;
            }
            traceStart = next.hitVec.addVector(
                    direction.xCoord * 1.0e-4D,
                    direction.yCoord * 1.0e-4D,
                    direction.zCoord * 1.0e-4D
            );
        }
        return null;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.anchored) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.setAnchorPosition(this.anchorExactX, this.anchorExactY, this.anchorExactZ);
        }

        if (this.shooter == null && this.shooterId >= 0) {
            Entity entity = this.worldObj.getEntityByID(this.shooterId);
            if (entity instanceof EntityPlayer) {
                this.shooter = (EntityPlayer) entity;
            }
        }

        if (this.shooter == null) {
            if (!this.worldObj.isRemote) {
                this.setDead();
            }
            return;
        }

        EntityPlayer player = this.shooter;
        if (!this.worldObj.isRemote && ItemHookshot.findHookStack(player, this.getEntityId()) == null) {
            if (!this.worldObj.isRemote) {
                this.setDead();
            }
            return;
        }

        if (this.anchored) {
            updateAnchoredPull(player);
            return;
        }

        flightTicks++;
        if (player.isSneaking() || flightTicks > MAX_FLIGHT_TICKS || this.getDistanceSqToEntity(player) > getMaxRangeSq()) {
            returning = true;
        }
        if (returning) {
            reelBackToPlayer(player);
        }
    }

    private double getMaxRangeSq() {
        double range = LegendGear.hookshotAnyBlock ? 40.0D : 25.0D;
        return range * range;
    }

    private void updateAnchoredPull(EntityPlayer player) {
        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;

        if (!this.worldObj.isRemote && !this.isValidMaterial(anchorX, anchorY, anchorZ)) {
            this.setDead();
            return;
        }

        if (player.isSneaking()) {
            if (!this.worldObj.isRemote) {
                this.setDead();
            }
            return;
        }

        double targetY = player.posY + player.getEyeHeight() * 0.65D;
        Vec3 toHook = Vec3.createVectorHelper(this.posX - player.posX, this.posY - targetY, this.posZ - player.posZ);
        double distance = toHook.lengthVector();
        if (distance <= 1.25D) {
            if (!this.worldObj.isRemote) {
                this.setDead();
            }
            player.fallDistance = 0.0F;
            return;
        }

        toHook = toHook.normalize();
        double strength = Math.min(PULL_MAX_STRENGTH, PULL_BASE_STRENGTH + distance * PULL_DISTANCE_STRENGTH);
        player.motionX += toHook.xCoord * strength;
        player.motionY += toHook.yCoord * strength + 0.015D;
        player.motionZ += toHook.zCoord * strength;
        player.fallDistance = 0.0F;
        player.velocityChanged = true;
    }

    private void reelBackToPlayer(EntityPlayer player) {
        if (this.getDistanceSqToEntity(player) <= CLOSE_DISTANCE_SQ) {
            if (!this.worldObj.isRemote) {
                this.setDead();
            }
            return;
        }

        this.setThrowableHeading(
                player.posX - this.posX,
                player.posY + player.getEyeHeight() * 0.65D - this.posY,
                player.posZ - this.posZ,
                (float) RETURN_SPEED,
                0.0F
        );
    }

    @Override
    public void setDead() {
        super.setDead();
        if (this.shooter != null && !this.worldObj.isRemote) {
            ItemHookshot.clearMatchingHook(this.shooter, this.getEntityId());
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (hit == null || this.anchored || this.returning) {
            return;
        }

        if (hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            Block block = this.worldObj.getBlock(hit.blockX, hit.blockY, hit.blockZ);
            if (this.isPassThroughBlock(block, hit.blockX, hit.blockY, hit.blockZ)) {
                Vec3 end = Vec3.createVectorHelper(
                        this.posX + this.motionX,
                        this.posY + this.motionY,
                        this.posZ + this.motionZ
                );
                MovingObjectPosition nextSolid = this.findNextSolidImpact(hit, end);
                if (nextSolid != null) {
                    this.onImpact(nextSolid);
                }
                return;
            }

            if (!this.worldObj.isRemote && this.isValidMaterial(hit.blockX, hit.blockY, hit.blockZ)) {
                this.anchorX = hit.blockX;
                this.anchorY = hit.blockY;
                this.anchorZ = hit.blockZ;
                this.anchorSide = hit.sideHit;
                this.anchored = true;
                this.motionX = 0.0D;
                this.motionY = 0.0D;
                this.motionZ = 0.0D;
                if (hit.hitVec != null) {
                    this.setSyncedAnchorPosition(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
                } else {
                    this.setSyncedAnchorPosition(hit.blockX + 0.5D, hit.blockY + 0.5D, hit.blockZ + 0.5D);
                }
                EntitySyncHelper.sync(this);
                this.velocityChanged = true;
            } else if (!this.worldObj.isRemote) {
                this.returning = true;
            }

            this.travelTime = Math.min(this.travelTime, 0);
            if (block == null || block.getMaterial() == Material.air) {
                return;
            }
            int id = Block.getIdFromBlock(block);
            int meta = this.worldObj.getBlockMetadata(hit.blockX, hit.blockY, hit.blockZ);

            if (!this.worldObj.isRemote) {
                this.worldObj.playSoundAtEntity(this, block.stepSound.getStepResourcePath(), 1.0F, 1.0F);
            } else {
                for (int i = 0; i < 10; i++) {
                    this.worldObj.spawnParticle("tilecrack_" + id + "_" + meta, this.posX, this.posY, this.posZ, this.rand.nextGaussian(), this.rand.nextGaussian(), this.rand.nextGaussian());
                }
            }
        } else if (hit.entityHit != null && hit.entityHit != this.shooter) {
            this.returning = true;
        }
    }

    private void setAnchorPosition(double x, double y, double z) {
        this.anchorExactX = x;
        this.anchorExactY = y;
        this.anchorExactZ = z;
        this.setPosition(x, y, z);
        this.prevPosX = x;
        this.prevPosY = y;
        this.prevPosZ = z;
        this.lastTickPosX = x;
        this.lastTickPosY = y;
        this.lastTickPosZ = z;
    }

    private void setSyncedAnchorPosition(double x, double y, double z) {
        this.setAnchorPosition(x, y, z);
    }

    public double getAnchorExactX() {
        return this.anchorExactX;
    }

    public double getAnchorExactY() {
        return this.anchorExactY;
    }

    public double getAnchorExactZ() {
        return this.anchorExactZ;
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeInt(this.shooter == null ? -1 : this.shooter.getEntityId());
        data.writeBoolean(this.anchored);
        data.writeInt(this.anchorSide);
        data.writeInt(this.anchorX);
        data.writeInt(this.anchorY);
        data.writeInt(this.anchorZ);
        data.writeDouble(this.anchorExactX);
        data.writeDouble(this.anchorExactY);
        data.writeDouble(this.anchorExactZ);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        this.shooterId = data.readInt();
        this.anchored = data.readBoolean();
        this.anchorSide = data.readInt();
        this.anchorX = data.readInt();
        this.anchorY = data.readInt();
        this.anchorZ = data.readInt();
        this.anchorExactX = data.readDouble();
        this.anchorExactY = data.readDouble();
        this.anchorExactZ = data.readDouble();
        if (this.shooterId >= 0) {
            Entity entity = this.worldObj.getEntityByID(this.shooterId);
            if (entity instanceof EntityPlayer) {
                this.shooter = (EntityPlayer) entity;
            }
        }
        if (this.anchored) {
            this.setAnchorPosition(this.anchorExactX, this.anchorExactY, this.anchorExactZ);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.shooter != null) {
            tag.setString("shooterName", this.shooter.getCommandSenderName());
        }
        tag.setByte("anchorSide", (byte)this.anchorSide);
        tag.setDouble("anchorExactX", this.anchorExactX);
        tag.setDouble("anchorExactY", this.anchorExactY);
        tag.setDouble("anchorExactZ", this.anchorExactZ);
        tag.setBoolean("anchored", this.anchored);
        tag.setInteger("anchorX", this.anchorX);
        tag.setInteger("anchorY", this.anchorY);
        tag.setInteger("anchorZ", this.anchorZ);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.shooter = this.worldObj.getPlayerEntityByName(tag.getString("shooterName"));
        if (this.shooter != null) {
            this.shooterId = this.shooter.getEntityId();
        }
        this.anchorSide = tag.getByte("anchorSide");
        this.anchorExactX = tag.getDouble("anchorExactX");
        this.anchorExactY = tag.getDouble("anchorExactY");
        this.anchorExactZ = tag.getDouble("anchorExactZ");
        this.anchored = tag.getBoolean("anchored");
        this.anchorX = tag.getInteger("anchorX");
        this.anchorY = tag.getInteger("anchorY");
        this.anchorZ = tag.getInteger("anchorZ");
        if (this.anchored) {
            this.setAnchorPosition(this.anchorExactX, this.anchorExactY, this.anchorExactZ);
        }
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        tag.setBoolean("anchored", this.anchored);
        tag.setInteger("anchorSide", this.anchorSide);
        tag.setInteger("anchorX", this.anchorX);
        tag.setInteger("anchorY", this.anchorY);
        tag.setInteger("anchorZ", this.anchorZ);
        tag.setDouble("anchorExactX", this.anchorExactX);
        tag.setDouble("anchorExactY", this.anchorExactY);
        tag.setDouble("anchorExactZ", this.anchorExactZ);
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        this.anchored = tag.getBoolean("anchored");
        this.anchorSide = tag.getInteger("anchorSide");
        this.anchorX = tag.getInteger("anchorX");
        this.anchorY = tag.getInteger("anchorY");
        this.anchorZ = tag.getInteger("anchorZ");
        this.anchorExactX = tag.getDouble("anchorExactX");
        this.anchorExactY = tag.getDouble("anchorExactY");
        this.anchorExactZ = tag.getDouble("anchorExactZ");
        if (this.anchored) {
            this.setAnchorPosition(this.anchorExactX, this.anchorExactY, this.anchorExactZ);
        }
    }
}
