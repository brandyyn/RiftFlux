package com.voidsrift.riftflux.entity;

import net.minecraft.entity.Entity;

public final class EntityParts {
    private EntityParts() {
    }

    /** The creature {@code entity} belongs to when it is a body-part hitbox ({@link IEntityPart}); else itself. */
    public static Entity resolve(Entity entity) {
        if (entity instanceof IEntityPart) {
            Entity owner = ((IEntityPart) entity).getPartOwner();
            return owner != null ? owner : entity;
        }
        return entity;
    }
}
