package com.voidsrift.riftflux.legendgear.locallooks.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

public final class LocalLooksGuiRender {
    private LocalLooksGuiRender() {
    }

    public static void drawTexture(ResourceLocation texture, int x, int y, int width, int height, float alpha) {
        Minecraft.getMinecraft().renderEngine.bindTexture(texture);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, alpha);
        tessellator.addVertexWithUV(x, y + height, 0.0D, 0.0D, 1.0D);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, 1.0D, 1.0D);
        tessellator.addVertexWithUV(x + width, y, 0.0D, 1.0D, 0.0D);
        tessellator.addVertexWithUV(x, y, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
    }

    public static void drawTiled(ResourceLocation texture, int width, int height) {
        Minecraft.getMinecraft().renderEngine.bindTexture(texture);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(0.25F, 0.25F, 0.25F, 1.0F);
        tessellator.addVertexWithUV(0.0D, height, 0.0D, 0.0D, height / 32.0D);
        tessellator.addVertexWithUV(width, height, 0.0D, width / 32.0D, height / 32.0D);
        tessellator.addVertexWithUV(width, 0.0D, 0.0D, width / 32.0D, 0.0D);
        tessellator.addVertexWithUV(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
    }
}
