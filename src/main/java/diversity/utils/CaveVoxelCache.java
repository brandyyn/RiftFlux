package diversity.utils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small transient handoff for expensive procedural cave voxel models.
 *
 * Minecraft retains every StructureStart seen by a map generator. Keeping a
 * Table3d on each component therefore leaked voxel graphs with exploration.
 * Models are removed as soon as their owning structure starts building, so
 * completed structures do not retain generated voxel graphs here.
 */
public final class CaveVoxelCache {
    private static final int MAX_MODELS = 8;
    private static final Map<Object, Table3d> MODELS =
            new LinkedHashMap<Object, Table3d>(16, 0.75F, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Object, Table3d> eldest) {
                    if (size() <= MAX_MODELS) {
                        return false;
                    }
                    eldest.getValue().clear();
                    return true;
                }
            };

    private CaveVoxelCache() {
    }

    public static synchronized Table3d take(Object owner) {
        return MODELS.remove(owner);
    }

    public static synchronized void put(Object owner, Table3d model) {
        if (owner == null || model == null) {
            return;
        }
        MODELS.put(owner, model);
    }

    public static synchronized void clear() {
        for (Table3d model : MODELS.values()) {
            model.clear();
        }
        MODELS.clear();
    }
}
