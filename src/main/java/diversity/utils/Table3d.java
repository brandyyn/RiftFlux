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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class Table3d
extends TreeMap<Integer, Table<Integer, Integer, EnumCubeType>> {
    public Table<Integer, Integer, TreeMap<Integer, EnumCubeType>> mutation = HashBasedTable.create();

    @Override
    public void clear() {
        for (Integer y : this.keySet()) {
            ((Table)this.get(y)).clear();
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
        return this.containsKey(y) ? ((Table)this.get(y)).rowKeySet() : null;
    }

    public Set<Integer> columnKeySet(int y) {
        return this.containsKey(y) ? ((Table)this.get(y)).columnKeySet() : null;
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
        for (Map.Entry<Integer, Table<Integer, Integer, EnumCubeType>> planeEntry : this.entrySet()) {
            Integer y = planeEntry.getKey();
            for (Table.Cell<Integer, Integer, EnumCubeType> cell : planeEntry.getValue().cellSet()) {
                Integer x = cell.getRowKey();
                Integer z = cell.getColumnKey();
                TreeMap<Integer, EnumCubeType> vertical = this.mutation.get(x, z);
                if (vertical == null) {
                    vertical = new TreeMap<Integer, EnumCubeType>();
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
        List<Table.Cell<Integer, Integer, TreeMap<Integer, EnumCubeType>>> cells =
                new ArrayList<Table.Cell<Integer, Integer, TreeMap<Integer, EnumCubeType>>>(this.mutation.cellSet());
        for (Table.Cell<Integer, Integer, TreeMap<Integer, EnumCubeType>> cell : cells) {
            Integer x = cell.getRowKey();
            Integer z = cell.getColumnKey();
            TreeMap<Integer, EnumCubeType> vertical = cell.getValue();
            Iterator<Map.Entry<Integer, EnumCubeType>> iterator = vertical.entrySet().iterator();
            while (iterator.hasNext()) {
                Integer y = iterator.next().getKey();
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
