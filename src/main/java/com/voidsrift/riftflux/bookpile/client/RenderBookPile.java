package com.voidsrift.riftflux.bookpile.client;

import com.gtnewhorizon.gtnhlib.client.renderer.vertex.DefaultVertexFormat;
import com.gtnewhorizons.angelica.api.tesr.TesrMaterial;
import com.gtnewhorizons.angelica.api.tesr.TesrMeshProvider;
import com.gtnewhorizons.angelica.api.tesr.TesrMeshSink;
import com.voidsrift.riftflux.bookpile.TileEntityBookPile;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.common.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** 1.7.10 port of Supplementaries' BookPileBlockTileRenderer and book model JSON. */
@Optional.Interface(iface = "com.gtnewhorizons.angelica.api.tesr.TesrMeshProvider", modid = "angelica")
public final class RenderBookPile extends TileEntitySpecialRenderer implements TesrMeshProvider {
    private static final double PAGE_U_LEFT = 11.0D;
    private static final double PAGE_U_MIDDLE = 11.5D;
    private static final double PAGE_U_RIGHT = 12.0D;

    private static final ResourceLocation[] TEXTURES = {
            texture("brown"), texture("orange"), texture("yellow"),
            texture("red"), texture("green"), texture("lime"),
            texture("cyan"), texture("blue"), texture("purple"),
            texture("enchanted"), texture("written"), texture("and_quill")
    };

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

