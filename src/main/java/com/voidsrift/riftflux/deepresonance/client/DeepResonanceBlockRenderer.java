package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.block.BlockDRSimple;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import com.voidsrift.riftflux.deepresonance.tile.TileTank;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fluids.Fluid;
import org.lwjgl.opengl.GL11;

/**
 * Chunk-mesh renderer for crystals, collectors, lenses and tanks. Replaces the original per-frame TESR model draws:
 * the geometry is rebuilt only when the chunk re-meshes (colour, empty state or tank level change).
 */
public final class DeepResonanceBlockRenderer implements ISimpleBlockRenderingHandler {
    private static final int[] LENS_ROTATION = {0, 2, 1, 3};

    private final int renderId;
    public DeepResonanceBlockRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
        Tessellator t = Tessellator.instance;
        if (block == DeepResonanceContent.tank || block instanceof BlockDRSimple) {
            renderer.setRenderBoundsFromBlock(block);
            drawInventoryCube(block, renderer);
            return;
        }
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        t.startDrawingQuads();
        if (block == DeepResonanceContent.crystal) {
            int rgb = DRColor.tint(meta);
            DeepResonanceClient.crystal().render(t, DeepResonanceContent.crystal.icon(meta, false), 0.0D, -0.5D, 0.0D, 1.0F, 0,
                    (rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F);
        } else if (block == DeepResonanceContent.collector) {
            DeepResonanceClient.collector().render(t, block.getIcon(0, 0), 0.0D, -0.5D, 0.0D, 1.0F, 0, 1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            DeepResonanceClient.lens().render(t, block.getIcon(0, 0), 0.0D, -0.5D, 0.45D, 1.0F, 0, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        t.draw();
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static void drawInventoryCube(Block block, RenderBlocks renderer) {
        Tessellator t = Tessellator.instance;
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        t.startDrawingQuads();
        t.setNormal(0.0F, -1.0F, 0.0F);
        renderer.renderFaceYNeg(block, 0, 0, 0, block.getIcon(0, 0));
        t.setNormal(0.0F, 1.0F, 0.0F);
        renderer.renderFaceYPos(block, 0, 0, 0, block.getIcon(1, 0));
        t.setNormal(0.0F, 0.0F, -1.0F);
        renderer.renderFaceZNeg(block, 0, 0, 0, block.getIcon(2, 0));
        t.setNormal(0.0F, 0.0F, 1.0F);
        renderer.renderFaceZPos(block, 0, 0, 0, block.getIcon(3, 0));
        t.setNormal(-1.0F, 0.0F, 0.0F);
        renderer.renderFaceXNeg(block, 0, 0, 0, block.getIcon(4, 0));
        t.setNormal(1.0F, 0.0F, 0.0F);
        renderer.renderFaceXPos(block, 0, 0, 0, block.getIcon(5, 0));
        t.draw();
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        Tessellator t = Tessellator.instance;
        if (block instanceof BlockDRSimple) {
            return renderGlowing(world, x, y, z, (BlockDRSimple) block, renderer);
        }
        t.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        if (block == DeepResonanceContent.crystal) {
            TileEntity te = world.getTileEntity(x, y, z);
            int meta = te instanceof TileCrystal ? ((TileCrystal) te).getColor() : DRColor.NATURAL;
            boolean empty = te instanceof TileCrystal && ((TileCrystal) te).isEmpty();
            int facing = te instanceof TileCrystal ? ((TileCrystal) te).getFacing() : 1;
            int rgb = DRColor.tint(meta);
            IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : DeepResonanceContent.crystal.icon(meta, empty);
            DeepResonanceClient.crystal().render(t, icon, x + 0.5D, y, z + 0.5D, 1.0F, 0, facing,
                    (rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F);
            return true;
        }
        if (block == DeepResonanceContent.collector) {
            IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, 0);
            DeepResonanceClient.collector().render(t, icon, x + 0.5D, y, z + 0.5D, 1.0F, 0, 1.0F, 1.0F, 1.0F, 1.0F);
            return true;
        }
        if (block == DeepResonanceContent.lens) {
            IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, 0);
            DeepResonanceClient.lens().render(t, icon, x + 0.5D, y, z + 0.5D, 1.0F, LENS_ROTATION[world.getBlockMetadata(x, y, z) & 3],
                    1.0F, 1.0F, 1.0F, 1.0F);
            return true;
        }
        return renderTank(world, x, y, z, block, renderer);
    }

    /**
     * Normal lit block, then the glow mask on every visible face at full brightness (like vanilla's grass side overlay),
     * so the ore specks stay bright in the dark without lighting the area.
     */
    private static boolean renderGlowing(IBlockAccess world, int x, int y, int z, BlockDRSimple block, RenderBlocks renderer) {
        boolean drawn = renderer.renderStandardBlock(block, x, y, z);
        if (renderer.hasOverrideBlockTexture() || block.glowIcon == null) {
            return drawn;
        }
        Tessellator t = Tessellator.instance;
        boolean ao = renderer.enableAO;
        renderer.enableAO = false;
        t.setBrightness(FULL_BRIGHT);
        t.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        IIcon glow = block.glowIcon;
        if (block.shouldSideBeRendered(world, x, y - 1, z, 0)) {
            renderer.renderFaceYNeg(block, x, y, z, glow);
        }
        if (block.shouldSideBeRendered(world, x, y + 1, z, 1)) {
            renderer.renderFaceYPos(block, x, y, z, glow);
        }
        if (block.shouldSideBeRendered(world, x, y, z - 1, 2)) {
            renderer.renderFaceZNeg(block, x, y, z, glow);
        }
        if (block.shouldSideBeRendered(world, x, y, z + 1, 3)) {
            renderer.renderFaceZPos(block, x, y, z, glow);
        }
        if (block.shouldSideBeRendered(world, x - 1, y, z, 4)) {
            renderer.renderFaceXNeg(block, x, y, z, glow);
        }
        if (block.shouldSideBeRendered(world, x + 1, y, z, 5)) {
            renderer.renderFaceXPos(block, x, y, z, glow);
        }
        renderer.enableAO = ao;
        return true;
    }

    private static final int FULL_BRIGHT = 0xF000F0;

    private static boolean renderTank(IBlockAccess world, int x, int y, int z, Block block, RenderBlocks renderer) {
        boolean drawn = renderer.renderStandardBlock(block, x, y, z);
        int level = world.getBlockMetadata(x, y, z);
        TileEntity te = world.getTileEntity(x, y, z);
        Fluid fluid = level > 0 && te instanceof TileTank ? ((TileTank) te).getRenderFluid() : null;
        if (fluid == null || renderer.hasOverrideBlockTexture()) {
            return drawn;
        }
        IIcon icon = fluid.getStillIcon();
        if (icon == null) {
            return drawn;
        }
        Tessellator t = Tessellator.instance;
        int light = Math.max(block.getMixedBrightnessForBlock(world, x, y, z), fluid.getLuminosity() << 4 | fluid.getLuminosity() << 20);
        t.setBrightness(light);
        int color = fluid.getColor();
        t.setColorRGBA_I(color & 0xFFFFFF, 200);
        double e = 0.01D;
        double h = e + (1.0D - 2 * e) * level / 15.0D;
        double x0 = x + e, x1 = x + 1 - e, z0 = z + e, z1 = z + 1 - e, y0 = y + e, y1 = y + h;
        float u0 = icon.getMinU(), u1 = icon.getMaxU(), v0 = icon.getMinV(), v1 = icon.getMaxV();
        float vh = v0 + (v1 - v0) * (float) (h - e);
        // Top
        t.addVertexWithUV(x0, y1, z0, u0, v0);
        t.addVertexWithUV(x0, y1, z1, u0, v1);
        t.addVertexWithUV(x1, y1, z1, u1, v1);
        t.addVertexWithUV(x1, y1, z0, u1, v0);
        // North (-z)
        t.addVertexWithUV(x1, y1, z0, u0, v0);
        t.addVertexWithUV(x1, y0, z0, u0, vh);
        t.addVertexWithUV(x0, y0, z0, u1, vh);
        t.addVertexWithUV(x0, y1, z0, u1, v0);
        // South (+z)
        t.addVertexWithUV(x0, y1, z1, u0, v0);
        t.addVertexWithUV(x0, y0, z1, u0, vh);
        t.addVertexWithUV(x1, y0, z1, u1, vh);
        t.addVertexWithUV(x1, y1, z1, u1, v0);
        // West (-x)
        t.addVertexWithUV(x0, y1, z0, u0, v0);
        t.addVertexWithUV(x0, y0, z0, u0, vh);
        t.addVertexWithUV(x0, y0, z1, u1, vh);
        t.addVertexWithUV(x0, y1, z1, u1, v0);
        // East (+x)
        t.addVertexWithUV(x1, y1, z1, u0, v0);
        t.addVertexWithUV(x1, y0, z1, u0, vh);
        t.addVertexWithUV(x1, y0, z0, u1, vh);
        t.addVertexWithUV(x1, y1, z0, u1, v0);
        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }
}
