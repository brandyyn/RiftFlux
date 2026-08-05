package net.nmccoy.legendgear.legacy.entities;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class EntityBomb extends Entity implements IEntityAdditionalSpawnData {

    public static final String PLAYER_BOMB_LIFT_TAG = "BombLift";
    public static final String PLAYER_BOMB_CARRYING_TIME_TAG = "bombCarryingTime";
    public static final int LONG_FUSE_TIME = 80;
    public static final int SHORT_FUSE_TIME = 10;
    public static final double SLOW_PULSE = 0.1D;
    public static final double FAST_PULSE = 1.0D;
    private static final double CARRY_FORWARD_OFFSET = 0.15D;
    private static final double CARRY_VERTICAL_OFFSET = 0.55D;
    private static final int THROWN_SPAWN_DATA_BYTES = 104;

    public EntityLivingBase thrower;
    public int fuse;
    public boolean primed;
    public double pulse;
    public boolean was_on_arrow;
    public boolean unblastable;
    private int ridingEntityId = -1;
    private int lastFuseTick = Integer.MIN_VALUE;

    public EntityBomb(World world) {
        super(world);
        this.noClip = false;
        this.setSize(0.5F, 0.5F);
    }

    public EntityBomb(World world, EntityLivingBase thrower, int fuseTime) {
        super(world);
        this.thrower = thrower;
        this.setSize(0.5F, 0.5F);
        this.launchFromLiving(thrower, 0.5F, 0.0F);
        this.fuse = fuseTime;
        this.noClip = false;
        this.setSize(0.5F, 0.5F);
        this.unblastable = this.fuse <= SHORT_FUSE_TIME;
    }

    public EntityBomb(World world, double x, double y, double z, int fuseTime) {
        super(world);
        this.setPosition(x, y, z);
        this.fuse = fuseTime;
        this.noClip = false;
        this.setSize(0.5F, 0.5F);
        this.unblastable = this.fuse <= SHORT_FUSE_TIME;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead && this.ridingEntity == null && this.onGround;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    public static int getConfiguredLongFuseTime() {
        return Math.max(1, LegendGear.bombFuseTime);
    }

    public static int getConfiguredShortFuseTime() {
        return Math.max(1, Math.min(SHORT_FUSE_TIME, getConfiguredLongFuseTime()));
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        if (((int) this.pulse) % 2 == 1) {
            return 240;
        }
        return super.getBrightnessForRender(partialTicks);
    }

    public void setThrowableHeading(double x, double y, double z, float velocity, float inaccuracy) {
        float magnitude = MathHelper.sqrt_double(x * x + y * y + z * z);
        x /= magnitude;
        y /= magnitude;
        z /= magnitude;
        x += this.rand.nextGaussian() * 0.007499999832361937D * inaccuracy;
        y += this.rand.nextGaussian() * 0.007499999832361937D * inaccuracy;
        z += this.rand.nextGaussian() * 0.007499999832361937D * inaccuracy;
        x *= velocity;
        y *= velocity;
        z *= velocity;
        this.motionX = x;
        this.motionY = y;
        this.motionZ = z;
        float horizontalMagnitude = MathHelper.sqrt_double(x * x + z * z);
        this.prevRotationYaw = this.rotationYaw = (float) (Math.atan2(x, z) * 180.0D / Math.PI);
        this.prevRotationPitch = this.rotationPitch = (float) (Math.atan2(y, horizontalMagnitude) * 180.0D / Math.PI);
    }

    public void throwFromPlayer(EntityPlayer player) {
        if (player == null) {
            return;
        }
        this.clearMountedCarrier();
        this.thrower = player;
        this.was_on_arrow = false;
        this.updateCarriedPosition(player);
        this.applyPlayerThrowMotion(player);
        this.syncThrownMotion(player);
    }

    public void prepareThrownFromBombBag(EntityPlayer player) {
        if (player == null) {
            return;
        }
        this.thrower = player;
        this.was_on_arrow = false;
        this.updateCarriedPosition(player);
        this.applyPlayerThrowMotion(player);
        this.markSpawnAligned();
    }

    public void syncThrownMotion(EntityPlayer player) {
        if (!this.worldObj.isRemote && player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(new S18PacketEntityTeleport(this));
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(this));
        }
    }

    public void syncThrownVelocity(EntityPlayer player) {
        if (!this.worldObj.isRemote && player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(this));
        }
    }

    public boolean shouldRenderAtCurrentPosition() {
        return false;
    }

    public void markNoInterpolation() {
        this.resetInterpolationToCurrentPosition();
    }

    public void markSpawnAligned() {
        this.resetInterpolationToCurrentPosition();
    }

    private void applyPlayerThrowMotion(EntityPlayer player) {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;
        float speed = 0.8F;
        this.motionX = -MathHelper.sin(player.rotationYaw / 180.0F * (float) Math.PI)
                * MathHelper.cos(player.rotationPitch / 180.0F * (float) Math.PI) * speed;
        this.motionZ = MathHelper.cos(player.rotationYaw / 180.0F * (float) Math.PI)
                * MathHelper.cos(player.rotationPitch / 180.0F * (float) Math.PI) * speed;
        this.motionY = -MathHelper.sin(player.rotationPitch / 180.0F * (float) Math.PI) * speed + 0.2D;
        this.rotationYaw = player.rotationYaw;
        this.prevRotationYaw = this.rotationYaw;
        this.rotationPitch = player.rotationPitch;
        this.prevRotationPitch = this.rotationPitch;
        this.fallDistance = 0.0F;
        this.isAirBorne = true;
        this.velocityChanged = true;
    }

    public void fizzle() {
        this.clearMountedCarrier();
        this.setDead();
        if (!this.worldObj.isRemote) {
            this.worldObj.spawnEntityInWorld(new EntityItem(
                    this.worldObj,
                    this.posX,
                    this.posY,
                    this.posZ,
                    new ItemStack(LegendGear.bombItem)
            ));
            this.worldObj.playSoundAtEntity(this, "random.fizz", 1.0F, 1.7F);
        } else {
            for (int i = 0; i < 3; i++) {
                this.worldObj.spawnParticle("explode", this.posX, this.posY + 0.5D, this.posZ, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.isDead) {
            return;
        }

        if (this.ridingEntity == null && this.ridingEntityId >= 0) {
            Entity mount = this.worldObj.getEntityByID(this.ridingEntityId);
            if (mount != null) {
                this.mountEntity(mount);
                this.was_on_arrow = mount instanceof EntityArrow;
                this.ridingEntityId = -1;
            }
        }

        if (this.isInWater()) {
            this.fizzle();
            return;
        }

        boolean carriedByPlayer = this.ridingEntity instanceof EntityPlayer;
        if (carriedByPlayer) {
            EntityPlayer player = (EntityPlayer) this.ridingEntity;
            player.getEntityData().setBoolean(PLAYER_BOMB_LIFT_TAG, true);
            player.getEntityData().setInteger(
                    PLAYER_BOMB_CARRYING_TIME_TAG,
                    player.getEntityData().getInteger(PLAYER_BOMB_CARRYING_TIME_TAG) + 1
            );
            this.updateCarriedPosition(player);
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
        }

        if (this.worldObj.isRemote) {
            this.worldObj.spawnParticle("smoke", this.posX, this.posY + 0.6D, this.posZ, 0.0D, 0.0D, 0.0D);
        }

        if (!carriedByPlayer) {
            this.motionY -= 0.04F;
            float friction = 0.98F;
            if (this.onGround) {
                friction = 0.58800006F;
                int x = MathHelper.floor_double(this.posX);
                int y = MathHelper.floor_double(this.boundingBox.minY) - 1;
                int z = MathHelper.floor_double(this.posZ);
                Block block = this.worldObj.getBlock(x, y, z);
                if (block != null && block.getMaterial() != Material.air) {
                    friction = block.slipperiness * 0.98F;
                }
            }

            this.motionX *= friction;
            this.motionY *= 0.9800000190734863D;
            this.motionZ *= friction;

            if (this.ridingEntity == null) {
                this.moveEntity(this.motionX, this.motionY, this.motionZ);
            }
        }

        if (!this.tickFuse()) {
            this.detonate();
        } else if (this.ridingEntity instanceof EntityArrow) {
            EntityArrow arrow = (EntityArrow) this.ridingEntity;
            this.motionX = arrow.motionX;
            this.motionY = arrow.motionY;
            this.motionZ = arrow.motionZ;
            this.setPosition(arrow.posX, arrow.posY, arrow.posZ);
            this.prevPosX = arrow.prevPosX;
            this.prevPosY = arrow.prevPosY;
            this.prevPosZ = arrow.prevPosZ;
            this.lastTickPosX = arrow.lastTickPosX;
            this.lastTickPosY = arrow.lastTickPosY;
            this.lastTickPosZ = arrow.lastTickPosZ;
            if (arrow.arrowShake != 0) {
                this.detonate();
            }
            this.was_on_arrow = true;
        } else if (this.was_on_arrow) {
            this.detonate();
        }
    }

    public void detonate() {
        if (!this.worldObj.isRemote) {
            Entity mount = this.ridingEntity;
            if (mount instanceof EntityPlayer) {
                this.updateCarriedPosition((EntityPlayer) mount);
            } else if (mount != null) {
                this.setPosition(mount.posX, mount.posY, mount.posZ);
            }
            if (mount != null) {
                this.clearMountedCarrier();
                if (mount instanceof EntityArrow) {
                    mount.setDead();
                }
            }
            this.worldObj.spawnEntityInWorld(new EntityBombBlast(this.worldObj, this.thrower, this.posX, this.posY, this.posZ));
        }
        this.setDead();
    }

    @Override
    public void updateRidden() {
        if (this.ridingEntity instanceof EntityPlayer) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.updateCarriedPosition((EntityPlayer) this.ridingEntity);
            if (!this.tickFuse()) {
                this.detonate();
            }
            return;
        }
        super.updateRidden();
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeInt(this.fuse);
        data.writeInt(this.ridingEntity == null ? -1 : this.ridingEntity.getEntityId());
        data.writeBoolean(this.unblastable);
        data.writeDouble(this.posX);
        data.writeDouble(this.posY);
        data.writeDouble(this.posZ);
        data.writeDouble(this.motionX);
        data.writeDouble(this.motionY);
        data.writeDouble(this.motionZ);
        data.writeDouble(this.prevPosX);
        data.writeDouble(this.prevPosY);
        data.writeDouble(this.prevPosZ);
        data.writeDouble(this.lastTickPosX);
        data.writeDouble(this.lastTickPosY);
        data.writeDouble(this.lastTickPosZ);
        data.writeFloat(this.rotationYaw);
        data.writeFloat(this.rotationPitch);
        data.writeInt(0);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        this.fuse = data.readInt();
        this.ridingEntityId = data.readInt();
        this.unblastable = data.readBoolean();
        if (data.readableBytes() < THROWN_SPAWN_DATA_BYTES) {
            return;
        }
        double precisePosX = data.readDouble();
        double precisePosY = data.readDouble();
        double precisePosZ = data.readDouble();
        this.setPosition(precisePosX, precisePosY, precisePosZ);
        this.motionX = data.readDouble();
        this.motionY = data.readDouble();
        this.motionZ = data.readDouble();
        this.prevPosX = data.readDouble();
        this.prevPosY = data.readDouble();
        this.prevPosZ = data.readDouble();
        this.lastTickPosX = data.readDouble();
        this.lastTickPosY = data.readDouble();
        this.lastTickPosZ = data.readDouble();
        this.rotationYaw = data.readFloat();
        this.prevRotationYaw = this.rotationYaw;
        this.rotationPitch = data.readFloat();
        this.prevRotationPitch = this.rotationPitch;
        this.isAirBorne = Math.abs(this.motionX) + Math.abs(this.motionY) + Math.abs(this.motionZ) > 0.0D;
        if (data.readableBytes() >= 4) {
            data.readInt();
        }
        this.resetInterpolationToCurrentPosition();
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        double deltaX = x - this.posX;
        double deltaY = y - this.posY;
        double deltaZ = z - this.posZ;
        double deltaSq = deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
        this.setRotation(yaw, pitch);
        if (deltaSq > 4.0D) {
            this.setPosition(x, y, z);
            this.resetInterpolationToCurrentPosition();
        }
    }

    private void resetInterpolationToCurrentPosition() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (player == null || this.isDead || this.ridingEntity != null) {
            return false;
        }

        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() == LegendGear.bombBag) {
            this.tryStoreInBombBag(player, held);
            return true;
        }

        if (!this.onGround) {
            return false;
        }

        if (!this.worldObj.isRemote && player.riddenByEntity == null) {
            this.mountEntity(player);
            player.getEntityData().setBoolean(PLAYER_BOMB_LIFT_TAG, true);
            player.getEntityData().setInteger(PLAYER_BOMB_CARRYING_TIME_TAG, 0);
            this.updateCarriedPosition(player);
            this.worldObj.playSoundAtEntity(player, "legendgear:lift", 0.3F, 1.0F);
            if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this, player));
            }
        }
        return true;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.fuse = tag.getInteger("fuse");
        this.unblastable = tag.getBoolean("unblastable");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("fuse", this.fuse);
        tag.setBoolean("unblastable", this.unblastable);
    }

    private void launchFromLiving(EntityLivingBase thrower, float velocity, float inaccuracy) {
        this.setLocationAndAngles(
                thrower.posX,
                thrower.posY + thrower.getEyeHeight(),
                thrower.posZ,
                thrower.rotationYaw,
                thrower.rotationPitch
        );
        this.posX -= MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
        this.posY -= 0.10000000149011612D;
        this.posZ -= MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
        this.setPosition(this.posX, this.posY, this.posZ);
        this.yOffset = 0.0F;
        float speed = 0.4F;
        double launchX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI)
                * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * speed;
        double launchZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI)
                * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * speed;
        double launchY = -MathHelper.sin(this.rotationPitch / 180.0F * (float) Math.PI) * speed;
        this.setThrowableHeading(launchX, launchY, launchZ, velocity, inaccuracy);
    }

    private void updateCarriedPosition(EntityPlayer player) {
        if (player == null) {
            return;
        }
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;
        float yawRadians = player.rotationYaw / 180.0F * (float) Math.PI;
        double carriedX = player.posX - MathHelper.sin(yawRadians) * CARRY_FORWARD_OFFSET;
        double carriedY = player.posY + player.getEyeHeight() + CARRY_VERTICAL_OFFSET;
        double carriedZ = player.posZ + MathHelper.cos(yawRadians) * CARRY_FORWARD_OFFSET;
        this.setPosition(carriedX, carriedY, carriedZ);
        this.rotationYaw = player.rotationYaw;
        this.prevRotationYaw = this.rotationYaw;
        this.rotationPitch = 0.0F;
        this.prevRotationPitch = this.rotationPitch;
    }

    private void clearMountedCarrier() {
        Entity mount = this.ridingEntity;
        if (mount instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) mount;
            player.getEntityData().setBoolean(PLAYER_BOMB_LIFT_TAG, false);
            player.getEntityData().setInteger(PLAYER_BOMB_CARRYING_TIME_TAG, 0);
        }
        if (mount != null) {
            this.mountEntity(null);
            this.ridingEntityId = -1;
            if (!this.worldObj.isRemote && mount instanceof EntityPlayerMP) {
                ((EntityPlayerMP) mount).playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this, null));
            }
        }
    }

    public boolean canStoreInBombBag() {
        return !this.isDead && this.ridingEntity == null;
    }

    public boolean tryStoreInBombBag(EntityPlayer player, ItemStack bag) {
        if (bag == null || bag.getItem() != LegendGear.bombBag) {
            return false;
        }
        if (!this.canStoreInBombBag()) {
            return false;
        }
        if (bag.getItemDamage() >= LegendGear.maxBombBagCapacity) {
            this.syncBombBag(player);
            return true;
        }
        if (!this.worldObj.isRemote) {
            bag.setItemDamage(Math.min(LegendGear.maxBombBagCapacity, bag.getItemDamage() + 1));
            this.syncBombBag(player);
            this.setDead();
            this.worldObj.playSoundAtEntity(player, "random.pop", 0.4F, 1.4F);
        }
        return true;
    }

    private void syncBombBag(EntityPlayer player) {
        if (player == null) {
            return;
        }
        player.inventory.markDirty();
        if (player.inventoryContainer != null) {
            player.inventoryContainer.detectAndSendChanges();
        }
    }

    private boolean tickFuse() {
        if (this.lastFuseTick == this.ticksExisted) {
            return this.fuse > 0 && !this.isBurning();
        }
        this.lastFuseTick = this.ticksExisted;
        if (!this.primed) {
            this.primed = true;
              this.worldObj.playSoundAtEntity(this, "game.tnt.primed", 1.0F, 1.0F);
        }

        this.fuse--;
        if (this.fuse < SHORT_FUSE_TIME) {
            this.pulse += FAST_PULSE;
        } else {
            this.pulse += SLOW_PULSE;
        }
        return this.fuse > 0 && !this.isBurning();
    }
}
