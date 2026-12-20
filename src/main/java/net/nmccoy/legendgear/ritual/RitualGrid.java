/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.ChunkPosition
 *  net.minecraft.world.World
 */
package net.nmccoy.legendgear.ritual;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.nmccoy.legendgear.ritual.Edge;

public class RitualGrid {
    public ObjectOpenHashSet<Edge> edges;
    public ChunkPosition center;
    public ChunkPosition[] places;
    public int[] offsets;
    public static final List<Edge> legitEdges = new ArrayList<Edge>();
    public static final int NUM_EDGES = 6;

    public RitualGrid(int x, int y, int z) {
        if (legitEdges.isEmpty()) {
            for (int i = 0; i < 8; ++i) {
                for (int j = i + 1; j < 8; ++j) {
                    legitEdges.add(new Edge(i, j));
                }
            }
            legitEdges.remove(new Edge(0, 4));
            legitEdges.remove(new Edge(1, 5));
            legitEdges.remove(new Edge(2, 6));
            legitEdges.remove(new Edge(3, 7));
        }
        this.center = new ChunkPosition(x, y, z);
        this.edges = new ObjectOpenHashSet();
        this.places = new ChunkPosition[8];
        this.offsets = new int[8];
        this.places[0] = new ChunkPosition(x + 3, y, z);
        this.places[1] = new ChunkPosition(x + 2, y, z + 2);
        this.places[2] = new ChunkPosition(x, y, z + 3);
        this.places[3] = new ChunkPosition(x - 2, y, z + 2);
        this.places[4] = new ChunkPosition(x - 3, y, z);
        this.places[5] = new ChunkPosition(x - 2, y, z - 2);
        this.places[6] = new ChunkPosition(x, y, z - 3);
        this.places[7] = new ChunkPosition(x + 2, y, z - 2);
        this.generateOffsets();
    }

    private void generateOffsets() {
        Random rand = new Random(this.center.hashCode() + 1);
        for (int i = 0; i < this.offsets.length; ++i) {
            int offset = rand.nextInt(6) + 1;
            if (offset >= 4) {
                ++offset;
            }
            this.offsets[i] = offset;
        }
    }

    public void clearEdges() {
        this.edges.clear();
    }

    public int makeEdgeFrom(int position, int offsetIndex) {
        int offset = this.offsets[offsetIndex];
        int end = (position + offset) % 8;
        if (offset != 0) {
            Edge edge = new Edge(position, end);
            if (this.edges.contains(edge)) {
                this.edges.remove(edge);
            } else {
                this.edges.add(edge);
            }
        }
        return end;
    }

    private void generateEdges() {
        Random rand = new Random(this.center.hashCode() + 3);
        while (this.edges.size() < 6) {
            this.edges.add(legitEdges.get(rand.nextInt(legitEdges.size())));
        }
    }

    public List<Integer> pointsConnectedTo(int point) {
        // Retain the public List API; store indices without boxing on insertion.
        IntArrayList points = new IntArrayList();
        for (Edge edge : this.edges) {
            if (!edge.hasPoint(point)) continue;
            points.add(edge.otherPoint(point));
        }
        return points;
    }

    public List<Integer> inhabitedPoints(World world) {
        IntArrayList points = new IntArrayList(8);
        for (int i = 0; i < 8; ++i) {
            ChunkPosition place = this.places[i];
            if (world.isAirBlock(place.chunkPosX, place.chunkPosY, place.chunkPosZ)) continue;
            points.add(i);
        }
        return points;
    }

    /** Counts current occupancy without allocating a list; block changes need no cached mirror. */
    public int countInhabitedPoints(World world) {
        int count = 0;
        for (int i = 0; i < 8; i++) {
            ChunkPosition place = this.places[i];
            if (!world.isAirBlock(place.chunkPosX, place.chunkPosY, place.chunkPosZ)) count++;
        }
        return count;
    }

    public boolean isGridStable(World world) {
        if (this.edges.isEmpty() || this.countInhabitedPoints(world) != 8) return false;
        // With every point occupied, only an edge leaving the eight-point grid is unstable.
        // Edges entirely outside the grid were ignored by the former adjacency-list check.
        for (Edge edge : this.edges) {
            boolean firstInside = edge.first >= 0 && edge.first < 8;
            boolean secondInside = edge.second >= 0 && edge.second < 8;
            if (firstInside != secondInside) return false;
        }
        return true;
    }

    public EdgeState getEdgeState(Edge edge, World world) {
        int occupied = 0;
        if (this.blockOnPoint(edge.first, world) != Blocks.air) {
            ++occupied;
        }
        if (this.blockOnPoint(edge.second, world) != Blocks.air) {
            ++occupied;
        }
        if (occupied == 0) {
            return EdgeState.EMPTY;
        }
        if (occupied == 2) {
            return EdgeState.STABLE;
        }
        return EdgeState.UNSTABLE;
    }

    public Block blockOnPoint(int point, World world) {
        ChunkPosition pos = this.places[point];
        return world.getBlock(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
    }

    public int metaOnPoint(int point, World world) {
        ChunkPosition pos = this.places[point];
        return world.getBlockMetadata(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
    }

    public static enum EdgeState {
        EMPTY,
        UNSTABLE,
        STABLE;

    }
}
