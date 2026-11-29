package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Thrown frisbee; tamed Man Dogs, Hotdogs and wolves chase it ({@link com.voidsrift.riftflux.pets.EntityAIFetchFrisbee}). Turns back into the item after resting on the ground. */
public class EntityFrisbee extends Entity implements IEntityAdditionalSpawnData {
    private static final int PICKUP_DELAY = 30;

    private int xTile;
    private int yTile;
    private int zTile;
    private int inTile;
    private boolean inGround;
    private double initialVelocity;
    private double bounceFactor;
    private int lifespan;

    public EntityFrisbee(World worldIn) {
        super(worldIn);
        setSize(0.25F, 0.25F);
        xTile = -1;
        yTile = -1;
        zTile = -1;
        inTile = 0;
        inGround = false;
        initialVelocity = 1.0D;
        bounceFactor = 0.14999999999999999D;
        lifespan = 120;
    }

    public EntityFrisbee(World worldIn, Entity entity) {
        this(worldIn);

        setRotation(entity.rotationYaw, 0.0F);

        double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180F);
        double d1 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180F);
        motionX = 0.59999999999999998D * d * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);
        motionY = -0.69999999999999996D * (double) MathHelper.sin((entity.rotationPitch / 180F) * (float) Math.PI);
        motionZ = 0.59999999999999998D * d1 * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);
        // 1.2.5 released it at eye height.
        setPosition(entity.posX + d * 0.80000000000000004D, entity.posY + entity.getEyeHeight(), entity.posZ + d1 * 0.80000000000000004D + (3D * d1 + d));
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
    }

    public EntityFrisbee(World worldIn, double d, double d1, double d2) {
        this(worldIn);
        setPosition(d, d1, d2);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setVelocity(double d, double d1, double d2) {
        motionX = d;
        motionY = d1;
        motionZ = d2;

        if (prevRotationPitch == 0.0F && prevRotationYaw == 0.0F) {
            float f = MathHelper.sqrt_double(d * d + d2 * d2);
            prevRotationYaw = rotationYaw = (float) ((Math.atan2(d, d2) * 180D) / Math.PI);
            prevRotationPitch = rotationPitch = (float) ((Math.atan2(d1, f) * 180D) / Math.PI);
        }
    }

    @Override
    public void onUpdate() {
        double d = motionX;
        double d1 = motionY;

        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;

        moveEntity(motionX, motionY, motionZ);

        if (handleWaterMovement()) {
            motionY += 0.0087999999523162842D;
            motionX *= 0.97999999999999998D;
            motionZ *= 0.68000000000000005D;
        }

        if (motionX != d) {
            motionX = -bounceFactor * d;
        }

        if (motionY != d1) {
            motionY = -bounceFactor * d1;
        } else if (!handleWaterMovement()) {
            motionY -= 0.0050000000000000001D;
        }

        motionX *= 0.97999999999999998D;
        motionY *= 0.999D;
        motionZ *= 0.97999999999999998D;

        if (isCollidedVertically) {
            motionX *= 0.25D;
            motionZ *= 0.25D;
        }

        if (onGround && lifespan-- < 0) {
            if (!worldObj.isRemote) {
                dropItem(CreepsItems.frisbee, 1);
            }

            setDead();
        }
    }

    /**
     * Smooth flight, as for LegendGear bombs: the spawn carries the exact position and motion (the vanilla spawn
     * packet rounds both), and the client then flies the frisbee itself, taking a server position only when it has
     * drifted more than 2 blocks. Both sides run the same physics, so small corrections only caused jitter.
     */
    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeDouble(posX);
        data.writeDouble(posY);
        data.writeDouble(posZ);
        data.writeDouble(motionX);
        data.writeDouble(motionY);
        data.writeDouble(motionZ);
        data.writeFloat(rotationYaw);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        setPosition(data.readDouble(), data.readDouble(), data.readDouble());
        motionX = data.readDouble();
        motionY = data.readDouble();
        motionZ = data.readDouble();
        prevRotationYaw = rotationYaw = data.readFloat();
        prevPosX = lastTickPosX = posX;
        prevPosY = lastTickPosY = posY;
        prevPosZ = lastTickPosZ = posZ;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        double dx = x - posX;
        double dy = y - posY;
        double dz = z - posZ;
        setRotation(yaw, pitch);
        if (dx * dx + dy * dy + dz * dz > 4.0D) {
            setPosition(x, y, z);
            prevPosX = lastTickPosX = posX;
            prevPosY = lastTickPosY = posY;
            prevPosZ = lastTickPosZ = posZ;
        }
    }

    /** 1.2.5 frisbees were item entities: any player can pick one up once it has flown 30 ticks. */
    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (worldObj.isRemote || isDead || ticksExisted < PICKUP_DELAY) {
            return;
        }
        if (player.inventory.addItemStackToInventory(new ItemStack(CreepsItems.frisbee))) {
            playSound("random.pop", 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            player.onItemPickup(this, 1);
            setDead();
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double d) {
        double d1 = boundingBox.getAverageEdgeLength() * 4.0D * 64.0D;
        return d < d1 * d1;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("xTile", xTile);
        compound.setInteger("yTile", yTile);
        compound.setInteger("zTile", zTile);
        compound.setInteger("inTile", inTile);
        compound.setBoolean("inGround", inGround);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        xTile = compound.getInteger("xTile");
        yTile = compound.getInteger("yTile");
        zTile = compound.getInteger("zTile");
        inTile = compound.getInteger("inTile");
        inGround = compound.getBoolean("inGround");
    }
}
