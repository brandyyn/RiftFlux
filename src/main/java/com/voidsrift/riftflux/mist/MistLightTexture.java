package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import java.nio.IntBuffer;
import java.util.Arrays;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Original packed two-height skylight/blocklight texture consumed by fog.frag. */
final class MistLightTexture {
    private int texture;
    private IntBuffer pixels;
    private int[] sampledPixels, uploadedPixels;
    int size;
    private WorldClient lastWorld;
    private int centerX, centerZ, sampleY, direction;
    private long refreshTick = Long.MIN_VALUE;
    private boolean emptyLight;

    boolean isEmptyLight() { return emptyLight; }

    void bind(WorldClient world, int cx, int cz, int offset, int height, int step) {
        int required = (offset * 2 + 1) * 16;
        boolean resized = size != required;
        if (texture == 0) texture = TextureUtil.glGenTextures();
        if (resized) {
            size = required;
            pixels = BufferUtils.createIntBuffer(size * size);
            sampledPixels = new int[size * size];
            uploadedPixels = new int[size * size];
            TextureUtil.allocateTexture(texture, size, size);
        }
        GlTextureStateCompat.bind(texture);
        if (resized) {
            // Filtering belongs to texture allocation. Light-data refreshes do
            // not change it; keep nearest sampling for the shader's bicubic path.
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        }
        long tick = world.getTotalWorldTime();
        if (!resized && lastWorld == world && cx == centerX && cz == centerZ && height == sampleY
                && direction == step && tick >= refreshTick && tick - refreshTick < 20) return;
        lastWorld = world; centerX = cx; centerZ = cz; sampleY = height; direction = step; refreshTick = tick;
        emptyLight = true;
        for (int dx = -offset; dx <= offset; dx++) for (int dz = -offset; dz <= offset; dz++) {
            Chunk chunk = world.getChunkProvider().chunkExists(cx + dx, cz + dz)
                    ? world.getChunkFromChunkCoords(cx + dx, cz + dz) : null;
            ExtendedBlockStorage a = storage(chunk, height), b = storage(chunk, height + step);
            int column = (dx + offset) * 16;
            int firstRow = (dz + offset) * 16;
            for (int z = 0; z < 16; z++) {
                int row = (firstRow + z) * size + column;
                // Misty World's FogTexture uses a transparent magenta sentinel for an
                // empty source section. Keeping that packed value matters: treating empty
                // sections as ordinary sky-lit air turns every unloaded/empty section into
                // a dark rectangular seam in the layered fog.
                if (a == null) {
                    Arrays.fill(sampledPixels, row, row + 16, 0x00FF00FF);
                    continue;
                }
                for (int x = 0; x < 16; x++) {
                    int sky = sky(a, height, x, z), skyNext = sky(b, height + step, x, z);
                    int block = block(a, height, x, z), blockNext = block(b, height + step, x, z);
                    int packed = blockNext << 24 | sky << 16 | block << 8 | skyNext;
                    sampledPixels[row + x] = packed;
                    if (packed != 0x00FF00FF) emptyLight = false;
                }
            }
        }
        // Preserve the existing refresh cadence and every packed light byte. A stationary
        // light field needs no driver transfer, even while the camera crosses chunks.
        // Reallocation must upload even if the new samples happen to be all zero.
        if (!resized && Arrays.equals(sampledPixels, uploadedPixels)) return;
        pixels.clear();
        pixels.put(sampledPixels).flip();
        // TextureUtil.allocateTexture uses nearest filtering in Misty World's FogTexture.
        // The shader performs its own bicubic interpolation; linear filtering here changes
        // the packed light samples and creates a visible band at the mist ceiling.
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, size, size,
                GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixels);
        int[] previous = uploadedPixels;
        uploadedPixels = sampledPixels;
        sampledPixels = previous;
    }

    void release() {
        if (texture != 0) TextureUtil.deleteTexture(texture);
        texture = 0; size = 0; pixels = null; sampledPixels = null; uploadedPixels = null; lastWorld = null;
        emptyLight = false;
    }

    private static ExtendedBlockStorage storage(Chunk chunk, int y) {
        return chunk == null || y < 0 || y > 255 ? null : chunk.getBlockStorageArray()[y >> 4];
    }
    private static int sky(ExtendedBlockStorage storage, int y, int x, int z) {
        return y < 0 ? 0 : storage == null ? 255 : storage.getExtSkylightValue(x, y & 15, z) * 17;
    }
    private static int block(ExtendedBlockStorage storage, int y, int x, int z) {
        int light = storage == null ? 0 : storage.getExtBlocklightValue(x, y & 15, z) * 17;
        return light * light / 255;
    }
}
