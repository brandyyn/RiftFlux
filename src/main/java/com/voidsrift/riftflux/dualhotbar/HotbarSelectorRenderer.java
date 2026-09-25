package com.voidsrift.riftflux.dualhotbar;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public final class HotbarSelectorRenderer {
    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation RIFT_SELECTOR =
            new ResourceLocation("riftflux:textures/gui/riftselector.png");
    private static final int SELECTOR_HEIGHT = 24;

    private static int scheduledX;
    private static int scheduledY;
    private static boolean selectorScheduled;

    private HotbarSelectorRenderer() {}

    public static void clearScheduled() {
        selectorScheduled = false;
    }

    public static void schedule(int x, int y) {
        scheduledX = x;
        scheduledY = y;
        selectorScheduled = true;
    }

    public static void drawScheduled() {
        if (!selectorScheduled) {
            return;
        }

        selectorScheduled = false;
        draw(scheduledX, scheduledY);
    }

    public static void draw(int x, int y) {
        Minecraft minecraft = Minecraft.getMinecraft();
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);

        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        int previousDefaultTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        boolean attributesPushed = false;
        boolean projectionPushed = false;
        boolean modelViewPushed = false;
        try {
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            attributesPushed = true;

            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPushMatrix();
            projectionPushed = true;
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPushMatrix();
            modelViewPushed = true;

            // Match DualHotbar's coordinate system if another HUD renderer changed it.
            minecraft.entityRenderer.setupOverlayRendering();

            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (ModConfig.enableHotbarSelectorTexture) {
                minecraft.getTextureManager().bindTexture(RIFT_SELECTOR);
                // Forge and DualHotbar already pass selector coordinates one pixel above the bar.
                drawCustomSelector(x, y);
            } else {
                minecraft.getTextureManager().bindTexture(WIDGETS);
                minecraft.ingameGUI.drawTexturedModalRect(x, y, 0, 22, 24, 22);
                minecraft.ingameGUI.drawTexturedModalRect(x, y + 21, 0, 22, 24, 1);
            }
        } finally {
            if (modelViewPushed) {
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glPopMatrix();
            }
            if (projectionPushed) {
                GL11.glMatrixMode(GL11.GL_PROJECTION);
                GL11.glPopMatrix();
            }
            if (attributesPushed) {
                GL11.glPopAttrib();
            }

            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTextureBinding);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private static void drawCustomSelector(int x, int y) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        // Keep the custom selector at its native 24x24 size, centered on Forge's 24x22 slot.
        tessellator.addVertexWithUV(x, y + SELECTOR_HEIGHT, 0.0D, 0.0F, 1.0F);
        tessellator.addVertexWithUV(x + 24, y + SELECTOR_HEIGHT, 0.0D, 1.0F, 1.0F);
        tessellator.addVertexWithUV(x + 24, y, 0.0D, 1.0F, 0.0F);
        tessellator.addVertexWithUV(x, y, 0.0D, 0.0F, 0.0F);
        tessellator.draw();
    }
}
