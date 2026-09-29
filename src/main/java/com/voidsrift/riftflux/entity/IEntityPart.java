package com.voidsrift.riftflux.entity;

import net.minecraft.entity.Entity;

/** A hitbox entity that belongs to a larger creature; effects aimed at the part should act on the owner. */
public interface IEntityPart {
    /** The creature this part belongs to, or null when it is not known (yet). */
    Entity getPartOwner();
}
