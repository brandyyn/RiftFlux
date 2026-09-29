package com.voidsrift.riftflux.morecreeps.util;

/**
 * Added to every {@code EntityLivingBase} by {@code MixinEntityLivingBase_CreepsScale}: the size a shrink or grow ray
 * gave a creature that has no size logic of its own. 1 means unchanged.
 */
public interface ICreepsScalable {
    float riftflux$getCreepsScale();

    /** Sets the scale and resizes the hitbox from the creature's unscaled size (either side; no sync). */
    void riftflux$setCreepsScale(float scale);

    /** Called after the entity set its own (unscaled) size through {@code setSize}; re-applies the scale. */
    void riftflux$afterSetSize();

    /** True when this entity was read from saved data (chunk load, dimension change) rather than newly created. */
    boolean riftflux$wasLoadedFromSave();
}
