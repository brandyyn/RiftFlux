package com.voidsrift.riftflux.compat.hats;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.common.Loader;
import hats.client.core.TickHandlerClient;
import hats.client.render.RenderHat;
import hats.common.core.CommonProxy;
import hats.common.entity.EntityHat;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Optional Hats integration for the pet-roster portrait. */
public final class HatsPreviewCompat {
    private HatsPreviewCompat() {
    }

    /**
     * Renders the Hats entity associated with the live pet over its roster
     * portrait. Hats are separate client entities, so GuiInventory's normal
     * living-entity render cannot draw them automatically.
     */
    public static void renderPreviewHat(
            EntityLivingBase source,
            EntityLivingBase preview,
            int guiX,
            int guiY,
            int guiScale,
            float guiYaw,
            float guiPitch,
            float partialTicks
    ) {
        if (!com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats") || preview == null) {
            return;
        }

        TickHandlerClient tickHandler = CommonProxy.tickHandlerClient;
        if (tickHandler == null) {
            return;
        }

        EntityHat hat = source == null
                ? null
                : tickHandler.mobHats == null
                ? null
                : tickHandler.mobHats.get(Integer.valueOf(source.getEntityId()));
        if (hat == null || hat.hatName == null || hat.hatName.isEmpty()) {
            hat = HatsPetGuiCompat.createHatFromSnapshot(preview);
        }
        if (hat == null) {
            return;
        }
        if (hat.info == null) {
            hat.validateHatInfo();
        }
        if (hat.info == null || hat.hatName == null || hat.hatName.isEmpty()) {
            return;
        }

        Render render = RenderManager.instance.getEntityRenderObject(hat);
        if (!(render instanceof RenderHat)) {
            return;
        }

        float previousRenderYawOffset = preview.renderYawOffset;
        float previousRotationYaw = preview.rotationYaw;
        float previousPrevRotationYaw = preview.prevRotationYaw;
        float previousRotationPitch = preview.rotationPitch;
        float previousPrevRenderYawOffset = preview.prevRenderYawOffset;
        float previousPrevRotationYawHead = preview.prevRotationYawHead;
        float previousRotationYawHead = preview.rotationYawHead;
        float previousPrevRotationPitch = preview.prevRotationPitch;
        EntityLivingBase previousParent = hat.parent;
        EntityLivingBase previousRenderingParent = hat.renderingParent;
        boolean previousRender = hat.render;
        Integer previewHatKey = null;
        EntityHat previousMappedHat = null;
        boolean previewHatMapped = false;
        float previousPlayerViewY = RenderManager.instance.playerViewY;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;

        applyGuiPose(preview, guiYaw, guiPitch);
        if (hat.parent == null) {
            hat.parent = preview;
        }
        hat.renderingParent = preview;
        hat.render = true;
        if (tickHandler.mobHats != null && hat.parent != null) {
            previewHatKey = Integer.valueOf(hat.parent.getEntityId());
            previousMappedHat = tickHandler.mobHats.get(previewHatKey);
            if (previousMappedHat != hat) {
                tickHandler.mobHats.put(previewHatKey, hat);
                previewHatMapped = true;
            }
        }
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL11.GL_COLOR_MATERIAL);
            GL11.glTranslatef((float) guiX, (float) guiY, 50.0F);
            GL11.glScalef((float) -guiScale, (float) guiScale, (float) guiScale);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
            RenderHelper.enableStandardItemLighting();
            GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(
                    -((float) Math.atan((double) (guiPitch / 40.0F))) * 20.0F,
                    1.0F,
                    0.0F,
                    0.0F
            );
            GL11.glTranslatef(0.0F, preview.yOffset, 0.0F);
            RenderManager.instance.playerViewY = 180.0F;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            ((RenderHat) render).renderHat(
                    hat,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0F,
                    partialTicks
            );
        } finally {
            RenderHelper.disableStandardItemLighting();
            RenderManager.instance.playerViewY = previousPlayerViewY;
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY
            );
            preview.renderYawOffset = previousRenderYawOffset;
            preview.rotationYaw = previousRotationYaw;
            preview.prevRotationYaw = previousPrevRotationYaw;
            preview.rotationPitch = previousRotationPitch;
            preview.prevRenderYawOffset = previousPrevRenderYawOffset;
            preview.prevRotationYawHead = previousPrevRotationYawHead;
            preview.rotationYawHead = previousRotationYawHead;
            preview.prevRotationPitch = previousPrevRotationPitch;
            hat.parent = previousParent;
            hat.renderingParent = previousRenderingParent;
            hat.render = previousRender;
            if (previewHatMapped && tickHandler.mobHats != null && previewHatKey != null
                    && tickHandler.mobHats.get(previewHatKey) == hat) {
                if (previousMappedHat == null) {
                    tickHandler.mobHats.remove(previewHatKey);
                } else {
                    tickHandler.mobHats.put(previewHatKey, previousMappedHat);
                }
            }
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private static void applyGuiPose(EntityLivingBase entity, float guiYaw, float guiPitch) {
        float bodyYaw = (float) Math.atan((double) (guiYaw / 40.0F)) * 20.0F;
        float rotationYaw = (float) Math.atan((double) (guiYaw / 40.0F)) * 40.0F;
        float rotationPitch = -((float) Math.atan((double) (guiPitch / 40.0F))) * 20.0F;
        entity.renderYawOffset = bodyYaw;
        entity.rotationYaw = rotationYaw;
        entity.prevRotationYaw = rotationYaw;
        entity.rotationPitch = rotationPitch;
        entity.prevRenderYawOffset = bodyYaw;
        entity.rotationYawHead = rotationYaw;
        entity.prevRotationYawHead = rotationYaw;
        entity.prevRotationPitch = rotationPitch;
    }
}
