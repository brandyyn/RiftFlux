package com.voidsrift.riftflux.fence;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

public class FenceOverrideData extends WorldSavedData {
    private static final String NAME = "riftflux_fence_overrides";
    private static final String TAG_OVERRIDES = "OriginalTextureFences";

    private final Int2ObjectOpenHashMap<LongOpenHashSet> originalTextureFences =
            new Int2ObjectOpenHashMap<LongOpenHashSet>();

    public FenceOverrideData(String name) {
        super(name);
    }

    public static FenceOverrideData get(World world) {
        if (world == null || world.mapStorage == null) {
            return null;
        }

        MapStorage storage = world.mapStorage;
        FenceOverrideData data = (FenceOverrideData) storage.loadData(FenceOverrideData.class, NAME);
        if (data == null) {
            data = new FenceOverrideData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    public static boolean markOriginal(World world, int x, int y, int z, int dim) {
        if (world == null || world.isRemote) {
            return false;
        }
        FenceOverrideData data = get(world);
        if (data == null) {
            return false;
        }
        LongOpenHashSet coordinates = data.originalTextureFences.get(dim);
        if (coordinates == null) {
            coordinates = new LongOpenHashSet();
            data.originalTextureFences.put(dim, coordinates);
        }
        boolean changed = coordinates.add(CoordinatePacker.pack(x, y, z));
        if (changed) {
            data.markDirty();
        }
        return changed;
    }

    public static boolean clearOriginal(World world, int x, int y, int z, int dim) {
        if (world == null || world.isRemote) {
            return false;
        }
        FenceOverrideData data = get(world);
        if (data == null) {
            return false;
        }
        LongOpenHashSet coordinates = data.originalTextureFences.get(dim);
        boolean changed = coordinates != null && coordinates.remove(CoordinatePacker.pack(x, y, z));
        if (changed) {
            if (coordinates.isEmpty()) {
                data.originalTextureFences.remove(dim);
            }
            data.markDirty();
        }
        return changed;
    }

    public static int[] getDimensionCoordinates(World world, int dim) {
        FenceOverrideData data = get(world);
        if (data == null) {
            return new int[0];
        }
        LongOpenHashSet coordinates = data.originalTextureFences.get(dim);
        if (coordinates == null || coordinates.isEmpty()) {
            return new int[0];
        }
        int[] packed = new int[coordinates.size() * 3];
        int index = 0;
        for (LongIterator iterator = coordinates.iterator(); iterator.hasNext();) {
            long coordinate = iterator.nextLong();
            packed[index++] = CoordinatePacker.unpackX(coordinate);
            packed[index++] = CoordinatePacker.unpackY(coordinate);
            packed[index++] = CoordinatePacker.unpackZ(coordinate);
        }
        return packed;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        originalTextureFences.clear();
        NBTTagList list = tag.getTagList(TAG_OVERRIDES, 8);
        for (int i = 0; i < list.tagCount(); i++) {
            String entry = list.getStringTagAt(i);
            if (entry != null && !entry.isEmpty()) {
                String[] parts = entry.split(":", 4);
                if (parts.length == 4) {
                    int dim = parseInt(parts[0]);
                    LongOpenHashSet coordinates = originalTextureFences.get(dim);
                    if (coordinates == null) {
                        coordinates = new LongOpenHashSet();
                        originalTextureFences.put(dim, coordinates);
                    }
                    coordinates.add(CoordinatePacker.pack(
                            parseInt(parts[1]), parseInt(parts[2]), parseInt(parts[3])));
                }
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Int2ObjectMap.Entry<LongOpenHashSet> dimension : originalTextureFences.int2ObjectEntrySet()) {
            int dim = dimension.getIntKey();
            for (LongIterator iterator = dimension.getValue().iterator(); iterator.hasNext();) {
                long coordinate = iterator.nextLong();
                String entry = dim + ":"
                        + CoordinatePacker.unpackX(coordinate) + ":"
                        + CoordinatePacker.unpackY(coordinate) + ":"
                        + CoordinatePacker.unpackZ(coordinate);
                list.appendTag(new NBTTagString(entry));
            }
        }
        tag.setTag(TAG_OVERRIDES, list);
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
