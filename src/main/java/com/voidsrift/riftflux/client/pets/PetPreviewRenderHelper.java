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
}
