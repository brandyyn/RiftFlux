package com.voidsrift.riftflux.optimization;

import java.util.List;

import com.voidsrift.riftflux.mixinhooks.ILargeEntityIndexed;
import com.voidsrift.riftflux.mixinhooks.ILargeEntityWorld;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Per-world index of entities too large for vanilla's {@code World.MAX_ENTITY_RADIUS} chunk margin
 * ({@code IndexLargeEntities}).
 *
 * <p>MovingWorld raises the global radius to its largest ship's size plus 2 and never lowers it, so every entity box
 * search in every world scans the extra chunks and sections for the rest of the session. With this option the radius
 * stays where it was. Ships are recorded here instead, and each box search adds the indexed entities that its narrower
 * chunk scan missed. The match test is the same as vanilla's chunk test, so the results contain the same entities.
 * Entities found only through the index are appended after the chunk-scan results.
 *
 * <p>The array is copy-on-write because async target selection and pathfinding call the world search methods off the
 * server thread. Changes happen only when a large entity joins, leaves or is first marked, which is rare.
 */
public final class LargeEntityIndex {
    public static final Entity[] EMPTY = new Entity[0];

    private LargeEntityIndex() {
    }

    /** Marks an entity large, and indexes it now if it is already in its world's entity list. */
    public static void markLarge(Entity entity) {
        ILargeEntityIndexed indexed = (ILargeEntityIndexed) entity;
        if (indexed.riftflux$isLargeEntity()) {
            return;
        }
        indexed.riftflux$setLargeEntity(true);
        if (indexed.riftflux$isInWorldEntityList() && entity.worldObj != null) {
            add(entity.worldObj, entity);
        }
    }

    public static void onEntityAdded(World world, Entity entity) {
        ILargeEntityIndexed indexed = (ILargeEntityIndexed) entity;
        indexed.riftflux$setInWorldEntityList(true);
        if (indexed.riftflux$isLargeEntity()) {
            add(world, entity);
        }
    }

    public static void onEntityRemoved(World world, Entity entity) {
        ILargeEntityIndexed indexed = (ILargeEntityIndexed) entity;
        indexed.riftflux$setInWorldEntityList(false);
        if (indexed.riftflux$isLargeEntity()) {
            remove(world, entity);
        }
    }

    private static void add(World world, Entity entity) {
        ILargeEntityWorld index = (ILargeEntityWorld) world;
        Entity[] current = index.riftflux$getLargeEntities();
        for (Entity existing : current) {
            if (existing == entity) {
                return;
            }
        }
        Entity[] next = new Entity[current.length + 1];
        System.arraycopy(current, 0, next, 0, current.length);
        next[current.length] = entity;
        index.riftflux$setLargeEntities(next);
    }

    private static void remove(World world, Entity entity) {
        ILargeEntityWorld index = (ILargeEntityWorld) world;
        Entity[] current = index.riftflux$getLargeEntities();
        for (int i = 0; i < current.length; i++) {
            if (current[i] == entity) {
                if (current.length == 1) {
                    index.riftflux$setLargeEntities(EMPTY);
                    return;
                }
                Entity[] next = new Entity[current.length - 1];
                System.arraycopy(current, 0, next, 0, i);
                System.arraycopy(current, i + 1, next, i, current.length - i - 1);
                index.riftflux$setLargeEntities(next);
                return;
            }
        }
    }

    /** Same test as {@code Chunk.getEntitiesWithinAABBForEntity}; skips entities the chunk scan already returned. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void appendExcluding(Entity[] large, Entity excluded, AxisAlignedBB box, IEntitySelector selector,
            List result) {
        for (Entity entity : large) {
            if (entity != excluded
                    && entity.boundingBox.intersectsWith(box)
                    && !result.contains(entity)
                    && (selector == null || selector.isEntityApplicable(entity))) {
                result.add(entity);
            }
        }
    }

    /** Same test as {@code Chunk.getEntitiesOfTypeWithinAAAB}; skips entities the chunk scan already returned. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void appendOfType(Entity[] large, Class type, AxisAlignedBB box, IEntitySelector selector,
            List result) {
        for (Entity entity : large) {
            if (type.isAssignableFrom(entity.getClass())
                    && entity.boundingBox.intersectsWith(box)
                    && !result.contains(entity)
                    && (selector == null || selector.isEntityApplicable(entity))) {
                result.add(entity);
            }
        }
    }
}
