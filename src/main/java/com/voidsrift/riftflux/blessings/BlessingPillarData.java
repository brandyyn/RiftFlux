package com.voidsrift.riftflux.blessings;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class BlessingPillarData extends WorldSavedData {
    private static final String NAME = "riftflux_blessing_pillars";
    private static final String TAG_BROKEN = "BrokenPillars";

    /** Broken pillar positions per dimension (packed coordinates, no String keys). */
    private final Int2ObjectOpenHashMap<HashSet3D> brokenByDimension = new Int2ObjectOpenHashMap<HashSet3D>();
    /** Saved entries that are not "dim:x:y:z"; kept as-is so a save never drops data. */
    private final ObjectArrayList<String> unparsedEntries = new ObjectArrayList<String>();

    public BlessingPillarData(String name) {
        super(name);
    }

    public static BlessingPillarData get(World world) {
        if (world == null) {
            return null;
        }
        MapStorage storage = world.mapStorage;
        BlessingPillarData data = (BlessingPillarData) storage.loadData(BlessingPillarData.class, NAME);
        if (data == null) {
            data = new BlessingPillarData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    public static void markBroken(World world, int x, int y, int z, int dim) {
        if (world == null || world.isRemote) {
            return;
        }
        BlessingPillarData data = get(world);
        if (data != null && data.brokenIn(dim, true).add(x, y, z)) {
            data.markDirty();
        }
    }

    public static void clearBroken(World world, int x, int y, int z, int dim) {
        if (world == null || world.isRemote) {
            return;
        }
        BlessingPillarData data = get(world);
        if (data != null && data.removeBroken(dim, x, y, z)) {
            data.markDirty();
        }
    }

    public static boolean isBroken(World world, int x, int y, int z, int dim) {
        if (world == null) {
            return false;
        }
        BlessingPillarData data = get(world);
        if (data == null) {
            return false;
        }
        HashSet3D broken = data.brokenIn(dim, false);
        return broken != null && broken.contains(x, y, z);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        brokenByDimension.clear();
        unparsedEntries.clear();
        NBTTagList list = tag.getTagList(TAG_BROKEN, 8);
        for (int i = 0; i < list.tagCount(); i++) {
            String key = list.getStringTagAt(i);
            if (key != null && !key.isEmpty()) {
                if (!parseInto(key)) {
                    unparsedEntries.add(key);
                }
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        // Same on-disk format as before: one "dim:x:y:z" string per broken pillar.
        for (Int2ObjectMap.Entry<HashSet3D> entry : brokenByDimension.int2ObjectEntrySet()) {
            final int dim = entry.getIntKey();
            entry.getValue().forEach((x, y, z) -> list.appendTag(new NBTTagString(dim + ":" + x + ":" + y + ":" + z)));
        }
        for (int i = 0; i < unparsedEntries.size(); i++) {
            list.appendTag(new NBTTagString(unparsedEntries.get(i)));
        }
        tag.setTag(TAG_BROKEN, list);
    }

    private HashSet3D brokenIn(int dim, boolean create) {
        HashSet3D broken = brokenByDimension.get(dim);
        if (broken == null && create) {
            broken = new HashSet3D();
            brokenByDimension.put(dim, broken);
        }
        return broken;
    }

    private boolean removeBroken(int dim, int x, int y, int z) {
        HashSet3D broken = brokenByDimension.get(dim);
        return broken != null && broken.remove(x, y, z);
    }

    /** Parses a saved "dim:x:y:z" entry; false when it is not in that form. */
    private boolean parseInto(String key) {
        String[] parts = key.split(":");
        if (parts.length != 4) {
            return false;
        }
        try {
            brokenIn(Integer.parseInt(parts[0]), true).add(
                    Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
