package com.voidsrift.riftflux.drawncarts.entity;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.lang.ref.WeakReference;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/**
 * Per-world index of carts that are being pulled, keyed by the puller's entity ID (the 1.18 mod kept the same map in a
 * world capability). Pulled carts move in {@link #tick()} at the end of the world tick, after their puller moved.
 *
 * <p>Server trackers and client trackers live in separate maps because the integrated server and the client thread use
 * them at the same time. Both are cleared on world unload.</p>
 */
public final class CartTracker {
    private static final Reference2ObjectOpenHashMap<World, CartTracker> SERVER = new Reference2ObjectOpenHashMap<World, CartTracker>();
    private static final Reference2ObjectOpenHashMap<World, CartTracker> CLIENT = new Reference2ObjectOpenHashMap<World, CartTracker>();
    /** Pending reattachments across all server worlds, so entity-join events return at once when there are none. */
    private static int pendingTotal;

    private final Int2ObjectOpenHashMap<EntityDrawn> pulling = new Int2ObjectOpenHashMap<EntityDrawn>();
    /**
     * Saved carts whose puller was not loaded yet, keyed by the puller's UUID. 1.7.10 has no UUID entity lookup, so the
     * puller is matched when it joins the world instead of scanning entity lists. Weak values: a cart that unloads
     * before its puller appears must not be kept alive by this map.
     */
    private final Object2ObjectOpenHashMap<UUID, WeakReference<EntityDrawn>> pending = new Object2ObjectOpenHashMap<UUID, WeakReference<EntityDrawn>>();

    private CartTracker() {
    }

    private static Reference2ObjectOpenHashMap<World, CartTracker> map(World world) {
        return world.isRemote ? CLIENT : SERVER;
    }

    public static CartTracker get(World world) {
        Reference2ObjectOpenHashMap<World, CartTracker> map = map(world);
        CartTracker tracker = map.get(world);
        if (tracker == null) {
            tracker = new CartTracker();
            map.put(world, tracker);
        }
        return tracker;
    }

    /** Nullable: no tracker exists until a cart was attached in that world. */
    public static CartTracker peek(World world) {
        return map(world).get(world);
    }

    public static void unload(World world) {
        CartTracker tracker = map(world).remove(world);
        if (tracker != null && !world.isRemote) {
            pendingTotal -= tracker.pending.size();
        }
    }

    public static void tick(World world) {
        CartTracker tracker = map(world).get(world);
        if (tracker != null && !tracker.pulling.isEmpty()) {
            tracker.tick();
        }
    }

    /** Server: hands a joining entity to the saved cart that was pulled by it. */
    public static void onEntityJoin(Entity entity) {
        if (pendingTotal == 0) {
            return;
        }
        CartTracker tracker = SERVER.get(entity.worldObj);
        if (tracker == null || tracker.pending.isEmpty()) {
            return;
        }
        WeakReference<EntityDrawn> ref = tracker.pending.remove(entity.getUniqueID());
        if (ref == null) {
            return;
        }
        pendingTotal--;
        EntityDrawn cart = ref.get();
        if (cart != null) {
            cart.offerPuller(entity);
        }
    }

    void addPending(UUID puller, EntityDrawn cart) {
        if (pending.put(puller, new WeakReference<EntityDrawn>(cart)) == null) {
            pendingTotal++;
        }
    }

    void addPulling(EntityDrawn drawn) {
        Entity puller = drawn.getPulling();
        if (puller != null) {
            pulling.put(puller.getEntityId(), drawn);
        }
    }

    /** Nullable: the cart pulled by {@code entity}. */
    public EntityDrawn getDrawn(Entity entity) {
        return pulling.get(entity.getEntityId());
    }

    public boolean isPulling(Entity entity) {
        return pulling.containsKey(entity.getEntityId());
    }

    private void tick() {
        ObjectIterator<EntityDrawn> it = pulling.values().iterator();
        while (it.hasNext()) {
            EntityDrawn cart = it.next();
            if (cart.shouldStopPulledTick()) {
                it.remove();
                continue;
            }
            if (cart.getPulling() instanceof EntityDrawn) {
                continue;
            }
            cart.pulledTick();
        }
    }
}
