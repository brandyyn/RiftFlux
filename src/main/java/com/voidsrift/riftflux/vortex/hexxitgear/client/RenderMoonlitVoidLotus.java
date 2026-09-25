package com.voidsrift.riftflux.vortex.hexxitgear.client;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RFBlockAccessWorldResolver;
import com.voidsrift.riftflux.util.RFPlantContext;
import com.voidsrift.riftflux.util.RFTessellatorCompat;
import com.voidsrift.riftflux.vortex.hexxitgear.block.BlockMoonlitVoidLotus;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Renders Moonlit Void Lotus with a Sparklestone-style full-bright petal overlay. */
@ThreadSafeISBRH(perThread = false)
public final class RenderMoonlitVoidLotus implements ISimpleBlockRenderingHandler {
    // Match RenderSparklestone's visual-only full-bright overlay. This does not
    // alter the block light value or illuminate nearby blocks.
    private static final int FULL_BRIGHT = 240;

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        // Flower items remain vanilla 2D icons.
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
        if (!(block instanceof BlockMoonlitVoidLotus)
                || modelId != MoonlitVoidLotusRenderIds.renderId) {
            return false;
        }

        BlockMoonlitVoidLotus lotus = (BlockMoonlitVoidLotus) block;
        Tessellator tessellator = RFTessellatorCompat.current();
        int baseBrightness = block.getMixedBrightnessForBlock(world, x, y, z);
        tessellator.setBrightness(baseBrightness);
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        drawCrossedSquares(tessellator, world, x, y, z,
                lotus.getIcon(0, world.getBlockMetadata(x, y, z)), 0.0D);

