/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashBasedTable
 *  com.google.common.collect.Table
 */
package diversity.utils;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import diversity.utils.EnumCubeType;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntIterable;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class Table3d
extends Int2ObjectAVLTreeMap<Table<Integer, Integer, EnumCubeType>> {
    public Table<Integer, Integer, Int2ObjectAVLTreeMap<EnumCubeType>> mutation = HashBasedTable.create();

    @Override
    public void clear() {
        for (IntIterator iterator = this.keySet().iterator(); iterator.hasNext();) {
            ((Table)this.get(iterator.nextInt())).clear();
        }
        super.clear();
        this.mutation.clear();
    }

    public boolean containsKey(int x, int y, int z) {
        return this.containsKey(y) && ((Table)this.get(y)).contains((Object)x, (Object)z);
    }

    public EnumCubeType get(int x, int y, int z) {
        return this.containsKey(x, y, z) ? (EnumCubeType)((Object)((Table)this.get(y)).get((Object)x, (Object)z)) : null;
    }

    public Set<Integer> rowKeySet(int y) {
        // Guava Table exposes boxed key-set views; storage on this class's Y axes is primitive.
        return this.containsKey(y) ? ((Table)this.get(y)).rowKeySet() : null;
    }

    public Set<Integer> columnKeySet(int y) {
        // Guava Table exposes boxed key-set views; storage on this class's Y axes is primitive.
        return this.containsKey(y) ? ((Table)this.get(y)).columnKeySet() : null;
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
        if (!this.containsKey(y)) {
            HashBasedTable table = HashBasedTable.create();
            this.put(y, table);
        }
        ((Table)this.get(y)).put((Object)x, (Object)z, (Object)cubeType);
        return cubeType;
    }

    public boolean remove(int x, int y, int z) {
        if (this.containsKey(x, y, z)) {
            Table plane = (Table)this.get(y);
            plane.remove((Object)x, (Object)z);
            if (plane.isEmpty()) {
                super.remove(y);
            }
            return true;
        }
        return false;
    }

    public void mutateTable() {
        this.mutation.clear();
        for (Int2ObjectMap.Entry<Table<Integer, Integer, EnumCubeType>> planeEntry : this.int2ObjectEntrySet()) {
            int y = planeEntry.getIntKey();
            for (Table.Cell<Integer, Integer, EnumCubeType> cell : planeEntry.getValue().cellSet()) {
                Integer x = cell.getRowKey();
                Integer z = cell.getColumnKey();
                Int2ObjectAVLTreeMap<EnumCubeType> vertical = this.mutation.get(x, z);
                if (vertical == null) {
                    vertical = new Int2ObjectAVLTreeMap<EnumCubeType>();
                    this.mutation.put(x, z, vertical);
                }
                vertical.put(y, cell.getValue());
            }
        }
    }

    /**
     * Drops generated coordinates from the secondary X/Z index. Structure
     * starts remain cached by Minecraft, so retaining this index caused every
     * explored Diversity cave to keep its full voxel model forever.
     */
    public void compactMutation() {
        List<Table.Cell<Integer, Integer, Int2ObjectAVLTreeMap<EnumCubeType>>> cells =
                new ArrayList<Table.Cell<Integer, Integer, Int2ObjectAVLTreeMap<EnumCubeType>>>(this.mutation.cellSet());
        for (Table.Cell<Integer, Integer, Int2ObjectAVLTreeMap<EnumCubeType>> cell : cells) {
            Integer x = cell.getRowKey();
            Integer z = cell.getColumnKey();
            Int2ObjectAVLTreeMap<EnumCubeType> vertical = cell.getValue();
            Iterator<Int2ObjectMap.Entry<EnumCubeType>> iterator = vertical.int2ObjectEntrySet().iterator();
            while (iterator.hasNext()) {
                int y = iterator.next().getIntKey();
                if (!this.containsKey(x, y, z)) {
                    iterator.remove();
                }
            }
            if (vertical.isEmpty()) {
                this.mutation.remove(x, z);
            }
        }
    }
}
