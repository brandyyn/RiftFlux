package com.voidsrift.riftflux.entity;

/**
 * For mobs whose model reaches far beyond their hitbox (long serpents and fish), the size portrait previews (pet
 * roster, corpses) should fit, in blocks at the mob's current size.
 */
public interface IPreviewBounds {
    /** Full model length along the body, in blocks. */
    float getPreviewLength();

    float getPreviewHeight();

    /**
     * How far the middle of the model lies behind the entity origin, in model blocks before the entity's size scale,
     * so the preview can centre the whole body.
     */
    float getPreviewCenterOffset();
}
