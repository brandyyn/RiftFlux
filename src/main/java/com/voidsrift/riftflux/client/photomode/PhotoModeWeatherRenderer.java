package com.voidsrift.riftflux.client.photomode;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/**
 * Precipitation for isometric photo mode. Vanilla and Angelica draw weather as one textured
 * column per block within a few blocks of the camera, which reads as a grid around the player in
 * an orthographic view and leaves the rest of the diorama dry. This renderer covers the whole
 * photo render grid instead: thin streaks (or drifting flakes in cold biomes) at stratified random
 * positions, faced to the view and sized in screen pixels so they stay fine at any zoom.
 *
 * <p>Streak placement is cached and rebuilt only when the grid, world or weather area changes,
 * plus a slow refresh for terrain heights, which change without a usable event. Per frame only
 * the falling offsets are computed. Nothing is allocated or drawn while it does not rain.
 */
public final class PhotoModeWeatherRenderer {

    /** Streaks per square block at full rain strength before the global cap applies. */
    private static final float STREAK_DENSITY = 0.3F;
    private static final int MAX_STREAKS = 60000;
    /** Height above the ground over which streaks fall before wrapping. */
    private static final float FALL_SPAN = 36.0F;
    private static final float RAIN_SPEED = 22.0F;
    private static final float SNOW_SPEED = 2.2F;
    /** Terrain heights have no change event the renderer can use, so refresh them slowly. */
    private static final int HEIGHT_REFRESH_TICKS = 200;
    private static final float SNOW_TEMPERATURE = 0.15F;

    private static float[] streakX;
    private static float[] streakZ;
    private static float[] streakGround;
    private static float[] streakPhase;
    private static float[] streakLength;
    private static float[] streakSpeed;
    private static boolean[] streakSnow;
    private static int streakCount;

    private static World cachedWorld;
    private static long cachedGridVersion = Long.MIN_VALUE;
    private static int cachedMinX;
    private static int cachedMinZ;
    private static int cachedMaxX;
    private static int cachedMaxZ;
    private static long refreshDeadline;

    private PhotoModeWeatherRenderer() {
    }

