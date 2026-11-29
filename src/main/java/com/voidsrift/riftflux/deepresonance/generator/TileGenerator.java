package com.voidsrift.riftflux.deepresonance.generator;

import cofh.api.energy.IEnergyProvider;
import cofh.api.energy.IEnergyReceiver;
import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.tile.TileDR;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * One generator block. Connected generator blocks share a {@link GeneratorNetwork.Network} (ID stored per block). Every
 * block pushes network energy into adjacent RF receivers, which are cached and rebuilt only on neighbour changes.
 */
public class TileGenerator extends TileDR implements IEnergyProvider {
    public static final int META_ON = 1;
    public static final int META_HAS_UPPER = 2;
    public static final int META_HAS_LOWER = 4;

    private static final ForgeDirection[] DIRS = ForgeDirection.VALID_DIRECTIONS;

    private int networkId = -1;
    private final IEnergyReceiver[] receivers = new IEnergyReceiver[6];
    private boolean receiversValid;
    private boolean hasReceivers;

    public int getNetworkId() {
        return networkId;
    }

    void setNetworkId(int id) {
        if (networkId != id) {
            networkId = id;
            markDirty();
        }
    }

    public GeneratorNetwork.Network getNetwork() {
        return networkId < 0 || worldObj.isRemote ? null : data().getOrCreate(networkId);
    }

