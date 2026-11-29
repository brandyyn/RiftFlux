package com.voidsrift.riftflux.deepresonance.client;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

/**
 * Minimal Wavefront OBJ loader for the quad-only Deep Resonance models. Parsed once into a flat array
 * (x, y, z, u, v, nx, ny, nz per vertex, four vertices per face) and emitted through the Tessellator, so the models go
 * into chunk meshes and item renders instead of per-frame immediate draws. V is flipped like Forge's loader.
 */
public final class ObjModel {
    private static final int STRIDE = 8;
    private final float[] data;

    private ObjModel(float[] data) {
        this.data = data;
    }

    public static ObjModel load(ResourceLocation location) {
        float[] v = new float[3 * 256];
        float[] vt = new float[2 * 256];
        float[] out = new float[STRIDE * 4 * 128];
        int vc = 0;
        int vtc = 0;
        int faces = 0;
        try (InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.trim().split("\\s+");
                if (p[0].equals("v")) {
                    v = ensure(v, vc * 3 + 3);
                    v[vc * 3] = Float.parseFloat(p[1]);
                    v[vc * 3 + 1] = Float.parseFloat(p[2]);
                    v[vc * 3 + 2] = Float.parseFloat(p[3]);
                    vc++;
                } else if (p[0].equals("vt")) {
                    vt = ensure(vt, vtc * 2 + 2);
                    vt[vtc * 2] = Float.parseFloat(p[1]);
                    vt[vtc * 2 + 1] = 1.0F - Float.parseFloat(p[2]);
                    vtc++;
                } else if (p[0].equals("f") && p.length >= 4) {
                    int corners = p.length - 1;
                    out = ensure(out, (faces + 1) * STRIDE * 4);
                    int base = faces * STRIDE * 4;
                    for (int c = 0; c < 4; c++) {
                        // Triangles repeat their last vertex so every face is a quad.
                        String[] idx = p[1 + Math.min(c, corners - 1)].split("/");
                        int vi = Integer.parseInt(idx[0]) - 1;
                        int ti = idx.length > 1 && !idx[1].isEmpty() ? Integer.parseInt(idx[1]) - 1 : 0;
                        int o = base + c * STRIDE;
                        out[o] = v[vi * 3];
                        out[o + 1] = v[vi * 3 + 1];
                        out[o + 2] = v[vi * 3 + 2];
                        out[o + 3] = vt[ti * 2];
                        out[o + 4] = vt[ti * 2 + 1];
                    }
                    storeNormal(out, base);
                    faces++;
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load model " + location, e);
        }
        return new ObjModel(Arrays.copyOf(out, faces * STRIDE * 4));
    }

    private static float[] ensure(float[] array, int size) {
        return size <= array.length ? array : Arrays.copyOf(array, Math.max(size, array.length * 2));
    }

    /**
     * Newell's method over all four corners: the crystal's tip faces repeat a vertex at the apex, which made a normal
     * from the first three corners zero and shaded those faces black.
     */
    private static void storeNormal(float[] d, int base) {
        float nx = 0.0F, ny = 0.0F, nz = 0.0F;
        for (int c = 0; c < 4; c++) {
            int a = base + c * STRIDE;
            int b = base + ((c + 1) & 3) * STRIDE;
            nx += (d[a + 1] - d[b + 1]) * (d[a + 2] + d[b + 2]);
            ny += (d[a + 2] - d[b + 2]) * (d[a] + d[b]);
            nz += (d[a] - d[b]) * (d[a + 1] + d[b + 1]);
        }
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-6F) {
            nx /= len;
            ny /= len;
            nz /= len;
        } else {
            nx = 0.0F;
            ny = 1.0F;
            nz = 0.0F;
        }
        for (int c = 0; c < 4; c++) {
            d[base + c * STRIDE + 5] = nx;
            d[base + c * STRIDE + 6] = ny;
            d[base + c * STRIDE + 7] = nz;
        }
    }

    /** Vanilla-style directional shade (top 1.0, bottom 0.5, z sides 0.8, x sides 0.6). */
    private static float shade(float nx, float ny, float nz) {
        return Math.min(1.0F, nx * nx * 0.6F + nz * nz * 0.8F + ny * ny * (ny > 0 ? 1.0F : 0.5F));
    }

    /** Upright model (growing up); see {@link #render(Tessellator, IIcon, double, double, double, float, int, int, float, float, float, float)}. */
    public void render(Tessellator t, IIcon icon, double ox, double oy, double oz, float scale, int rotation, float r, float g, float b, float alpha) {
        render(t, icon, ox, oy, oz, scale, rotation, 1, r, g, b, alpha);
    }

    /**
     * Emits the model. (ox, oy, oz) is where the model origin (bottom centre) sits when it stands upright, so for a full
     * block it is the bottom centre of the block. {@code rotation} is a quarter-turn count around the model's own up
     * axis; {@code facing} (ForgeDirection ordinal) is the direction the model grows towards, so 0 hangs it from the
     * ceiling and 2..5 attach it to a wall. Colour channels are 0..1 multipliers.
     */
    public void render(Tessellator t, IIcon icon, double ox, double oy, double oz, float scale, int rotation, int facing,
            float r, float g, float b, float alpha) {
        float du = icon.getMaxU() - icon.getMinU();
        float dv = icon.getMaxV() - icon.getMinV();
        float minU = icon.getMinU();
        float minV = icon.getMinV();
        double cy = oy + 0.5D;
        float[] p = new float[3];
        float[] n = new float[3];
        for (int i = 0; i < data.length; i += STRIDE) {
            orient(data[i] * scale, data[i + 1] * scale, data[i + 2] * scale, rotation, facing, true, p);
            orient(data[i + 5], data[i + 6], data[i + 7], rotation, facing, false, n);
            float s = shade(n[0], n[1], n[2]);
            t.setColorRGBA_F(r * s, g * s, b * s, alpha);
            t.addVertexWithUV(ox + p[0], cy + p[1], oz + p[2], minU + data[i + 3] * du, minV + data[i + 4] * dv);
        }
    }

    /** Model space (y up from 0) to block-centre space; directions skip the half-block offsets. */
    private static void orient(float x, float y, float z, int rotation, int facing, boolean point, float[] out) {
        float rx;
        float rz;
        switch (rotation & 3) {
            case 1: rx = z; rz = -x; break;
            case 2: rx = -x; rz = -z; break;
            case 3: rx = -z; rz = x; break;
            default: rx = x; rz = z; break;
        }
        float h = point ? 0.5F : 0.0F;
        // Each mapping is a proper rotation, so face winding stays front-facing.
        switch (facing) {
            case 0: out[0] = rx; out[1] = h - y; out[2] = -rz; break;
            case 2: out[0] = rx; out[1] = rz; out[2] = h - y; break;
            case 3: out[0] = rx; out[1] = -rz; out[2] = y - h; break;
            case 4: out[0] = h - y; out[1] = -rz; out[2] = rx; break;
            case 5: out[0] = y - h; out[1] = rz; out[2] = rx; break;
            default: out[0] = rx; out[1] = y - h; out[2] = rz; break;
        }
    }
}
