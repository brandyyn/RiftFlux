package com.voidsrift.riftflux.client;

import java.util.Arrays;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

/** Unfogged lightning draws belong after Angelica's entity model flush, before tiles. */
public final class ChromaticraftLightningBoundary {
    private static boolean accepting;
    private static int size;
    private static Entity[] entities = new Entity[8];
    private static Render[] renderers = new Render[8];
    private static double[] xyz = new double[24];
    private static float[] rotations = new float[16];

    private ChromaticraftLightningBoundary() {}

    public static void begin() {
        clear();
        // Shader packs own entity IDs and their deferred/translucent pass boundaries.
        accepting = !net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
    }

    public static boolean enqueue(Render renderer, Entity entity, double x, double y, double z,
            float yaw, float partialTicks) {
        if (!accepting) return false; // GUI/tooltip previews retain immediate rendering.
        if (size == entities.length) {
            int capacity = size * 2;
            entities = Arrays.copyOf(entities, capacity);
            renderers = Arrays.copyOf(renderers, capacity);
            xyz = Arrays.copyOf(xyz, capacity * 3);
            rotations = Arrays.copyOf(rotations, capacity * 2);
        }
        entities[size] = entity;
        renderers[size] = renderer;
        xyz[size * 3] = x;
        xyz[size * 3 + 1] = y;
        xyz[size * 3 + 2] = z;
        rotations[size * 2] = yaw;
        rotations[size * 2 + 1] = partialTicks;
        size++;
        return true;
    }

    public static void finish() {
        accepting = false;
        if (size == 0) return;
        int activeTexture = GlTextureStateCompat.activeTexture();
        int clientTexture = GlTextureStateCompat.clientActiveTexture();
        float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            for (int i = 0; i < size; i++) {
                renderers[i].doRender(entities[i], xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2],
                        rotations[i * 2], rotations[i * 2 + 1]);
            }
        } finally {
            clear();
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            GlTextureStateCompat.activate(activeTexture);
            GlTextureStateCompat.activateClient(clientTexture);
        }
    }

    public static void clear() {
        accepting = false;
        Arrays.fill(entities, 0, size, null);
        Arrays.fill(renderers, 0, size, null);
        size = 0;
    }
}
