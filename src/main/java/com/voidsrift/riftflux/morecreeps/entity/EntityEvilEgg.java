package com.voidsrift.riftflux.morecreeps.entity;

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

/** Thrown evil egg: explodes on impact, or rarely hatches an Evil Chicken instead. */
public class EntityEvilEgg extends EntityThrowable {
    protected double bounceFactor;
    protected boolean exploded;
    protected double initialVelocity;
    /** The thrower, credited with the explosion as in 1.2.5. Not saved: a reloaded egg explodes unattributed. */
    protected Entity owner;

    public EntityEvilEgg(World world) {
        super(world);
        setSize(0.25F, 0.25F);
        bounceFactor = 0.84999999999999998D;
        initialVelocity = 1.0D;
        exploded = false;
    }

    public EntityEvilEgg(World world, Entity entity) {
        this(world);
        owner = entity;

        setRotation(entity.rotationYaw, 0.0F);

        double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180F);
        double d1 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180F);
        motionX = 1.1000000000000001D * d * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);
        motionY = -1.1000000000000001D * (double) MathHelper.sin((entity.rotationPitch / 180F) * (float) Math.PI);
        motionZ = 1.1000000000000001D * d1 * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);
        // 1.2.5 released it at eye height.
        setPosition(entity.posX + d * 0.80000000000000004D, entity.posY + entity.getEyeHeight(), entity.posZ + d1 * 0.80000000000000004D);
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
    }

    public EntityEvilEgg(World world, double x, double y, double z) {
        this(world);
        setPosition(x, y, z);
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
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double d) {
        double d1 = boundingBox.getAverageEdgeLength() * 4.0D;
        d1 *= 64.0D;
        return d < d1 * d1;
    }

    @Override
    protected void onImpact(MovingObjectPosition result) {
    }

    private void explode() {
        if (!exploded && !worldObj.isRemote) {
            exploded = true;
            worldObj.createExplosion(owner, posX, posY, posZ, ItemsConfig.EVIL_EGG_EXPLOSION, true);
            setDead();
        }
    }

    /** On a collision the egg rarely hatches an Evil Chicken; otherwise it explodes. */
    private void hatchOrExplode() {
        if (rand.nextInt(40) == 0) {
            if (!worldObj.isRemote) {
                EntityEvilChicken evilChicken = new EntityEvilChicken(worldObj);
                evilChicken.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0.0F);
                evilChicken.motionX = rand.nextFloat() * 0.3F;
                evilChicken.motionY = rand.nextFloat() * 0.4F;
                evilChicken.motionZ = rand.nextFloat() * 0.4F;
                worldObj.spawnEntityInWorld(evilChicken);
            }
        } else {
            explode();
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

        if (motionX != d) {
            hatchOrExplode();
        }

        // 1.12.2 tested the vertical collision twice, giving it two hatch-or-explode rolls; kept as is.
        if (motionY != d1) {
            hatchOrExplode();
        }

        if (motionY != d1) {
            hatchOrExplode();
        } else {
            motionY -= 0.040000000000000001D;
        }

        motionX *= 0.97999999999999998D;
        motionY *= 0.995D;
        motionZ *= 0.97999999999999998D;

        if (handleWaterMovement()) {
            for (int i = 0; i < 8; i++) {
                for (int k = 0; k < 10; k++) {
                    float f = 0.85F;
                    worldObj.spawnParticle("bubble", posX - motionX - 0.25D * (double) f, posY - motionY - 0.25D * (double) f,
                            posZ - motionZ - 0.25D * (double) f, motionX, motionY, motionZ);
                }
            }

            setDead();
        }

        @SuppressWarnings("unchecked")
        List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this,
                boundingBox.addCoord(motionX, motionY, motionZ).expand(1.0D, 1.0D, 1.0D));
        for (Entity entity : entities) {
            if (entity.canBeCollidedWith() && !(entity instanceof EntityPlayer)) {
                explode();
            }
        }
    }
}
