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
    private int vao, positions, colourBuffer;
    private boolean registered;
    private boolean coloursDirty;

    private AngelicaStarBufferRenderer() {}

    static boolean render(BetaStarsRenderHelper.StarGeometryCache geometry, float brightness, float time,
            float red, float green, float blue) {
        // Static buffers cannot be recorded into a display list or take ownership of a shader pack's layout.
        if (!GLContext.getCapabilities().OpenGL33 || DisplayListManager.isRecording()
                || GLStateManager.glGetInteger(GL20.GL_CURRENT_PROGRAM) != 0) return false;
        if (geometry.visibleStars == 0) return true;
        // The reference omits these quads completely, even if alpha testing or blending is disabled.
        // Retain its draw for dawn/dusk frames requiring omission instead of drawing transparent geometry.
        int size = geometry.visibleStars * 16;
        if (INSTANCE.colours == null || INSTANCE.colours.capacity() < size) {
            INSTANCE.colours = BufferUtils.createByteBuffer(size);
            INSTANCE.coloursDirty = true;
        }
        INSTANCE.colours.limit(size);
        int colourChanges = updateColours(geometry, INSTANCE.colours, brightness, time, red, green, blue);
        INSTANCE.coloursDirty |= (colourChanges & 1) != 0;
        if ((colourChanges & 2) != 0) return false;
        INSTANCE.draw(geometry);
        return true;
    }

    private void draw(BetaStarsRenderHelper.StarGeometryCache nextGeometry) {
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
            if (replacement) {
                uploadPositions(nextGeometry);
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
            GLStateManager.glVertexPointer(3, GL11.GL_FLOAT, 0, 0L);
            GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, colourBuffer);
            GLStateManager.glColorPointer(4, GL11.GL_UNSIGNED_BYTE, 0, 0L);
            GLStateManager.glEnableClientState(GL11.GL_VERTEX_ARRAY);
            GLStateManager.glEnableClientState(GL11.GL_COLOR_ARRAY);
            GLStateManager.glDisableClientState(GL11.GL_NORMAL_ARRAY);
            // Tessellator's sky batch has positions and packed colours, but no texture coordinates.
            com.voidsrift.riftflux.client.GlTextureStateCompat.activateClient(GL13.GL_TEXTURE0);
            GLStateManager.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            GLStateManager.glDrawArrays(GL11.GL_QUADS, 0, geometry.visibleStars * 4);
        } finally {
            GLStateManager.glPopClientAttrib();
            GLStateManager.glBindVertexArray(previousVao);
            GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, previousBuffer);
        }
    }

    private void uploadPositions(BetaStarsRenderHelper.StarGeometryCache nextGeometry) {
        if (positions == 0) positions = GLStateManager.glGenBuffers();
        FloatBuffer vertices = BufferUtils.createFloatBuffer(nextGeometry.visibleStars * 12);
        for (int i = 0; i < nextGeometry.visibleStars * 12; i++) vertices.put((float) nextGeometry.vertices[i]);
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
        vao = positions = colourBuffer = 0;
        geometry = null;
        colours = null;
        coloursDirty = false;
    }
}
