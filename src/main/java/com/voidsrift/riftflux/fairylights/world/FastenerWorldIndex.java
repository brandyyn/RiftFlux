package com.voidsrift.riftflux.fairylights.world;

import com.voidsrift.riftflux.fairylights.tileentity.TileEntityConnectionFastener;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.world.World;

import java.util.WeakHashMap;

/**
 * Per-world lifecycle index of loaded {@link TileEntityConnectionFastener} instances on both client and server.
 * Eliminates full {@code World.loadedTileEntityList} scans from rendering and jingle ticks.
 */
public final class FastenerWorldIndex {
    // WeakHashMap retains weak World keys so unloaded worlds can be collected even if an unload event is missed.
    private static final WeakHashMap<World, ObjectOpenHashSet<TileEntityConnectionFastener>> CLIENT_FASTENERS =
            new WeakHashMap<World, ObjectOpenHashSet<TileEntityConnectionFastener>>();
    private static final WeakHashMap<World, ObjectOpenHashSet<TileEntityConnectionFastener>> SERVER_FASTENERS =
            new WeakHashMap<World, ObjectOpenHashSet<TileEntityConnectionFastener>>();
    private static int clientFastenerCount;
    private static int serverFastenerCount;

    private FastenerWorldIndex() {
    }

    private static WeakHashMap<World, ObjectOpenHashSet<TileEntityConnectionFastener>> mapFor(World world) {
        return world.isRemote ? CLIENT_FASTENERS : SERVER_FASTENERS;
    }

    public static void track(TileEntityConnectionFastener fastener) {
        if (fastener == null) {
            return;
        }
        World world = fastener.getWorldObj();
        if (world == null) {
            return;
        }
        WeakHashMap<World, ObjectOpenHashSet<TileEntityConnectionFastener>> map = mapFor(world);
        ObjectOpenHashSet<TileEntityConnectionFastener> set = map.get(world);
        if (set == null) {
            set = new ObjectOpenHashSet<TileEntityConnectionFastener>();
            map.put(world, set);
        }
        if (set.add(fastener)) {
            if (world.isRemote) clientFastenerCount++;
            else serverFastenerCount++;
        }
    }

    public static void untrack(TileEntityConnectionFastener fastener) {
        if (fastener == null) {
            return;
        }
        World world = fastener.getWorldObj();
        if (world == null) {
            return;
        }
        WeakHashMap<World, ObjectOpenHashSet<TileEntityConnectionFastener>> map = mapFor(world);
        ObjectOpenHashSet<TileEntityConnectionFastener> set = map.get(world);
        if (set != null) {
            if (set.remove(fastener)) {
                if (world.isRemote) clientFastenerCount = Math.max(0, clientFastenerCount - 1);
                else serverFastenerCount = Math.max(0, serverFastenerCount - 1);
            }
            if (set.isEmpty()) {
                map.remove(world);
            }
        }
    }

    public static ObjectOpenHashSet<TileEntityConnectionFastener> getFasteners(World world) {
        if (world == null) {
            return null;
        }
        if (world.isRemote ? clientFastenerCount == 0 : serverFastenerCount == 0) {
            return null;
        }
        return mapFor(world).get(world);
    }

    public static boolean hasFasteners(World world) {
        ObjectOpenHashSet<TileEntityConnectionFastener> set = getFasteners(world);
        return set != null && !set.isEmpty();
    }

    public static void onWorldUnload(World world) {
        if (world == null) {
            return;
        }
        ObjectOpenHashSet<TileEntityConnectionFastener> removed = mapFor(world).remove(world);
        if (removed != null) {
            if (world.isRemote) clientFastenerCount = Math.max(0, clientFastenerCount - removed.size());
            else serverFastenerCount = Math.max(0, serverFastenerCount - removed.size());
        }
    }

    public static void clear() {
        CLIENT_FASTENERS.clear();
        SERVER_FASTENERS.clear();
        clientFastenerCount = 0;
        serverFastenerCount = 0;
    }
}
