package com.voidsrift.riftflux.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import net.minecraft.entity.Entity;

/**
 * Typed access to MovingWorld's ship handler. MovingWorld is not a compile dependency (it will be removed from the
 * pack), so the one accessor is resolved once here. Only the MovingWorld late mixin loads this class, and that mixin
 * is registered only when the mod is present.
 */
public final class MovingWorldShips {
    private static final MethodHandle GET_SHIP = resolveGetShip();

    private MovingWorldShips() {
    }

    /** {@code MovingWorldHandlerCommon.getMovingWorld()}. */
    public static Entity ship(Object handler) {
        try {
            return (Entity) GET_SHIP.invokeExact(handler);
        } catch (RuntimeException | Error error) {
            throw error;
        } catch (Throwable error) {
            throw new IllegalStateException("MovingWorld getMovingWorld failed", error);
        }
    }

    private static MethodHandle resolveGetShip() {
        try {
            ClassLoader loader = MovingWorldShips.class.getClassLoader();
            Class<?> handler = Class.forName(
                    "darkevilmac.movingworld.common.entity.MovingWorldHandlerCommon", false, loader);
            Class<?> ship = Class.forName(
                    "darkevilmac.movingworld.common.entity.EntityMovingWorld", false, loader);
            return MethodHandles.publicLookup()
                    .findVirtual(handler, "getMovingWorld", MethodType.methodType(ship))
                    .asType(MethodType.methodType(Entity.class, Object.class));
        } catch (ReflectiveOperationException error) {
            // The mixin that calls this targets the same class, so a mismatch is a MovingWorld version change.
            throw new IllegalStateException("Unsupported MovingWorld version for IndexLargeEntities", error);
        }
    }
}
