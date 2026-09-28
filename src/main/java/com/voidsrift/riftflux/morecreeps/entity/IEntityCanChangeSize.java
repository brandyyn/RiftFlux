package com.voidsrift.riftflux.morecreeps.entity;

/** Creatures that react to the shrink and grow rays. */
public interface IEntityCanChangeSize {
    /** The amount a shrink or grow ray changes this entity's size when it hits. */
    float getRayAmount();

    /** The largest size this entity can reach. */
    float maxGrowth();

    /** Called when a grow ray hits this entity. */
    void onGrow(EntityGrow source);

    /** The smallest size this entity can reach. */
    float maxShrink();

    /** Called when a shrink ray hits this entity. */
    void onShrink(EntityShrink source);
}
