package com.voidsrift.riftflux.client.voxel;

/**
 * The outline of a texture's opaque pixels, as runs of pixel edges that border transparency. Front and back faces
 * cover the whole sprite and rely on alpha cutout; these edges become the side walls that give it depth.
 * Immutable, so chunk-building threads can read it freely.
 */
public final class VoxelShape {
    /** Edge above pixel row {@code line}: faces towards v = 0. */
    public static final int TOP = 0;
    /** Edge below pixel row {@code line}: faces towards v = 1. */
    public static final int BOTTOM = 1;
    /** Edge left of pixel column {@code line}: faces towards u = 0. */
    public static final int LEFT = 2;
    /** Edge right of pixel column {@code line}: faces towards u = 1. */
    public static final int RIGHT = 3;

    final int width;
    final int height;
    /** Four ints per edge: kind, line (row or column), first and last pixel along the edge, inclusive. */
    final int[] edges;
    /** Fraction of the width, from u = 0, where the leftmost and past the rightmost opaque column lie. */
    public final float opaqueMinU;
    public final float opaqueMaxU;

    VoxelShape(int width, int height, int[] edges) {
        this.width = width;
        this.height = height;
        this.edges = edges;
        int minColumn = width;
        int maxColumn = -1;
        for (int i = 0; i < edges.length; i += 4) {
            if (edges[i] == LEFT) {
                minColumn = Math.min(minColumn, edges[i + 1]);
            } else if (edges[i] == RIGHT) {
                maxColumn = Math.max(maxColumn, edges[i + 1]);
            }
        }
        opaqueMinU = maxColumn < 0 ? 0.0F : (float) minColumn / width;
        opaqueMaxU = maxColumn < 0 ? 1.0F : (float) (maxColumn + 1) / width;
    }

    /** Builds the outline of a row-major opacity mask. */
    static VoxelShape fromMask(boolean[] opaque, int width, int height) {
        IntList edges = new IntList();
        for (int y = 0; y < height; y++) {
            addRuns(edges, TOP, y, opaque, width, height, true, -1);
            addRuns(edges, BOTTOM, y, opaque, width, height, true, 1);
        }
        for (int x = 0; x < width; x++) {
            addRuns(edges, LEFT, x, opaque, width, height, false, -1);
            addRuns(edges, RIGHT, x, opaque, width, height, false, 1);
        }
        return new VoxelShape(width, height, edges.toArray());
    }

    /** Adds merged runs of opaque pixels on {@code line} whose neighbour in direction {@code step} is see-through. */
    private static void addRuns(IntList edges, int kind, int line, boolean[] opaque, int width, int height,
            boolean alongRow, int step) {
        int length = alongRow ? width : height;
        int start = -1;
        for (int i = 0; i <= length; i++) {
            boolean exposed = i < length && isExposed(opaque, width, height, alongRow ? i : line, alongRow ? line : i,
                    alongRow ? 0 : step, alongRow ? step : 0);
            if (exposed && start < 0) {
                start = i;
            } else if (!exposed && start >= 0) {
                edges.add(kind);
                edges.add(line);
                edges.add(start);
                edges.add(i - 1);
                start = -1;
            }
        }
    }

    private static boolean isExposed(boolean[] opaque, int width, int height, int x, int y, int dx, int dy) {
        if (!opaque[y * width + x]) {
            return false;
        }
        int nx = x + dx;
        int ny = y + dy;
        return nx < 0 || ny < 0 || nx >= width || ny >= height || !opaque[ny * width + nx];
    }

    /** Minimal growable int array for building shapes. */
    private static final class IntList {
        private int[] values = new int[64];
        private int size;

        void add(int value) {
            if (size == values.length) {
                int[] grown = new int[size * 2];
                System.arraycopy(values, 0, grown, 0, size);
                values = grown;
            }
            values[size++] = value;
        }

        int[] toArray() {
            int[] result = new int[size];
            System.arraycopy(values, 0, result, 0, size);
            return result;
        }
    }
}
