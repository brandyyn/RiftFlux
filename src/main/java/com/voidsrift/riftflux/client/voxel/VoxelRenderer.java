package com.voidsrift.riftflux.client.voxel;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

/**
 * Draws a sprite as a solid slab: the flat quad vanilla would draw, given depth along its normal, with side walls
 * along the edges of its opaque pixels. Allocation-free and stateless, so it can run on chunk-building threads.
 *
 * <p>The quad is given as its four corners at texture coordinates (0,0), (1,0), (1,1) and (0,1), exactly as vanilla
 * places them, so 3D rails and ladders line up with the textures and orientations vanilla uses.</p>
 */
public final class VoxelRenderer {
    private VoxelRenderer() {
    }

    /**
     * @param corners twelve values: x, y, z of the corners at uv (0,0), (1,0), (1,1), (0,1)
     * @param outX    any vector on the front side of the quad (up for rails, away from the wall for ladders)
     * @param back    offset of the back face along the front normal (usually negative)
     * @param front   offset of the front face along the front normal
     */
    public static void render(Tessellator tess, IIcon icon, VoxelShape shape, double[] corners,
            double outX, double outY, double outZ, double back, double front) {
        render(tess, icon, shape, corners, outX, outY, outZ, back, front, 0xFFFFFF);
    }

    /** @param tint 0xRRGGBB multiplier applied over the directional shading, e.g. a biome colour */
    public static void render(Tessellator tess, IIcon icon, VoxelShape shape, double[] corners,
            double outX, double outY, double outZ, double back, double front, int tint) {
        double ox = corners[0];
        double oy = corners[1];
        double oz = corners[2];
        // The quads vanilla draws are parallelograms, so two tangents describe them.
        double ux = corners[3] - ox;
        double uy = corners[4] - oy;
        double uz = corners[5] - oz;
        double vx = corners[9] - ox;
        double vy = corners[10] - oy;
        double vz = corners[11] - oz;
        double nx = uy * vz - uz * vy;
        double ny = uz * vx - ux * vz;
        double nz = ux * vy - uy * vx;
        double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
        // The corner order winds counter-clockwise around u x v. Point the normal to the front side; when that
        // means flipping it, every face's winding flips too.
        boolean flipped = nx * outX + ny * outY + nz * outZ < 0.0D;
        if (flipped) {
            length = -length;
        }
        nx /= length;
        ny /= length;
        nz /= length;

        double minU = icon.getMinU();
        double minV = icon.getMinV();
        double spanU = icon.getMaxU() - minU;
        double spanV = icon.getMaxV() - minV;

        // Front and back faces cover the whole sprite; alpha cutout gives them the texture's outline.
        shade(tess, nx, ny, nz, tint);
        quad(tess, ox, oy, oz, ux, uy, uz, vx, vy, vz, nx * front, ny * front, nz * front,
                0, 0, 1, 0, 1, 1, 0, 1, minU, minV, spanU, spanV, flipped);
        shade(tess, -nx, -ny, -nz, tint);
        quad(tess, ox, oy, oz, ux, uy, uz, vx, vy, vz, nx * back, ny * back, nz * back,
                0, 0, 1, 0, 1, 1, 0, 1, minU, minV, spanU, spanV, !flipped);

        int[] edges = shape.edges;
        double w = shape.width;
        double h = shape.height;
        for (int i = 0; i < edges.length; i += 4) {
            int kind = edges[i];
            int line = edges[i + 1];
            int first = edges[i + 2];
            int last = edges[i + 3] + 1;
            double au;
            double av;
            double bu;
            double bv;
            // Texture coordinate of the edge's own pixel, sampled at its centre along the depth.
            double tu0;
            double tv0;
            double tu1;
            double tv1;
            boolean reverse;
            if (kind == VoxelShape.TOP || kind == VoxelShape.BOTTOM) {
                double v = (kind == VoxelShape.TOP ? line : line + 1) / h;
                au = first / w;
                bu = last / w;
                av = v;
                bv = v;
                tu0 = au;
                tu1 = bu;
                tv0 = tv1 = (line + 0.5D) / h;
                // Outward is -v for a top edge, +v for a bottom edge.
                shadeSigned(tess, vx, vy, vz, kind == VoxelShape.TOP ? -1.0D : 1.0D, tint);
                reverse = kind == VoxelShape.BOTTOM;
            } else {
                double u = (kind == VoxelShape.LEFT ? line : line + 1) / w;
                au = u;
                bu = u;
                av = first / h;
                bv = last / h;
                tu0 = tu1 = (line + 0.5D) / w;
                tv0 = av;
                tv1 = bv;
                shadeSigned(tess, ux, uy, uz, kind == VoxelShape.LEFT ? -1.0D : 1.0D, tint);
                reverse = kind == VoxelShape.LEFT;
            }
            wall(tess, ox, oy, oz, ux, uy, uz, vx, vy, vz, nx, ny, nz, back, front,
                    au, av, bu, bv, tu0, tv0, tu1, tv1, minU, minV, spanU, spanV, reverse != flipped);
        }
    }

