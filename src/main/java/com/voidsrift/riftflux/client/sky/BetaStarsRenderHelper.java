package com.voidsrift.riftflux.client.sky;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.BufferUtils;

import java.nio.DoubleBuffer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class BetaStarsRenderHelper {
    private static final int DEFAULT_STAR_COUNT = 1500;
    private static final float SUNSET_FADE_IN_MAX_BRIGHTNESS = 0.45F;
    private static final float SUNSET_RED_TINT_THRESHOLD = 0.45F;
    private static final long RANDOM_MULTIPLIER = 0x5DEECE66DL;
    private static final long RANDOM_ADDEND = 0xBL;
    private static final long RANDOM_MASK = (1L << 48) - 1L;
    private static boolean renderedThisSkyPass;
    private static boolean betterSkiesReflectionInitialized;
    private static Field betterSkiesLayerTextureField;
    private static Field betterSkiesLayerPropertiesField;
    private static Method propertiesGetResourceMethod;
    private static Method propertiesEntrySetMethod;
    private static StarGeometryCache starGeometryCache;
    private static final boolean ANGELICA_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
    private static final DoubleBuffer STAR_HORIZON_PLANE = BufferUtils.createDoubleBuffer(4);

    private BetaStarsRenderHelper() {
    }

    public static int resolvePreferredStarCount() {
        int configuredCount = ModConfig.betaStarsCount;
        if (configuredCount > 0) {
            return configuredCount;
        }
        return configuredCount == 0 ? 0 : DEFAULT_STAR_COUNT;
    }

    public static boolean shouldRenderBetaStars(Minecraft mc) {
        return shouldRenderBetaStars(mc, 0.0F);
    }

    public static boolean shouldRenderBetaStars(Minecraft mc, float partialTicks) {
        if (!ModConfig.betaStarsEnabled || mc == null || mc.theWorld == null || mc.theWorld.provider == null) {
            return false;
        }
        return !mc.theWorld.provider.hasNoSky;
    }

    public static float computeStarBrightness(Minecraft mc, float partialTicks) {
        if (!shouldRenderBetaStars(mc, partialTicks)) {
            return 0.0F;
        }

        float rainFade = 1.0F - mc.theWorld.getRainStrength(partialTicks);
        float baseBrightness = clamp01(mc.theWorld.getStarBrightness(partialTicks) * rainFade);
        float sunsetFadeIn = computeSunsetFadeInBrightness(mc, partialTicks) * rainFade;
        float brightness = Math.max(baseBrightness, sunsetFadeIn);
        return clamp01(brightness * computeSunsetVisibilityGate(mc, partialTicks));
    }

    public static void renderBetaStars(int starCount, float baseBrightness, float partialTicks) {
        if (starCount <= 0 || baseBrightness <= 0.0F) {
            return;
        }

        long starSeed = resolveStarSeed();
        double sizeMultiplier = Math.max(0.1D, (double) ModConfig.betaStarsSizeMultiplier);
        StarGeometryCache geometry = getStarGeometry(
                starCount,
                starSeed,
                sizeMultiplier,
                ModConfig.betaStarsRandomBlink
        );
        float time = resolveRenderTime(partialTicks);
        int starColor = StarColorEventHelper.resolveCurrentColor(Minecraft.getMinecraft());
        float starRed = (float) (starColor >> 16 & 255) / 255.0F;
        float starGreen = (float) (starColor >> 8 & 255) / 255.0F;
        float starBlue = (float) (starColor & 255) / 255.0F;

        if (ModConfig.enableAngelicaStarBuffers && ANGELICA_LOADED
                && AngelicaStarBufferRenderer.render(geometry, baseBrightness, time, starRed, starGreen, starBlue, partialTicks)) {
            return;
        }
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();

        for (int i = 0; i < geometry.visibleStars; ++i) {
            float blinkFactor = geometry.getBlinkFactor(i, time);
            float starAlpha = clamp01(baseBrightness * blinkFactor);
            if (starAlpha <= 0.003F) {
                continue;
            }
            tessellator.setColorRGBA_F(starRed, starGreen, starBlue, starAlpha);
            int vertexOffset = i * 12;
            for (int vertex = 0; vertex < 12; vertex += 3) {
                tessellator.addVertex(
                        geometry.vertices[vertexOffset + vertex],
                        geometry.vertices[vertexOffset + vertex + 1],
                        geometry.vertices[vertexOffset + vertex + 2]
                );
            }
        }

        tessellator.draw();
    }

    private static StarGeometryCache getStarGeometry(
            int starCount,
            long starSeed,
            double sizeMultiplier,
            boolean randomBlink
    ) {
        StarGeometryCache cached = starGeometryCache;
        if (cached != null && cached.matches(starCount, starSeed, sizeMultiplier, randomBlink)) {
            return cached;
        }

        StarGeometryCache rebuilt = StarGeometryCache.build(starCount, starSeed, sizeMultiplier, randomBlink);
        starGeometryCache = rebuilt;
        return rebuilt;
    }

    private static int skyWorldId;
    private static long skyTick = Long.MIN_VALUE, skyDay;
    private static boolean skyFrozen;

    // The client clock still interpolates 0..1 every tick with daylight cycling disabled.
    // Stabilize only orbital motion. Twinkle uses the independent animation clock.
    public static boolean isSkyClockFrozen(Minecraft mc) {
        int worldId = System.identityHashCode(mc.theWorld);
        long tick = mc.theWorld.getTotalWorldTime();
        if (tick != skyTick || worldId != skyWorldId) {
            long day = mc.theWorld.getWorldTime();
            skyFrozen = worldId == skyWorldId && tick > skyTick && day == skyDay;
            skyTick = tick;
            skyDay = day;
            skyWorldId = worldId;
        }
        return skyFrozen;
    }

    public static void applySunMoonRotation(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }
        GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(mc.theWorld.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);
    }

    public static void undoSunMoonRotation(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }
        GL11.glRotatef(-mc.theWorld.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
    }

    public static void beginSkyRenderPass() {
        beginSkyRenderPass(null, 0.0F);
    }

    public static void beginSkyRenderPass(Minecraft mc, float partialTicks) {
        renderedThisSkyPass = false;
        if (!ModConfig.clipStarsBelowHorizon) {
            return;
        }
        if (mc != null && mc.theWorld != null) {
            // Skip glPushAttrib/glClipPlane/glGetClipPlane/glPopAttrib entirely when stars are invisible (daytime).
            if (ModConfig.betaStarsEnabled) {
                if (resolvePreferredStarCount() <= 0 || computeStarBrightness(mc, partialTicks) <= 0.0F) {
                    return;
                }
            } else {
                float vanillaBrightness = mc.theWorld.getStarBrightness(partialTicks)
                        * (1.0F - mc.theWorld.getRainStrength(partialTicks));
                if (vanillaBrightness <= 0.0F) {
                    return;
                }
            }
        }
        // Capture world up before the sky's celestial rotations. Discard translation so
        // the plane passes through the eye and represents the angular world horizon.
        GL11.glPushAttrib(GL11.GL_TRANSFORM_BIT);
        try {
            STAR_HORIZON_PLANE.put(0, 0.0D).put(1, 1.0D).put(2, 0.0D).put(3, 0.0D);
            GL11.glClipPlane(GL11.GL_CLIP_PLANE0, STAR_HORIZON_PLANE);
            GL11.glGetClipPlane(GL11.GL_CLIP_PLANE0, STAR_HORIZON_PLANE);
            // Stars sit on a radius-100 sphere; offsetting the plane by 100 * sin(angle)
            // moves the cutoff that many degrees below the horizon.
            STAR_HORIZON_PLANE.put(3, 100.0D * Math.sin(Math.toRadians(ModConfig.starHorizonClipDegreesBelow)));
        } finally {
            GL11.glPopAttrib();
        }
    }

    /** The caller preserves enable and transform attributes around the star draw. */
    public static void applyStarHorizonClip() {
        if (!ModConfig.clipStarsBelowHorizon) {
            return;
        }
        int matrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glLoadIdentity();
            GL11.glClipPlane(GL11.GL_CLIP_PLANE0, STAR_HORIZON_PLANE);
        } finally {
            GL11.glPopMatrix();
            GL11.glMatrixMode(matrixMode);
        }
        GL11.glEnable(GL11.GL_CLIP_PLANE0);
    }

    public static boolean hasRenderedThisSkyPass() {
        return renderedThisSkyPass;
    }

    public static void markRenderedThisSkyPass() {
        renderedThisSkyPass = true;
    }

    /** Resource metadata is classified by the layer constructor/reload cache, never on every draw. */
    public static boolean classifyBetterSkiesStarLayer(Object layer) {
        if (layer == null) {
            return false;
        }

        initializeBetterSkiesReflection(layer.getClass());
        if (betterSkiesLayerTextureField == null && betterSkiesLayerPropertiesField == null) {
            return false;
        }

        try {
            if (looksLikeStarResource(stringifyResource(betterSkiesLayerTextureField == null ? null : betterSkiesLayerTextureField.get(layer)))) {
                return true;
            }
            Object properties = betterSkiesLayerPropertiesField == null ? null : betterSkiesLayerPropertiesField.get(layer);
            return properties != null && looksLikeStarProperties(properties);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("BetterSkies layer metadata read failed", failure);
        }
    }

    private static void initializeBetterSkiesReflection(Class<?> layerClass) {
        if (betterSkiesReflectionInitialized) {
            return;
        }
        betterSkiesReflectionInitialized = true;

        try {
            betterSkiesLayerTextureField = layerClass.getDeclaredField("texture");
            betterSkiesLayerTextureField.setAccessible(true);
        } catch (NoSuchFieldException | SecurityException absent) {
            betterSkiesLayerTextureField = null;
        }

        try {
            betterSkiesLayerPropertiesField = layerClass.getDeclaredField("properties");
            betterSkiesLayerPropertiesField.setAccessible(true);
        } catch (NoSuchFieldException | SecurityException absent) {
            betterSkiesLayerPropertiesField = null;
        }

        if (betterSkiesLayerPropertiesField == null) {
            return;
        }

        try {
            Class<?> propertiesClass = betterSkiesLayerPropertiesField.getType();
            propertiesGetResourceMethod = propertiesClass.getMethod("getResource");
            propertiesEntrySetMethod = propertiesClass.getMethod("entrySet");
            propertiesGetResourceMethod.setAccessible(true);
            propertiesEntrySetMethod.setAccessible(true);
        } catch (NoSuchMethodException | SecurityException absent) {
            propertiesGetResourceMethod = null;
            propertiesEntrySetMethod = null;
        }
    }

    private static boolean looksLikeStarProperties(Object properties) {
        if (properties == null) {
            return false;
        }

        try {
            if (looksLikeStarResource(stringifyResource(propertiesGetResourceMethod == null ? null : propertiesGetResourceMethod.invoke(properties)))) {
                return true;
            }
            Object entries = propertiesEntrySetMethod == null ? null : propertiesEntrySetMethod.invoke(properties);
            if (!(entries instanceof Set)) {
                return false;
            }
            for (Object entryObj : (Set<?>) entries) {
                if (!(entryObj instanceof Map.Entry)) {
                    continue;
                }
                Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
                String key = entry.getKey() == null ? "" : entry.getKey().toString().toLowerCase(Locale.ROOT);
                String value = entry.getValue() == null ? "" : entry.getValue().toString();
                if ("source".equals(key) && looksLikeStarResource(value)) {
                    return true;
                }
                if (("texture".equals(key) || "resource".equals(key)) && looksLikeStarResource(value)) {
                    return true;
                }
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("BetterSkies property metadata read failed", failure);
        }

        return false;
    }

    private static boolean looksLikeStarResource(Object resourceObj) {
        String value = stringifyResource(resourceObj);
        if (value == null || value.isEmpty()) {
            return false;
        }
        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.contains("star")
                || normalized.contains("constellation")
                || normalized.contains("starfield");
    }

    private static String stringifyResource(Object resourceObj) {
        if (resourceObj == null) {
            return null;
        }
        if (resourceObj instanceof ResourceLocation) {
            return ((ResourceLocation) resourceObj).toString();
        }
        return resourceObj.toString();
    }

    private static float computeSunsetFadeInBrightness(Minecraft mc, float partialTicks) {
        if (mc == null || mc.theWorld == null || mc.theWorld.provider == null) {
            return 0.0F;
        }

        float timeOfDay = getTimeOfDay(mc, partialTicks);
        int fadeStart = ModConfig.betaStarsSunsetFadeStartTick;
        int fadeEnd = Math.max(fadeStart + 1, ModConfig.betaStarsSunsetFadeEndTick);
        if (timeOfDay < (float) fadeStart || timeOfDay >= (float) fadeEnd) {
            return 0.0F;
        }

        float[] sunrise = mc.theWorld.provider.calcSunriseSunsetColors(
                mc.theWorld.getCelestialAngle(partialTicks),
                partialTicks
        );
        if (sunrise == null || sunrise.length < 4) {
            return 0.0F;
        }

        float redTintFade = clamp01((clamp01(sunrise[3]) - SUNSET_RED_TINT_THRESHOLD) / (1.0F - SUNSET_RED_TINT_THRESHOLD));
        float horizonFade = smoothstep(clamp01((timeOfDay - (float) fadeStart) / (float) (fadeEnd - fadeStart)));
        float fade = redTintFade * horizonFade;
        return fade * fade * SUNSET_FADE_IN_MAX_BRIGHTNESS;
    }

    private static float computeSunsetVisibilityGate(Minecraft mc, float partialTicks) {
        float timeOfDay = getTimeOfDay(mc, partialTicks);
        int fadeStart = ModConfig.betaStarsSunsetFadeStartTick;
        int fadeEnd = Math.max(fadeStart + 1, ModConfig.betaStarsSunsetFadeEndTick);
        if (timeOfDay >= 12000.0F && timeOfDay < (float) fadeStart) {
            return 0.0F;
        }
        if (timeOfDay >= (float) fadeStart && timeOfDay < (float) fadeEnd) {
            return smoothstep(clamp01((timeOfDay - (float) fadeStart) / (float) (fadeEnd - fadeStart)));
        }
        return 1.0F;
    }

    private static float getTimeOfDay(Minecraft mc, float partialTicks) {
        if (mc == null || mc.theWorld == null) {
            return 0.0F;
        }
        float timeOfDay = (float) (mc.theWorld.getWorldTime() % 24000L) + partialTicks;
        if (timeOfDay < 0.0F) {
            timeOfDay += 24000.0F;
        }
        if (timeOfDay >= 24000.0F) {
            timeOfDay -= 24000.0F;
        }
        return timeOfDay;
    }

    private static float resolveRenderTime(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return partialTicks;
        }
        return (float) mc.theWorld.getTotalWorldTime() + partialTicks;
    }

    private static long resolveStarSeed() {
        if (!ModConfig.betaStarsRandomPatternEveryNight) {
            return 10842L;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return 10842L;
        }
        long day = mc.theWorld.getWorldTime() / 24000L;
        return 10842L ^ (day * 341873128712L);
    }


    static final class StarGeometryCache {
        private final int starCount;
        private final long starSeed;
        private final double sizeMultiplier;
        final boolean randomBlink;
        final double[] vertices;
        private final float[] blinkPhase;
        private final float[] blinkBaseSpeed;
        private final float[] blinkShimmerMultiplier;
        private final boolean[] blinkAccent;
        final int visibleStars;
        private final float minSpeed = ModConfig.betaStarsTwinkleMinSpeed;
        private final float maxSpeed = ModConfig.betaStarsTwinkleMaxSpeed;
        private final float floor = Math.min(ModConfig.betaStarsTwinkleMinBrightness, ModConfig.betaStarsTwinkleMaxBrightness);
        private final float span = Math.abs(ModConfig.betaStarsTwinkleMaxBrightness - ModConfig.betaStarsTwinkleMinBrightness);

        private StarGeometryCache(
                int starCount,
                long starSeed,
                double sizeMultiplier,
                boolean randomBlink,
                double[] vertices,
                float[] blinkPhase,
                float[] blinkBaseSpeed,
                float[] blinkShimmerMultiplier,
                boolean[] blinkAccent,
                int visibleStars
        ) {
            this.starCount = starCount;
            this.starSeed = starSeed;
            this.sizeMultiplier = sizeMultiplier;
            this.randomBlink = randomBlink;
            this.vertices = vertices;
            this.blinkPhase = blinkPhase;
            this.blinkBaseSpeed = blinkBaseSpeed;
            this.blinkShimmerMultiplier = blinkShimmerMultiplier;
            this.blinkAccent = blinkAccent;
            this.visibleStars = visibleStars;
        }

        private static StarGeometryCache build(
                int starCount,
                long starSeed,
                double sizeMultiplier,
                boolean randomBlink
        ) {
            double[] vertices = new double[starCount * 12];
            float[] blinkPhase = new float[starCount];
            float[] blinkBaseSpeed = new float[starCount];
            float[] blinkShimmerMultiplier = new float[starCount];
            boolean[] blinkAccent = new boolean[starCount];
            float lower = Math.min(ModConfig.betaStarsTwinkleMinSpeed, ModConfig.betaStarsTwinkleMaxSpeed);
            float spread = Math.abs(ModConfig.betaStarsTwinkleMaxSpeed - ModConfig.betaStarsTwinkleMinSpeed);
            long randomSeed = initialRandomSeed(starSeed);
            int visibleStars = 0;

            for (int i = 0; i < starCount; ++i) {
                randomSeed = nextRandomSeed(randomSeed);
                double d0 = (double) (nextRandomFloat(randomSeed) * 2.0F - 1.0F);
                randomSeed = nextRandomSeed(randomSeed);
                double d1 = (double) (nextRandomFloat(randomSeed) * 2.0F - 1.0F);
                randomSeed = nextRandomSeed(randomSeed);
                double d2 = (double) (nextRandomFloat(randomSeed) * 2.0F - 1.0F);
                randomSeed = nextRandomSeed(randomSeed);
                double d3 = (0.35D + (double) (nextRandomFloat(randomSeed) * 0.25F)) * sizeMultiplier;
                double d4 = d0 * d0 + d1 * d1 + d2 * d2;
                if (d4 >= 1.0D || d4 <= 0.01D) {
                    continue;
                }

                d4 = 1.0D / Math.sqrt(d4);
                d0 *= d4;
                d1 *= d4;
                d2 *= d4;
                double d5 = d0 * 100.0D;
                double d6 = d1 * 100.0D;
                double d7 = d2 * 100.0D;
                double d8 = Math.atan2(d0, d2);
                double d9 = Math.sin(d8);
                double d10 = Math.cos(d8);
                double d11 = Math.atan2(Math.sqrt(d0 * d0 + d2 * d2), d1);
                double d12 = Math.sin(d11);
                double d13 = Math.cos(d11);
                randomSeed = nextRandomSeed(randomSeed);
                long highBits = randomSeed >>> 22;
                randomSeed = nextRandomSeed(randomSeed);
                long lowBits = randomSeed >>> 21;
                double d14 = (((highBits << 27) + lowBits) / (double) (1L << 53)) * Math.PI * 2.0D;
                double d15 = Math.sin(d14);
                double d16 = Math.cos(d14);

                int vertexOffset = visibleStars * 12;
                for (int j = 0; j < 4; ++j) {
                    double d17 = 0.0D;
                    double d18 = (double) ((j & 2) - 1) * d3;
                    double d19 = (double) ((j + 1 & 2) - 1) * d3;
                    double d20 = d18 * d16 - d19 * d15;
                    double d21 = d19 * d16 + d18 * d15;
                    double d22 = d20 * d12 + d17 * d13;
                    double d23 = d17 * d12 - d20 * d13;
                    double d24 = d23 * d9 - d21 * d10;
                    double d25 = d21 * d9 + d23 * d10;
                    int offset = vertexOffset + j * 3;
                    vertices[offset] = d5 + d24;
                    vertices[offset + 1] = d6 + d22;
                    vertices[offset + 2] = d7 + d25;
                }

                if (randomBlink) {
                    randomSeed = nextRandomSeed(randomSeed);
                    blinkPhase[visibleStars] = nextRandomFloat(randomSeed) * ((float) Math.PI * 2.0F);
                    randomSeed = nextRandomSeed(randomSeed);
                    blinkBaseSpeed[visibleStars] = 0.1125F * (lower + nextRandomFloat(randomSeed) * spread);
                    randomSeed = nextRandomSeed(randomSeed);
                    // Retain the old floor draw in the seed sequence so positions stay unchanged.
                    randomSeed = nextRandomSeed(randomSeed);
                    blinkShimmerMultiplier[visibleStars] = 2.1F + nextRandomFloat(randomSeed) * 1.7F;
                    randomSeed = nextRandomSeed(randomSeed);
                    blinkAccent[visibleStars] = nextRandomFloat(randomSeed) < 0.08F;
                }
                ++visibleStars;
            }

            return new StarGeometryCache(
                    starCount,
                    starSeed,
                    sizeMultiplier,
                    randomBlink,
                    vertices,
                    blinkPhase,
                    blinkBaseSpeed,
                    blinkShimmerMultiplier,
                    blinkAccent,
                    visibleStars
            );
        }

        private boolean matches(int starCount, long starSeed, double sizeMultiplier, boolean randomBlink) {
            return this.starCount == starCount
                    && this.starSeed == starSeed
                    && this.sizeMultiplier == sizeMultiplier
                    && this.randomBlink == randomBlink
                    && (!randomBlink || (minSpeed == ModConfig.betaStarsTwinkleMinSpeed
                        && maxSpeed == ModConfig.betaStarsTwinkleMaxSpeed
                        && floor == Math.min(ModConfig.betaStarsTwinkleMinBrightness, ModConfig.betaStarsTwinkleMaxBrightness)
                        && span == Math.abs(ModConfig.betaStarsTwinkleMaxBrightness - ModConfig.betaStarsTwinkleMinBrightness)));
        }

        // Keep range reduction in double so a long-running world retains fractional phase.
        private static final int WAVE_SIZE = 2048;
        private static final float[] WAVE = createWave();

        private static float[] createWave() {
            float[] values = new float[WAVE_SIZE + 1];
            for (int i = 0; i < WAVE_SIZE; i++) {
                values[i] = (float) Math.sin(i * (2.0 * Math.PI / WAVE_SIZE));
            }
            values[WAVE_SIZE] = values[0];
            return values;
        }

        private static float wave(float angle) {
            double position = angle * (WAVE_SIZE / (2.0 * Math.PI));
            long whole = (long) position;
            if (position < whole) whole--;
            int i = (int) whole & (WAVE_SIZE - 1);
            return WAVE[i] + (WAVE[i + 1] - WAVE[i]) * (float) (position - whole);
        }

        float getBlinkFactor(int index, float time) {
            if (!this.randomBlink) {
                return 1.0F;
            }
            if (span == 0.0F) return floor;
            float speed = this.blinkBaseSpeed[index]
                    * Math.max(0.05F, ModConfig.betaStarsTwinkleSpeedMultiplier);
            float phase = this.blinkPhase[index];
            float slowWave = 0.5F + 0.5F * wave(time * speed + phase);
            float shimmerWave = 0.5F + 0.5F * wave(
                    time * speed * this.blinkShimmerMultiplier[index] + phase * 1.73F
            );
            // A trough in either wave used to silence the other one.
            float shimmer = 0.55F * slowWave + 0.45F * shimmerWave;
            if (this.blinkAccent[index]) {
                float accent = 0.5F + 0.5F * wave(time * speed * 2.4F + phase * 2.9F);
                shimmer = Math.max(shimmer, accent * accent);
            }
            return floor + span * clamp01(shimmer);
        }
    }

    private static long initialRandomSeed(long seed) {
        return (seed ^ RANDOM_MULTIPLIER) & RANDOM_MASK;
    }

    private static long nextRandomSeed(long seed) {
        return (seed * RANDOM_MULTIPLIER + RANDOM_ADDEND) & RANDOM_MASK;
    }

    private static float nextRandomFloat(long seed) {
        return (float) (seed >>> 24) / (float) (1 << 24);
    }

    private static float smoothstep(float value) {
        float t = clamp01(value);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float clamp01(float value) {
        if (value < 0.0F) {
            return 0.0F;
        }
        if (value > 1.0F) {
            return 1.0F;
        }
        return value;
    }

}
