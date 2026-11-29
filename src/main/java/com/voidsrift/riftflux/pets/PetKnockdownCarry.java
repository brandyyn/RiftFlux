package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.nmccoy.legendgear.legacy.items.ItemTitanBand;

public final class PetKnockdownCarry {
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

    /**
     * Whether the player's hand allows picking up or throwing a knocked-down pet (petKnockdownCarryRequiresEmptyHand).
     * Backhand runs a right-click as an offhand action by swapping the offhand stack into the selected slot, so with
     * an empty offhand the selected slot reads empty even though the main hand holds an item; Backhand's own record of
     * the main hand item is checked as well.
     */
    public static boolean handAllowsCarry(EntityPlayer player) {
        return !ModConfig.petKnockdownCarryRequiresEmptyHand
                || player.getCurrentEquippedItem() == null
                && com.voidsrift.riftflux.compat.BackhandCompat.getMainhandItem(player) == null;
    }

    public static boolean isThrown(EntityLivingBase entity) {
        if (entity == null || entity.ridingEntity != null) {
            // A mounted pet is carried, never thrown. A thrown state left over from a throw whose landing the client
            // missed made a picked-up pet spin on its carrier.
            return false;
        }
        if (getState(entity) == STATE_THROWN) {
            return true;
        }
        // On the client a carried pet that is no longer mounted has been thrown. This used to also wait for a non-zero
        // velocity; when the velocity packet had not arrived (or was zero) the pet stayed in carry state and was
        // pinned in place until a relog.
        if (entity.worldObj.isRemote
                && entity.ridingEntity == null
                && getState(entity) == STATE_CARRIED) {
            markThrown(entity);
            // A stale on-ground flag from riding settled the throw at once, anchoring the pet at head height.
            entity.onGround = false;
            return true;
        }
        return false;
    }

    /**
     * Carry state already known in memory, without reading saved data. For per-tick checks on healthy mobs: reading
     * it would create a Forge data compound on every mob just to find nothing there.
     */
    public static boolean hasRuntimeState(EntityLivingBase entity) {
        if (!(entity instanceof PetKnockdownCarryAccess)) {
            return false;
        }
        PetKnockdownCarryAccess access = (PetKnockdownCarryAccess) entity;
        return access.riftflux$isCarryStateInitialized() && access.riftflux$getCarryState() != STATE_NONE;
    }

    public static boolean hasState(EntityLivingBase entity) {
        return entity != null && getState(entity) != STATE_NONE;
    }

    public static boolean canMoveWhileKnockedDown(EntityLivingBase entity) {
        return ModConfig.enablePetKnockdownPickupAndThrow && isThrown(entity);
    }

    /** Called every tick while carried (updateCarriedPosition); only a state change touches the saved flags. */
    public static void markCarried(EntityLivingBase entity) {
        if (getState(entity) == STATE_CARRIED) {
            return;
        }
        writeState(entity, STATE_CARRIED);
    }

    public static void markThrown(EntityLivingBase entity) {
        writeState(entity, STATE_THROWN);
    }

    public static void settleThrown(EntityLivingBase entity) {
        writeState(entity, STATE_NONE);
    }

    /**
     * Saves the state as at most one flag. Clearing only removes flags from existing Forge data, so a mob that was
     * never carried gets no Forge data written to its save.
     */
    private static void writeState(EntityLivingBase entity, byte state) {
        if (state == STATE_NONE) {
            NBTTagCompound data = PetRosterService.peekForgeData(entity);
            if (data != null) {
                data.removeTag(CARRIED_TAG);
                data.removeTag(THROWN_TAG);
            }
        } else {
            NBTTagCompound data = entity.getEntityData();
            data.setBoolean(state == STATE_CARRIED ? CARRIED_TAG : THROWN_TAG, true);
            data.removeTag(state == STATE_CARRIED ? THROWN_TAG : CARRIED_TAG);
        }
        setState(entity, state);
    }

    public static void clearState(EntityLivingBase entity) {
        if (entity == null) {
            return;
        }
        writeState(entity, STATE_NONE);
        if (entity.ridingEntity instanceof EntityPlayer) {
            EntityPlayer carrier = (EntityPlayer) entity.ridingEntity;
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
                access.riftflux$setCarryState(readSavedState(entity));
                access.riftflux$setCarryStateInitialized(true);
            }
            return access.riftflux$getCarryState();
        }
        return readSavedState(entity);
    }

    private static byte readSavedState(EntityLivingBase entity) {
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        if (data == null) {
            return STATE_NONE;
        }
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
