package com.voidsrift.riftflux.client.voxel;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.util.RFTessellatorCompat;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

/**
 * 3D rails and ladders. Each uses the corners vanilla gives its flat quad (see RenderBlocks.renderBlockMinecartTrack
 * and renderBlockLadder) and hands them to {@link VoxelRenderer}. Returns false, leaving vanilla to draw, when the
 * texture has no shape: breaking overlays, and textures that are not plain image files.
 */
public final class VoxelBlocks {
    private static final double PIXEL = 1.0D / 16.0D;
    /** Vanilla draws ladders this far from the wall. */
    private static final double LADDER_OFFSET = 0.05D;
    /** Corner scratch per chunk-building thread. */
    private static final ThreadLocal<double[]> CORNERS = new ThreadLocal<double[]>() {
        @Override
        protected double[] initialValue() {
            return new double[12];
        }
    };

    private VoxelBlocks() {
    }

    public static boolean renderRail(RenderBlocks renderer, BlockRailBase rail, int x, int y, int z) {
        int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
        IIcon icon = renderer.hasOverrideBlockTexture() ? null : renderer.getBlockIconFromSideAndMetadata(rail, 0, meta);
        VoxelShape shape = icon == null ? null : VoxelShapes.get(icon);
        if (shape == null) {
            return false;
        }
        if (rail.isPowered()) {
            meta &= 7;
        }
        // Corners in vanilla's order: v0 at uv (1,0), v1 (1,1), v2 (0,1), v3 (0,0).
        double x0 = x + 1;
        double x1 = x + 1;
        double x2 = x;
        double x3 = x;
        double z0 = z;
        double z1 = z + 1;
        double z2 = z + 1;
        double z3 = z;
        double y0 = y + PIXEL;
        double y1 = y + PIXEL;
        double y2 = y + PIXEL;
        double y3 = y + PIXEL;
        if (meta == 1 || meta == 2 || meta == 3 || meta == 7) {
            x0 = x3 = x + 1;
            x1 = x2 = x;
            z0 = z1 = z + 1;
            z2 = z3 = z;
        } else if (meta == 8) {
            x0 = x1 = x;
            x2 = x3 = x + 1;
            z0 = z3 = z + 1;
            z1 = z2 = z;
        } else if (meta == 9) {
            x0 = x3 = x;
            x1 = x2 = x + 1;
            z0 = z1 = z;
            z2 = z3 = z + 1;
        }
        if (meta == 2 || meta == 4) {
            y0 += 1.0D;
            y3 += 1.0D;
        } else if (meta == 3 || meta == 5) {
            y1 += 1.0D;
            y2 += 1.0D;
        }
        double[] corners = CORNERS.get();
        set(corners, 0, x3, y3, z3);
        set(corners, 1, x0, y0, z0);
        set(corners, 2, x1, y1, z1);
        set(corners, 3, x2, y2, z2);

        Tessellator tess = RFTessellatorCompat.current();
        tess.setBrightness(rail.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
        double depth = MinecartConfig.railThickness * PIXEL;
        // The top of the rail stays where vanilla draws it; the depth goes down towards the ground.
        VoxelRenderer.render(tess, icon, shape, corners, 0.0D, 1.0D, 0.0D, -depth, 0.0D);
        return true;
    }

    public static boolean renderLadder(RenderBlocks renderer, Block ladder, int x, int y, int z) {
        IIcon icon = renderer.hasOverrideBlockTexture() ? null : renderer.getBlockIconFromSide(ladder, 0);
        VoxelShape shape = icon == null ? null : VoxelShapes.get(icon);
        if (shape == null) {
            return false;
        }
        int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
        if (meta < 2 || meta > 5) {
            return false;
        }
        Tessellator tess = RFTessellatorCompat.current();
        tess.setBrightness(ladder.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
        renderWall(tess, icon, shape, meta, x, y, z, com.voidsrift.riftflux.ModConfig.ladderThickness, 0xFFFFFF);
        return true;
    }

    /**
     * 3D vine faces, tinted like vanilla. Side faces use the ladder wall placement for the same wall; the ceiling
     * quad under a normal cube stays flat, as vanilla draws it.
     */
    public static boolean renderVine(RenderBlocks renderer, Block vine, int x, int y, int z) {
        IIcon icon = renderer.hasOverrideBlockTexture() ? null : renderer.getBlockIconFromSide(vine, 0);
        VoxelShape shape = icon == null ? null : VoxelShapes.get(icon);
        if (shape == null) {
            return false;
        }
        int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
        int tint = vine.colorMultiplier(renderer.blockAccess, x, y, z);
        Tessellator tess = RFTessellatorCompat.current();
        tess.setBrightness(vine.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
        float thickness = com.voidsrift.riftflux.ModConfig.vineThickness;
        // Vine face bits 1 south, 2 west, 4 north, 8 east match ladder metadata 2, 5, 3, 4.
        if ((meta & 1) != 0) renderWall(tess, icon, shape, 2, x, y, z, thickness, tint);
        if ((meta & 2) != 0) renderWall(tess, icon, shape, 5, x, y, z, thickness, tint);
        if ((meta & 4) != 0) renderWall(tess, icon, shape, 3, x, y, z, thickness, tint);
        if ((meta & 8) != 0) renderWall(tess, icon, shape, 4, x, y, z, thickness, tint);
        if (renderer.blockAccess.getBlock(x, y + 1, z).isBlockNormalCube()) {
            tess.setColorOpaque_F(((tint >> 16) & 255) / 255.0F, ((tint >> 8) & 255) / 255.0F, (tint & 255) / 255.0F);
            double py = y + 1 - LADDER_OFFSET;
            double minU = icon.getMinU();
            double minV = icon.getMinV();
            double maxU = icon.getMaxU();
            double maxV = icon.getMaxV();
            tess.addVertexWithUV(x + 1, py, z, minU, minV);
            tess.addVertexWithUV(x + 1, py, z + 1, minU, maxV);
            tess.addVertexWithUV(x, py, z + 1, maxU, maxV);
            tess.addVertexWithUV(x, py, z, maxU, minV);
        }
        return true;
    }

    /** One wall-mounted face in ladder metadata orientation (2..5), as vanilla's flat ladder quad places it. */
    private static void renderWall(Tessellator tess, IIcon icon, VoxelShape shape, int meta, int x, int y, int z,
            float thickness, int tint) {
        double[] corners = CORNERS.get();
        double outX;
        double outZ;
        if (meta == 5) {
            double px = x + LADDER_OFFSET;
            set(corners, 0, px, y + 1, z + 1);
            set(corners, 1, px, y + 1, z);
            set(corners, 2, px, y, z);
            set(corners, 3, px, y, z + 1);
            outX = 1.0D;
            outZ = 0.0D;
        } else if (meta == 4) {
            double px = x + 1 - LADDER_OFFSET;
            set(corners, 0, px, y + 1, z);
            set(corners, 1, px, y + 1, z + 1);
            set(corners, 2, px, y, z + 1);
            set(corners, 3, px, y, z);
            outX = -1.0D;
            outZ = 0.0D;
        } else if (meta == 3) {
            double pz = z + LADDER_OFFSET;
            set(corners, 0, x, y + 1, pz);
            set(corners, 1, x + 1, y + 1, pz);
            set(corners, 2, x + 1, y, pz);
            set(corners, 3, x, y, pz);
            outX = 0.0D;
            outZ = 1.0D;
        } else {
            double pz = z + 1 - LADDER_OFFSET;
            set(corners, 0, x + 1, y + 1, pz);
            set(corners, 1, x, y + 1, pz);
            set(corners, 2, x, y, pz);
            set(corners, 3, x + 1, y, pz);
            outX = 0.0D;
            outZ = -1.0D;
        }
        double depth = thickness * PIXEL;
        // Keep the back just off the wall and let the rest stand out into the room.
        double back = -Math.min(depth, LADDER_OFFSET - 0.005D);
        VoxelRenderer.render(tess, icon, shape, corners, outX, 0.0D, outZ, back, back + depth, tint);
    }

    private static void set(double[] corners, int index, double x, double y, double z) {
        corners[index * 3] = x;
        corners[index * 3 + 1] = y;
        corners[index * 3 + 2] = z;
    }
}
