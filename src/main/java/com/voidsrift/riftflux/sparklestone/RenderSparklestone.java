package com.voidsrift.riftflux.sparklestone;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.legendgear.client.StarryOverlayRenderer;
import com.voidsrift.riftflux.util.RFTessellatorCompat;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

import java.util.Random;

// World rendering uses the supplied RenderBlocks, a thread-local pass and published tint snapshots.
// Inventory GL calls remain on the render thread; no tessellator is retained by this renderer.
@ThreadSafeISBRH(perThread = false)
public class RenderSparklestone implements ISimpleBlockRenderingHandler {
    private static final double OVERLAY_OFFSET = 0.001D;
    private static final double OVERLAY_LAYER_OFFSET = 0.00025D;
    private static final int GLOW_PATTERN_COUNT = 8;

    private final int renderId;

    public RenderSparklestone(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        this.renderInventoryCube(block, renderer, block.getIcon(0, 0), false);
        IIcon overlay = StarryOverlayRenderer.getTintedSparkleOverlayIcon(
                ((BlockSparklestone) block).getInventoryOverlayIcon(),
                StarryOverlayRenderer.getActiveInventorySparkleTint()
        );
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_POLYGON_BIT);
        try {
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(-1.0F, -1.0F);
            StarryOverlayRenderer.setSparkleOverlayColor(
                    Tessellator.instance,
                    StarryOverlayRenderer.getActiveInventorySparkleTint()
            );
            this.renderInventoryCube(block, renderer, overlay, true);
        } finally {
            Tessellator.instance.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
        }
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }

    private void renderInventoryCube(Block block, RenderBlocks renderer, IIcon icon, boolean fullBright) {
        Tessellator tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        if (fullBright) tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, -1.0F, 0.0F);
        renderer.renderFaceYNeg(block, 0.0D, 0.0D, 0.0D, icon);
        tessellator.draw();

        tessellator.startDrawingQuads();
        if (fullBright) tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        renderer.renderFaceYPos(block, 0.0D, 0.0D, 0.0D, icon);
        tessellator.draw();

        tessellator.startDrawingQuads();
        if (fullBright) tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, 0.0F, -1.0F);
        renderer.renderFaceZNeg(block, 0.0D, 0.0D, 0.0D, icon);
        tessellator.draw();

        tessellator.startDrawingQuads();
        if (fullBright) tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, 0.0F, 1.0F);
        renderer.renderFaceZPos(block, 0.0D, 0.0D, 0.0D, icon);
        tessellator.draw();

        tessellator.startDrawingQuads();
        if (fullBright) tessellator.setBrightness(240);
        tessellator.setNormal(-1.0F, 0.0F, 0.0F);
        renderer.renderFaceXNeg(block, 0.0D, 0.0D, 0.0D, icon);
        tessellator.draw();

        tessellator.startDrawingQuads();
        if (fullBright) tessellator.setBrightness(240);
        tessellator.setNormal(1.0F, 0.0F, 0.0F);
        renderer.renderFaceXPos(block, 0.0D, 0.0D, 0.0D, icon);
        tessellator.draw();
    }

    @Override
    public boolean renderWorldBlock(
            IBlockAccess world,
            int x,
            int y,
            int z,
            Block block,
            int modelId,
            RenderBlocks renderer
    ) {
        BlockSparklestone sparklestone = (BlockSparklestone) block;
        if (sparklestone.getCurrentRenderPass() == 0) {
            return renderer.renderStandardBlock(block, x, y, z);
        }

        Tessellator tessellator = RFTessellatorCompat.current();
        int tint = StarryOverlayRenderer.getWorldSparkleTint(world, x, y, z);
        tessellator.setBrightness(240);
        StarryOverlayRenderer.setSparkleOverlayColor(tessellator, tint);

        int visualSeed = world.getBlockMetadata(x, y, z) & 15;
        Random random = new Random(
                ChunkCoordIntPair.chunkXZ2Int(x, z)
                        ^ (long) y
                        ^ (long) visualSeed * 0x9E3779B9L
        );
        int rotation = ModConfig.randomizeSparklestoneRotationOnPlacement
                ? visualSeed & 3
                : 0;
        int layerCount = ModConfig.sparklestoneMinGlowLayers;
        if (ModConfig.sparklestoneMaxGlowLayers > layerCount) {
            layerCount += random.nextInt(ModConfig.sparklestoneMaxGlowLayers - layerCount + 1);
        }
        int[] patterns = createShuffledPatterns(random);

        int oldEast = renderer.uvRotateEast;
        int oldWest = renderer.uvRotateWest;
        int oldSouth = renderer.uvRotateSouth;
        int oldNorth = renderer.uvRotateNorth;
        int oldTop = renderer.uvRotateTop;
        int oldBottom = renderer.uvRotateBottom;
        renderer.uvRotateEast = rotation;
        renderer.uvRotateWest = rotation;
        renderer.uvRotateSouth = rotation;
        renderer.uvRotateNorth = rotation;
        renderer.uvRotateTop = rotation;
        renderer.uvRotateBottom = rotation;

        for (int layer = 0; layer < layerCount; ++layer) {
            this.renderOverlayLayer(
                    world,
                    x,
                    y,
                    z,
                    block,
                    sparklestone,
                    renderer,
                    patterns[layer],
                    OVERLAY_OFFSET + layer * OVERLAY_LAYER_OFFSET,
                    tint
            );
        }

        renderer.uvRotateEast = oldEast;
        renderer.uvRotateWest = oldWest;
        renderer.uvRotateSouth = oldSouth;
        renderer.uvRotateNorth = oldNorth;
        renderer.uvRotateTop = oldTop;
        renderer.uvRotateBottom = oldBottom;
        return true;
    }

    private static int[] createShuffledPatterns(Random random) {
        int[] patterns = new int[GLOW_PATTERN_COUNT];
        for (int i = 0; i < patterns.length; ++i) {
            patterns[i] = i;
        }
        for (int i = patterns.length - 1; i > 0; --i) {
            int swapIndex = random.nextInt(i + 1);
            int swap = patterns[i];
            patterns[i] = patterns[swapIndex];
            patterns[swapIndex] = swap;
        }
        return patterns;
    }

    private void renderOverlayLayer(
            IBlockAccess world,
            int x,
            int y,
            int z,
            Block block,
            BlockSparklestone sparklestone,
            RenderBlocks renderer,
            int pattern,
            double offset,
            int tint
    ) {
        if (block.shouldSideBeRendered(world, x, y - 1, z, 0)) {
            renderer.renderFaceYNeg(
                    block, x, y - offset, z,
                    StarryOverlayRenderer.getTintedSparkleOverlayIcon(
                            sparklestone.getOverlayIcon(0, x, y, z, pattern), tint)
            );
        }
        if (block.shouldSideBeRendered(world, x, y + 1, z, 1)) {
            renderer.renderFaceYPos(
                    block, x, y + offset, z,
                    StarryOverlayRenderer.getTintedSparkleOverlayIcon(
                            sparklestone.getOverlayIcon(1, x, y, z, pattern), tint)
            );
        }
        if (block.shouldSideBeRendered(world, x, y, z - 1, 2)) {
            renderer.renderFaceZNeg(
                    block, x, y, z - offset,
                    StarryOverlayRenderer.getTintedSparkleOverlayIcon(
                            sparklestone.getOverlayIcon(2, x, y, z, pattern), tint)
            );
        }
        if (block.shouldSideBeRendered(world, x, y, z + 1, 3)) {
            renderer.renderFaceZPos(
                    block, x, y, z + offset,
                    StarryOverlayRenderer.getTintedSparkleOverlayIcon(
                            sparklestone.getOverlayIcon(3, x, y, z, pattern), tint)
            );
        }
        if (block.shouldSideBeRendered(world, x - 1, y, z, 4)) {
            renderer.renderFaceXNeg(
                    block, x - offset, y, z,
                    StarryOverlayRenderer.getTintedSparkleOverlayIcon(
                            sparklestone.getOverlayIcon(4, x, y, z, pattern), tint)
            );
        }
        if (block.shouldSideBeRendered(world, x + 1, y, z, 5)) {
            renderer.renderFaceXPos(
                    block, x + offset, y, z,
                    StarryOverlayRenderer.getTintedSparkleOverlayIcon(
                            sparklestone.getOverlayIcon(5, x, y, z, pattern), tint)
            );
        }
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return this.renderId;
    }
}
