package com.voidsrift.riftflux.blessings.client;

import com.voidsrift.riftflux.blessings.TileEntityBlessingPillar;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class RenderBlessingPillar extends TileEntitySpecialRenderer {
    private static final ResourceLocation TEXTURE_BASE =
            new ResourceLocation("riftflux", "textures/blocks/blessing_pillar.png");
    private static final ResourceLocation TEXTURE_ACTIVE =
            new ResourceLocation("riftflux", "textures/blocks/blessing_pillar_active.png");
    private static final ResourceLocation TEXTURE_GLOW =
            new ResourceLocation("riftflux", "textures/blocks/blessing_pillar_glow.png");

    private final ModelBlessingPillar model = new ModelBlessingPillar();

    @Override
    public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
        if (!(tileEntity instanceof TileEntityBlessingPillar)) {
            return;
        }
        TileEntityBlessingPillar pillar = (TileEntityBlessingPillar) tileEntity;
        Tessellator tessellator = Tessellator.instance;
        float brightness = tileEntity.getWorldObj().getBlock(tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord)
                .getMixedBrightnessForBlock(tileEntity.getWorldObj(), tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord);
        int skyLight = tileEntity.getWorldObj().getLightBrightnessForSkyBlocks(tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord, 0);
        int lightLow = skyLight % 65536;
        int lightHigh = skyLight / 65536;
        tessellator.setColorOpaque_F(brightness, brightness, brightness);

        boolean active = false;
        if (tileEntity.getWorldObj() != null) {
            int meta = tileEntity.getWorldObj().getBlockMetadata(tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord);
            active = meta >= 2;
        } else {
            active = pillar.isActive();
        }

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightLow, lightHigh);
            GL11.glTranslatef((float) x, (float) y, (float) z);
            GL11.glRotatef(180.0f, 1.0f, 0.0f, 0.0f);
            GL11.glTranslatef(0.5f, -1.5f, -0.5f);
            int glintRgb = active ? GlintRuneColors.getRgb(pillar.getGlint()) : -1;
            if (glintRgb < 0) {
                bindTexture(active ? TEXTURE_ACTIVE : TEXTURE_BASE);
                model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
            } else {
                // Rune-coloured highlights: unlit base, then the greyscale highlight mask tinted at full brightness.
                bindTexture(TEXTURE_BASE);
                model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                bindTexture(TEXTURE_GLOW);
                // Unlit so every face is equally bright; the offset keeps the coplanar overlay from z-fighting.
                GL11.glDisable(GL11.GL_LIGHTING);
                GL11.glPushAttrib(GL11.GL_POLYGON_BIT);
                GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
                GL11.glPolygonOffset(-1.0f, -1.0f);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0f, 240.0f);
                GL11.glColor4f((glintRgb >> 16 & 255) / 255.0f, (glintRgb >> 8 & 255) / 255.0f,
                        (glintRgb & 255) / 255.0f, 1.0f);
                model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                // Restores the caller's offset factors; only coloured artifacts pay for this push.
                GL11.glPopAttrib();
            }
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }
}
