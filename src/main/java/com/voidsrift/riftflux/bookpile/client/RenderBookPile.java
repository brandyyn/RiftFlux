package com.voidsrift.riftflux.bookpile.client;

import com.voidsrift.riftflux.bookpile.TileEntityBookPile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class RenderBookPile extends TileEntitySpecialRenderer {
    private static final ResourceLocation[] PLAIN_BOOK_TEXTURES = {
            texture("brown"),
            texture("orange"),
            texture("yellow"),
            texture("red"),
            texture("green"),
            texture("lime"),
            texture("cyan"),
            texture("blue"),
            texture("purple")
    };
    private static final ResourceLocation ENCHANTED_BOOK_TEXTURE = texture("enchanted");
    private static final ResourceLocation WRITABLE_BOOK_TEXTURE = texture("and_quill");
    private static final ResourceLocation WRITTEN_BOOK_TEXTURE = texture("written");
    private static final int[] COLOR_STEPS = {1, 2, 4, 5, 7, 8};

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
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        int brightness = pile.getWorldObj().getLightBrightnessForSkyBlocks(
                pile.xCoord,
                pile.yCoord,
                pile.zCoord,
                0
        );
        for (int i = 0; i < count; i++) {
            ItemStack book = pile.getBook(i);
            Minecraft.getMinecraft().getTextureManager().bindTexture(getTexture(pile, book, i));
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, i * 0.25F, 0.0F);
            GL11.glRotatef(getRotation(pile, i), 0.0F, 1.0F, 0.0F);
            renderBook(0.625F, 0.25F, 0.5F, brightness);
            GL11.glPopMatrix();
        }
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    private static ResourceLocation getTexture(TileEntityBookPile pile, ItemStack stack, int index) {
        if (stack != null) {
            if (stack.getItem() == Items.enchanted_book) {
                return ENCHANTED_BOOK_TEXTURE;
            }
            if (stack.getItem() == Items.writable_book) {
                return WRITABLE_BOOK_TEXTURE;
            }
            if (stack.getItem() == Items.written_book) {
                return WRITTEN_BOOK_TEXTURE;
            }
        }
        int hash = visualHash(pile, 0);
        int start = (hash & Integer.MAX_VALUE) % PLAIN_BOOK_TEXTURES.length;
        int step = COLOR_STEPS[(hash >>> 12 & Integer.MAX_VALUE) % COLOR_STEPS.length];
        int color = (start + index * step) % PLAIN_BOOK_TEXTURES.length;
        return PLAIN_BOOK_TEXTURES[color];
    }

    private static float getRotation(TileEntityBookPile pile, int index) {
        return ((visualHash(pile, index) >>> 8) & 31) * 11.25F;
    }

    private static int visualHash(TileEntityBookPile pile, int index) {
        int hash = pile.xCoord * 73428767 ^ pile.yCoord * 912931 ^ pile.zCoord * 43828933;
        hash ^= index * 0x9E3779B9;
        hash ^= hash >>> 16;
        hash *= 0x7FEB352D;
        return hash ^ hash >>> 15;
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("riftflux", "textures/blocks/books/book_" + name + ".png");
    }

    private static void renderBook(float width, float height, float depth, int brightness) {
        double x0 = -width / 2.0D;
        double x1 = width / 2.0D;
        double y0 = 0.0D;
        double y1 = height;
        double z0 = -depth / 2.0D;
        double z1 = depth / 2.0D;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(brightness);
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);

        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        quad(tessellator, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 6, 6, 10, 16);
        tessellator.setNormal(0.0F, -1.0F, 0.0F);
        quad(tessellator, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, 6, 4, 16);
        tessellator.setNormal(0.0F, 0.0F, -1.0F);
        quad(tessellator, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 4, 6, 6, 16);
        tessellator.setNormal(0.0F, 0.0F, 1.0F);
        quad(tessellator, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 10.5, 6, 12.5, 16);
        tessellator.setNormal(-1.0F, 0.0F, 0.0F);
        quad(tessellator, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, 0, 2, 4, 6);
        tessellator.setNormal(1.0F, 0.0F, 0.0F);
        quad(tessellator, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 6, 2, 10, 6);
        tessellator.draw();
    }

    private static void quad(
            Tessellator tessellator,
            double x0,
            double y0,
            double z0,
            double x1,
            double y1,
            double z1,
            double x2,
            double y2,
            double z2,
            double x3,
            double y3,
            double z3,
            double u0,
            double v0,
            double u1,
            double v1
    ) {
        double minU = u0 / 32.0D;
        double minV = v0 / 16.0D;
        double maxU = u1 / 32.0D;
        double maxV = v1 / 16.0D;
        tessellator.addVertexWithUV(x0, y0, z0, minU, maxV);
        tessellator.addVertexWithUV(x1, y1, z1, maxU, maxV);
        tessellator.addVertexWithUV(x2, y2, z2, maxU, minV);
        tessellator.addVertexWithUV(x3, y3, z3, minU, minV);
    }
}
