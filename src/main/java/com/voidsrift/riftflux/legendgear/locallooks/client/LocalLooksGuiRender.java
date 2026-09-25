package com.voidsrift.riftflux.legendgear.locallooks.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class LocalLooksGuiRender {
    private LocalLooksGuiRender() {
    }

    public static void drawTexture(ResourceLocation texture, int x, int y, int width, int height, float alpha) {
        drawTexture(texture, x, y, width, height, alpha, 0.0D);
    }

    public static void drawTexture(ResourceLocation texture, int x, int y, int width, int height,
            float alpha, double z) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getMinecraft().renderEngine.bindTexture(texture);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, alpha);
        tessellator.addVertexWithUV(x, y + height, z, 0.0D, 1.0D);
        tessellator.addVertexWithUV(x + width, y + height, z, 1.0D, 1.0D);
        tessellator.addVertexWithUV(x + width, y, z, 1.0D, 0.0D);
        tessellator.addVertexWithUV(x, y, z, 0.0D, 0.0D);
        tessellator.draw();
        GL11.glPopAttrib();
    }

    public static void drawTexturePixels(ResourceLocation texture, int x, int y, int width, int height,
            float alpha, int[] pixels, int textureSize, double z) {
        if (pixels == null || pixels.length == 0 || textureSize <= 0) {
            return;
        }
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getMinecraft().renderEngine.bindTexture(texture);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, alpha);
        for (int pixel : pixels) {
            int pixelX = pixel % textureSize;
            int pixelY = pixel / textureSize;
            double x0 = x + width * (double) pixelX / textureSize;
            double x1 = x + width * (double) (pixelX + 1) / textureSize;
            double y0 = y + height * (double) pixelY / textureSize;
            double y1 = y + height * (double) (pixelY + 1) / textureSize;
            double u0 = pixelX / (double) textureSize;
            double u1 = (pixelX + 1) / (double) textureSize;
            double v0 = pixelY / (double) textureSize;
            double v1 = (pixelY + 1) / (double) textureSize;
            tessellator.addVertexWithUV(x0, y1, z, u0, v1);
            tessellator.addVertexWithUV(x1, y1, z, u1, v1);
            tessellator.addVertexWithUV(x1, y0, z, u1, v0);
            tessellator.addVertexWithUV(x0, y0, z, u0, v0);
        }
        tessellator.draw();
        GL11.glPopAttrib();
    }

    public static void drawTiled(ResourceLocation texture, int width, int height) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getMinecraft().renderEngine.bindTexture(texture);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(0.25F, 0.25F, 0.25F, 1.0F);
        tessellator.addVertexWithUV(0.0D, height, 0.0D, 0.0D, height / 32.0D);
        tessellator.addVertexWithUV(width, height, 0.0D, width / 32.0D, height / 32.0D);
        tessellator.addVertexWithUV(width, 0.0D, 0.0D, width / 32.0D, 0.0D);
        tessellator.addVertexWithUV(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
        GL11.glPopAttrib();
    }
}
