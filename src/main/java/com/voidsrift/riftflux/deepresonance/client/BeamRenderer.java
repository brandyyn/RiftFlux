package com.voidsrift.riftflux.deepresonance.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import org.lwjgl.opengl.GL11;

/** Camera-facing beam quads and halo billboards in TESR space (camera at the origin). */
final class BeamRenderer {
    private BeamRenderer() {
    }

    /** Additive, depth-write-free state shared by every beam draw; restored by {@link #end()}. */
    static void begin() {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glDepthMask(false);
    }

    static void end() {
        GL11.glPopAttrib();
    }

    /** Adds one beam quad from s to e, width w, facing the camera. The Tessellator must be drawing quads. */
    static void beam(Tessellator t, double sx, double sy, double sz, double ex, double ey, double ez, double w) {
        double dx = ex - sx, dy = ey - sy, dz = ez - sz;
        double vx = sx + dx * 0.5D, vy = sy + dy * 0.5D, vz = sz + dz * 0.5D;
        double nx = dy * vz - dz * vy, ny = dz * vx - dx * vz, nz = dx * vy - dy * vx;
        double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-6D) {
            return;
        }
        nx = nx / len * w;
        ny = ny / len * w;
        nz = nz / len * w;
        t.addVertexWithUV(sx - nx, sy - ny, sz - nz, 0.0D, 0.0D);
        t.addVertexWithUV(sx + nx, sy + ny, sz + nz, 0.0D, 1.0D);
        t.addVertexWithUV(ex + nx, ey + ny, ez + nz, 1.0D, 1.0D);
        t.addVertexWithUV(ex - nx, ey - ny, ez - nz, 1.0D, 0.0D);
    }

    /** Adds a camera-facing square of half-size r centred at (x, y, z). */
    static void halo(Tessellator t, double x, double y, double z, double r) {
        float yaw = (float) Math.toRadians(RenderManager.instance.playerViewY);
        float pitch = (float) Math.toRadians(RenderManager.instance.playerViewX);
        double rx = Math.cos(yaw), rz = Math.sin(yaw);
        double ux = -Math.sin(pitch) * Math.sin(yaw), uy = Math.cos(pitch), uz = Math.sin(pitch) * Math.cos(yaw);
        t.addVertexWithUV(x - (rx + ux) * r, y - uy * r, z - (rz + uz) * r, 0.0D, 1.0D);
        t.addVertexWithUV(x + (rx - ux) * r, y - uy * r, z + (rz - uz) * r, 1.0D, 1.0D);
        t.addVertexWithUV(x + (rx + ux) * r, y + uy * r, z + (rz + uz) * r, 1.0D, 0.0D);
        t.addVertexWithUV(x - (rx - ux) * r, y + uy * r, z - (rz - uz) * r, 0.0D, 0.0D);
    }
}
