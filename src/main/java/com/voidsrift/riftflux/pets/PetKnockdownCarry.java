package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.nmccoy.legendgear.legacy.items.ItemTitanBand;

public final class PetKnockdownCarry {
    public static final String PLAYER_CARRY_TICKS_TAG = "RiftFluxPetCarryTicks";
    private static final byte STATE_NONE = 0;
    private static final byte STATE_CARRIED = 1;
    private static final byte STATE_THROWN = 2;
    private static final String CARRIED_TAG = "RiftFluxPetCarried";
    private static final String THROWN_TAG = "RiftFluxPetThrown";
    private static final double CARRY_FORWARD_OFFSET = 0.15D;
    /** Height of a carried pet above the top of the carrier's head (the former eye height + 0.55 on the server). */
    private static final double CARRY_ABOVE_HEAD = 0.37D;

    private PetKnockdownCarry() {
    }

    public static boolean isCarried(EntityLivingBase entity) {
        if (entity == null || !(entity.ridingEntity instanceof EntityPlayer)) {
            return false;
        }
        // Only a knocked-down pet can be carried. Without this, the client-side fallback below also claimed every other
        // living mob riding a player (More Creeps ponies, kids and guinea pigs stacked on heads and shoulders) and moved
        // it to the carry position. Knockdown is health based, so both sides agree on it.
        if (!PetKnockdown.isKnockedDown(entity)) {
            return false;
        }

        // Titan Band uses the same vanilla riding relation for ordinary living
        // mobs. On the client the old remote-side fallback treated every such
        // mount as a pet until a state packet arrived; that made the pet tick
        // clear Titan passengers immediately after pickup. Keep the two carry
        // systems mutually exclusive at their shared boundary.
        if (ItemTitanBand.isTitanBandPassenger((EntityPlayer) entity.ridingEntity, entity)) {
            return false;
        }

        return entity.worldObj.isRemote || getState(entity) == STATE_CARRIED;
    }

    public static boolean isThrown(EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        if (getState(entity) == STATE_THROWN) {
            return true;
        }
        if (entity.worldObj.isRemote
                && entity.ridingEntity == null
                && getState(entity) == STATE_CARRIED
                && (entity.motionX != 0.0D || entity.motionY != 0.0D || entity.motionZ != 0.0D)) {
            markThrown(entity);
            return true;
        }
        return false;
    }

    public static boolean hasState(EntityLivingBase entity) {
        return entity != null && getState(entity) != STATE_NONE;
    }

    public static boolean canMoveWhileKnockedDown(EntityLivingBase entity) {
        return ModConfig.enablePetKnockdownPickupAndThrow && isThrown(entity);
    }

    public static void markCarried(EntityLivingBase entity) {
        entity.getEntityData().setBoolean(CARRIED_TAG, true);
        entity.getEntityData().setBoolean(THROWN_TAG, false);
        setState(entity, STATE_CARRIED);
    }

    public static void markThrown(EntityLivingBase entity) {
        entity.getEntityData().setBoolean(CARRIED_TAG, false);
        entity.getEntityData().setBoolean(THROWN_TAG, true);
        setState(entity, STATE_THROWN);
    }

    public static void settleThrown(EntityLivingBase entity) {
        entity.getEntityData().setBoolean(THROWN_TAG, false);
        setState(entity, STATE_NONE);
    }

    public static void clearState(EntityLivingBase entity) {
        if (entity == null) {
            return;
        }
        entity.getEntityData().setBoolean(CARRIED_TAG, false);
        entity.getEntityData().setBoolean(THROWN_TAG, false);
        setState(entity, STATE_NONE);
        if (entity.ridingEntity instanceof EntityPlayer) {
            EntityPlayer carrier = (EntityPlayer) entity.ridingEntity;
            carrier.getEntityData().setInteger(PLAYER_CARRY_TICKS_TAG, 0);
            entity.mountEntity(null);
        }
    }

    public static void updateCarriedPosition(EntityLivingBase entity, EntityPlayer player) {
        if (entity == null || player == null) {
            return;
        }

        markCarried(entity);
        float yawRadians = player.rotationYaw / 180.0F * (float) Math.PI;
        double x = player.posX - MathHelper.sin(yawRadians) * CARRY_FORWARD_OFFSET;
        // From the hitbox top: posY and getEyeHeight() differ between sides (feet + 1.62 on the server, eye level +
        // 0.12 on the client), which placed the pet at different heights on each side.
        double y = player.boundingBox.maxY + CARRY_ABOVE_HEAD;
        double z = player.posZ + MathHelper.cos(yawRadians) * CARRY_FORWARD_OFFSET;
        entity.setPosition(x, y, z);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;
        entity.fallDistance = 0.0F;
    }

    private static byte getState(EntityLivingBase entity) {
        if (entity instanceof PetKnockdownCarryAccess) {
            PetKnockdownCarryAccess access = (PetKnockdownCarryAccess) entity;
            if (!access.riftflux$isCarryStateInitialized()) {
                NBTTagCompound data = entity.getEntityData();
                byte state = data.getBoolean(CARRIED_TAG)
                        ? STATE_CARRIED
                        : (data.getBoolean(THROWN_TAG) ? STATE_THROWN : STATE_NONE);
                access.riftflux$setCarryState(state);
                access.riftflux$setCarryStateInitialized(true);
            }
            return access.riftflux$getCarryState();
        }
        NBTTagCompound data = entity.getEntityData();
        return data.getBoolean(CARRIED_TAG)
                ? STATE_CARRIED
                : (data.getBoolean(THROWN_TAG) ? STATE_THROWN : STATE_NONE);
    }

    private static void setState(EntityLivingBase entity, byte state) {
        if (entity instanceof PetKnockdownCarryAccess) {
            PetKnockdownCarryAccess access = (PetKnockdownCarryAccess) entity;
            access.riftflux$setCarryState(state);
            access.riftflux$setCarryStateInitialized(true);
        }
    }
}
