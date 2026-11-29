package com.voidsrift.riftflux.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public final class PrimedTntCarry {
    private static final String CARRIED_TAG = "RiftFluxTntCarried";
    private static final String THROWN_TAG = "RiftFluxTntThrown";
    private static final double CARRY_FORWARD_OFFSET = 0.15D;
    private static final double CARRY_VERTICAL_OFFSET = 0.55D;

    // Cache optional entity types without loading either mod.
    private static final ClassValue<Boolean> MODDED_PRIMED_TNT = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            String name = type.getName();
            return "ic2.core.block.EntityItnt".equals(name)
                    || "com.kentington.thaumichorizons.common.entities.EntityAlchemitePrimed".equals(name);
        }
    };

    public static boolean isSupported(Entity entity) {
        return entity instanceof EntityTNTPrimed
                || (entity != null && MODDED_PRIMED_TNT.get(entity.getClass()));
    }

    private PrimedTntCarry() {
    }

    public static boolean isCarried(Entity tnt) {
        return tnt != null
                && tnt.ridingEntity instanceof EntityPlayer
                && isSupported(tnt)
                && (tnt.worldObj.isRemote || flag(tnt, CARRIED_TAG));
    }

    /** Reads a flag without creating Forge data on TNT that was never carried (checked for every primed TNT). */
    private static boolean flag(Entity tnt, String tag) {
        net.minecraft.nbt.NBTTagCompound data = com.voidsrift.riftflux.pets.PetRosterService.peekForgeData(tnt);
        return data != null && data.getBoolean(tag);
    }

    public static void markCarried(Entity tnt) {
        tnt.getEntityData().setBoolean(CARRIED_TAG, true);
        tnt.getEntityData().setBoolean(THROWN_TAG, false);
    }

    public static void markReleased(Entity tnt) {
        tnt.getEntityData().setBoolean(CARRIED_TAG, false);
    }

    public static void markThrown(Entity tnt) {
        tnt.getEntityData().setBoolean(CARRIED_TAG, false);
        tnt.getEntityData().setBoolean(THROWN_TAG, true);
    }

    public static boolean isThrown(Entity tnt) {
        if (tnt == null) {
            return false;
        }
        if (flag(tnt, THROWN_TAG)) {
            return true;
        }
        if (tnt.worldObj.isRemote
                && tnt.ridingEntity == null
                && flag(tnt, CARRIED_TAG)
                && (tnt.motionX != 0.0D || tnt.motionY != 0.0D || tnt.motionZ != 0.0D)) {
            markThrown(tnt);
            return true;
        }
        return false;
    }

    public static void settleThrown(Entity tnt) {
        net.minecraft.nbt.NBTTagCompound data = tnt == null ? null : com.voidsrift.riftflux.pets.PetRosterService.peekForgeData(tnt);
        if (data != null) {
            data.removeTag(THROWN_TAG);
        }
    }

    public static void clearState(Entity tnt) {
        if (tnt == null) {
            return;
        }
        markReleased(tnt);
        settleThrown(tnt);
        if (tnt.ridingEntity instanceof EntityPlayer) {
            tnt.mountEntity(null);
        }
    }

    public static void updateCarriedPosition(Entity tnt, EntityPlayer player) {
        if (tnt == null || player == null) {
            return;
        }

        markCarried(tnt);
        float yawRadians = player.rotationYaw / 180.0F * (float) Math.PI;
        double x = player.posX - MathHelper.sin(yawRadians) * CARRY_FORWARD_OFFSET;
        double y = player.posY + (double) player.getEyeHeight() + CARRY_VERTICAL_OFFSET;
        double z = player.posZ + MathHelper.cos(yawRadians) * CARRY_FORWARD_OFFSET;
        tnt.setPosition(x, y, z);
        tnt.motionX = 0.0D;
        tnt.motionY = 0.0D;
        tnt.motionZ = 0.0D;
        tnt.fallDistance = 0.0F;
    }
}
