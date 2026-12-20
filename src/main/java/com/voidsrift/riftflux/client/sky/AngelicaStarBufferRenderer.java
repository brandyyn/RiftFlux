package com.voidsrift.riftflux.client.sky;

import com.gtnewhorizons.angelica.glsm.DisplayListManager;
import com.gtnewhorizons.angelica.glsm.GLStateManager;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.BufferUtils;
import com.voidsrift.riftflux.client.PostProcessRenderer;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

/** Angelica-only buffers; animation and the fixed-function pipeline remain those of the original renderer. */
public final class AngelicaStarBufferRenderer {
    private static final AngelicaStarBufferRenderer INSTANCE = new AngelicaStarBufferRenderer();
    private BetaStarsRenderHelper.StarGeometryCache geometry;
    private ByteBuffer colours;
    private int vao, positions, colourBuffer, haloTexture;
    private boolean texturedPositions;
    private boolean registered;
    private boolean coloursDirty;
    private boolean coloursValid;
    private float lastBrightness, lastTime, lastRed, lastGreen, lastBlue, lastTwinkleSpeed;

    private AngelicaStarBufferRenderer() {}

    static boolean render(BetaStarsRenderHelper.StarGeometryCache geometry, float brightness, float time,
            float red, float green, float blue, float partialTicks) {
        // Static buffers cannot be recorded into a display list or take ownership of a shader pack's layout.
        if (!GLContext.getCapabilities().OpenGL33 || DisplayListManager.isRecording()
                || GLStateManager.glGetInteger(GL20.GL_CURRENT_PROGRAM) != 0) return false;
        if (geometry.visibleStars == 0) return true;
        // World time is a float in the animation model. In older worlds multiple
        // frames share an identical sample. Reuse its bytes without rounding time.
        float speed = com.voidsrift.riftflux.ModConfig.betaStarsTwinkleSpeedMultiplier;
        if (INSTANCE.coloursValid && INSTANCE.geometry == geometry
                && INSTANCE.lastBrightness == brightness && INSTANCE.lastRed == red
                && INSTANCE.lastGreen == green && INSTANCE.lastBlue == blue
                && (!geometry.randomBlink || (INSTANCE.lastTime == time && INSTANCE.lastTwinkleSpeed == speed))) {
            INSTANCE.draw(geometry, partialTicks);
            return true;
        }
        // A fallback can leave a partially updated buffer. Never reuse it.
        INSTANCE.coloursValid = false;
        int size = geometry.visibleStars * 16;
        if (INSTANCE.colours == null || INSTANCE.colours.capacity() < size) {
            INSTANCE.colours = BufferUtils.createByteBuffer(size);
            INSTANCE.coloursDirty = true;
        }
        INSTANCE.colours.limit(size);
        int colourChanges = updateColours(geometry, INSTANCE.colours, brightness, time, red, green, blue);
        INSTANCE.coloursDirty |= (colourChanges & 1) != 0;
        // Use the reference draw when dawn or dusk requires omitting transparent stars.
        if ((colourChanges & 2) != 0) return false;
        INSTANCE.draw(geometry, partialTicks);
        INSTANCE.lastBrightness = brightness;
        INSTANCE.lastTime = time;
        INSTANCE.lastRed = red;
        INSTANCE.lastGreen = green;
        INSTANCE.lastBlue = blue;
        INSTANCE.lastTwinkleSpeed = speed;
        INSTANCE.coloursValid = true;
        return true;
    }

