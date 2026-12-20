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
    private int tileMaskTexture;
    private int tileSize;
    private IntBuffer pixels;
    private IntBuffer tilePixels;
    private int[] sampledPixels, uploadedPixels;
    private int[] tileData;
    int size;
    private WorldClient lastWorld;
    private int centerX, centerZ, sampleY, direction;
    private long refreshTick = Long.MIN_VALUE;
    private boolean emptyLight;

    boolean isEmptyLight() { return emptyLight; }

    int tileMaskTexture() { return tileMaskTexture; }

    void bind(WorldClient world, int cx, int cz, int offset, int height, int step) {
        int required = (offset * 2 + 1) * 16;
        int requiredTiles = offset * 2 + 1;
        boolean resized = size != required;
        if (texture == 0) texture = TextureUtil.glGenTextures();
        if (tileMaskTexture == 0) tileMaskTexture = TextureUtil.glGenTextures();
        if (resized) {
            size = required;
            tileSize = requiredTiles;
            pixels = BufferUtils.createIntBuffer(size * size);
            tilePixels = BufferUtils.createIntBuffer(tileSize * tileSize);
            sampledPixels = new int[size * size];
            uploadedPixels = new int[size * size];
            tileData = new int[tileSize * tileSize];
            TextureUtil.allocateTexture(texture, size, size);
            TextureUtil.allocateTexture(tileMaskTexture, tileSize, tileSize);
        }
        GlTextureStateCompat.bind(texture);
        if (resized) {
            // Filtering belongs to texture allocation. Light-data refreshes do
            // not change it; keep nearest sampling for the shader's bicubic path.
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GlTextureStateCompat.bind(tileMaskTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GlTextureStateCompat.bind(texture);
        }
        long tick = world.getTotalWorldTime();
        if (!resized && lastWorld == world && cx == centerX && cz == centerZ && height == sampleY
                && direction == step && tick >= refreshTick && tick - refreshTick < 20) return;
        lastWorld = world; centerX = cx; centerZ = cz; sampleY = height; direction = step; refreshTick = tick;
        emptyLight = true;
        Arrays.fill(tileData, 0);
        for (int dx = -offset; dx <= offset; dx++) for (int dz = -offset; dz <= offset; dz++) {
            Chunk chunk = world.getChunkProvider().chunkExists(cx + dx, cz + dz)
                    ? world.getChunkFromChunkCoords(cx + dx, cz + dz) : null;
            ExtendedBlockStorage a = storage(chunk, height), b = storage(chunk, height + step);
            int column = (dx + offset) * 16;
            int firstRow = (dz + offset) * 16;
            boolean chunkNonEmpty = false;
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
                    if (packed != 0x00FF00FF) {
                        emptyLight = false;
                        chunkNonEmpty = true;
                    }
                }
            }
            if (chunkNonEmpty) {
                int tx = dx + offset;
                int tz = dz + offset;
                // Dilate by one chunk so the 2-texel bicubic footprint never misses a lit neighbor.
                int x0 = Math.max(0, tx - 1), x1 = Math.min(tileSize - 1, tx + 1);
                int z0 = Math.max(0, tz - 1), z1 = Math.min(tileSize - 1, tz + 1);
                for (int iz = z0; iz <= z1; iz++) {
                    int tRow = iz * tileSize;
                    for (int ix = x0; ix <= x1; ix++) tileData[tRow + ix] = 0xFFFFFFFF;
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
        tilePixels.clear();
        tilePixels.put(tileData).flip();
        GlTextureStateCompat.bind(tileMaskTexture);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, tileSize, tileSize,
                GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, tilePixels);
        GlTextureStateCompat.bind(texture);
        int[] previous = uploadedPixels;
        uploadedPixels = sampledPixels;
        sampledPixels = previous;
    }

    void release() {
        if (texture != 0) TextureUtil.deleteTexture(texture);
        if (tileMaskTexture != 0) TextureUtil.deleteTexture(tileMaskTexture);
        texture = 0; tileMaskTexture = 0; size = 0; tileSize = 0;
        pixels = null; tilePixels = null; sampledPixels = null; uploadedPixels = null; tileData = null; lastWorld = null;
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
