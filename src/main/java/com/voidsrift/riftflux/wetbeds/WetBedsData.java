package com.voidsrift.riftflux.wetbeds;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/**
 * Wet beds of one dimension: bed head position (packed with GTNHLib's {@link CoordinatePacker}) to the world total
 * time it dries at. Expired entries are removed when read. {@code spent} holds wet beds already used for a respawn in
 * ONCE mode.
 */
public final class WetBedsData extends WorldSavedData {
    private static final String DATA_ID = "RiftFluxWetBeds";
    private static final String POSITIONS = "Positions";
    private static final String UNTIL = "Until";
    private static final String SPENT = "Spent";
    private static final String LAST_RAIN_END = "LastRainEnd";

    final Long2LongOpenHashMap wetUntil = new Long2LongOpenHashMap();
    final LongOpenHashSet spent = new LongOpenHashSet();
    /** In memory only: the dry time last sent to clients, so rain extensions are not resent every check. */
    final Long2LongOpenHashMap sentUntil = new Long2LongOpenHashMap();
    /** World total time the last rain in this dimension stopped; 0 when none has been seen. */
    long lastRainEnd;
    /** In memory: whether it was raining at the previous world tick, to detect rain starting and stopping. */
    boolean rainingMirror;
    boolean mirrorReady;
    /** In memory: loaded chunks holding remembered beds, evaluated at the end of the world tick. */
    final LongOpenHashSet pendingChunks = new LongOpenHashSet();

    public WetBedsData() {
        super(DATA_ID);
    }

    public WetBedsData(String name) {
        super(name);
    }

    static WetBedsData get(World world) {
        WetBedsData data = (WetBedsData) world.perWorldStorage.loadData(WetBedsData.class, DATA_ID);
        if (data == null) {
            data = new WetBedsData();
            world.perWorldStorage.setData(DATA_ID, data);
        }
        return data;
    }

    /** Whether the bed is wet at {@code now}; removes the entry when it has dried. */
    boolean isWet(long key, long now) {
        long until = wetUntil.get(key);
        if (until == 0L) {
            return false;
        }
        if (now < until) {
            return true;
        }
        wetUntil.remove(key);
        spent.remove(key);
        sentUntil.remove(key);
        markDirty();
        return false;
    }

    /** Sets the dry time unless a later one is already set; returns whether the bed was dry before. */
    boolean wet(long key, long until, long now) {
        long previous = wetUntil.get(key);
        boolean wasDry = previous == 0L || previous <= now;
        if (!wasDry && previous >= until) {
            return false;
        }
        wetUntil.put(key, until);
        markDirty();
        return wasDry;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        wetUntil.clear();
        spent.clear();
        lastRainEnd = tag.getLong(LAST_RAIN_END);
        long[] positions = readLongs(tag, POSITIONS);
        long[] until = readLongs(tag, UNTIL);
        for (int i = 0; i < positions.length && i < until.length; i++) {
            wetUntil.put(positions[i], until[i]);
        }
        for (long key : readLongs(tag, SPENT)) {
            spent.add(key);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        long[] positions = new long[wetUntil.size()];
        long[] until = new long[wetUntil.size()];
        int i = 0;
        ObjectIterator<Long2LongMap.Entry> iterator = wetUntil.long2LongEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Long2LongMap.Entry entry = iterator.next();
            positions[i] = entry.getLongKey();
            until[i] = entry.getLongValue();
            i++;
        }
        writeLongs(tag, POSITIONS, positions);
        writeLongs(tag, UNTIL, until);
        writeLongs(tag, SPENT, spent.toLongArray());
        tag.setLong(LAST_RAIN_END, lastRainEnd);
    }

    /** 1.7.10 NBT has no long arrays; each long is stored as two ints. */
    private static void writeLongs(NBTTagCompound tag, String name, long[] values) {
        int[] ints = new int[values.length * 2];
        for (int i = 0; i < values.length; i++) {
            ints[i * 2] = (int) (values[i] >>> 32);
            ints[i * 2 + 1] = (int) values[i];
        }
        tag.setIntArray(name, ints);
    }

    private static long[] readLongs(NBTTagCompound tag, String name) {
        int[] ints = tag.getIntArray(name);
        long[] values = new long[ints.length / 2];
        for (int i = 0; i < values.length; i++) {
            values[i] = ((long) ints[i * 2] << 32) | (ints[i * 2 + 1] & 0xFFFFFFFFL);
        }
        return values;
    }

    static long key(int x, int y, int z) {
        return CoordinatePacker.pack(x, y, z);
    }
}
