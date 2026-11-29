package com.voidsrift.riftflux.carvablepumpkins;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public final class TileEntityCarvablePumpkin extends TileEntity {
    public final PumpkinFaceData data = new PumpkinFaceData();
    private boolean cachedLight;

    @Override public boolean canUpdate() { return false; }
    @Override public void readFromNBT(NBTTagCompound tag) { super.readFromNBT(tag); data.read(tag); cachedLight = data.lit; }
    @Override public void writeToNBT(NBTTagCompound tag) { super.writeToNBT(tag); data.write(tag); }
    @Override public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }
    @Override public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        boolean wasLit = data.lit;
        readFromNBT(packet.func_148857_g());
        if (wasLit != data.lit) worldObj.func_147451_t(xCoord, yCoord, zCoord);
        worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
        com.voidsrift.riftflux.carvablepumpkins.client.PumpkinClient.synchronise(this);
    }
    public void changed() {
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        if (cachedLight != data.lit) {
            cachedLight = data.lit;
            worldObj.func_147451_t(xCoord, yCoord, zCoord);
        }
    }
}
