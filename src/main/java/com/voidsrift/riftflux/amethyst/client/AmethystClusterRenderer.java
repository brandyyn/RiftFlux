package com.voidsrift.riftflux.amethyst.client;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import com.voidsrift.riftflux.util.RFTessellatorCompat;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/**
 * Amethyst buds and clusters: two crossed planes pointing along the facing in metadata % 6 (ported from Et Futurum
 * Requiem). Tinted by the block's colour multiplier. Items are drawn flat from the block icon.
 */
@ThreadSafeISBRH(perThread = false)
public final class AmethystClusterRenderer implements ISimpleBlockRenderingHandler {
    private static final double HALF_WIDTH = 0.45D;

    private final int renderId;

    public AmethystClusterRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        Tessellator tessellator = RFTessellatorCompat.current();
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        int color = block.colorMultiplier(world, x, y, z);
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;
        if (EntityRenderer.anaglyphEnable) {
            float ar = (r * 30.0F + g * 59.0F + b * 11.0F) / 100.0F;
            float ag = (r * 30.0F + g * 70.0F) / 100.0F;
            float ab = (r * 30.0F + b * 70.0F) / 100.0F;
            r = ar;
            g = ag;
            b = ab;
        }
        tessellator.setColorOpaque_F(r, g, b);

        int meta = world.getBlockMetadata(x, y, z);
        IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : renderer.getBlockIconFromSideAndMetadata(block, 0, meta);
        double u0 = icon.getMinU();
        double v0 = icon.getMinV();
        double u1 = icon.getMaxU();
        double v1 = icon.getMaxV();

        switch (meta % 6) {
            case 0:
                vertical(tessellator, x, z, y, y + 1, u0, v0, u1, v1);
                break;
            case 1:
                vertical(tessellator, x, z, y + 1, y, u0, v0, u1, v1);
                break;
            case 2:
                alongZ(tessellator, x, y, z, z + 1, u0, v0, u1, v1);
                break;
            case 3:
                alongZ(tessellator, x, y, z + 1, z, u0, v0, u1, v1);
                break;
            case 4:
                alongX(tessellator, y, z, x, x + 1, u0, v0, u1, v1);
                break;
            default:
                alongX(tessellator, y, z, x + 1, x, u0, v0, u1, v1);
                break;
        }
        return true;
    }

    /** Planes along Y; tip is the top edge of the texture. */
    private static void vertical(Tessellator t, int x, int z, double tip, double base, double u0, double v0, double u1, double v1) {
        double a0 = x + 0.5D - HALF_WIDTH;
        double a1 = x + 0.5D + HALF_WIDTH;
        double b0 = z + 0.5D - HALF_WIDTH;
        double b1 = z + 0.5D + HALF_WIDTH;
        t.addVertexWithUV(a0, tip, b0, u0, v0);
        t.addVertexWithUV(a0, base, b0, u0, v1);
        t.addVertexWithUV(a1, base, b1, u1, v1);
        t.addVertexWithUV(a1, tip, b1, u1, v0);
        t.addVertexWithUV(a1, tip, b1, u0, v0);
        t.addVertexWithUV(a1, base, b1, u0, v1);
        t.addVertexWithUV(a0, base, b0, u1, v1);
        t.addVertexWithUV(a0, tip, b0, u1, v0);
        t.addVertexWithUV(a0, tip, b1, u0, v0);
        t.addVertexWithUV(a0, base, b1, u0, v1);
        t.addVertexWithUV(a1, base, b0, u1, v1);
        t.addVertexWithUV(a1, tip, b0, u1, v0);
        t.addVertexWithUV(a1, tip, b0, u0, v0);
        t.addVertexWithUV(a1, base, b0, u0, v1);
        t.addVertexWithUV(a0, base, b1, u1, v1);
        t.addVertexWithUV(a0, tip, b1, u1, v0);
    }

    /** Planes along X. */
    private static void alongX(Tessellator t, int y, int z, double tip, double base, double u0, double v0, double u1, double v1) {
        double a0 = z + 0.5D - HALF_WIDTH;
        double a1 = z + 0.5D + HALF_WIDTH;
        double b0 = y + 0.5D - HALF_WIDTH;
        double b1 = y + 0.5D + HALF_WIDTH;
        t.addVertexWithUV(tip, b0, a0, u0, v0);
        t.addVertexWithUV(base, b0, a0, u0, v1);
        t.addVertexWithUV(base, b1, a1, u1, v1);
        t.addVertexWithUV(tip, b1, a1, u1, v0);
        t.addVertexWithUV(tip, b1, a1, u0, v0);
        t.addVertexWithUV(base, b1, a1, u0, v1);
        t.addVertexWithUV(base, b0, a0, u1, v1);
        t.addVertexWithUV(tip, b0, a0, u1, v0);
        t.addVertexWithUV(tip, b1, a0, u0, v0);
        t.addVertexWithUV(base, b1, a0, u0, v1);
        t.addVertexWithUV(base, b0, a1, u1, v1);
        t.addVertexWithUV(tip, b0, a1, u1, v0);
        t.addVertexWithUV(tip, b0, a1, u0, v0);
        t.addVertexWithUV(base, b0, a1, u0, v1);
        t.addVertexWithUV(base, b1, a0, u1, v1);
        t.addVertexWithUV(tip, b1, a0, u1, v0);
    }

    /** Planes along Z. */
    private static void alongZ(Tessellator t, int x, int y, double tip, double base, double u0, double v0, double u1, double v1) {
        double a0 = y + 0.5D - HALF_WIDTH;
        double a1 = y + 0.5D + HALF_WIDTH;
        double b0 = x + 0.5D - HALF_WIDTH;
        double b1 = x + 0.5D + HALF_WIDTH;
        t.addVertexWithUV(b0, a0, tip, u0, v0);
        t.addVertexWithUV(b0, a0, base, u0, v1);
        t.addVertexWithUV(b1, a1, base, u1, v1);
        t.addVertexWithUV(b1, a1, tip, u1, v0);
        t.addVertexWithUV(b1, a1, tip, u0, v0);
        t.addVertexWithUV(b1, a1, base, u0, v1);
        t.addVertexWithUV(b0, a0, base, u1, v1);
        t.addVertexWithUV(b0, a0, tip, u1, v0);
        t.addVertexWithUV(b1, a0, tip, u0, v0);
        t.addVertexWithUV(b1, a0, base, u0, v1);
        t.addVertexWithUV(b0, a1, base, u1, v1);
        t.addVertexWithUV(b0, a1, tip, u1, v0);
        t.addVertexWithUV(b0, a1, tip, u0, v0);
        t.addVertexWithUV(b0, a1, base, u0, v1);
        t.addVertexWithUV(b1, a0, base, u1, v1);
        t.addVertexWithUV(b1, a0, tip, u1, v0);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }
}
