package com.voidsrift.riftflux.starsofdeath.client;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.starsofdeath.DeathStar;
import com.voidsrift.riftflux.starsofdeath.StarsOfDeathConfig;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import java.util.ArrayList;
import org.lwjgl.opengl.GL11;

/**
 * Draws the death stars on the celestial sphere right after the sky, in the camera's view without the sun/moon
 * rotation, so they stay fixed above their death points. Port of Where the Sky Remembers' renderer: each star is an
 * 8x8 patch wrapped onto a sphere of radius 100, additively blended, with no depth test.
 */
public final class StarsOfDeathRenderer {
    private static final ResourceLocation STAR_BODY_TEXTURE =
            new ResourceLocation("riftflux", "textures/misc/stars_of_death/latest_death_star.png");
    private static final ResourceLocation STAR_HALO_TEXTURE =
            new ResourceLocation("riftflux", "textures/misc/stars_of_death/latest_death_star_halo.png");
    private static final ResourceLocation OLD_STAR_TEXTURE =
            new ResourceLocation("riftflux", "textures/misc/stars_of_death/old_death_star.png");

    private static final double SPHERE_RADIUS = 100.0D;
    private static final double EPSILON = 1.0E-8D;
    private static final int PATCH_SEGMENTS = 8;
    private static final float OLDEST_OLD_STAR_OPACITY = 0.3F;
    private static final float OLD_STAR_SCALE_FACTOR = 0.140625F;
    /* Texture-space centres of the visible star shapes; the halo is shifted so both centres line up. */
    private static final double MAIN_TEXTURE_CENTER_X = 32.378D;
    private static final double MAIN_TEXTURE_CENTER_Y = 31.313D;
    private static final double HALO_TEXTURE_CENTER_X = 32.449D;
    private static final double HALO_TEXTURE_CENTER_Y = 31.292D;
    private static final double TEXTURE_CANVAS_CENTER = 31.5D;
    private static final double MAIN_TEXTURE_SIZE = 64.0D;

    /* Config revisions start at 1 after the first load, so revision 0 never matches a real answer. */
    private static int cachedDimension;
    private static int cachedRevision;
    private static boolean cachedShows;

    /* Render-thread scratch: direction, right and up axes of the star being drawn. */
    private static double dirX;
    private static double dirY;
    private static double dirZ;
    private static double rightX;
    private static double rightY;
    private static double rightZ;
    private static double upX;
    private static double upY;
    private static double upZ;

    private StarsOfDeathRenderer() {
    }

    /** Called at the end of {@code RenderGlobal.renderSky}, with the camera's sky view matrix current. */
    public static void renderSky(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        WorldClient world = mc.theWorld;
        if (world == null) {
            return;
        }
        // Blacklisted dimensions stop here: one cached comparison per frame, nothing else runs.
        int dimension = world.provider.dimensionId;
        if (!showsInDimension(dimension)) {
            return;
        }
        DeathStar[] stars = StarsOfDeathClientState.starsFor(dimension);
        EntityLivingBase viewer = mc.renderViewEntity;
        if ((stars.length == 0 && StarsOfDeathClientState.fading.isEmpty()) || viewer == null) {
            return;
        }
        double observerX = viewer.prevPosX + (viewer.posX - viewer.prevPosX) * partialTicks;
        double observerZ = viewer.prevPosZ + (viewer.posZ - viewer.prevPosZ) * partialTicks;
        if (IsometricPhotoModeController.instance().isActive()
                || viewer.isPotionActive(Potion.blindness)
                || viewer.isInsideOfMaterial(Material.lava)) {
            return;
        }

        StarsOfDeathShaderPhase.begin();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT
                | GL11.GL_DEPTH_BUFFER_BIT);
        try {
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);