    /** A face spanning the given uv corners, offset by (dx, dy, dz) from the base quad. */
    private static void quad(Tessellator tess, double ox, double oy, double oz, double ux, double uy, double uz,
            double vx, double vy, double vz, double dx, double dy, double dz,
            double u0, double v0, double u1, double v1, double u2, double v2, double u3, double v3,
            double minU, double minV, double spanU, double spanV, boolean reverse) {
        if (reverse) {
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u3, v3, minU, minV, spanU, spanV);
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u2, v2, minU, minV, spanU, spanV);
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u1, v1, minU, minV, spanU, spanV);
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u0, v0, minU, minV, spanU, spanV);
        } else {
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u0, v0, minU, minV, spanU, spanV);
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u1, v1, minU, minV, spanU, spanV);
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u2, v2, minU, minV, spanU, spanV);
            vertex(tess, ox + dx, oy + dy, oz + dz, ux, uy, uz, vx, vy, vz, u3, v3, minU, minV, spanU, spanV);
        }
    }

    private static void vertex(Tessellator tess, double ox, double oy, double oz, double ux, double uy, double uz,
            double vx, double vy, double vz, double u, double v,
            double minU, double minV, double spanU, double spanV) {
        tess.addVertexWithUV(ox + ux * u + vx * v, oy + uy * u + vy * v, oz + uz * u + vz * v,
                minU + spanU * u, minV + spanV * v);
    }

    /** A side wall from point a to point b (in uv), across the slab's depth. */
    private static void wall(Tessellator tess, double ox, double oy, double oz, double ux, double uy, double uz,
            double vx, double vy, double vz, double nx, double ny, double nz, double back, double front,
            double au, double av, double bu, double bv, double tu0, double tv0, double tu1, double tv1,
            double minU, double minV, double spanU, double spanV, boolean reverse) {
        double ax = ox + ux * au + vx * av;
        double ay = oy + uy * au + vy * av;
        double az = oz + uz * au + vz * av;
        double bx = ox + ux * bu + vx * bv;
        double by = oy + uy * bu + vy * bv;
        double bz = oz + uz * bu + vz * bv;
        double sU0 = minU + spanU * tu0;
        double sV0 = minV + spanV * tv0;
        double sU1 = minU + spanU * tu1;
        double sV1 = minV + spanV * tv1;
        double bkx = nx * back;
        double bky = ny * back;
        double bkz = nz * back;
        double frx = nx * front;
        double fry = ny * front;
        double frz = nz * front;
        if (reverse) {
            tess.addVertexWithUV(ax + frx, ay + fry, az + frz, sU0, sV0);
            tess.addVertexWithUV(bx + frx, by + fry, bz + frz, sU1, sV1);
            tess.addVertexWithUV(bx + bkx, by + bky, bz + bkz, sU1, sV1);
            tess.addVertexWithUV(ax + bkx, ay + bky, az + bkz, sU0, sV0);
        } else {
            tess.addVertexWithUV(ax + bkx, ay + bky, az + bkz, sU0, sV0);
            tess.addVertexWithUV(bx + bkx, by + bky, bz + bkz, sU1, sV1);
            tess.addVertexWithUV(bx + frx, by + fry, bz + frz, sU1, sV1);
            tess.addVertexWithUV(ax + frx, ay + fry, az + frz, sU0, sV0);
        }
    }

    private static void shadeSigned(Tessellator tess, double x, double y, double z, double sign, int tint) {
        double length = Math.sqrt(x * x + y * y + z * z);
        shade(tess, x * sign / length, y * sign / length, z * sign / length, tint);
    }

    /** Vanilla's directional face shading (top 1.0, bottom 0.5, north/south 0.8, east/west 0.6) for any normal. */
    private static void shade(Tessellator tess, double x, double y, double z, int tint) {
        float light = (float) (x * x * 0.6D + z * z * 0.8D + y * y * (y > 0.0D ? 1.0D : 0.5D));
        tess.setColorOpaque_F(light * ((tint >> 16) & 255) / 255.0F, light * ((tint >> 8) & 255) / 255.0F, light * (tint & 255) / 255.0F);
    }
}
