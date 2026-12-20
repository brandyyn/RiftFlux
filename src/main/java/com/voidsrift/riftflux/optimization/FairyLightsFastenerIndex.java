package com.voidsrift.riftflux.optimization;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Tracks loaded client-side Fairy Lights fasteners per World so ConnectionRenderer skips
 * Frustrum allocation, GL state changes, and full loadedTileEntityList scans when none are loaded.
 */
public final class FairyLightsFastenerIndex {
    private static final WeakHashMap<World, Set<TileEntity>> CLIENT_FASTENERS =
            new WeakHashMap<World, Set<TileEntity>>(4);

    private FairyLightsFastenerIndex() {
    }

    public static void track(World world, TileEntity tile) {
        if (world == null || !world.isRemote || tile == null) {
            return;
        }
        Set<TileEntity> set = CLIENT_FASTENERS.get(world);
        if (set == null) {
            set = Collections.newSetFromMap(new IdentityHashMap<TileEntity, Boolean>(8));
            CLIENT_FASTENERS.put(world, set);
        }
        set.add(tile);
    }

    public static void untrack(World world, TileEntity tile) {
        if (world == null || !world.isRemote || tile == null) {
            return;
        }
        Set<TileEntity> set = CLIENT_FASTENERS.get(world);
        if (set == null) {
            return;
        }
        set.remove(tile);
        if (set.isEmpty()) {
            CLIENT_FASTENERS.remove(world);
        }
    }

    public static boolean hasClientFasteners(World world) {
        if (world == null || CLIENT_FASTENERS.isEmpty()) {
            return false;
        }
        Set<TileEntity> set = CLIENT_FASTENERS.get(world);
        return set != null && !set.isEmpty();
    }
}
