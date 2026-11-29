package diversity.utils;

/**
 * Dense voxel model for one procedural cave.
 *
 * The former model nested hash maps three levels deep (Y tree, X map, Z map)
 * plus a second X/Z/Y index, costing tens of bytes per voxel in boxed entries
 * and map tables. Caves are compact blobs, so one byte per cell over the
 * occupied bounding box is far smaller and every lookup is plain arithmetic.
 *
 * The grid grows with padding when a cell lands outside it, so carving code
 * does not have to predict its extent. Cell value 0 means absent; otherwise
 * the value is the {@link EnumCubeType} ordinal plus one.
 */
public class Table3d {
    private static final EnumCubeType[] TYPES = EnumCubeType.values();
    private static final int PAD_XZ = 16;
    private static final int PAD_Y = 8;

    private byte[] cells;
    private int originX;
    private int originY;
    private int originZ;
    private int sizeX;
    private int sizeY;
    private int sizeZ;

    // Bounds of cells actually set; empty when min > max.
    private int minX = Integer.MAX_VALUE;
    private int minY = Integer.MAX_VALUE;
    private int minZ = Integer.MAX_VALUE;
    private int maxX = Integer.MIN_VALUE;
    private int maxY = Integer.MIN_VALUE;
    private int maxZ = Integer.MIN_VALUE;

    public void clear() {
        this.cells = null;
        this.sizeX = this.sizeY = this.sizeZ = 0;
        this.minX = this.minY = this.minZ = Integer.MAX_VALUE;
        this.maxX = this.maxY = this.maxZ = Integer.MIN_VALUE;
    }

    public boolean isEmpty() {
        return this.minX > this.maxX;
    }

    public int minX() {
        return this.minX;
    }

    public int minY() {
        return this.minY;
    }

    public int minZ() {
        return this.minZ;
    }

    public int maxX() {
        return this.maxX;
    }

    public int maxY() {
        return this.maxY;
    }

    public int maxZ() {
        return this.maxZ;
    }

    private int index(int x, int y, int z) {
        int lx = x - this.originX;
        int ly = y - this.originY;
        int lz = z - this.originZ;
        if (lx < 0 || ly < 0 || lz < 0 || lx >= this.sizeX || ly >= this.sizeY || lz >= this.sizeZ) {
            return -1;
        }
        return (ly * this.sizeX + lx) * this.sizeZ + lz;
    }

    public boolean containsKey(int x, int y, int z) {
        int index = this.index(x, y, z);
        return index >= 0 && this.cells[index] != 0;
    }

    public EnumCubeType get(int x, int y, int z) {
        int index = this.index(x, y, z);
        if (index < 0) {
            return null;
        }
        int value = this.cells[index];
        return value == 0 ? null : TYPES[value - 1];
    }

    public EnumCubeType put(int x, int y, int z, EnumCubeType cubeType) {
        int index = this.index(x, y, z);
        if (index < 0) {
            this.grow(x, y, z);
            index = this.index(x, y, z);
        }
        this.cells[index] = (byte)(cubeType.ordinal() + 1);
        if (x < this.minX) this.minX = x;
        if (x > this.maxX) this.maxX = x;
        if (y < this.minY) this.minY = y;
        if (y > this.maxY) this.maxY = y;
        if (z < this.minZ) this.minZ = z;
        if (z > this.maxZ) this.maxZ = z;
        return cubeType;
    }

    private void grow(int x, int y, int z) {
        int newMinX;
        int newMinY;
        int newMinZ;
        int newMaxX;
        int newMaxY;
        int newMaxZ;
        if (this.cells == null) {
            newMinX = x - PAD_XZ;
            newMinY = y - PAD_Y;
            newMinZ = z - PAD_XZ;
            newMaxX = x + PAD_XZ;
            newMaxY = y + PAD_Y;
            newMaxZ = z + PAD_XZ;
        } else {
            newMinX = Math.min(this.originX, x - PAD_XZ);
            newMinY = Math.min(this.originY, y - PAD_Y);
            newMinZ = Math.min(this.originZ, z - PAD_XZ);
            newMaxX = Math.max(this.originX + this.sizeX - 1, x + PAD_XZ);
            newMaxY = Math.max(this.originY + this.sizeY - 1, y + PAD_Y);
            newMaxZ = Math.max(this.originZ + this.sizeZ - 1, z + PAD_XZ);
        }
        int newSizeX = newMaxX - newMinX + 1;
        int newSizeY = newMaxY - newMinY + 1;
        int newSizeZ = newMaxZ - newMinZ + 1;
        byte[] resized = new byte[newSizeX * newSizeY * newSizeZ];
        if (this.cells != null) {
            for (int ly = 0; ly < this.sizeY; ++ly) {
                for (int lx = 0; lx < this.sizeX; ++lx) {
                    int from = (ly * this.sizeX + lx) * this.sizeZ;
                    int to = ((ly + this.originY - newMinY) * newSizeX + (lx + this.originX - newMinX)) * newSizeZ
                            + (this.originZ - newMinZ);
                    System.arraycopy(this.cells, from, resized, to, this.sizeZ);
                }
            }
        }
        this.cells = resized;
        this.originX = newMinX;
        this.originY = newMinY;
        this.originZ = newMinZ;
        this.sizeX = newSizeX;
        this.sizeY = newSizeY;
        this.sizeZ = newSizeZ;
    }
}
