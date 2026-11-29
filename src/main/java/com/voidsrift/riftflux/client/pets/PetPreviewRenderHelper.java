package com.voidsrift.riftflux.client.pets;

import com.voidsrift.riftflux.entity.IPreviewBounds;
import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.MinecraftForgeClient;

/** Shared model fitting used by pet roster and corpse item/altar previews. */
public final class PetPreviewRenderHelper {
    private static final float PREVIEW_WIDTH = 34.0F;
    private static final float PREVIEW_HEIGHT = 38.0F;
    private static final int MIN_GUI_SCALE = 1;
    private static final int MAX_GUI_SCALE = 34;

    private static int previewDepth;

    private PetPreviewRenderHelper() {
    }

    /** True while a preview portrait is being drawn; renderers may centre long models then. */
    public static boolean isRenderingPreview() {
        return previewDepth > 0;
    }

    /**
     * GUI scale that fits the whole mob in the preview box at its current size. Previews are built from saved data
     * and never tick, so a ray or mob-size scale read from that data is applied to the hitbox here first.
     */
    public static int getGuiScale(EntityLivingBase entity) {
        if (entity instanceof ICreepsScalable) {
            ICreepsScalable scalable = (ICreepsScalable) entity;
            scalable.riftflux$setCreepsScale(scalable.riftflux$getCreepsScale());
        }
        float width = entity.width;
        float height = entity.height;
        if (entity instanceof IPreviewBounds) {
            width = Math.max(width, ((IPreviewBounds) entity).getPreviewLength());
            height = Math.max(height, ((IPreviewBounds) entity).getPreviewHeight());
        }
        width = Math.max(0.5F, width);
        height = Math.max(0.5F, height);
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
        private final int renderPass;

        private PreviewState(EntityLivingBase entity) {
            // The world renderer leaves Forge's entity render pass at -1, so renderers that draw their main model only
            // in pass 0 (CritterPet spiders, for one) would draw nothing but their overlay layers in the portrait.
            // A GUI portrait is a main-pass draw, exactly like GuiInventory's player preview in the world pass.
            this.renderPass = MinecraftForgeClient.getRenderPass();
            ForgeHooksClient.setRenderPass(0);
            this.entity = entity;
            this.hurtTime = entity.hurtTime;
            this.maxHurtTime = entity.maxHurtTime;
            this.deathTime = entity.deathTime;
            this.hurtResistantTime = entity.hurtResistantTime;

            entity.hurtTime = 0;
            entity.maxHurtTime = 0;
            entity.deathTime = 0;
            entity.hurtResistantTime = 0;
            ++previewDepth;
        }

        public void restore() {
            --previewDepth;
            this.entity.hurtTime = this.hurtTime;
            this.entity.maxHurtTime = this.maxHurtTime;
            this.entity.deathTime = this.deathTime;
            this.entity.hurtResistantTime = this.hurtResistantTime;
            ForgeHooksClient.setRenderPass(this.renderPass);
        }
    }
}
