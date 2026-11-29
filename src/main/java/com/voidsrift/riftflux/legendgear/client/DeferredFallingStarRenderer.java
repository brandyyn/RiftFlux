package com.voidsrift.riftflux.legendgear.client;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Arrays;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.nmccoy.legendgear.render.RenderFallingStar;
import org.lwjgl.opengl.GL11;

/** Queues only submitted star draws until the owning world atmosphere boundary. */
public final class DeferredFallingStarRenderer {
    private static final DeferredFallingStarRenderer INSTANCE = new DeferredFallingStarRenderer();
    private static boolean cloudsPending, registered;
    private static int size;
    private static Entity[] entities = new Entity[8];
    private static RenderFallingStar[] renderers = new RenderFallingStar[8];
    private static double[] positions = new double[24];
    private static float[] rotations = new float[16];
    private static int[] tints = new int[8];
    /** Block-star scale, or 0 for entity stars that replay through doRender. */
    private static float[] scales = new float[8];

    private DeferredFallingStarRenderer() {}

    public static void beginFrame(boolean deferStars) {
        clear();
        // Above the cloud layer, vanilla's cloud call itself follows translucent
        // entities. Ownership must start before those entities submit their draws.
        cloudsPending = deferStars;
    }

    public static boolean defer(RenderFallingStar renderer, Entity entity,
            double x, double y, double z, float yaw, float partialTicks) {
        if (!cloudsPending) return false;
        enqueue(renderer, entity, x, y, z, yaw, partialTicks, 0.0F);
        return true;
    }

    /**
     * Queues a placed-star or star-lantern core. Its fog toggle is outside Angelica's TESR
     * batch format, so drawing it inside the TESR keeps the whole renderer immediate. The
     * caller's translate/scale is captured because the queue replays at the camera transform.
     * Returns false outside the world pass (GUI and tooltip previews draw immediately).
     */
    public static boolean deferBlockStar(RenderFallingStar renderer, Entity entity,
            double x, double y, double z, float scale) {
        if (!cloudsPending) return false;
        enqueue(renderer, entity, x, y, z, 0.0F, 0.0F, scale);
        return true;
    }

    private static void enqueue(RenderFallingStar renderer, Entity entity,
            double x, double y, double z, float yaw, float partialTicks, float scale) {
        if (!registered) {
            MinecraftForge.EVENT_BUS.register(INSTANCE);
            registered = true;
        }
        if (size == entities.length) {
            int capacity = size * 2;
            entities = Arrays.copyOf(entities, capacity);
            renderers = Arrays.copyOf(renderers, capacity);
            positions = Arrays.copyOf(positions, capacity * 3);
            rotations = Arrays.copyOf(rotations, capacity * 2);
            tints = Arrays.copyOf(tints, capacity);
            scales = Arrays.copyOf(scales, capacity);
        }
        entities[size] = entity;
        renderers[size] = renderer;
        positions[size * 3] = x;
        positions[size * 3 + 1] = y;
        positions[size * 3 + 2] = z;
        rotations[size * 2] = yaw;
        rotations[size * 2 + 1] = partialTicks;
        // Placed-star callers temporarily change this shared renderer's tint.
        tints[size] = renderer.tintRgb;
        scales[size] = scale;
        size++;
    }

    public static void finishClouds() {
        cloudsPending = false;
        if (size == 0) return;
        int activeTexture = GlTextureStateCompat.activeTexture();
        int clientTexture = GlTextureStateCompat.clientActiveTexture();
        float brightnessX = OpenGlHelper.lastBrightnessX;
        float brightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            for (int i = 0; i < size; i++) {
                RenderFallingStar renderer = renderers[i];
                int previousTint = renderer.tintRgb;
                try {
                    renderer.tintRgb = tints[i];
                    float scale = scales[i];
                    if (scale != 0.0F) {
                        GL11.glPushMatrix();
                        GL11.glTranslated(positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2]);
                        GL11.glScalef(scale, scale, scale);
                        renderer.renderNow(entities[i], 0.0, 0.0, 0.0);
                        GL11.glPopMatrix();
                    } else {
                        renderer.doRender(entities[i], positions[i * 3], positions[i * 3 + 1],
                                positions[i * 3 + 2], rotations[i * 2], rotations[i * 2 + 1]);
                    }
                } finally {
                    renderer.tintRgb = previousTint;
                }
            }
        } finally {
            clear();
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, brightnessX, brightnessY);
            GlTextureStateCompat.activate(activeTexture);
            GlTextureStateCompat.activateClient(clientTexture);
        }
    }

    private static void clear() {
        Arrays.fill(entities, 0, size, null);
        Arrays.fill(renderers, 0, size, null);
        size = 0;
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) beginFrame(false);
    }
}
