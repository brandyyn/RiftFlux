package com.voidsrift.riftflux.util;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.voidsrift.riftflux.net.MsgSyncCrossedPlantFacing;
import com.voidsrift.riftflux.net.RFNetwork;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shared flags / helpers for plant- and foliage-related tweaks.
 */
public class RFPlantContext {

    private static final ThreadLocal<int[]> ITEM_BLOCK_PLACEMENT_DEPTH = new ThreadLocal<int[]>() {
        @Override
        protected int[] initialValue() {
            return new int[1];
        }
    };

    // ------------------------------------------------------------------------
    // Optional: worldgen / bonemeal flags (if you already use these elsewhere)
    // ------------------------------------------------------------------------

    public static boolean bonemealPlacementActive = false;

    private static int worldGenDepth = 0;

    public static void pushWorldGen() {
        worldGenDepth++;
    }

    public static void popWorldGen() {
        if (worldGenDepth > 0) {
            worldGenDepth--;
        }
    }

    public static boolean isWorldGenActive() {
        return worldGenDepth > 0;
    }

    public static void beginItemBlockPlacement() {
        ITEM_BLOCK_PLACEMENT_DEPTH.get()[0]++;
    }

    public static void endItemBlockPlacement() {
        int[] depth = ITEM_BLOCK_PLACEMENT_DEPTH.get();
        if (depth[0] > 0) {
            depth[0]--;
        }
    }

    /**
     * True while an ItemBlock placement is being processed.
     *
     * <p>The ItemBlock mixins scope this flag around {@code onItemUse} and
     * the client's earlier placement validation. Keep
     * this as a depth check instead of inspecting the stack: plant support
     * validation runs frequently during ordinary world ticks, and
     * {@code Thread#getStackTrace()} allocates on every one of those checks.</p>
     */
    public static boolean isItemBlockPlacementCall() {
        return ITEM_BLOCK_PLACEMENT_DEPTH.get()[0] > 0;
    }

    public static boolean hasNonAirSupportBelow(World world, int x, int y, int z) {
        if (world == null || y <= 0) {
            return false;
        }
        Block ground = world.getBlock(x, y - 1, z);
        return ground != null && ground != Blocks.air;
    }

    // ------------------------------------------------------------------------
    // Player-placed position tracking (used by plant and harvest checks)
    // ------------------------------------------------------------------------

    private static final Map<World, HashSet3D> PLAYER_PLACED =
            new WeakHashMap<World, HashSet3D>();
    private static final Map<World, Long2ByteOpenHashMap> CROSSED_PLANT_FACING =
            new WeakHashMap<World, Long2ByteOpenHashMap>();
    private static volatile boolean hasAnyCrossedPlantFacing;

    /** Mark a block position as being placed by a player. */
    public static void markPlayerPlaced(World world, int x, int y, int z) {
        if (world == null) return;
        if (!world.isRemote) {
            RFPlayerPlacedPlantData.get(world).add(x, y, z);
            return;
        }
        synchronized (PLAYER_PLACED) {
            HashSet3D set = PLAYER_PLACED.get(world);
            if (set == null) {
                set = new HashSet3D();
                PLAYER_PLACED.put(world, set);
            }
            set.add(x, y, z);
        }
    }

    /**
     * Marks placed crossed-plant facing from player yaw (0-3).
     */
    public static void markCrossedPlantFacingFromPlacer(World world, int x, int y, int z, EntityLivingBase placer) {
        if (placer == null) return;
        // For crossed plants we store a direct "face the player" cardinal:
        // 0=north, 1=east, 2=south, 3=west.
        int facing = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        markCrossedPlantFacing(world, x, y, z, facing);
    }

    /**
     * Stores crossed-plant facing at this position (0-3).
     */
    public static void markCrossedPlantFacing(World world, int x, int y, int z, int facing) {
        if (world == null) return;
        long key = CoordinatePacker.pack(x, y, z);
        byte value = (byte) (facing & 3);
        synchronized (CROSSED_PLANT_FACING) {
            Long2ByteOpenHashMap map = CROSSED_PLANT_FACING.get(world);
            if (map == null) {
                map = new Long2ByteOpenHashMap();
                map.defaultReturnValue((byte) -1);
                CROSSED_PLANT_FACING.put(world, map);
            }
            map.put(key, value);
            hasAnyCrossedPlantFacing = true;
        }
        if (!world.isRemote && world.provider != null && RFNetwork.CH != null) {
            RFNetwork.CH.sendToDimension(
                    new MsgSyncCrossedPlantFacing(world.provider.dimensionId, x, y, z, value & 3),
                    world.provider.dimensionId
            );
        }
    }

    /**
     * Returns placed crossed-plant facing (0-3), or fallback when unknown.
     */
    public static int getCrossedPlantFacing(World world, int x, int y, int z, int fallback) {
        if (world == null || !hasAnyCrossedPlantFacing) return fallback & 3;
        long key = CoordinatePacker.pack(x, y, z);
        synchronized (CROSSED_PLANT_FACING) {
            Long2ByteOpenHashMap map = CROSSED_PLANT_FACING.get(world);
            if (map == null) {
                return fallback & 3;
            }
            byte value = map.get(key);
            return value < 0 ? (fallback & 3) : (value & 3);
        }
    }

    public static boolean hasAnyCrossedPlantFacing() {
        return hasAnyCrossedPlantFacing;
    }

    /** True if this position was previously marked as player-placed. */
    public static boolean isPlayerPlaced(World world, int x, int y, int z) {
        if (world == null) return false;
        if (!world.isRemote) {
            return RFPlayerPlacedPlantData.get(world).contains(x, y, z);
        }
        synchronized (PLAYER_PLACED) {
            HashSet3D set = PLAYER_PLACED.get(world);
            return set != null && set.contains(x, y, z);
        }
    }

    /** Optional cleanup when a bush is removed; purely to limit map size. */
    public static void clearPlayerPlaced(World world, int x, int y, int z) {
        if (world == null) return;
        if (!world.isRemote) {
            RFPlayerPlacedPlantData.get(world).remove(x, y, z);
        }
        long key = CoordinatePacker.pack(x, y, z);
        synchronized (PLAYER_PLACED) {
            HashSet3D set = PLAYER_PLACED.get(world);
            if (set != null) {
                set.remove(x, y, z);
                if (set.isEmpty()) {
                    PLAYER_PLACED.remove(world);
                }
            }
        }
        synchronized (CROSSED_PLANT_FACING) {
            Long2ByteOpenHashMap map = CROSSED_PLANT_FACING.get(world);
            if (map != null) {
                map.remove(key);
                if (map.isEmpty()) {
                    CROSSED_PLANT_FACING.remove(world);
                    refreshHasAnyCrossedPlantFacingLocked();
                }
            }
        }
    }

    public static void clearWorld(World world) {
        if (world == null) return;
        RFPlayerPlacedPlantData.unload(world);
        synchronized (PLAYER_PLACED) {
            PLAYER_PLACED.remove(world);
        }
        synchronized (CROSSED_PLANT_FACING) {
            CROSSED_PLANT_FACING.remove(world);
            refreshHasAnyCrossedPlantFacingLocked();
        }
    }

    private static void refreshHasAnyCrossedPlantFacingLocked() {
        hasAnyCrossedPlantFacing = !CROSSED_PLANT_FACING.isEmpty();
    }
}
