package com.voidsrift.riftflux.minecart.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * The real minecart riding inside a {@link EntityRailRoller}. Being a genuine cart is what lets liveries, Immersive
 * Engineering shaders and other cart features apply to it: players click and paint it like any cart, and the roller
 * draws it with the game's own cart renderer. While it rides a roller it does no cart physics of its own (the roller
 * places it every tick), never collides or gets pushed, and passes hits on to the roller; without one it is an
 * ordinary empty minecart.
 */
public class EntityRollerCart extends net.minecraft.entity.item.EntityMinecartEmpty {
    /**
     * The roller this cart rode when it was saved inside a player's data. Vanilla restores only the first mount of a
     * player who logs back in, so the cart remounts (or rebuilds) its roller itself on its first tick.
     */
    private NBTTagCompound pendingRoller;

    public EntityRollerCart(World world) {
        super(world);
    }

    public EntityRollerCart(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    /** Named after its roller while it rides one. */
    @Override
    public String getCommandSenderName() {
        return ridingEntity instanceof EntityRailRoller ? ridingEntity.getCommandSenderName() : super.getCommandSenderName();
    }

    public EntityRailRoller roller() {
        return ridingEntity instanceof EntityRailRoller ? (EntityRailRoller) ridingEntity : null;
    }

    @Override
    public void onUpdate() {
        if (pendingRoller != null && !worldObj.isRemote) {
            restoreRoller();
        }
        if (!(ridingEntity instanceof EntityRailRoller)) {
            super.onUpdate();
            return;
        }
        // Damage wobble and fire still tick; movement belongs to the roller.
        if (getRollingAmplitude() > 0) {
            setRollingAmplitude(getRollingAmplitude() - 1);
        }
        if (getDamage() > 0.0F) {
            setDamage(getDamage() - 1.0F);
        }
        onEntityUpdate();
        rotationPitch = 0.0F;
        prevRotationPitch = 0.0F;
        if (worldObj.isRemote) {
            // Riding zeroes motion each tick; the rolling sounds read it, so report the wheel's movement.
            EntityRailRoller roller = (EntityRailRoller) ridingEntity;
            motionX = roller.clientMotionX;
            motionZ = roller.clientMotionZ;
        }
    }

    private void restoreRoller() {
        NBTTagCompound tag = pendingRoller;
        pendingRoller = null;
        if (ridingEntity != null) {
            // The chunk loader already put it back.
            return;
        }
        long most = tag.getLong("UUIDMost");
        long least = tag.getLong("UUIDLeast");
        EntityRailRoller roller = null;
        List<?> nearby = worldObj.getEntitiesWithinAABB(EntityRailRoller.class, boundingBox.expand(4.0D, 4.0D, 4.0D));
        for (Object entry : nearby) {
            EntityRailRoller candidate = (EntityRailRoller) entry;
            if (candidate.getUniqueID().getMostSignificantBits() == most && candidate.getUniqueID().getLeastSignificantBits() == least) {
                roller = candidate;
                break;
            }
        }
        if (roller == null) {
            Entity created = EntityList.createEntityFromNBT(tag, worldObj);
            if (!(created instanceof EntityRailRoller)) {
                return;
            }
            roller = (EntityRailRoller) created;
            worldObj.spawnEntityInWorld(roller);
        } else if (roller.riddenByEntity instanceof EntityRollerCart && roller.riddenByEntity.riddenByEntity == null) {
            // A stand-in cart made while this one was away.
            roller.riddenByEntity.setDead();
        } else if (roller.riddenByEntity != null && !roller.riddenByEntity.isDead) {
            return;
        }
        mountEntity(roller);
    }

    /** The roller always stands on whatever it was placed on; never snap the cart onto rails underneath. */
    @Override
    public Vec3 func_70489_a(double x, double y, double z) {
        return ridingEntity instanceof EntityRailRoller ? null : super.func_70489_a(x, y, z);
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return ridingEntity instanceof EntityRailRoller ? null : super.getBoundingBox();
    }

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        return ridingEntity instanceof EntityRailRoller ? null : super.getCollisionBox(entity);
    }

    @Override
    public boolean canBePushed() {
        return !(ridingEntity instanceof EntityRailRoller) && super.canBePushed();
    }

    @Override
    public void applyEntityCollision(Entity entity) {
        if (!(ridingEntity instanceof EntityRailRoller)) {
            super.applyEntityCollision(entity);
        }
    }

    /**
     * While it rides an empty roller the cart's box is the whole wheel's, so clicking anywhere on the wheel targets the
     * cart (to get in, paint it or shade it). The box is only used for that here: the cart has no collision of its own.
     * Once someone sits in it the box is the cart's own again: the rider's eyes would be inside the big box, and the
     * game targets a vehicle the eyes are inside even for its own rider, so every right-click re-seated them.
     */
    @Override
    public void setPosition(double x, double y, double z) {
        super.setPosition(x, y, z);
        if (ridingEntity instanceof EntityRailRoller && riddenByEntity == null) {
            AxisAlignedBB wheel = ridingEntity.boundingBox;
            boundingBox.setBounds(Math.min(wheel.minX, boundingBox.minX), Math.min(wheel.minY, boundingBox.minY),
                    Math.min(wheel.minZ, boundingBox.minZ), Math.max(wheel.maxX, boundingBox.maxX),
                    Math.max(wheel.maxY, boundingBox.maxY), Math.max(wheel.maxZ, boundingBox.maxZ));
        }
    }

    /** Hits on the cart break the whole roller. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (ridingEntity instanceof EntityRailRoller) {
            return ridingEntity.attackEntityFrom(source, amount);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("Riding", 10)) {
            pendingRoller = tag.getCompoundTag("Riding");
        }
    }
}
