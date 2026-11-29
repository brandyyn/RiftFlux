package com.voidsrift.riftflux.spawner;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.kimchi.EntityKimchi;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public final class TileKimchiCage extends TileEntity {
    private NBTTagCompound pet;

    @Override
    public boolean canUpdate() {
        return false;
    }

    void store(NBTTagCompound data) {
        pet = data;
        markDirty();
    }

    NBTTagCompound take() {
        NBTTagCompound data = pet;
        pet = null;
        markDirty();
        return data;
    }

    boolean release(EntityPlayer player, int side) {
        if (pet == null || !ModConfig.enableKimchiModule
                || !player.getUniqueID().toString().equals(pet.getString("OwnerUUID"))) {
            return false;
        }

        EntityKimchi kimchi = new EntityKimchi(worldObj);
        kimchi.readFromNBT(pet);
        kimchi.dimension = worldObj.provider.dimensionId;
        kimchi.motionX = kimchi.motionY = kimchi.motionZ = 0.0D;
        kimchi.fallDistance = 0.0F;
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        if (!positionForRelease(kimchi, direction)
                && (direction == ForgeDirection.UP || !positionForRelease(kimchi, ForgeDirection.UP))) {
            return false;
        }

        // A cancelled spawn must leave the cage authoritative and must not restore the recall snapshot.
        kimchi.getEntityData().setBoolean(PetRosterService.ENTITY_PROVISIONAL_TELEPORT_TAG, true);
        if (!worldObj.spawnEntityInWorld(kimchi)) {
            return false;
        }
        kimchi.getEntityData().removeTag(PetRosterService.ENTITY_PROVISIONAL_TELEPORT_TAG);
        take();
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, 0, 3);
        worldObj.removeTileEntity(xCoord, yCoord, zCoord);
        PetRosterEntry entry = PetRosterService.track(kimchi, true);
        if (entry != null) {
            PetRosterService.applyMode(kimchi, entry.mode);
        }
        return true;
    }

    private boolean positionForRelease(EntityKimchi kimchi, ForgeDirection direction) {
        int x = xCoord + direction.offsetX;
        int y = yCoord + direction.offsetY;
        int z = zCoord + direction.offsetZ;
        if (!worldObj.blockExists(x, y, z)) {
            return false;
        }
        kimchi.setLocationAndAngles(x + 0.5D, y, z + 0.5D, kimchi.rotationYaw, 0.0F);
        return worldObj.getCollidingBoundingBoxes(kimchi, kimchi.boundingBox).isEmpty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        pet = tag.hasKey("Pet", 10) ? tag.getCompoundTag("Pet") : null;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (pet != null) {
            tag.setTag("Pet", pet);
        }
    }
}
