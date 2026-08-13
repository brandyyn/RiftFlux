package com.voidsrift.riftflux.bookpile.client;

import com.voidsrift.riftflux.bookpile.TileEntityBookPile;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public final class RenderBookPile extends TileEntitySpecialRenderer {
    private static final int[] PLAIN_COLORS = {
            0x6E3F24, 0xB85C27, 0xC89B32, 0x963A32, 0x476A3B,
            0x75A842, 0x3F8B8A, 0x3D5F9B, 0x76508C
    };
    private static final int[] COLOR_STEPS = {1, 2, 4, 5, 7, 8};
    private static final int PAGE_COLOR = 0xE8D7B1;

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityBookPile)) {
            return;
        }
        TileEntityBookPile pile = (TileEntityBookPile)tile;
        int count = pile.getBookCount();
        if (count == 0) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LIGHTING_BIT);
        try {
            GL11.glTranslated(x + 0.5D, y, z + 0.5D);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_CULL_FACE);
            int brightness = pile.getWorldObj().getLightBrightnessForSkyBlocks(
                    pile.xCoord,
                    pile.yCoord,
                    pile.zCoord,
                    0
            );
            for (int i = 0; i < count; i++) {
                GL11.glPushMatrix();
                GL11.glTranslatef(0.0F, i * 0.25F, 0.0F);
                GL11.glRotatef(getRotation(pile, i), 0.0F, 1.0F, 0.0F);
                renderClosedBook(getCoverColor(pile, pile.getBook(i), i), brightness);
                GL11.glPopMatrix();
            }
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    private static void renderClosedBook(int coverColor, int brightness) {
        int darkCover = shade(coverColor, 0.68F);
        int pageEdge = shade(PAGE_COLOR, 0.88F);

        // Bottom and top covers.
        drawBox(-0.32D, 0.00D, -0.25D, 0.32D, 0.035D, 0.25D, darkCover, coverColor, brightness);
        drawBox(-0.32D, 0.215D, -0.25D, 0.32D, 0.25D, 0.25D, darkCover, coverColor, brightness);

        // Recessed page block and rounded-looking spine strip.
        drawBox(-0.27D, 0.035D, -0.225D, 0.29D, 0.215D, 0.225D, pageEdge, PAGE_COLOR, brightness);
        drawBox(-0.32D, 0.035D, -0.25D, -0.265D, 0.215D, 0.25D, darkCover, coverColor, brightness);

        // Two narrow cover bands give readable book detail without foreign item decals.
        int band = shade(coverColor, 0.80F);
        drawBox(-0.18D, 0.251D, -0.251D, -0.145D, 0.257D, 0.251D, band, band, brightness);
        drawBox(0.145D, 0.251D, -0.251D, 0.18D, 0.257D, 0.251D, band, band, brightness);
    }

    private static int getCoverColor(TileEntityBookPile pile, ItemStack stack, int index) {
        if (stack != null) {
            if (stack.getItem() == Items.enchanted_book) {
                return 0x684083;
            }
            if (stack.getItem() == Items.writable_book) {
                return 0x765034;
            }
            if (stack.getItem() == Items.written_book) {
                return 0x9C3F3F;
            }
        }
        int hash = visualHash(pile, 0);
        int start = (hash & Integer.MAX_VALUE) % PLAIN_COLORS.length;
        int step = COLOR_STEPS[(hash >>> 12 & Integer.MAX_VALUE) % COLOR_STEPS.length];
        return PLAIN_COLORS[(start + index * step) % PLAIN_COLORS.length];
    }

    private static float getRotation(TileEntityBookPile pile, int index) {
        int value = (visualHash(pile, index) >>> 8) & 15;
        return (value - 7.5F) * 1.5F;
    }

    private static int visualHash(TileEntityBookPile pile, int index) {
        int hash = pile.xCoord * 73428767 ^ pile.yCoord * 912931 ^ pile.zCoord * 43828933;
        hash ^= index * 0x9E3779B9;
        hash ^= hash >>> 16;
        hash *= 0x7FEB352D;
        return hash ^ hash >>> 15;
    }

    private static int shade(int color, float factor) {
        int red = Math.min(255, Math.round((color >> 16 & 255) * factor));
        int green = Math.min(255, Math.round((color >> 8 & 255) * factor));
        int blue = Math.min(255, Math.round((color & 255) * factor));
        return red << 16 | green << 8 | blue;
    }

    private static void drawBox(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            int sideColor, int topColor, int brightness
    ) {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setBrightness(brightness);

        color(t, topColor);
        t.setNormal(0, 1, 0);
        face(t, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ);
        color(t, sideColor);
        t.setNormal(0, -1, 0);
        face(t, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
        t.setNormal(0, 0, -1);
        face(t, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ);
        t.setNormal(0, 0, 1);
        face(t, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ);
        t.setNormal(-1, 0, 0);
        face(t, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ);
        t.setNormal(1, 0, 0);
        face(t, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ);
        t.draw();
    }

    private static void color(Tessellator t, int color) {
        t.setColorOpaque_I(color);
    }

    private static void face(
            Tessellator t,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            double x2, double y2, double z2,
            double x3, double y3, double z3
    ) {
        t.addVertex(x0, y0, z0);
        t.addVertex(x1, y1, z1);
        t.addVertex(x2, y2, z2);
        t.addVertex(x3, y3, z3);
    }
}
