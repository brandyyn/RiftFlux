package com.voidsrift.riftflux.entity;

import java.lang.reflect.Method;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

/**
 * Shared rules for RiftFlux's optimized entity collision system ({@code OptimizedEntityCollisions}).
 *
 * <p>Movement collision: vanilla {@code World#getCollidingBoundingBoxes} gathers every entity near a moving entity and
 * keeps only those whose {@code getBoundingBox()} is solid, plus those the mover's own {@code getCollisionBox(Entity)}
 * accepts. Only classes that override one of those methods (boats, minecarts, modded vehicles) can ever contribute,
 * so movers that do not override {@code getCollisionBox} only need to see entities that override
 * {@code getBoundingBox}. Override detection runs once per class.
 *
 * <p>Pushing: the nearby-entity query only returns entities that can take part ({@link #PUSHABLE}), instead of
 * building a list of everything and filtering afterwards.
 */
public final class EntityCollisionOptimizer {
    /** Entities vanilla pushing would act on. */
    public static final IEntitySelector PUSHABLE = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return entity.canBePushed();
        }
    };

    /** Entities vanilla pushing acts on, plus living entities for RestoreEntityPushingPlayer. */
    public static final IEntitySelector PUSHABLE_OR_LIVING = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return entity.canBePushed() || (entity instanceof EntityLivingBase && !entity.isDead);
        }
    };

    /** Entities that may return a solid box from {@code getBoundingBox()}. */
    public static final IEntitySelector SOLID_BOX = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return HAS_SOLID_BOX.get(entity.getClass());
        }
    };

    // ClassValue<Boolean> only ever holds Boolean.TRUE/FALSE constants; there is no hash collection or allocation.
    private static final ClassValue<Boolean> HAS_SOLID_BOX = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            // MCP name in development, SRG name in production.
            return overrides(type, "getBoundingBox", "func_70046_E", 0);
        }
    };

    private static final ClassValue<Boolean> COLLIDES_WITH_OTHERS = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return overrides(type, "getCollisionBox", "func_70114_g", 1);
        }
    };

    private EntityCollisionOptimizer() {
    }

    /** True when this mover can collide with ordinary entities and needs vanilla's full nearby-entity list. */
    public static boolean needsFullCollisionList(Entity mover) {
        return COLLIDES_WITH_OTHERS.get(mover.getClass());
    }

    private static boolean overrides(Class<?> type, String devName, String srgName, int parameterCount) {
        for (Class<?> c = type; c != null && c != Entity.class; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getParameterTypes().length == parameterCount
                        && (method.getName().equals(devName) || method.getName().equals(srgName))) {
                    return true;
                }
            }
        }
        return false;
    }
}
