/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.village.Village
 */
package diversity.utils;

import diversity.entity.EntityGlobalVillager;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.village.Village;

public class VillageData {
    private static final Map<Village, WeakReference<EntityGlobalVillager>> map =
            new WeakHashMap<Village, WeakReference<EntityGlobalVillager>>();

    public static void addChief(Village village, EntityGlobalVillager chief) {
        if (village == null || chief == null) {
            return;
        }
        EntityGlobalVillager current = getChief(village);
        if (current == null) {
            chief.setChief();
            map.put(village, new WeakReference<EntityGlobalVillager>(chief));
        }
    }

    public static EntityGlobalVillager getChief(Village village) {
        if (village == null) {
            return null;
        }
        WeakReference<EntityGlobalVillager> reference = map.get(village);
        EntityGlobalVillager chief = reference == null ? null : reference.get();
        if (chief == null || chief.isDead) {
            map.remove(village);
            return null;
        }
        return chief;
    }

    public static void onDeadChief(Village village) {
        map.remove(village);
    }

    public static void onAnihilated(Village village) {
        map.remove(village);
    }

    public static void clear() {
        map.clear();
    }
}
