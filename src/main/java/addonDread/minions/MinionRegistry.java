package addonDread.minions;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Runtime-only index of live necromancer minions.
 *
 * <p>The old registry used player display names as keys and strongly retained
 * every minion entity until its death callback ran. That kept entities from
 * unloaded chunks and worlds alive. This registry uses stable player UUIDs and
 * weak entity references; world/server lifecycle cleanup removes the indexes
 * that can no longer be useful.</p>
 */
public final class MinionRegistry {
    private static final Object2ObjectOpenHashMap<UUID, ObjectArrayList<MinionReference>> MINIONS_BY_OWNER =
            new Object2ObjectOpenHashMap<UUID, ObjectArrayList<MinionReference>>();
    private static final ReferenceQueue<IMinion> COLLECTED_MINIONS = new ReferenceQueue<IMinion>();

    private MinionRegistry() {
    }

    public static void register(EntityPlayer owner, IMinion minion) {
        if (owner == null) {
            return;
        }
        register(owner.getUniqueID(), minion);
    }

    public static void register(IMinion minion) {
        if (minion == null) {
            return;
        }
        EntityPlayer owner = minion.getMaster();
        if (owner != null) {
            register(owner.getUniqueID(), minion);
        }
    }

    public static List<IMinion> getMinions(EntityPlayer owner) {
        ObjectArrayList<IMinion> result = new ObjectArrayList<IMinion>();
        if (owner == null || owner.getUniqueID() == null) {
            return result;
        }

        purgeCollected();
        UUID ownerId = owner.getUniqueID();
        ObjectArrayList<MinionReference> references = MINIONS_BY_OWNER.get(ownerId);
        if (references == null) {
            return result;
        }

        Iterator<MinionReference> iterator = references.iterator();
        while (iterator.hasNext()) {
            MinionReference reference = iterator.next();
            IMinion minion = reference.get();
            if (isStale(minion)) {
                iterator.remove();
                continue;
            }
            result.add(minion);
        }
        removeOwnerIfEmpty(ownerId, references);
        return result;
    }

    public static void unregister(IMinion minion) {
        if (minion == null) {
            return;
        }

        purgeCollected();
        EntityPlayer owner = minion.getMaster();
        UUID ownerId = owner == null ? null : owner.getUniqueID();
        if (ownerId != null) {
            removeFromOwner(ownerId, minion);
            return;
        }

        ObjectIterator<Object2ObjectMap.Entry<UUID, ObjectArrayList<MinionReference>>> iterator =
                MINIONS_BY_OWNER.object2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            Object2ObjectMap.Entry<UUID, ObjectArrayList<MinionReference>> entry = iterator.next();
            removeFromList(entry.getValue(), minion);
            if (entry.getValue().isEmpty()) {
                iterator.remove();
            }
        }
    }

    public static void clearWorld(World world) {
        if (world == null) {
            return;
        }

        purgeCollected();
        ObjectIterator<Object2ObjectMap.Entry<UUID, ObjectArrayList<MinionReference>>> iterator =
                MINIONS_BY_OWNER.object2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            Object2ObjectMap.Entry<UUID, ObjectArrayList<MinionReference>> entry = iterator.next();
            Iterator<MinionReference> references = entry.getValue().iterator();
            while (references.hasNext()) {
                MinionReference reference = references.next();
                IMinion minion = reference.get();
                if (isStale(minion) || minion instanceof Entity && ((Entity) minion).worldObj == world) {
                    references.remove();
                }
            }
            if (entry.getValue().isEmpty()) {
                iterator.remove();
            }
        }
    }

    public static void clearAll() {
        MINIONS_BY_OWNER.clear();
        while (COLLECTED_MINIONS.poll() != null) {
            // Drop queued weak-reference bookkeeping during server shutdown.
        }
    }

    private static void register(UUID ownerId, IMinion minion) {
        if (ownerId == null || isStale(minion)) {
            return;
        }

        purgeCollected();
        ObjectArrayList<MinionReference> references = MINIONS_BY_OWNER.get(ownerId);
        if (references == null) {
            references = new ObjectArrayList<MinionReference>();
            MINIONS_BY_OWNER.put(ownerId, references);
        }

        Iterator<MinionReference> iterator = references.iterator();
        while (iterator.hasNext()) {
            MinionReference reference = iterator.next();
            IMinion existing = reference.get();
            if (existing == null) {
                iterator.remove();
            } else if (existing == minion) {
                return;
            }
        }
        references.add(new MinionReference(ownerId, minion));
    }

    private static void removeFromOwner(UUID ownerId, IMinion minion) {
        ObjectArrayList<MinionReference> references = MINIONS_BY_OWNER.get(ownerId);
        if (references == null) {
            return;
        }
        removeFromList(references, minion);
        removeOwnerIfEmpty(ownerId, references);
    }

    private static void removeFromList(ObjectArrayList<MinionReference> references, IMinion minion) {
        Iterator<MinionReference> iterator = references.iterator();
        while (iterator.hasNext()) {
            IMinion existing = iterator.next().get();
            if (existing == null || existing == minion) {
                iterator.remove();
            }
        }
    }

    private static void removeOwnerIfEmpty(UUID ownerId, ObjectArrayList<MinionReference> references) {
        if (references.isEmpty()) {
            MINIONS_BY_OWNER.remove(ownerId);
        }
    }

    private static boolean isStale(IMinion minion) {
        if (minion == null) {
            return true;
        }
        if (minion instanceof Entity) {
            Entity entity = (Entity) minion;
            return entity.isDead || entity.worldObj == null;
        }
        return false;
    }

    private static void purgeCollected() {
        MinionReference reference;
        while ((reference = (MinionReference) COLLECTED_MINIONS.poll()) != null) {
            ObjectArrayList<MinionReference> references = MINIONS_BY_OWNER.get(reference.ownerId);
            if (references != null) {
                references.remove(reference);
                removeOwnerIfEmpty(reference.ownerId, references);
            }
        }
    }

    private static final class MinionReference extends WeakReference<IMinion> {
        private final UUID ownerId;

        private MinionReference(UUID ownerId, IMinion minion) {
            super(minion, COLLECTED_MINIONS);
            this.ownerId = ownerId;
        }
    }
}
