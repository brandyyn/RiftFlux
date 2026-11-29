package com.voidsrift.riftflux.deepresonance.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/**
 * Base tile for the Deep Resonance module. Saved state goes through {@link #writeState}; the small client mirror goes
 * through {@link #writeSync}, sent only by {@link #sync()} when something the client draws actually changed.
 */
public abstract class TileDR extends TileEntity {
    /** Persisted state (also written into dropped item stacks by blocks that keep contents). */
    protected void writeState(NBTTagCompound tag) {
    }

    protected void readState(NBTTagCompound tag) {
    }

    /** Client-visible state. */
    protected void writeSync(NBTTagCompound tag) {
    }

    protected void readSync(NBTTagCompound tag) {
    }

    /** A neighbouring block changed; drop cached neighbour references. */
    public void onNeighborChanged() {
    }

    @Override
    public final void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        writeState(tag);
        writeSync(tag);
    }

    @Override
    public final void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        readState(tag);
        readSync(tag);
    }

    /** Saves without the comparator neighbour updates of {@link #markDirty()}; for per-tick counters. */
    protected final void markChunkDirty() {
        if (worldObj != null) {
            worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
        }
    }

    protected final void sync() {
        if (worldObj != null && !worldObj.isRemote) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeSync(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readSync(packet.func_148857_g());
        onClientSync();
    }

    protected void onClientSync() {
    }
}
