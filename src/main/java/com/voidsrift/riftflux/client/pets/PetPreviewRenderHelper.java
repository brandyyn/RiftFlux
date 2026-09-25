package com.voidsrift.riftflux.client.pets;

import net.minecraft.entity.EntityLivingBase;

/** Shared model fitting used by pet roster and corpse item/altar previews. */
public final class PetPreviewRenderHelper {
    private static final float PREVIEW_WIDTH = 34.0F;
    private static final float PREVIEW_HEIGHT = 38.0F;
    private static final int MIN_GUI_SCALE = 8;
    private static final int MAX_GUI_SCALE = 34;

    private PetPreviewRenderHelper() {
    }

    public static int getGuiScale(EntityLivingBase entity) {
        float width = Math.max(0.5F, entity.width);
        float height = Math.max(0.5F, entity.height);
        int scale = (int)Math.floor(Math.min(PREVIEW_WIDTH / width, PREVIEW_HEIGHT / height));
        return Math.max(MIN_GUI_SCALE, Math.min(MAX_GUI_SCALE, scale));
    }

    public static float getNormalizedWorldScale(EntityLivingBase entity) {
        return (float)getGuiScale(entity) / (float)MAX_GUI_SCALE;
    }

    /**
     * Removes transient world-render state while a roster preview is drawn.
     *
     * Clear transient hurt/death timers before rendering. Keep health intact
     * so RiftFlux's knockdown pose remains visible, and never mutate a live pet.
     */
    public static PreviewState beginRender(EntityLivingBase entity) {
        return entity == null ? null : new PreviewState(entity);
    }

    public static final class PreviewState {
        private final EntityLivingBase entity;
        private final int hurtTime;
        private final int maxHurtTime;
        private final int deathTime;
        private final int hurtResistantTime;

        private PreviewState(EntityLivingBase entity) {
            this.entity = entity;
            this.hurtTime = entity.hurtTime;
            this.maxHurtTime = entity.maxHurtTime;
            this.deathTime = entity.deathTime;
            this.hurtResistantTime = entity.hurtResistantTime;

            entity.hurtTime = 0;
            entity.maxHurtTime = 0;
            entity.deathTime = 0;
            entity.hurtResistantTime = 0;

        }

        public void restore() {
            this.entity.hurtTime = this.hurtTime;
            this.entity.maxHurtTime = this.maxHurtTime;
            this.entity.deathTime = this.deathTime;
            this.entity.hurtResistantTime = this.hurtResistantTime;
        }
    }
}