        int brightness = pile.getWorldObj().getLightBrightnessForSkyBlocks(
                pile.xCoord,
                pile.yCoord,
                pile.zCoord,
                0
        );
        Minecraft minecraft = Minecraft.getMinecraft();
        net.minecraft.client.renderer.texture.TextureManager textureManager = minecraft.getTextureManager();
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(
                net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glTranslated(x, y, z);
            GL11.glTranslatef(0.0F, -0.375F, 0.0F);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

            boolean floating = pile.isFloating();
            float time = floating ? pile.getWorldObj().getTotalWorldTime() % 24000L + partialTicks : 0.0F;
            int boundType = -1;
            for (int i = 0; i < count; i++) {
                int type = pile.getVisualType(i);
                if (type != boundType) {
                    textureManager.bindTexture(TEXTURES[type]);
                    boundType = type;
                }
                GL11.glPushMatrix();
                float angle = pile.getVisualAngle(i);
                if (floating) {
                    angle += applyFloatTransform(i, time);
                }
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                // After laying the book flat, local X is the world vertical axis.
                GL11.glRotatef(angle, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(-0.5F, -0.3125F, -0.5F);
                renderSupplementariesBook(brightness, type != 11);
                GL11.glPopMatrix();
                if (!floating) {
                    GL11.glTranslatef(0.0F, 0.25F, 0.0F);
                }
            }
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(
                    net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    /**
     * Lifts, bobs, and tilts one floating book, returning its extra yaw sway in degrees.
     * Each book gets its own phase so the pile drifts apart instead of moving as one block.
     */
    private static float applyFloatTransform(int index, float time) {
        float phase = index * 1.9F;
        float bob = (float)Math.sin(time * 0.045F + phase) * 0.06F;
        float tilt = (float)Math.sin(time * 0.031F + phase * 1.3F) * 6.0F;
        GL11.glTranslatef(
                0.0F,
                TileEntityBookPile.getFloatingBookBottom(index) + bob,
                0.0F
        );
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        GL11.glRotatef(tilt, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(tilt * 0.6F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        return (float)Math.sin(time * 0.02F + phase * 0.7F) * 30.0F;
    }

    @Override
    public Object angelica$meshKey(TileEntity tile) {
        // Floating piles animate every frame, so they use the immediate TESR path instead of a cached mesh.
        if (!(tile instanceof TileEntityBookPile)) {
            return null;
        }
        TileEntityBookPile pile = (TileEntityBookPile)tile;
        return pile.getBookCount() > 0 && !pile.isFloating() ? tile : null;
    }

    @Override
    public boolean angelica$meshDirty(TileEntity tile) {
        TileEntityBookPile pile = (TileEntityBookPile)tile;
        return pile.isRenderMeshDirty(getBrightness(pile));
    }

    @Override
    @Optional.Method(modid = "angelica")
    public void angelica$build(TesrMeshSink sink, TileEntity tile) {
        TileEntityBookPile pile = (TileEntityBookPile)tile;
        int brightness = getBrightness(pile);
        TesrMaterial material = TesrMaterial.builder()
                .color(1.0F, 1.0F, 1.0F, 1.0F)
                .lightmap(brightness & 65535, brightness >>> 16)
                .cutout(0.1F)
                .build();
        int count = pile.getBookCount();
        Tessellator[] buckets = new Tessellator[TEXTURES.length];
        for (int i = 0; i < count; i++) {
            int type = pile.getVisualType(i);
            Tessellator tessellator = buckets[type];
            if (tessellator == null) {
                tessellator = sink.angelica$bucket(
                        DefaultVertexFormat.POSITION_TEXTURE_NORMAL,
                        TEXTURES[type],
                        material
                );
                buckets[type] = tessellator;
            }
            renderSupplementariesBook(tessellator, type != 11, new BookTransform(pile.getVisualAngle(i), i));
        }
        pile.markRenderMeshBuilt(brightness);
    }

    private static int getBrightness(TileEntityBookPile pile) {
        return pile.getWorldObj().getLightBrightnessForSkyBlocks(pile.xCoord, pile.yCoord, pile.zCoord, 0);
    }

    private static void renderSupplementariesBook(int brightness, boolean clasp) {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setBrightness(brightness);
        t.setColorOpaque_F(1.0F, 1.0F, 1.0F);

        renderSupplementariesBook(t, clasp, null);
        t.draw();
    }

    private static void renderSupplementariesBook(Tessellator t, boolean clasp, BookTransform transform) {

        north(t, 6, 0, 4, 10, 10, 4, 6, 6, 16, 0, transform);
        // The page is four model units wide, while its two clean white texels
        // occupy U=11..12. Repeat those texels one at a time so the page and
        // the adjacent one-unit binding strips share the same pixel grid.
        southPage(t, 6, 0, 11, 10, 10, 6, 16, transform);

        // The flat-book transform makes west the upper cover. The and_quill
        // artwork has its red detail on east, so exchange its cover UVs.
        east(t, 10, 0, 4, 10, 12, clasp ? 0 : 6, 6, clasp ? 4 : 10, 16, 0, transform);
        west(t, 6, 0, 4, 10, 12, clasp ? 6 : 0, 6, clasp ? 10 : 4, 16, 0, transform);
        up(t, 6, 10, 4, 10, 12, 6, 2, 10, 6, 90, transform);
        down(t, 6, 0, 4, 10, 12, 0, 2, 4, 6, 90, transform);

        east(t, 7, 0, 11, 10, 12, 10, 6, 10.5, 16, 0, transform);
        south(t, 6, 0, 12, 7, 10, 10.5, 6, 11, 16, 0, transform);
        north(t, 9, 0, 11, 10, 10, 0, 0, 0.5, 10, 0, transform);
        south(t, 9, 0, 12, 10, 10, 12, 6, 12.5, 16, 0, transform);
        west(t, 9, 0, 11, 10, 12, 12.5, 6, 13, 16, 0, transform);

        if (clasp) {
            south(t, 7, 4, 12, 9, 6, 14, 3, 15, 5, 0, transform);
            up(t, 7, 6, 11, 9, 12, 12.5, 2, 13.5, 3, 0, transform);
            down(t, 7, 4, 11, 9, 12, 13.5, 2, 14.5, 3, 0, transform);
        }
    }

    private static void north(Tessellator t, double x0, double y0, double z, double x1, double y1,
                              double u0, double v0, double u1, double v1, int rotation, BookTransform transform) {
        normal(t, 0, 0, -1, transform);
        face(t, x1, y0, z, x0, y0, z, x0, y1, z, x1, y1, z, u0, v0, u1, v1, rotation, transform);
    }

    private static void south(Tessellator t, double x0, double y0, double z, double x1, double y1,
                              double u0, double v0, double u1, double v1, int rotation, BookTransform transform) {
        normal(t, 0, 0, 1, transform);
        face(t, x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z, u0, v0, u1, v1, rotation, transform);
    }

    private static void southPage(Tessellator t, double x0, double y0, double z, double x1, double y1,
                                  double v0, double v1, BookTransform transform) {
        normal(t, 0, 0, 1, transform);
        pageQuad(t, x0, y0, z, x0 + 1.0D, y1, PAGE_U_LEFT, PAGE_U_MIDDLE, v0, v1, transform);
        pageQuad(t, x0 + 1.0D, y0, z, x0 + 2.0D, y1,
                PAGE_U_MIDDLE, PAGE_U_RIGHT, v0, v1, transform);
        pageQuad(t, x0 + 2.0D, y0, z, x0 + 3.0D, y1,
                PAGE_U_LEFT, PAGE_U_MIDDLE, v0, v1, transform);
        pageQuad(t, x0 + 3.0D, y0, z, x1, y1,
                PAGE_U_MIDDLE, PAGE_U_RIGHT, v0, v1, transform);
    }

    private static void pageQuad(Tessellator t, double x0, double y0, double z, double x1, double y1,
                                 double u0, double u1, double v0, double v1, BookTransform transform) {
        face(t, x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z,
                u0, v0, u1, v1, 0, transform);
    }

    private static void east(Tessellator t, double x, double y0, double z0, double y1, double z1,
                             double u0, double v0, double u1, double v1, int rotation, BookTransform transform) {
        normal(t, 1, 0, 0, transform);
        face(t, x, y0, z1, x, y0, z0, x, y1, z0, x, y1, z1, u0, v0, u1, v1, rotation, transform);
    }

    private static void west(Tessellator t, double x, double y0, double z0, double y1, double z1,
                             double u0, double v0, double u1, double v1, int rotation, BookTransform transform) {
        normal(t, -1, 0, 0, transform);
        face(t, x, y0, z0, x, y0, z1, x, y1, z1, x, y1, z0, u0, v0, u1, v1, rotation, transform);
    }

    private static void up(Tessellator t, double x0, double y, double z0, double x1, double z1,
                           double u0, double v0, double u1, double v1, int rotation, BookTransform transform) {
        normal(t, 0, 1, 0, transform);
        face(t, x0, y, z1, x1, y, z1, x1, y, z0, x0, y, z0, u0, v0, u1, v1, rotation, transform);
    }

    private static void down(Tessellator t, double x0, double y, double z0, double x1, double z1,
                             double u0, double v0, double u1, double v1, int rotation, BookTransform transform) {
        normal(t, 0, -1, 0, transform);
        face(t, x0, y, z0, x1, y, z0, x1, y, z1, x0, y, z1, u0, v0, u1, v1, rotation, transform);
    }

    private static void face(Tessellator t,
                             double x0, double y0, double z0, double x1, double y1, double z1,
                             double x2, double y2, double z2, double x3, double y3, double z3,
                             double u0, double v0, double u1, double v1, int rotation, BookTransform transform) {
        switch ((rotation / 90) & 3) {
            case 1:
                vertex(t, x0, y0, z0, u1, v1, transform);
                vertex(t, x1, y1, z1, u1, v0, transform);
                vertex(t, x2, y2, z2, u0, v0, transform);
                vertex(t, x3, y3, z3, u0, v1, transform);
                return;
            case 2:
                vertex(t, x0, y0, z0, u1, v0, transform);
                vertex(t, x1, y1, z1, u0, v0, transform);
                vertex(t, x2, y2, z2, u0, v1, transform);
                vertex(t, x3, y3, z3, u1, v1, transform);
                return;
            case 3:
                vertex(t, x0, y0, z0, u0, v0, transform);
                vertex(t, x1, y1, z1, u0, v1, transform);
                vertex(t, x2, y2, z2, u1, v1, transform);
                vertex(t, x3, y3, z3, u1, v0, transform);
                return;
            default:
                vertex(t, x0, y0, z0, u0, v1, transform);
                vertex(t, x1, y1, z1, u1, v1, transform);
                vertex(t, x2, y2, z2, u1, v0, transform);
                vertex(t, x3, y3, z3, u0, v0, transform);
        }
    }

    private static void vertex(Tessellator t, double x, double y, double z, double u, double v,
                               BookTransform transform) {
        // Minecraft JSON face UVs always use a normalized 0..16 grid. Blockbench's
        // texture_size field describes source pixels; vanilla's model loader does not divide U by it.
        double modelX = x / 16.0D;
        double modelY = y / 16.0D;
        double modelZ = z / 16.0D;
        if (transform != null) {
            double centeredY = modelY - 0.3125D;
            double centeredZ = modelZ - 0.5D;
            double rotatedY = centeredY * transform.cos - centeredZ * transform.sin;
            double rotatedZ = centeredY * transform.sin + centeredZ * transform.cos;
            modelY = 1.0D - modelX + transform.yOffset;
            modelX = rotatedY + 0.5D;
            modelZ = rotatedZ + 0.5D;
        }
        t.addVertexWithUV(modelX, modelY, modelZ, u / 16.0D, v / 16.0D);
    }

    private static void normal(Tessellator t, double x, double y, double z, BookTransform transform) {
        if (transform == null) {
            t.setNormal((float)x, (float)y, (float)z);
            return;
        }
        double rotatedY = y * transform.cos - z * transform.sin;
        double rotatedZ = y * transform.sin + z * transform.cos;
        t.setNormal((float)rotatedY, (float)-x, (float)rotatedZ);
    }

    private static final class BookTransform {
        final double cos;
        final double sin;
        final double yOffset;

        BookTransform(float angleDegrees, int index) {
            double radians = Math.toRadians(angleDegrees);
            this.cos = Math.cos(radians);
            this.sin = Math.sin(radians);
            this.yOffset = -0.375D + index * 0.25D;
        }
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("riftflux", "textures/blocks/books/book_" + name + ".png");
    }
}
