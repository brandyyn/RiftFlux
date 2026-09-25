package com.voidsrift.riftflux.nei;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL12;

/** Shared 3D rendering for the downward-facing piston used by the presser NEI UI. */
public final class SmallPlatePresserNeiRenderHelper {
    /** Render the normal piston model, then rotate the complete model downward. */
    private static final int PISTON_RENDER_METADATA = 1;

    private SmallPlatePresserNeiRenderHelper() {
    }

    /** Renders the piston with the vanilla inventory transform and a down-facing head. */
    public static void drawDownwardPiston(int x, int y, float zLevel) {
        RenderBlocks renderer = RenderBlocks.getInstance();
        boolean previousInventoryTint = renderer.useInventoryTint;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        int previousDefaultTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            // The recipe handler deliberately disables textures while drawing its
            // lines.  Restore the item-render state before emitting piston faces.
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.5F);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_LIGHTING);
            RenderHelper.enableGUIStandardItemLighting();

            GL11.glTranslatef(x - 2.0F, y + 3.0F, -3.0F + zLevel);
            GL11.glScalef(10.0F, 10.0F, 10.0F);
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, -1.0F);
            GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);

            renderer.useInventoryTint = true;
            renderDownwardPistonBlock(renderer);
        } finally {
            renderer.useInventoryTint = previousInventoryTint;
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTextureBinding);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    /**
     * RenderBlocks' 1.7.10 render-type-16 branch replaces the supplied piston
     * metadata with 1. Draw the same six faces directly so metadata 0 survives.
     */
    private static void renderDownwardPistonBlock(RenderBlocks renderer) {
        Blocks.piston.setBlockBoundsForItemRender();
        renderer.setRenderBoundsFromBlock(Blocks.piston);
        // Metadata 1 gives us the coherent vanilla piston texture layout. Flip
        // the complete centered model so the piston head is on the underside.
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, -1.0F, 0.0F);
        renderer.renderFaceYNeg(Blocks.piston, 0.0D, 0.0D, 0.0D,
                renderer.getBlockIconFromSideAndMetadata(
                        Blocks.piston, 0, PISTON_RENDER_METADATA));
        tessellator.draw();

        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        renderer.renderFaceYPos(Blocks.piston, 0.0D, 0.0D, 0.0D,
                renderer.getBlockIconFromSideAndMetadata(
                        Blocks.piston, 1, PISTON_RENDER_METADATA));
        tessellator.draw();

        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 0.0F, -1.0F);
        renderer.renderFaceZNeg(Blocks.piston, 0.0D, 0.0D, 0.0D,
                renderer.getBlockIconFromSideAndMetadata(
                        Blocks.piston, 2, PISTON_RENDER_METADATA));
        tessellator.draw();

        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 0.0F, 1.0F);
        renderer.renderFaceZPos(Blocks.piston, 0.0D, 0.0D, 0.0D,
                renderer.getBlockIconFromSideAndMetadata(
                        Blocks.piston, 3, PISTON_RENDER_METADATA));
        tessellator.draw();

        tessellator.startDrawingQuads();
        tessellator.setNormal(-1.0F, 0.0F, 0.0F);
        renderer.renderFaceXNeg(Blocks.piston, 0.0D, 0.0D, 0.0D,
                renderer.getBlockIconFromSideAndMetadata(
                        Blocks.piston, 4, PISTON_RENDER_METADATA));
        tessellator.draw();

        tessellator.startDrawingQuads();
        tessellator.setNormal(1.0F, 0.0F, 0.0F);
        renderer.renderFaceXPos(Blocks.piston, 0.0D, 0.0D, 0.0D,
                renderer.getBlockIconFromSideAndMetadata(
                        Blocks.piston, 5, PISTON_RENDER_METADATA));
        tessellator.draw();

        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }
}