    private void draw(BetaStarsRenderHelper.StarGeometryCache nextGeometry, float partialTicks) {
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.register(this);
        }
        int previousVao = GLStateManager.getBoundVAO();
        int previousBuffer = GLStateManager.getBoundVBO();
        // Angelica emulates client array state; do not query legacy driver pointers on core-profile GL.
        GLStateManager.glPushClientAttrib(GL11.GL_CLIENT_VERTEX_ARRAY_BIT);
        try {
            boolean replacement = geometry != nextGeometry;
            if (vao == 0) vao = GLStateManager.glGenVertexArrays();
            GLStateManager.glBindVertexArray(vao);
            boolean direct = PostProcessRenderer.canDrawDirectStarHalos(partialTicks)
                    && GlTextureStateCompat.activeTexture() == GL13.GL_TEXTURE0;
            if (replacement || texturedPositions != direct) {
                uploadPositions(nextGeometry, direct);
                texturedPositions = direct;
                geometry = nextGeometry;
            }
            if (colourBuffer == 0) colourBuffer = GLStateManager.glGenBuffers();
            if (replacement || coloursDirty) {
                GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, colourBuffer);
                colours.position(0);
                GLStateManager.glBufferData(GL15.GL_ARRAY_BUFFER, colours, GL15.GL_STREAM_DRAW);
                coloursDirty = false;
            }
            GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, positions);
            GLStateManager.glVertexPointer(3, GL11.GL_FLOAT, direct ? 20 : 0, 0L);
            GlTextureStateCompat.activateClient(GL13.GL_TEXTURE0);
            if (direct) {
                GLStateManager.glTexCoordPointer(2, GL11.GL_FLOAT, 20, 12L);
                GLStateManager.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            } else {
                GLStateManager.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            }
            GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, colourBuffer);
            GLStateManager.glColorPointer(4, GL11.GL_UNSIGNED_BYTE, 0, 0L);
            GLStateManager.glEnableClientState(GL11.GL_VERTEX_ARRAY);
            GLStateManager.glEnableClientState(GL11.GL_COLOR_ARRAY);
            GLStateManager.glDisableClientState(GL11.GL_NORMAL_ARRAY);
            if (direct) drawHalos(geometry.visibleStars * 4);
            else GLStateManager.glDrawArrays(GL11.GL_QUADS, 0, geometry.visibleStars * 4);
        } finally {
            GLStateManager.glPopClientAttrib();
            GLStateManager.glBindVertexArray(previousVao);
            GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, previousBuffer);
        }
    }

    private void drawHalos(int count) {
        int previous = GlTextureStateCompat.bindingForUnit(GL13.GL_TEXTURE0);
        boolean enabled = GLStateManager.glIsEnabled(GL11.GL_TEXTURE_2D);
        try {
            if (haloTexture == 0) createHaloTexture();
            else GlTextureStateCompat.bind(haloTexture);
            if (!enabled) GLStateManager.glEnable(GL11.GL_TEXTURE_2D);
            GLStateManager.glDrawArrays(GL11.GL_QUADS, 0, count);
            PostProcessRenderer.markDirectStarsDrawn();
        } finally {
            if (!enabled) GLStateManager.glDisable(GL11.GL_TEXTURE_2D);
            // This draw never changes the active server unit, so restore the binding directly.
            GlTextureStateCompat.bind(previous);
        }
    }

    private void createHaloTexture() {
        ByteBuffer pixels = BufferUtils.createByteBuffer(128 * 128 * 4);
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                double dx = Math.max(0, Math.abs(x - 63.5) - 32);
                double dy = Math.max(0, Math.abs(y - 63.5) - 32);
                double distanceSquared = dx * dx + dy * dy;
                double edge = Math.min(1, (31.5 - Math.max(dx, dy)) / 6);
                int alpha = distanceSquared == 0 ? 255 : (int) Math.round(48 * Math.exp(-distanceSquared / 290) * edge);
                pixels.put((byte) 255).put((byte) 255).put((byte) 255).put((byte) alpha);
            }
        }
        pixels.flip();
        haloTexture = GLStateManager.glGenTextures();
        GlTextureStateCompat.bind(haloTexture);
        GLStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GLStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GLStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 33071);
        GLStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 33071);
        GLStateManager.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, 128, 128, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
    }

    private void uploadPositions(BetaStarsRenderHelper.StarGeometryCache nextGeometry, boolean direct) {
        if (positions == 0) positions = GLStateManager.glGenBuffers();
        FloatBuffer vertices = BufferUtils.createFloatBuffer(nextGeometry.visibleStars * (direct ? 20 : 12));
        double[] xyz = nextGeometry.vertices;
        for (int i = 0; i < nextGeometry.visibleStars * 4; i++) {
            // Double each quad about its centre. The opaque middle half keeps the original star size.
            int base = (i & ~3) * 3;
            for (int axis = 0; axis < 3; axis++) {
                double v = xyz[3 * i + axis];
                if (direct) v = 2 * v - 0.5 * (xyz[base + axis] + xyz[base + axis + 6]);
                vertices.put((float) v);
            }
            if (direct) vertices.put((i & 3) == 1 || (i & 3) == 2 ? 1F : 0F).put((i & 2) == 0 ? 0F : 1F);
        }
        vertices.flip();
        GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, positions);
        GLStateManager.glBufferData(GL15.GL_ARRAY_BUFFER, vertices, GL15.GL_STATIC_DRAW);
    }

    static int updateColours(BetaStarsRenderHelper.StarGeometryCache geometry, ByteBuffer colours,
            float brightness, float time, float red, float green, float blue) {
        int r = (int) (red * 255.0F) & 0xFF, g = (int) (green * 255.0F) & 0xFF, b = (int) (blue * 255.0F) & 0xFF;
        // Pack the RGBA bytes once per star in the buffer's byte order so each corner is one int compare/write.
        boolean little = colours.order() == java.nio.ByteOrder.LITTLE_ENDIAN;
        int rgb = little ? r | g << 8 | b << 16 : r << 24 | g << 16 | b << 8;
        int changes = 0;
        for (int star = 0; star < geometry.visibleStars; star++) {
            float alpha = Math.max(0.0F, Math.min(1.0F, brightness * geometry.getBlinkFactor(star, time)));
            if (alpha <= 0.003F) {
                // The caller falls back to the reference draw for this frame; remaining stars are rewritten next frame.
                return changes | 2;
            }
            int a = (int) (alpha * 255.0F) & 0xFF;
            int packed = little ? rgb | a << 24 : rgb | a;
            int offset = star * 16;
            if (colours.getInt(offset) != packed || colours.getInt(offset + 4) != packed
                    || colours.getInt(offset + 8) != packed || colours.getInt(offset + 12) != packed) {
                colours.putInt(offset, packed).putInt(offset + 4, packed)
                        .putInt(offset + 8, packed).putInt(offset + 12, packed);
                changes |= 1;
            }
        }
        return changes;
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) release();
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        release();
    }

    private void release() {
        if (vao != 0) GLStateManager.glDeleteVertexArrays(vao);
        if (positions != 0) GLStateManager.glDeleteBuffers(positions);
        if (colourBuffer != 0) GLStateManager.glDeleteBuffers(colourBuffer);
        if (haloTexture != 0) GLStateManager.glDeleteTextures(haloTexture);
        vao = positions = colourBuffer = haloTexture = 0;
        geometry = null;
        colours = null;
        coloursDirty = false;
        coloursValid = false;
    }
}
