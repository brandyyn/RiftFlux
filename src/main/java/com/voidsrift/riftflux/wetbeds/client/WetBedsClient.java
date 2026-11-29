package com.voidsrift.riftflux.wetbeds.client;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import com.voidsrift.riftflux.wetbeds.WetBedsConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.client.Minecraft;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Wet beds of the client's current dimension: packed head position to the world total time it dries at. Chunk
 * building (possibly on Angelica's worker threads) reads an immutable snapshot that the client thread replaces on every
 * change, so readers never see a map being modified.
 */
public final class WetBedsClient {
    private static final Long2LongOpenHashMap EMPTY = new Long2LongOpenHashMap();
    private static volatile Long2LongOpenHashMap snapshot = EMPTY;
    private static int tickCounter;

    private WetBedsClient() {
    }

    public static void registerEvents() {
        FMLCommonHandler.instance().bus().register(new Events());
    }

    /** Client thread. */
    public static void apply(boolean replace, long[] keys, long[] until) {
        Long2LongOpenHashMap previous = snapshot;
        Long2LongOpenHashMap next = replace ? new Long2LongOpenHashMap(keys.length) : new Long2LongOpenHashMap(previous);
        for (int i = 0; i < keys.length; i++) {
            next.put(keys[i], until[i]);
        }
        snapshot = next.isEmpty() ? EMPTY : next;
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null) {
            return;
        }
        if (replace) {
            rerender(world, previous);
        }
        for (long key : keys) {
            rerender(world, key);
        }
    }

    /** Colour multiplier for the bed block at this position; 1 when dry. Safe on chunk-building threads. */
    public static float shade(IBlockAccess access, int x, int y, int z) {
        Long2LongOpenHashMap wet = snapshot;
        if (wet.isEmpty()) {
            return 1.0F;
        }
        int meta = access.getBlockMetadata(x, y, z);
        if (!BlockBed.isBlockHeadOfBed(meta)) {
            int[] offset = BlockBed.field_149981_a[BlockDirectional.getDirection(meta)];
            x += offset[0];
            z += offset[1];
        }
        return wet.containsKey(CoordinatePacker.pack(x, y, z)) ? WetBedsConfig.wetShade : 1.0F;
    }

    private static void rerender(World world, Long2LongOpenHashMap keys) {
        ObjectIterator<Long2LongMap.Entry> iterator = keys.long2LongEntrySet().fastIterator();
        while (iterator.hasNext()) {
            rerender(world, iterator.next().getLongKey());
        }
    }

    /** The bed's other half is at most one block away from its head. */
    private static void rerender(World world, long key) {
        int x = CoordinatePacker.unpackX(key);
        int y = CoordinatePacker.unpackY(key);
        int z = CoordinatePacker.unpackZ(key);
        world.markBlockRangeForRenderUpdate(x - 1, y, z - 1, x + 1, y, z + 1);
    }

    /**
     * Drying is time-based and beds are drawn into chunk meshes, so the client checks its own small wet set once a
     * second and re-renders the beds that dried. Nothing runs while no bed is wet.
     */
    private static void expire(World world) {
        Long2LongOpenHashMap wet = snapshot;
        if (wet.isEmpty() || ++tickCounter % 20 != 0) {
            return;
        }
        long now = world.getTotalWorldTime();
        Long2LongOpenHashMap next = null;
        ObjectIterator<Long2LongMap.Entry> iterator = wet.long2LongEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Long2LongMap.Entry entry = iterator.next();
            if (entry.getLongValue() <= now) {
                if (next == null) {
                    next = new Long2LongOpenHashMap(wet);
                }
                next.remove(entry.getLongKey());
                rerender(world, entry.getLongKey());
            }
        }
        if (next != null) {
            snapshot = next.isEmpty() ? EMPTY : next;
        }
    }

    public static final class Events {
        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                World world = Minecraft.getMinecraft().theWorld;
                if (world != null) {
                    expire(world);
                }
            }
        }

        @SubscribeEvent
        public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    snapshot = EMPTY;
                }
            });
        }
    }
}