    /** Replaces the vanilla weather pass while photo mode is active. */
    public static void render(float partialTicks) {
        Minecraft minecraft = Minecraft.getMinecraft();
        World world = minecraft.theWorld;
        EntityLivingBase camera = minecraft.renderViewEntity;
        if (world == null || camera == null) {
            return;
        }
        float strength = world.getRainStrength(partialTicks);
        if (strength <= 0.0F) {
            return;
        }

        ensureStreaks(world, camera);
        if (streakCount == 0) {
            return;
        }

        double cameraX = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * partialTicks;
        double cameraY = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * partialTicks;
        double cameraZ = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * partialTicks;
        float yaw = (camera.prevRotationYaw + (camera.rotationYaw - camera.prevRotationYaw) * partialTicks)
                * (float) Math.PI / 180.0F;
        // Horizontal axis perpendicular to the view: streaks and flakes face the camera.
        float rightX = MathHelper.cos(yaw);
        float rightZ = MathHelper.sin(yaw);
        double viewHeight = IsometricPhotoModeController.instance().getOrthographicViewHeight(partialTicks);
        float pixel = (float) (viewHeight / Math.max(1, minecraft.displayHeight));
        float rainHalfWidth = Math.max(0.015F, pixel * 0.6F);
        float flakeHalfSize = Math.max(0.05F, pixel * 1.4F);

        float seconds = (world.getTotalWorldTime() % 24000L + partialTicks) / 20.0F;
        float light = 0.3F + 0.7F * world.getSunBrightness(partialTicks);
        int drawn = Math.round(streakCount * Math.min(1.0F, strength));

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            // Untextured geometry: neither the lightmap nor the block atlas may modulate it.
            GlTextureStateCompat.activate(OpenGlHelper.lightmapTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            // Keep the caller's fog: photo mode has none in air, but a submerged camera fogs the
            // scene and the precipitation must fade with it rather than draw crisply on top.
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glTranslated(-cameraX, -cameraY, -cameraZ);

            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            for (int i = 0; i < drawn; i++) {
                float speed = streakSpeed[i];
                float fall = streakPhase[i] - seconds * speed / FALL_SPAN;
                float y = streakGround[i] + (fall - MathHelper.floor_float(fall)) * FALL_SPAN;
                float x = streakX[i];
                float z = streakZ[i];
                if (streakSnow[i]) {
                    float sway = MathHelper.sin(seconds * 0.9F + streakPhase[i] * 6.2831855F) * 0.35F;
                    addFlake(tessellator, x + rightX * sway, y, z + rightZ * sway, rightX, rightZ,
                            flakeHalfSize, light, strength);
                } else {
                    addStreak(tessellator, x, y, z, streakLength[i], rightX, rightZ, rainHalfWidth,
                            light, strength);
                }
            }
            tessellator.draw();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(previousActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private static void addStreak(Tessellator tessellator, float x, float y, float z, float length,
                                  float rightX, float rightZ, float halfWidth, float light, float strength) {
        float offsetX = rightX * halfWidth;
        float offsetZ = rightZ * halfWidth;
        float red = 0.62F * light;
        float green = 0.72F * light;
        float blue = 0.92F * light;
        // Fade in from the top so each streak reads as falling motion rather than a bar.
        tessellator.setColorRGBA_F(red, green, blue, 0.0F);
        tessellator.addVertex(x - offsetX, y + length, z - offsetZ);
        tessellator.addVertex(x + offsetX, y + length, z + offsetZ);
        tessellator.setColorRGBA_F(red, green, blue, 0.55F * strength);
        tessellator.addVertex(x + offsetX, y, z + offsetZ);
        tessellator.addVertex(x - offsetX, y, z - offsetZ);
    }

    private static void addFlake(Tessellator tessellator, float x, float y, float z, float rightX, float rightZ,
                                 float halfSize, float light, float strength) {
        float offsetX = rightX * halfSize;
        float offsetZ = rightZ * halfSize;
        float shade = 0.95F * light;
        tessellator.setColorRGBA_F(shade, shade, shade, 0.85F * strength);
        tessellator.addVertex(x - offsetX, y + halfSize, z - offsetZ);
        tessellator.addVertex(x + offsetX, y + halfSize, z + offsetZ);
        tessellator.addVertex(x + offsetX, y - halfSize, z + offsetZ);
        tessellator.addVertex(x - offsetX, y - halfSize, z - offsetZ);
    }

    private static void ensureStreaks(World world, EntityLivingBase camera) {
        int minX;
        int minZ;
        int maxX;
        int maxZ;
        long gridVersion;
        AngelicaPhotoModeRenderGrid.Bounds bounds = AngelicaPhotoModeRenderGrid.get();
        if (bounds != null) {
            minX = bounds.minChunkX << 4;
            minZ = bounds.minChunkZ << 4;
            maxX = (bounds.maxChunkX + 1) << 4;
            maxZ = (bounds.maxChunkZ + 1) << 4;
            gridVersion = bounds.version;
        } else {
            // Without a Celeritas render grid, cover the client render distance around the view.
            int radius = Minecraft.getMinecraft().gameSettings.renderDistanceChunks << 4;
            int centreX = MathHelper.floor_double(camera.posX) >> 4 << 4;
            int centreZ = MathHelper.floor_double(camera.posZ) >> 4 << 4;
            minX = centreX - radius;
            minZ = centreZ - radius;
            maxX = centreX + radius + 16;
            maxZ = centreZ + radius + 16;
            gridVersion = Long.MIN_VALUE + 1;
        }

        long now = world.getTotalWorldTime();
        if (cachedWorld == world && cachedGridVersion == gridVersion
                && cachedMinX == minX && cachedMinZ == minZ && cachedMaxX == maxX && cachedMaxZ == maxZ
                && now < refreshDeadline) {
            return;
        }
        cachedWorld = world;
        cachedGridVersion = gridVersion;
        cachedMinX = minX;
        cachedMinZ = minZ;
        cachedMaxX = maxX;
        cachedMaxZ = maxZ;
        refreshDeadline = now + HEIGHT_REFRESH_TICKS;
        build(world, minX, minZ, maxX, maxZ);
    }

    private static void build(World world, int minX, int minZ, int maxX, int maxZ) {
        long area = (long) (maxX - minX) * (maxZ - minZ);
        float density = Math.min(STREAK_DENSITY, MAX_STREAKS / (float) Math.max(1L, area));
        // One streak per cell at a hashed offset (stratified jitter): even coverage, no grid.
        float cell = (float) (1.0D / Math.sqrt(density));
        int cellsX = Math.max(1, (int) ((maxX - minX) / cell));
        int cellsZ = Math.max(1, (int) ((maxZ - minZ) / cell));
        int capacity = Math.min(MAX_STREAKS, cellsX * cellsZ);
        ensureCapacity(capacity);

        int topY = world.getHeight();
        int count = 0;
        for (int cz = 0; cz < cellsZ && count < capacity; cz++) {
            for (int cx = 0; cx < cellsX && count < capacity; cx++) {
                long hash = mix(((long) (minX / cell + cx) << 32) ^ (long) (minZ / cell + cz) & 0xFFFFFFFFL);
                float x = minX + (cx + unit(hash)) * cell;
                float z = minZ + (cz + unit(hash >>> 16)) * cell;
                int blockX = MathHelper.floor_float(x);
                int blockZ = MathHelper.floor_float(z);
                if (!world.blockExists(blockX, 64, blockZ)) {
                    continue;
                }
                BiomeGenBase biome = world.getBiomeGenForCoords(blockX, blockZ);
                if (biome == null || !biome.canSpawnLightningBolt() && !biome.getEnableSnow()) {
                    continue;
                }
                int ground = world.getPrecipitationHeight(blockX, blockZ);
                if (ground >= topY) {
                    continue;
                }
                streakX[count] = x;
                streakZ[count] = z;
                streakGround[count] = ground;
                streakPhase[count] = unit(hash >>> 32);
                streakLength[count] = 0.9F + 1.6F * unit(hash >>> 40);
                streakSnow[count] = biome.getFloatTemperature(blockX, ground, blockZ) < SNOW_TEMPERATURE;
                float speedJitter = 0.8F + 0.4F * unit(hash >>> 48);
                streakSpeed[count] = (streakSnow[count] ? SNOW_SPEED : RAIN_SPEED) * speedJitter;
                count++;
            }
        }
        // Weaker rain draws only a prefix of the streaks; shuffle so that prefix spans the grid.
        shuffle(count);
        streakCount = count;
    }

    private static void shuffle(int count) {
        long state = 0x9E3779B97F4A7C15L;
        for (int i = count - 1; i > 0; i--) {
            state = mix(state + i);
            int j = (int) ((state >>> 33) % (i + 1));
            swap(i, j);
        }
    }

    private static void swap(int i, int j) {
        float x = streakX[i]; streakX[i] = streakX[j]; streakX[j] = x;
        float z = streakZ[i]; streakZ[i] = streakZ[j]; streakZ[j] = z;
        float g = streakGround[i]; streakGround[i] = streakGround[j]; streakGround[j] = g;
        float p = streakPhase[i]; streakPhase[i] = streakPhase[j]; streakPhase[j] = p;
        float l = streakLength[i]; streakLength[i] = streakLength[j]; streakLength[j] = l;
        float s = streakSpeed[i]; streakSpeed[i] = streakSpeed[j]; streakSpeed[j] = s;
        boolean snow = streakSnow[i]; streakSnow[i] = streakSnow[j]; streakSnow[j] = snow;
    }

    private static void ensureCapacity(int capacity) {
        if (streakX != null && streakX.length >= capacity) {
            return;
        }
        streakX = new float[capacity];
        streakZ = new float[capacity];
        streakGround = new float[capacity];
        streakPhase = new float[capacity];
        streakLength = new float[capacity];
        streakSpeed = new float[capacity];
        streakSnow = new boolean[capacity];
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 33)) * 0xFF51AFD7ED558CCDL;
        value = (value ^ (value >>> 33)) * 0xC4CEB9FE1A85EC53L;
        return value ^ (value >>> 33);
    }

    private static float unit(long bits) {
        return (bits & 0xFFFF) / 65536.0F;
    }

    /** Releases all cached streaks; called when photo mode ends or the world changes. */
    public static void clear() {
        streakX = null;
        streakZ = null;
        streakGround = null;
        streakPhase = null;
        streakLength = null;
        streakSpeed = null;
        streakSnow = null;
        streakCount = 0;
        cachedWorld = null;
        cachedGridVersion = Long.MIN_VALUE;
        refreshDeadline = 0L;
    }
}