    @Override
    public void onNeighborChanged() {
        receiversValid = false;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || networkId < 0) {
            return;
        }
        if (!receiversValid) {
            refreshReceivers();
        }
        if (!hasReceivers) {
            return;
        }
        GeneratorNetwork data = data();
        GeneratorNetwork.Network network = data.getOrCreate(networkId);
        int stored = network.energy;
        if (stored <= 0) {
            return;
        }
        int start = stored;
        for (int i = 0; i < 6 && stored > 0; i++) {
            IEnergyReceiver receiver = receivers[i];
            if (receiver == null) {
                continue;
            }
            if (((TileEntity) receiver).isInvalid()) {
                receiversValid = false;
                continue;
            }
            int offer = Math.min(stored, DeepResonanceConfig.rfPerTickGenerator);
            stored -= receiver.receiveEnergy(DIRS[i].getOpposite(), offer, false);
        }
        if (stored != start) {
            network.energy = stored;
            data.markDirty();
        }
    }

    private void refreshReceivers() {
        receiversValid = true;
        hasReceivers = false;
        for (int i = 0; i < 6; i++) {
            ForgeDirection dir = DIRS[i];
            TileEntity te = worldObj.getTileEntity(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
            // Other generator blocks share this buffer; pushing into them would only move energy in a circle.
            if (te instanceof IEnergyReceiver && !(te instanceof TileGenerator)
                    && ((IEnergyReceiver) te).canConnectEnergy(dir.getOpposite())) {
                receivers[i] = (IEnergyReceiver) te;
                hasReceivers = true;
            } else {
                receivers[i] = null;
            }
        }
    }

    /** Joins, creates or merges networks for a newly placed block. */
    public void addBlockToNetwork() {
        GeneratorNetwork data = data();
        IntArrayList adjacent = new IntArrayList(6);
        for (ForgeDirection dir : DIRS) {
            TileGenerator other = generatorAt(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
            if (other != null && other.networkId >= 0 && !adjacent.contains(other.networkId)) {
                adjacent.add(other.networkId);
            }
        }
        if (adjacent.isEmpty()) {
            networkId = data.newId();
            data.getOrCreate(networkId).generatorBlocks = 1;
        } else if (adjacent.size() == 1) {
            networkId = adjacent.getInt(0);
            GeneratorNetwork.Network network = data.getOrCreate(networkId);
            network.active = false;
            network.generatorBlocks++;
        } else {
            int energy = 0;
            for (int i = 0; i < adjacent.size(); i++) {
                GeneratorNetwork.Network network = data.getOrCreate(adjacent.getInt(i));
                network.active = false;
                energy += network.energy;
            }
            int master = adjacent.getInt(0);
            flood(xCoord, yCoord, zCoord, null, master, data);
            data.getOrCreate(master).energy = energy;
            data.removeEmpty();
        }
        markDirty();
        data.markDirty();
    }

    /** Splits the remaining blocks into networks and shares the energy by size. */
    public void removeBlockFromNetwork() {
        GeneratorNetwork data = data();
        int totalEnergy = 0;
        int totalBlocks = 1;
        int oldId = networkId;
        if (oldId >= 0) {
            GeneratorNetwork.Network network = data.getOrCreate(oldId);
            network.active = false;
            network.generatorBlocks--;
            totalEnergy = network.energy;
            totalBlocks = Math.max(1, network.generatorBlocks);
            networkId = -1;
        }
        HashSet3D excluded = new HashSet3D();
        excluded.add(xCoord, yCoord, zCoord);
        for (ForgeDirection dir : DIRS) {
            int x = xCoord + dir.offsetX, y = yCoord + dir.offsetY, z = zCoord + dir.offsetZ;
            if (generatorAt(x, y, z) != null) {
                flood(x, y, z, excluded, -1, data);
            }
        }
        int idToUse = oldId;
        int share = totalEnergy / totalBlocks;
        int remainder = totalEnergy % totalBlocks;
        for (ForgeDirection dir : DIRS) {
            int x = xCoord + dir.offsetX, y = yCoord + dir.offsetY, z = zCoord + dir.offsetZ;
            TileGenerator other = generatorAt(x, y, z);
            if (other != null && other.networkId < 0) {
                if (idToUse < 0) {
                    idToUse = data.newId();
                }
                GeneratorNetwork.Network network = data.getOrCreate(idToUse);
                network.generatorBlocks = 0;
                flood(x, y, z, excluded, idToUse, data);
                network.energy = share * network.generatorBlocks + remainder;
                remainder = 0;
                idToUse = -1;
            }
        }
        data.removeEmpty();
        data.markDirty();
    }

    /** Assigns {@code newId} to every generator connected to the start block (iterative, no recursion). */
    private void flood(int sx, int sy, int sz, HashSet3D excluded, int newId, GeneratorNetwork data) {
        HashSet3D done = new HashSet3D();
        IntArrayList stack = new IntArrayList();
        stack.add(sx);
        stack.add(sy);
        stack.add(sz);
        done.add(sx, sy, sz);
        while (!stack.isEmpty()) {
            int z = stack.removeInt(stack.size() - 1);
            int y = stack.removeInt(stack.size() - 1);
            int x = stack.removeInt(stack.size() - 1);
            TileGenerator gen = generatorAt(x, y, z);
            if (gen == null) {
                continue;
            }
            if (gen.networkId != newId) {
                if (gen.networkId >= 0) {
                    data.getOrCreate(gen.networkId).generatorBlocks--;
                }
                gen.setNetworkId(newId);
                if (newId >= 0) {
                    data.getOrCreate(newId).generatorBlocks++;
                }
            }
            for (ForgeDirection dir : DIRS) {
                int nx = x + dir.offsetX, ny = y + dir.offsetY, nz = z + dir.offsetZ;
                if ((excluded == null || !excluded.contains(nx, ny, nz)) && !done.contains(nx, ny, nz)
                        && worldObj.getBlock(nx, ny, nz) == DeepResonanceContent.generator) {
                    done.add(nx, ny, nz);
                    stack.add(nx);
                    stack.add(ny);
                    stack.add(nz);
                }
            }
        }
    }

    /** Switches the network on or off and updates the lit texture of every connected block. */
    public void activate(boolean active) {
        GeneratorNetwork data = data();
        GeneratorNetwork.Network network = getNetwork();
        if (network == null || network.active == active) {
            return;
        }
        network.active = active;
        data.markDirty();
        HashSet3D done = new HashSet3D();
        IntArrayList stack = new IntArrayList();
        stack.add(xCoord);
        stack.add(yCoord);
        stack.add(zCoord);
        done.add(xCoord, yCoord, zCoord);
        while (!stack.isEmpty()) {
            int z = stack.removeInt(stack.size() - 1);
            int y = stack.removeInt(stack.size() - 1);
            int x = stack.removeInt(stack.size() - 1);
            int meta = worldObj.getBlockMetadata(x, y, z);
            int newMeta = active ? meta | META_ON : meta & ~META_ON;
            if (newMeta != meta) {
                worldObj.setBlockMetadataWithNotify(x, y, z, newMeta, 2);
            }
            for (ForgeDirection dir : DIRS) {
                int nx = x + dir.offsetX, ny = y + dir.offsetY, nz = z + dir.offsetZ;
                if (!done.contains(nx, ny, nz) && worldObj.getBlock(nx, ny, nz) == DeepResonanceContent.generator) {
                    done.add(nx, ny, nz);
                    stack.add(nx);
                    stack.add(ny);
                    stack.add(nz);
                }
            }
        }
    }

    private TileGenerator generatorAt(int x, int y, int z) {
        if (worldObj.getBlock(x, y, z) != DeepResonanceContent.generator) {
            return null;
        }
        TileEntity te = worldObj.getTileEntity(x, y, z);
        return te instanceof TileGenerator ? (TileGenerator) te : null;
    }

    /** The world's network data, looked up once per tile (the instance lives as long as the world). */
    private GeneratorNetwork networkData;

    private GeneratorNetwork data() {
        if (networkData == null) {
            networkData = GeneratorNetwork.get(worldObj);
        }
        return networkData;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        tag.setInteger("networkId", networkId);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        networkId = tag.hasKey("networkId") ? tag.getInteger("networkId") : -1;
    }

    // IEnergyProvider

    @Override
    public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
        GeneratorNetwork.Network network = getNetwork();
        if (network == null) {
            return 0;
        }
        int extracted = Math.min(Math.min(maxExtract, network.energy), DeepResonanceConfig.rfPerTickGenerator);
        if (!simulate && extracted > 0) {
            network.energy -= extracted;
            data().markDirty();
        }
        return extracted;
    }

    @Override
    public int getEnergyStored(ForgeDirection from) {
        GeneratorNetwork.Network network = getNetwork();
        return network == null ? 0 : network.energy;
    }

    @Override
    public int getMaxEnergyStored(ForgeDirection from) {
        GeneratorNetwork.Network network = getNetwork();
        return network == null ? 0 : network.maxEnergy();
    }

    @Override
    public boolean canConnectEnergy(ForgeDirection from) {
        return true;
    }
}
