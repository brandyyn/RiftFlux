package diversity.utils;

import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntIterable;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntSet;

public class Table3d
extends Int2ObjectAVLTreeMap<Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>>> {
    public final MutationIndex mutation = new MutationIndex();

    @Override
    public void clear() {
        for (IntIterator iterator = this.keySet().iterator(); iterator.hasNext();) {
            this.get(iterator.nextInt()).clear();
        }
        super.clear();
        this.mutation.clear();
    }

    public boolean containsKey(int x, int y, int z) {
        Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>> plane = this.get(y);
        return plane != null && plane.containsKey(x) && plane.get(x).containsKey(z);
    }

    public EnumCubeType get(int x, int y, int z) {
        Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>> plane = this.get(y);
        if (plane == null) {
            return null;
        }
        Int2ObjectOpenHashMap<EnumCubeType> row = plane.get(x);
        return row == null ? null : row.get(z);
    }

    public IntSet rowKeySet(int y) {
        Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>> plane = this.get(y);
        return plane == null ? null : plane.keySet();
    }

    /** Returns the existing primitive Z index for one X row. No temporary union set. */
    public IntSet columnKeySet(int y, int x) {
        Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>> plane = this.get(y);
        if (plane == null) {
            return null;
        }
        Int2ObjectOpenHashMap<EnumCubeType> row = plane.get(x);
        return row == null ? null : row.keySet();
    }

    /** Preserves the old TreeMap traversal API without restoring boxed Y-key storage. */
    public IntIterable descendingKeySet() {
        return new IntIterable() {
            @Override
            public IntIterator iterator() {
                final IntBidirectionalIterator ascending = Table3d.this.keySet().iterator();
                ascending.skip(Table3d.this.size());
                return new IntIterator() {
                    @Override
                    public boolean hasNext() {
                        return ascending.hasPrevious();
                    }

                    @Override
                    public int nextInt() {
                        return ascending.previousInt();
                    }

                    @Override
                    public void remove() {
                        ascending.remove();
                    }
                };
            }
        };
    }

    public EnumCubeType put(int x, int y, int z, EnumCubeType cubeType) {
        Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>> plane = this.get(y);
        if (plane == null) {
            plane = new Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>>();
            this.put(y, plane);
        }
        Int2ObjectOpenHashMap<EnumCubeType> row = plane.get(x);
        if (row == null) {
            row = new Int2ObjectOpenHashMap<EnumCubeType>();
            plane.put(x, row);
        }
        row.put(z, cubeType);
        return cubeType;
    }

    public boolean remove(int x, int y, int z) {
        Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>> plane = this.get(y);
        if (plane == null) {
            return false;
        }
        Int2ObjectOpenHashMap<EnumCubeType> row = plane.get(x);
        if (row == null || row.remove(z) == null) {
            return false;
        }
        if (row.isEmpty()) {
            plane.remove(x);
        }
        if (plane.isEmpty()) {
            super.remove(y);
        }
        return true;
    }

    public void mutateTable() {
        this.mutation.clear();
        for (Int2ObjectMap.Entry<Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<EnumCubeType>>> planeEntry : this.int2ObjectEntrySet()) {
            int y = planeEntry.getIntKey();
            for (Int2ObjectMap.Entry<Int2ObjectOpenHashMap<EnumCubeType>> rowEntry : planeEntry.getValue().int2ObjectEntrySet()) {
                int x = rowEntry.getIntKey();
                for (Int2ObjectMap.Entry<EnumCubeType> cell : rowEntry.getValue().int2ObjectEntrySet()) {
                    int z = cell.getIntKey();
                    Int2ObjectAVLTreeMap<EnumCubeType> vertical = this.mutation.get(x, z);
                    if (vertical == null) {
                        vertical = new Int2ObjectAVLTreeMap<EnumCubeType>();
                        this.mutation.put(x, z, vertical);
                    }
                    vertical.put(y, cell.getValue());
                }
            }
        }
    }

    /**
     * Drops generated coordinates from the secondary X/Z index. Structure
     * starts remain cached by Minecraft, so retaining this index caused every
     * explored Diversity cave to keep its full voxel model forever.
     */
    public void compactMutation() {
        for (IntIterator xIterator = this.mutation.rowKeySet().iterator(); xIterator.hasNext();) {
            int x = xIterator.nextInt();
            Int2ObjectOpenHashMap<Int2ObjectAVLTreeMap<EnumCubeType>> row = this.mutation.row(x);
            for (IntIterator zIterator = row.keySet().iterator(); zIterator.hasNext();) {
                int z = zIterator.nextInt();
                Int2ObjectAVLTreeMap<EnumCubeType> vertical = row.get(z);
                for (IntIterator yIterator = vertical.keySet().iterator(); yIterator.hasNext();) {
                    int y = yIterator.nextInt();
                    if (!this.containsKey(x, y, z)) {
                        yIterator.remove();
                    }
                }
                if (vertical.isEmpty()) {
                    zIterator.remove();
                }
            }
            if (row.isEmpty()) {
                xIterator.remove();
            }
        }
    }

    public static final class MutationIndex {
        private final Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<Int2ObjectAVLTreeMap<EnumCubeType>>> values =
                new Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<Int2ObjectAVLTreeMap<EnumCubeType>>>();

        public void clear() {
            values.clear();
        }

        public Int2ObjectAVLTreeMap<EnumCubeType> get(int x, int z) {
            Int2ObjectOpenHashMap<Int2ObjectAVLTreeMap<EnumCubeType>> row = values.get(x);
            return row == null ? null : row.get(z);
        }

        public void put(int x, int z, Int2ObjectAVLTreeMap<EnumCubeType> vertical) {
            Int2ObjectOpenHashMap<Int2ObjectAVLTreeMap<EnumCubeType>> row = values.get(x);
            if (row == null) {
                row = new Int2ObjectOpenHashMap<Int2ObjectAVLTreeMap<EnumCubeType>>();
                values.put(x, row);
            }
            row.put(z, vertical);
        }

        public IntSet rowKeySet() {
            return values.keySet();
        }

        public Int2ObjectOpenHashMap<Int2ObjectAVLTreeMap<EnumCubeType>> row(int x) {
            return values.get(x);
        }
    }
}
