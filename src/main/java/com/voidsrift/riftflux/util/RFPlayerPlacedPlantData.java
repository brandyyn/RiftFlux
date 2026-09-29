package com.voidsrift.riftflux.util;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.Map;
import java.util.WeakHashMap;

/** Persistent player-placement markers, stored separately for each dimension. */
public final class RFPlayerPlacedPlantData extends WorldSavedData {
    private static final String NAME = "riftflux_player_placed_plants";
    private static final Map<World, RFPlayerPlacedPlantData> CACHE =
            new WeakHashMap<World, RFPlayerPlacedPlantData>();
    private final HashSet3D positions = new HashSet3D();

    public RFPlayerPlacedPlantData(String name) {
        super(name);
    }

    static RFPlayerPlacedPlantData get(World world) {
        synchronized (CACHE) {
            RFPlayerPlacedPlantData data = CACHE.get(world);
            if (data == null) {
                data = (RFPlayerPlacedPlantData) world.perWorldStorage.loadData(
                        RFPlayerPlacedPlantData.class, NAME);
                if (data == null) {
                    data = new RFPlayerPlacedPlantData(NAME);
                    world.perWorldStorage.setData(NAME, data);
                }
                CACHE.put(world, data);
            }
            return data;
        }
    }

    static void unload(World world) {
        synchronized (CACHE) {
            CACHE.remove(world);
        }
    }

    boolean contains(int x, int y, int z) {
        return positions.contains(x, y, z);
    }

    void add(int x, int y, int z) {
        if (positions.add(x, y, z)) markDirty();
    }

    void remove(int x, int y, int z) {
        if (positions.remove(x, y, z)) markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        positions.clear();
        int[] coordinates = tag.getIntArray("Positions");
        for (int i = 0; i + 2 < coordinates.length; i += 3) {
            positions.add(coordinates[i], coordinates[i + 1], coordinates[i + 2]);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        int[] coordinates = new int[positions.size() * 3];
        int index = 0;
        for (LongIterator iterator = positions.iterator(); iterator.hasNext();) {
            long position = iterator.nextLong();
            coordinates[index++] = CoordinatePacker.unpackX(position);
            coordinates[index++] = CoordinatePacker.unpackY(position);
            coordinates[index++] = CoordinatePacker.unpackZ(position);
        }
        tag.setIntArray("Positions", coordinates);
    }
}