            long now = Minecraft.getSystemTime();
            StarsOfDeathClientState.expireFades(now);
            float baseScale = StarsOfDeathConfig.starScale;
            renderOldStars(mc, stars, dimension, now, observerX, observerZ, baseScale * OLD_STAR_SCALE_FACTOR);
            if (stars.length != 0) {
                renderLatestStar(mc, world, stars[0], observerX, observerZ, baseScale, partialTicks,
                        StarsOfDeathClientState.latestFadeInFactor(dimension, now));
            }
            ArrayList<StarsOfDeathClientState.FadingStar> fading = StarsOfDeathClientState.fading;
            for (int i = 0; i < fading.size(); i++) {
                StarsOfDeathClientState.FadingStar star = fading.get(i);
                if (star.dimension == dimension && star.oldIndex < 0) {
                    renderLatestStar(mc, world, star.star, observerX, observerZ, baseScale, partialTicks,
                            star.factor(now));
                }
            }
        } finally {
            GL11.glPopAttrib();
            StarsOfDeathShaderPhase.end();
        }
    }

    /** Resolved once per dimension change or config reload. */
    private static boolean showsInDimension(int dimension) {
        if (cachedDimension != dimension || cachedRevision != StarsOfDeathConfig.revision) {
            cachedDimension = dimension;
            cachedRevision = StarsOfDeathConfig.revision;
            cachedShows = StarsOfDeathConfig.showsInDimension(dimension);
        }
        return cachedShows;
    }

    /** Live old stars and fading old stars of this dimension share one draw. */
    private static void renderOldStars(Minecraft mc, DeathStar[] stars, int dimension, long now, double observerX,
            double observerZ, float baseScale) {
        if (baseScale <= 0.0F) {
            return;
        }
        int maxOld = Math.max(1, StarsOfDeathConfig.maxOldStars);
        int present = Math.min(Math.max(0, stars.length - 1), maxOld);
        boolean drawing = false;
        for (int index = 0; index < present; index++) {
            drawing = addOldStar(mc, drawing, stars[index + 1], index, maxOld, 1.0F, observerX, observerZ, baseScale);
        }
        ArrayList<StarsOfDeathClientState.FadingStar> fading = StarsOfDeathClientState.fading;
        for (int i = 0; i < fading.size(); i++) {
            StarsOfDeathClientState.FadingStar star = fading.get(i);
            if (star.dimension == dimension && star.oldIndex >= 0) {
                drawing = addOldStar(mc, drawing, star.star, Math.min(star.oldIndex, maxOld - 1), maxOld, star.factor(now),
                        observerX, observerZ, baseScale);
            }
        }
        if (drawing) {
            Tessellator.instance.draw();
        }
    }

    /**
     * Adds one old star to the shared draw, starting it on first use; returns whether the draw is open. Each step back
     * is the same fixed step from {@code NewestOldStarScale} to {@code OldestOldStarScale} (and full to 0.3 opacity),
     * reached at the {@code MaxOldStars}-th older death, however many there are now.
     */
    private static boolean addOldStar(Minecraft mc, boolean drawing, DeathStar star, int index, int maxOld, float fade,
            double observerX, double observerZ, float baseScale) {
        float age = maxOld <= 1 ? 0.0F : Math.min(1.0F, index / (float) (maxOld - 1));
        float opacity = lerp(age, 1.0F, OLDEST_OLD_STAR_OPACITY) * fade;
        if (opacity <= 0.0F) {
            return drawing;
        }
        float scale = lerp(age, StarsOfDeathConfig.newestOldStarScale, StarsOfDeathConfig.oldestOldStarScale);
        Tessellator tessellator = Tessellator.instance;
        if (!drawing) {
            mc.getTextureManager().bindTexture(OLD_STAR_TEXTURE);
            tessellator.startDrawingQuads();
        }
        setDirection(star, observerX, observerZ);
        setRolledAxes(oldStarRoll(star));
        tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, opacity);
        addSphericalPatch(tessellator, baseScale * scale, 0.0D, 0.0D);
        return true;
    }

    private static void renderLatestStar(Minecraft mc, WorldClient world, DeathStar star, double observerX,
            double observerZ, float baseScale, float partialTicks, float fade) {
        if (fade <= 0.0F) {
            return;
        }
        setDirection(star, observerX, observerZ);
        setRolledAxes(StarsOfDeathConfig.starRollDegrees);

        double seconds = (world.getTotalWorldTime() + (double) partialTicks) / 20.0D;
        double speed = StarsOfDeathConfig.pulseSpeed;
        double pulse = Math.sin(seconds * speed) * 0.68D + Math.sin(seconds * speed * 0.43D + 1.7D) * 0.32D;
        float alphaPulse = (float) clamp(1.0D + pulse * StarsOfDeathConfig.pulseStrength * 0.7D, 0.0D, 1.25D);

        float bodyScale = baseScale * StarsOfDeathConfig.coreScale;
        float haloScale = baseScale * StarsOfDeathConfig.haloScale;
        double haloOffsetX = haloCenterOffset(MAIN_TEXTURE_CENTER_X, HALO_TEXTURE_CENTER_X, bodyScale, haloScale);
        double haloOffsetY = -haloCenterOffset(MAIN_TEXTURE_CENTER_Y, HALO_TEXTURE_CENTER_Y, bodyScale, haloScale);

        // Additive blending outputs colour * alpha, so the pulse is folded into alpha to keep the halo tint unclamped.
        float haloAlpha = Math.min(1.0F, StarsOfDeathConfig.haloOpacity * alphaPulse) * fade;
        drawLayer(mc, STAR_HALO_TEXTURE, haloScale, 170.0F / 255.0F, 225.0F / 255.0F, 1.0F, haloAlpha,
                haloOffsetX, haloOffsetY);
        drawLayer(mc, STAR_BODY_TEXTURE, bodyScale, 1.0F, 1.0F, 1.0F, StarsOfDeathConfig.starOpacity * fade,
                0.0D, 0.0D);
    }

    private static void drawLayer(Minecraft mc, ResourceLocation texture, float size, float red, float green,
            float blue, float alpha, double offsetX, double offsetY) {
        if (size <= 0.0F || alpha <= 0.0F) {
            return;
        }
        mc.getTextureManager().bindTexture(texture);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(red, green, blue, alpha);
        addSphericalPatch(tessellator, size, offsetX, offsetY);
        tessellator.draw();
    }

    private static double haloCenterOffset(double mainCenter, double haloCenter, float mainSize, float haloSize) {
        return ((mainCenter - TEXTURE_CANVAS_CENTER) * mainSize - (haloCenter - TEXTURE_CANVAS_CENTER) * haloSize)
                / MAIN_TEXTURE_SIZE;
    }

    /**
     * Points the star from the observer towards the death point: straight overhead when standing on it, sinking
     * towards {@code FarElevationDegrees} above the horizon as the horizontal distance grows.
     */
    private static void setDirection(DeathStar star, double observerX, double observerZ) {
        double dx = star.x - observerX;
        double dz = star.z - observerZ;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal <= EPSILON) {
            dirX = 0.0D;
            dirY = 1.0D;
            dirZ = 0.0D;
            return;
        }
        double maxPolar = Math.PI / 2.0D - Math.toRadians(StarsOfDeathConfig.farElevationDegrees);
        double polar = maxPolar * (2.0D / Math.PI) * Math.atan(horizontal / StarsOfDeathConfig.virtualSkyHeight);
        double horizontalScale = Math.sin(polar) / horizontal;
        dirX = dx * horizontalScale;
        dirY = Math.cos(polar);
        dirZ = dz * horizontalScale;
    }

    /** Tangent axes from rotating the zenith frame onto the direction, then rolled about the direction. */
    private static void setRolledAxes(double rollDegrees) {
        double a = 1.0D / (1.0D + dirY);
        double b = -dirX * dirZ * a;
        double baseRightX = 1.0D - dirX * dirX * a;
        double baseRightY = -dirX;
        double baseRightZ = b;
        double baseUpX = b;
        double baseUpY = -dirZ;
        double baseUpZ = 1.0D - dirZ * dirZ * a;
        double roll = Math.toRadians(rollDegrees);
        double cos = Math.cos(roll);
        double sin = Math.sin(roll);
        rightX = baseRightX * cos + baseUpX * sin;
        rightY = baseRightY * cos + baseUpY * sin;
        rightZ = baseRightZ * cos + baseUpZ * sin;
        upX = baseUpX * cos - baseRightX * sin;
        upY = baseUpY * cos - baseRightY * sin;
        upZ = baseUpZ * cos - baseRightZ * sin;
    }

    private static void addSphericalPatch(Tessellator tessellator, float size, double offsetX, double offsetY) {
        double angularSize = size / SPHERE_RADIUS;
        double angularOffsetX = offsetX / SPHERE_RADIUS;
        double angularOffsetY = offsetY / SPHERE_RADIUS;
        for (int row = 0; row < PATCH_SEGMENTS; row++) {
            double vTop = (double) row / PATCH_SEGMENTS;
            double vBottom = (double) (row + 1) / PATCH_SEGMENTS;
            double angleTop = (0.5D - vTop) * angularSize + angularOffsetY;
            double angleBottom = (0.5D - vBottom) * angularSize + angularOffsetY;
            for (int column = 0; column < PATCH_SEGMENTS; column++) {
                double uLeft = (double) column / PATCH_SEGMENTS;
                double uRight = (double) (column + 1) / PATCH_SEGMENTS;
                double angleLeft = (uLeft - 0.5D) * angularSize + angularOffsetX;
                double angleRight = (uRight - 0.5D) * angularSize + angularOffsetX;
                addSphericalVertex(tessellator, angleLeft, angleBottom, uLeft, vBottom);
                addSphericalVertex(tessellator, angleRight, angleBottom, uRight, vBottom);
                addSphericalVertex(tessellator, angleRight, angleTop, uRight, vTop);
                addSphericalVertex(tessellator, angleLeft, angleTop, uLeft, vTop);
            }
        }
    }

    private static void addSphericalVertex(Tessellator tessellator, double angleX, double angleY, double u, double v) {
        double tangentX = rightX * angleX + upX * angleY;
        double tangentY = rightY * angleX + upY * angleY;
        double tangentZ = rightZ * angleX + upZ * angleY;
        double radius = Math.sqrt(angleX * angleX + angleY * angleY);
        double directionScale;
        double tangentScale;
        if (radius <= EPSILON) {
            directionScale = 1.0D;
            tangentScale = 1.0D;
        } else {
            directionScale = Math.cos(radius);
            tangentScale = Math.sin(radius) / radius;
        }
        tessellator.addVertexWithUV(
                (dirX * directionScale + tangentX * tangentScale) * SPHERE_RADIUS,
                (dirY * directionScale + tangentY * tangentScale) * SPHERE_RADIUS,
                (dirZ * directionScale + tangentZ * tangentScale) * SPHERE_RADIUS,
                u, v);
    }

    /** Stable pseudo-random roll per old star, so each keeps its own orientation. */
    private static double oldStarRoll(DeathStar star) {
        long seed = star.time;
        seed ^= Long.rotateLeft(Double.doubleToLongBits(star.x), 11);
        seed ^= Long.rotateLeft(Double.doubleToLongBits(star.y), 29);
        seed ^= Long.rotateLeft(Double.doubleToLongBits(star.z), 47);
        long mixed = mixSeed(seed);
        return (double) (mixed >>> 11) * 0x1.0p-53 * 360.0D;
    }

    private static long mixSeed(long value) {
        value ^= value >>> 33;
        value *= 0xff51afd7ed558ccdL;
        value ^= value >>> 33;
        value *= 0xc4ceb9fe1a85ec53L;
        return value ^ value >>> 33;
    }

    private static float lerp(float progress, float from, float to) {
        return from + progress * (to - from);
    }

    private static double clamp(double value, double min, double max) {
        return value < min ? min : value > max ? max : value;
    }
}
