package diversity.utils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small transient cache for expensive procedural cave voxel models.
 *
 * A cave spans several populate passes. Its model stays here until the last
 * pass covering it has built (see GlobalFeature#finishCaveChunk), so the model
 * is generated once instead of once per chunk. Minecraft retains every
 * StructureStart, so models never live on the components themselves; the
 * access-ordered cap bounds memory when exploration leaves caves half built.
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

    public static synchronized Table3d get(Object owner) {
        return MODELS.get(owner);
    }

    public static synchronized void remove(Object owner) {
        Table3d model = MODELS.remove(owner);
        if (model != null) {
            model.clear();
        }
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