        World renderWorld = RFBlockAccessWorldResolver.resolve(world);
        if (renderWorld == null) {
            Minecraft minecraft = Minecraft.getMinecraft();
            renderWorld = minecraft == null ? null : minecraft.theWorld;
        }
        IIcon glow = lotus.getMoonlitGlowIcon();
        if (renderWorld != null && !renderWorld.isDaytime() && glow != null) {
            // Render the petal mask in the same pass as the flower. This avoids
            // losing the overlay when a renderer skips a secondary custom pass.
            // The emissive texture has alpha only on the flower head.
            tessellator.setBrightness(FULL_BRIGHT);
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            drawCrossedSquares(tessellator, world, x, y, z, glow, 0.001D);
        }
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return MoonlitVoidLotusRenderIds.renderId;
    }

    /**
     * Vanilla RenderBlocks.drawCrossedSquares uses Tessellator.instance directly.
     * Angelica may render this handler on a thread-local tessellator, so emit the
     * same crossed geometry through the active tessellator instead. This keeps
     * the brightness set above attached to the glow vertices.
     */
    private static void drawCrossedSquares(
            Tessellator tessellator,
            IBlockAccess world,
            int x,
            int y,
            int z,
            IIcon icon,
            double offset
    ) {
        if (icon == null) {
            return;
        }

        double minU = icon.getMinU();
        double minV = icon.getMinV();
        double maxU = icon.getMaxU();
        double maxV = icon.getMaxV();
        // Vanilla crossed flowers use +/-0.45 on both horizontal axes. The
        // direction-aware form below uses a normalized tangent, so compensate
        // its length when the global directional-plant option is off.
        double half = 0.45D * (ModConfig.directionalCrossedPlantRenderingByPlacement
                ? 1.0D
                : Math.sqrt(2.0D));
        double centerX = x + 0.5D;
        double centerZ = z + 0.5D;
        double y0 = y;
        double y1 = y + 1.0D;

        if (ModConfig.directionalCrossedPlantRenderingByPlacement) {
            int anchorY = getFacingAnchorY(world, x, y, z);
            int fallbackFacing = (int) (((long) (x * 73428767)
                    ^ (long) (anchorY * 912367)
                    ^ (long) (z * 1315423911)) & 3L);
            int facing = fallbackFacing;
            if (ModConfig.directionalCrossedPlantFacePlayerOnPlacement) {
                World resolvedWorld = RFBlockAccessWorldResolver.resolve(world);
                facing = RFPlantContext.getCrossedPlantFacing(
                        resolvedWorld, x, anchorY, z, fallbackFacing);
            }
            drawDirectionalCross(tessellator, centerX, centerZ, y0, y1, half,
                    minU, minV, maxU, maxV, facing, offset);
            return;
        }
        drawDirectionalCross(tessellator, centerX, centerZ, y0, y1, half,
                minU, minV, maxU, maxV, 0, offset);
    }

    private static void drawDirectionalCross(
            Tessellator tessellator,
            double centerX,
            double centerZ,
            double y0,
            double y1,
            double half,
            double minU,
            double minV,
            double maxU,
            double maxV,
            int facing,
            double offset
    ) {
        double diagonal = Math.sqrt(0.5D);
        switch (facing & 3) {
            case 0:
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        -diagonal, -diagonal, minU, minV, maxU, maxV, offset);
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        diagonal, -diagonal, minU, minV, maxU, maxV, offset);
                break;
            case 1:
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        diagonal, -diagonal, minU, minV, maxU, maxV, offset);
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        diagonal, diagonal, minU, minV, maxU, maxV, offset);
                break;
            case 2:
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        diagonal, diagonal, minU, minV, maxU, maxV, offset);
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        -diagonal, diagonal, minU, minV, maxU, maxV, offset);
                break;
            default:
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        -diagonal, diagonal, minU, minV, maxU, maxV, offset);
                drawTwoSidedPlane(tessellator, centerX, centerZ, y0, y1, half,
                        -diagonal, -diagonal, minU, minV, maxU, maxV, offset);
                break;
        }
    }

    private static void drawTwoSidedPlane(
            Tessellator tessellator,
            double centerX,
            double centerZ,
            double y0,
            double y1,
            double half,
            double frontX,
            double frontZ,
            double minU,
            double minV,
            double maxU,
            double maxV,
            double offset
    ) {
        double tangentX = frontZ;
        double tangentZ = -frontX;
        double x1 = centerX - tangentX * half;
        double z1 = centerZ - tangentZ * half;
        double x2 = centerX + tangentX * half;
        double z2 = centerZ + tangentZ * half;
        double offsetX = frontX * offset;
        double offsetZ = frontZ * offset;
        x1 += offsetX;
        z1 += offsetZ;
        x2 += offsetX;
        z2 += offsetZ;
        addQuad(tessellator,
                x1, y1, z1, minU, minV,
                x1, y0, z1, minU, maxV,
                x2, y0, z2, maxU, maxV,
                x2, y1, z2, maxU, minV);
        addQuad(tessellator,
                x2, y1, z2, maxU, minV,
                x2, y0, z2, maxU, maxV,
                x1, y0, z1, minU, maxV,
                x1, y1, z1, minU, minV);
    }

    private static int getFacingAnchorY(IBlockAccess world, int x, int y, int z) {
        if (world == null) {
            return y;
        }
        try {
            if (world.getBlock(x, y, z) instanceof BlockDoublePlant
                    && BlockDoublePlant.func_149887_c(world.getBlockMetadata(x, y, z))) {
                return y - 1;
            }
        } catch (Throwable ignored) {
            // A nonstandard IBlockAccess should not break block rendering.
        }
        return y;
    }

    private static void addQuad(
            Tessellator tessellator,
            double x1, double y1, double z1, double u1, double v1,
            double x2, double y2, double z2, double u2, double v2,
            double x3, double y3, double z3, double u3, double v3,
            double x4, double y4, double z4, double u4, double v4
    ) {
        tessellator.addVertexWithUV(x1, y1, z1, u1, v1);
        tessellator.addVertexWithUV(x2, y2, z2, u2, v2);
        tessellator.addVertexWithUV(x3, y3, z3, u3, v3);
        tessellator.addVertexWithUV(x4, y4, z4, u4, v4);
    }

}
