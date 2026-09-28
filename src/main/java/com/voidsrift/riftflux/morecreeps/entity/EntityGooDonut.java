package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.List;

/**
 * Thrown goo donut (1.2.5 {@code CREEPSEntityGooDonut}): bounces around and explodes with strength 3.85 when its
 * 30-tick fuse runs out or it touches a creature. Water defuses it back into the item.
 */
public class EntityGooDonut extends EntityThrowable {
    protected double bounceFactor;
    protected double initialVelocity;
    protected int fuse;
    protected boolean exploded;

    public EntityGooDonut(World world) {
        super(world);
        setSize(0.25F, 0.25F);
        initialVelocity = 1.0D;
        bounceFactor = 0.84999999999999998D;
        exploded = false;
        fuse = 30;
    }

    public EntityGooDonut(World world, Entity entity) {
        this(world);

        setRotation(entity.rotationYaw, 0.0F);

        double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180F);
        double d1 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180F);

        motionX = 0.69999999999999996D * d * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);
        motionY = -0.80000000000000004D * (double) MathHelper.sin((entity.rotationPitch / 180F) * (float) Math.PI);
        motionZ = 0.69999999999999996D * d1 * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);

        // 1.2.5 released it at eye height.
        setPosition(entity.posX + d * 0.80000000000000004D, entity.posY + entity.getEyeHeight(), entity.posZ + d1 * 0.80000000000000004D);

        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
    }

    @Override
    public void onUpdate() {
        double d = motionX;
        double d1 = motionY;
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        moveEntity(motionX, motionY, motionZ);

        if (motionX != d) {
            motionX = -bounceFactor * d;
        }

        if (motionY != d1) {
            motionY = -bounceFactor * d1;
        } else {
            motionY -= 0.040000000000000001D;
        }

        motionX *= 0.97999999999999998D;
        motionY *= 0.995D;
        motionZ *= 0.97999999999999998D;

        if (fuse-- <= 0) {
            explode();
        }

        // 1.2.5 also went off on touching any creature other than a player.
        if (!worldObj.isRemote && !isDead) {
            @SuppressWarnings("unchecked")
            List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this,
                    boundingBox.addCoord(motionX, motionY, motionZ).expand(1.0D, 1.0D, 1.0D));
            for (Entity entity : entities) {
                if (entity.canBeCollidedWith() && !(entity instanceof EntityPlayer)) {
                    explode();
                    break;
                }
            }
        }

        if (handleWaterMovement()) {
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 10; j++) {
                    float f = 0.85F;
                    worldObj.spawnParticle("bubble", posX - motionX - 0.25D * (double) f, posY - motionY - 0.25D * (double) f,
                            posZ - motionZ - 0.25D * (double) f, motionX, motionY, motionZ);
                }
            }

            setDead();

            if (!worldObj.isRemote) {
                dropItem(CreepsItems.gooDonut, 1);
            }
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition result) {
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double d) {
        double d1 = boundingBox.getAverageEdgeLength() * 4.0D;
        d1 *= 64.0D;
        return d < d1 * d1;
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

    private void explode() {
        if (!exploded) {
            exploded = true;
            if (!worldObj.isRemote) {
                worldObj.createExplosion(null, posX, posY, posZ, ItemsConfig.GOO_DONUT_EXPLOSION, true);
            }
            setDead();
        }
    }
}
