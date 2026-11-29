package com.voidsrift.riftflux.kimchi;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/** Closed, stepped cloud shell with separate opaque eyes. */
@SideOnly(Side.CLIENT)
final class ModelKimchi {
    private static final String[] SILHOUETTE = {
            "........####........",
            "......#######.###...",
            ".....#############..",
            "..#################.",
            ".###################",
            "####################",
            "####################",
            ".###################",
            "###################.",
            ".##################.",
            "..################..",
            "....#############...",
            ".....##########.....",
            ".......######......."
    };
    private static final int[] SIZE = {SILHOUETTE[0].length(), SILHOUETTE.length, 10};
    private static final int[] CLOUD_TONES = {0xC09028, 0xD39F2D, 0xE3B13B};
    private static final float[] FACE_SHADE = {0.83F, 0.93F, 0.72F, 1.0F, 0.87F, 1.0F};
    private static final int CLOUD_ALPHA = 171;
    private static final float PIXEL = 1.0F / 16.0F;
    private static final float EYE_DEPTH = SIZE[2] * 0.5F * PIXEL + 1.0F / 1024.0F;
    private static final Face[] SHELL = buildShell();

    private ModelKimchi() {
    }

    static void render(double x, double y, double z, float yaw, float phase, float scale, long tick, int seed) {
        render(x, y, z, yaw, phase, scale, tick, seed, 1.0F);
    }

