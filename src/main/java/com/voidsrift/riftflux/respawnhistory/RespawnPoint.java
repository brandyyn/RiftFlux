package com.voidsrift.riftflux.respawnhistory;

import cpw.mods.fml.common.registry.GameData;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;

/** One remembered respawn point and the block it was set on (null for forced points such as /spawnpoint). */
public final class RespawnPoint {
    private static final String DIM = "Dim";
    private static final String X = "X";
    private static final String Y = "Y";
    private static final String Z = "Z";
    private static final String FORCED = "Forced";
    private static final String BLOCK = "Block";
    private static final String TIME = "Time";

    public final int dimension;
    public final int x;
    public final int y;
    public final int z;
    public final boolean forced;
    /** The block when the point was set; null when forced or when the block could not be read. */
    public final Block block;
    /** World total time of the point's dimension when it was set; rain before this cannot have wet it. */
    public final long setTime;

    RespawnPoint(int dimension, int x, int y, int z, boolean forced, Block block, long setTime) {
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.forced = forced;
        this.block = block;
        this.setTime = setTime;
    }

    boolean samePlace(int dimension, int x, int y, int z) {
        return this.dimension == dimension && this.x == x && this.y == y && this.z == z;
    }

    ChunkCoordinates coordinates() {
        return new ChunkCoordinates(x, y, z);
    }

    NBTTagCompound save() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger(DIM, dimension);
        tag.setInteger(X, x);
        tag.setInteger(Y, y);
        tag.setInteger(Z, z);
        tag.setBoolean(FORCED, forced);
        tag.setLong(TIME, setTime);
        if (block != null) {
            String name = GameData.getBlockRegistry().getNameForObject(block);
            if (name != null) {
                tag.setString(BLOCK, name);
            }
        }
        return tag;
    }

    /** A saved block that no longer exists in the registry loads as a missing block, so the point is skipped. */
    static RespawnPoint load(NBTTagCompound tag) {
        Block block = null;
        boolean missingBlock = false;
        if (tag.hasKey(BLOCK)) {
            block = GameData.getBlockRegistry().getObject(tag.getString(BLOCK));
            missingBlock = block == null || block == net.minecraft.init.Blocks.air;
        }
        if (missingBlock) {
            return null;
        }
        return new RespawnPoint(tag.getInteger(DIM), tag.getInteger(X), tag.getInteger(Y), tag.getInteger(Z),
                tag.getBoolean(FORCED), block, tag.getLong(TIME));
    }
}
