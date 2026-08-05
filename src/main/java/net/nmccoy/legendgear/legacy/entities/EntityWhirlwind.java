package net.nmccoy.legendgear.legacy.entities;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.List;

public class EntityWhirlwind extends EntityThrowable implements IEntityAdditionalSpawnData {

    private int throwerID;

    public EntityWhirlwind(World world) {
        super(world);
    }

    public EntityWhirlwind(World world, EntityLivingBase thrower) {
        super(world, thrower);
        this.throwerID = thrower.getEntityId();
        this.setLocationAndAngles(thrower.posX, thrower.posY + thrower.getEyeHeight(), thrower.posZ, thrower.rotationYaw, thrower.rotationPitch);
        this.setPosition(this.posX, this.posY, this.posZ);
        this.yOffset = 0.0F;
        float speed = 0.4F;
        this.motionX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI)
                * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * speed;
        this.motionZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI)
                * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * speed;
        this.motionY = -MathHelper.sin((this.rotationPitch + this.func_70183_g()) / 180.0F * (float) Math.PI) * speed;
        this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.func_70182_d(), 0.0F);
    }

    private static Vec3 vec(double x, double y, double z) {
        return Vec3.createVectorHelper(x, y, z);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.worldObj.isRemote) {
            Vec3 forward = vec(this.motionX, this.motionY, this.motionZ);
            if (forward.lengthVector() > 0.0D) {
                forward = forward.normalize();
                Vec3 right = forward.crossProduct(vec(0.0D, 1.0D, 0.0D));
                if (right.lengthVector() > 0.0D) {
                    right = right.normalize();
                    Vec3 up = right.crossProduct(forward).normalize();
                    double theta = this.ticksExisted * -0.4D;
                    double radius = 1.0D;
                    double radius2 = 0.5D;
                    double velocity = 0.3D;
                    for (int i = 0; i < 3; i++) {
                        double lx = Math.cos(theta);
                        double ly = Math.sin(theta);
                        Vec3 out = vec(
                                right.xCoord * lx + up.xCoord * ly,
                                right.yCoord * lx + up.yCoord * ly,
                                right.zCoord * lx + up.zCoord * ly
                        );
                        if (!this.isInWater()) {
                            this.worldObj.spawnParticle("spell", this.posX + out.xCoord * radius, this.posY + out.yCoord * radius, this.posZ + out.zCoord * radius, out.xCoord * velocity, out.yCoord * velocity, out.zCoord * velocity);
                            this.worldObj.spawnParticle("explode", this.posX + out.xCoord * radius2, this.posY + out.yCoord * radius2, this.posZ + out.zCoord * radius2, out.xCoord * velocity, out.yCoord * velocity, out.zCoord * velocity);
                        } else {
                            this.worldObj.spawnParticle("bubble", this.posX + out.xCoord * radius2, this.posY + out.yCoord * radius2, this.posZ + out.zCoord * radius2, out.xCoord * velocity, out.yCoord * velocity, out.zCoord * velocity);
                        }
                        theta += Math.PI * 2.0D / 3.0D;
                    }
                }
            }
        }

        List entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(1.0D, 1.0D, 1.0D));
        for (Object object : entities) {
            Entity entity = (Entity) object;
            if ((LegendGear.medallionEffectsAffectPlayer || entity.getEntityId() != this.throwerID)
                    && entity instanceof EntityLivingBase) {
                entity.motionX = this.motionX;
                entity.motionY = this.motionY;
                entity.motionZ = this.motionZ;
                entity.velocityChanged = true;
            }
        }

        if (this.ticksExisted > 30) {
            this.setDead();
        }
    }

    @Override
    protected float getGravityVelocity() {
        return 0.0F;
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            this.setDead();
        }
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeInt(this.throwerID);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        this.throwerID = data.readInt();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("throwerID", this.throwerID);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.throwerID = tag.getInteger("throwerID");
    }
}
