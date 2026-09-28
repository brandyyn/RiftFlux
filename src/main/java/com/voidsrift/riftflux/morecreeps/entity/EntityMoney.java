package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.CreepsPlayerData;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageSetLawyerFine;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Thrown money (1.2.5 {@code CREEPSEntityMoney}): a light bill that flutters down and barely bounces, floats in
 * water and can be picked up again. In flight it pays 50 off the thrower's Lawyer fine when it reaches a Lawyer
 * From Hell, and hurts a Preacher it hits (credited to the thrower; the False Idol achievement for a Preacher
 * killed by money is granted centrally in {@code MoreCreepsEvents}).
 */
public class EntityMoney extends EntityCreepItem {
    private static final double BOUNCE_FACTOR = 0.15D;

    public EntityMoney(World world) {
        super(world, new ItemStack(CreepsItems.money));
    }

    public EntityMoney(World world, double x, double y, double z) {
        super(world, x, y, z, new ItemStack(CreepsItems.money));
    }

    public EntityMoney(World world, Entity entity) {
        this(world);

        double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F);
        double d1 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F);

        // 1.2.5 released it at eye height.
        setPosition(entity.posX + d * 0.8D, entity.posY + entity.getEyeHeight(), entity.posZ + d1 * 0.8D);
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;

        rotationYaw = entity.rotationYaw;

        motionX = 0.6D * d * (double) MathHelper.cos((entity.rotationPitch / 180.0F) * (float) Math.PI);
        motionY = -0.7D * (double) MathHelper.sin((entity.rotationPitch / 180.0F) * (float) Math.PI);
        motionZ = 0.6D * d1 * (double) MathHelper.cos((entity.rotationPitch / 180.0F) * (float) Math.PI);
    }

    /** 1.2.5 bill physics: weak bounce off walls and floors, slow fall, buoyant in water, grips the ground. */
    @Override
    protected void updateMotion() {
        double prevX = motionX;
        double prevY = motionY;
        double prevZ = motionZ;
        moveEntity(motionX, motionY, motionZ);

        boolean inWater = isInWater();
        if (inWater) {
            motionY += 0.0088D;
            motionX *= 0.98D;
            motionZ *= 0.68D;
        }
        if (motionX != prevX) {
            motionX = -BOUNCE_FACTOR * prevX;
        }
        // 1.2.5 only bounced on X and Y; Z bounces the same way here so walls behave alike.
        if (motionZ != prevZ) {
            motionZ = -BOUNCE_FACTOR * prevZ;
        }
        if (motionY != prevY) {
            motionY = -BOUNCE_FACTOR * prevY;
        } else if (!inWater) {
            motionY -= 0.005D;
        }
        motionX *= 0.98D;
        motionY -= 0.008D;
        motionZ *= 0.98D;
        if (isCollidedVertically) {
            motionX *= 0.15D;
            motionZ *= 0.15D;
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (isDead || onGround || worldObj.isRemote) {
            return;
        }

        @SuppressWarnings("unchecked")
        List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this,
                boundingBox.addCoord(motionX, motionY, motionZ).expand(0.5D, 0.5D, 0.5D));
        for (Entity entity : entities) {
            if (!entity.canBeCollidedWith()) {
                continue;
            }
            if (entity instanceof EntityPreacher) {
                EntityPlayer thrower = getThrowerEntity();
                entity.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), ItemsConfig.MONEY_DAMAGE);
                setDead();
                return;
            }
            if (entity instanceof EntityLawyerFromHell) {
                EntityPlayer thrower = getThrowerEntity();
                if (thrower != null) {
                    CreepsPlayerData data = CreepsPlayerData.get(thrower);
                    data.takeFine(50);
                    if (thrower instanceof EntityPlayerMP) {
                        CreepsNetwork.CHANNEL.sendTo(new MessageSetLawyerFine(data.getFine()), (EntityPlayerMP) thrower);
                    }
                }

                // One payment per bill: 1.12.2 kept iterating and charged every lawyer in range.
                setDead();
                return;
            }
        }
    }
}