    static void render(double x, double y, double z, float yaw, float phase, float scale, long tick, int seed,
            float eyeScale) {
        float pulse = MathHelper.sin(phase) * 0.025F;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT
                | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef((float) x, (float) y, (float) z);
            GL11.glRotatef(-yaw, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(scale * (1.0F + pulse), scale * (1.0F - pulse), scale);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDepthMask(false);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA,
                    GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);

            Tessellator mesh = Tessellator.instance;
            mesh.startDrawingQuads();
            for (Face face : SHELL) {
                mesh.setColorRGBA_I(face.argb & 0xFFFFFF, face.argb >>> 24);
                for (int i = 0; i < face.vertices.length; i += 3) {
                    mesh.addVertex(face.vertices[i], face.vertices[i + 1], face.vertices[i + 2]);
                }
            }
            Eyes eyes = eyesAt(tick, seed);
            mesh.setColorOpaque_I(0x100D0A);
            eye(mesh, eyes.left, eyeScale);
            eye(mesh, eyes.right, eyeScale);
            mesh.draw();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static Face[] buildShell() {
        List<Face> faces = new ArrayList<>();
        int[] position = new int[3];
        for (int axis = 0; axis < 3; ++axis) {
            int uAxis = (axis + 1) % 3;
            int vAxis = (axis + 2) % 3;
            int width = SIZE[uAxis];
            int height = SIZE[vAxis];
            int[][] colors = new int[height][width];
            for (int direction = -1; direction <= 1; direction += 2) {
                for (int layer = 0; layer < SIZE[axis]; ++layer) {
                    for (int v = 0; v < height; ++v) {
                        position[vAxis] = v;
                        for (int u = 0; u < width; ++u) {
                            position[uAxis] = u;
                            position[axis] = layer;
                            boolean inside = isSolid(position[0], position[1], position[2]);
                            position[axis] += direction;
                            boolean neighbor = isSolid(position[0], position[1], position[2]);
                            position[axis] = layer;
                            colors[v][u] = inside && !neighbor ? faceColor(axis, direction, position[0], position[1])
                                    : 0;
                        }
                    }
                    mergeFaces(faces, colors, axis, direction, layer + (direction > 0 ? 1 : 0));
                }
            }
        }
        return faces.toArray(new Face[0]);
    }

    private static boolean isSolid(int x, int y, int z) {
        int row = SIZE[1] - 1 - y;
        if (!inSilhouette(x, row)) {
            return false;
        }
        int radius = 2;
        if (inSilhouette(x - 1, row) && inSilhouette(x + 1, row)
                && inSilhouette(x, row - 1) && inSilhouette(x, row + 1)) {
            radius = 4;
        }
        if (inSilhouette(x - 2, row) && inSilhouette(x + 2, row)
                && inSilhouette(x, row - 2) && inSilhouette(x, row + 2)) {
            radius = 5;
        }
        int middle = SIZE[2] / 2;
        if (x < 6) {
            // Push the little trailing puffs back from the face.
            return z >= middle - radius && z < middle + Math.min(radius, 3);
        }
        // Keep the face flat across every eye pose.
        int frontRadius = x >= 8 && x < 17 && y >= 4 && y < 9 ? 5 : radius;
        return z >= middle - radius && z < middle + frontRadius;
    }

    private static boolean inSilhouette(int x, int row) {
        return x >= 0 && x < SIZE[0] && row >= 0 && row < SIZE[1] && SILHOUETTE[row].charAt(x) == '#';
    }

    static float yawTowardViewer(double renderX, double renderZ, float fallbackYaw) {
        // The world render origin is the viewer. The front of the unrotated model points along positive Z.
        if (renderX * renderX + renderZ * renderZ < 1.0E-8D) {
            return fallbackYaw;
        }
        return (float) Math.toDegrees(Math.atan2(renderX, -renderZ));
    }

    static Eyes eyesAt(long tick, int seed) {
        long offsetTick = tick + Math.floorMod(seed, 96);
        int window = (int) Math.floorDiv(offsetTick, 96L);
        int roll = window * 0x9E3779B9 + seed;
        roll ^= roll >>> 16;
        roll *= 0x85EBCA6B;
        roll ^= roll >>> 13;
        int elapsed = (int) Math.floorMod(offsetTick, 96L) - 9 - (roll >>> 16 & 31);
        if (elapsed < 0) {
            return Eyes.OPEN;
        }
        if (elapsed < 3) {
            return Eyes.BLINK;
        }
        // Expressions last 40-51 ticks after the three-tick blink.
        int expressionEnd = 43 + (roll >>> 24 & 15) % 12;
        if (elapsed >= expressionEnd || (roll & 3) == 0) {
            return Eyes.OPEN;
        }
        switch (roll >>> 2 & 7) {
            case 0: return Eyes.LOOK_LEFT;
            case 1: return Eyes.LOOK_RIGHT;
            case 2: return Eyes.WIDE;
            case 3: return Eyes.SQUINT;
            case 4: return Eyes.WINK;
            case 5: return Eyes.SIDE_EYE;
            default: return Eyes.OPEN;
        }
    }

    private static void eye(Tessellator mesh, int[] bounds, float scale) {
        float halfWidth = bounds[2] * PIXEL * scale * 0.5F;
        float halfHeight = bounds[3] * PIXEL * (bounds[3] == 1 ? 1.0F : scale) * 0.5F;
        float centerX = (bounds[0] + bounds[2] * 0.5F - SIZE[0] * 0.5F) * PIXEL;
        float centerY = (bounds[1] + bounds[3] * 0.5F - SIZE[1] * 0.5F) * PIXEL;
        float left = centerX - halfWidth;
        float right = centerX + halfWidth;
        float bottom = centerY - halfHeight;
        float top = centerY + halfHeight;
        mesh.addVertex(left, bottom, EYE_DEPTH);
        mesh.addVertex(right, bottom, EYE_DEPTH);
        mesh.addVertex(right, top, EYE_DEPTH);
        mesh.addVertex(left, top, EYE_DEPTH);
    }

    enum Eyes {
        OPEN(9, 6, 2, 2, 14, 6, 2, 2),
        BLINK(9, 6, 2, 1, 14, 6, 2, 1),
        LOOK_LEFT(8, 6, 2, 2, 13, 6, 2, 2),
        LOOK_RIGHT(10, 6, 2, 2, 15, 6, 2, 2),
        WIDE(9, 5, 2, 4, 14, 5, 2, 4),
        SQUINT(8, 7, 3, 1, 14, 7, 3, 1),
        WINK(9, 6, 2, 1, 14, 6, 2, 2),
        SIDE_EYE(8, 5, 2, 3, 13, 6, 2, 1);

        private final int[] left;
        private final int[] right;

        Eyes(int x1, int y1, int width1, int height1, int x2, int y2, int width2, int height2) {
            left = new int[]{x1, y1, width1, height1};
            right = new int[]{x2, y2, width2, height2};
        }
    }

    private static int faceColor(int axis, int direction, int x, int y) {
        int height = y + (x < 6 ? 1 : 0);
        int tone = CLOUD_TONES[height / 5];
        float shade = FACE_SHADE[axis * 2 + (direction > 0 ? 1 : 0)];
        int red = (int) ((tone >> 16) * shade);
        int green = (int) ((tone >> 8 & 0xFF) * shade);
        int blue = (int) ((tone & 0xFF) * shade);
        return CLOUD_ALPHA << 24 | red << 16 | green << 8 | blue;
    }

    private static void mergeFaces(List<Face> faces, int[][] colors, int axis, int direction, int layer) {
        for (int v = 0; v < colors.length; ++v) {
            for (int u = 0; u < colors[v].length; ++u) {
                int color = colors[v][u];
                if (color == 0) {
                    continue;
                }
                int endU = u + 1;
                while (endU < colors[v].length && colors[v][endU] == color) {
                    ++endU;
                }
                int endV = v + 1;
                while (endV < colors.length && matches(colors[endV], u, endU, color)) {
                    ++endV;
                }
                for (int row = v; row < endV; ++row) {
                    Arrays.fill(colors[row], u, endU, 0);
                }
                faces.add(new Face(color, axis, direction, layer, u, v, endU, endV));
            }
        }
    }

    private static boolean matches(int[] row, int start, int end, int color) {
        for (int i = start; i < end; ++i) {
            if (row[i] != color) {
                return false;
            }
        }
        return true;
    }

    private static final class Face {
        private final int argb;
        private final float[] vertices = new float[12];

        private Face(int argb, int axis, int direction, int layer, int u, int v, int endU, int endV) {
            this.argb = argb;
            vertex(0, axis, layer, u, v);
            vertex(direction > 0 ? 3 : 9, axis, layer, endU, v);
            vertex(6, axis, layer, endU, endV);
            vertex(direction > 0 ? 9 : 3, axis, layer, u, endV);
        }

        private void vertex(int offset, int axis, int layer, int u, int v) {
            set(offset, axis, layer);
            set(offset, (axis + 1) % 3, u);
            set(offset, (axis + 2) % 3, v);
        }

        private void set(int offset, int axis, int coordinate) {
            vertices[offset + axis] = (coordinate - SIZE[axis] * 0.5F) * PIXEL;
        }
    }
}
