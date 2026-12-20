package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.client.sky.CelestialFogEventClientState;
import com.voidsrift.riftflux.client.sky.FogStateCompat;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.mixin.accessor.MinecraftAccessor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.nio.FloatBuffer;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.BufferUtils;

/** Native 1.7.10 adaptation of Misty World's advanced fog renderer, without fog damage. */
public final class MistRenderer implements IResourceManagerReloadListener {
    private static final float TOP_TRANSITION_FADE_DEPTH = 3.4F;
    private static final float TOP_TRANSITION_HANDOFF_DEPTH = 4.0F;
    private static final float WALL_ENTRY_START_DEPTH = 2.4F;
    private static final float WALL_ENTRY_END_DEPTH = 3.4F;
    private static final int GL_FOG_DISTANCE_MODE_NV = 34138;
    private static final int GL_EYE_RADIAL_NV = 34139;
    // World-last fishing spots and custom entity/TESR renderers do not inherit the
    // terrain pass's fog setup. Their shader path supplies the same radial distance,
    // so the normal object path uses the terrain density exactly.
    private static final float OBJECT_FOG_DENSITY_SCALE = 1.0F;
    private static final String HAT_ENTITY_CLASS = "hats.common.entity.EntityHat";
    /** Internal shader marker only; Hat pixel alpha is never replaced with this value. */
    private static final float HAT_FOG_MARKER_ALPHA = 0.5F;
    private static final int WALL_ATTRIB_BITS =
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                    | GL11.GL_POLYGON_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_TEXTURE_BIT
                    | GL11.GL_CURRENT_BIT | GL11.GL_FOG_BIT;
    private static final int VOLUME_FAST_ATTRIB_BITS =
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                    | GL11.GL_POLYGON_BIT | GL11.GL_SCISSOR_BIT;
    private static int wallCylinderList;
    private static final int CLIENT_ALL_ATTRIB_BITS = -1;
    private static final int WALL_SIDES = 16;
    private static final double[] WALL_X = new double[WALL_SIDES];
    private static final double[] WALL_Z = new double[WALL_SIDES];
    static {
        for (int side = 0; side < WALL_SIDES; side++) {
            double angle = Math.PI - Math.PI / WALL_SIDES - side * (Math.PI * 2.0D / WALL_SIDES);
            WALL_X[side] = Math.cos(angle);
            WALL_Z[side] = Math.sin(angle);
        }
    }
    private static final FloatBuffer FOG_COLOR_BUFFER = BufferUtils.createFloatBuffer(4);
    private static float lastFogR = Float.NaN, lastFogG, lastFogB, lastFogA;
    private static final java.nio.IntBuffer WATER_VIEWPORT_BUFFER = BufferUtils.createIntBuffer(16);
    private static final MistAppearance appearance = new MistAppearance();
    private static WorldClient transitionWorld;
    private static double transitionEyeY = Double.NaN;
    private static boolean topTransitionEntering;
    private static boolean topTransitionDirectionKnown;
    private static boolean worldRenderPass;
    /** Stays open through EntityRenderer.renderWorld RETURN so post-hand PostProcessRenderer reuses frame caches. */
    private static boolean frameCacheOpen;
    /** Cached per-frame result of active(mc.theWorld, mc.renderViewEntity) during worldRenderPass. */
    private static boolean worldRenderMistActive;
    private static int worldRenderMistRevision = Integer.MIN_VALUE;
    private static boolean frameActiveValid;
    private static WorldClient frameActiveWorld;
    private static EntityLivingBase frameActiveView;
    private static int frameActiveRevision = Integer.MIN_VALUE;
    private static boolean frameActiveValue;
    private static boolean frameOnsetValid;
    private static WorldClient frameOnsetWorld;
    private static int frameOnsetRevision = Integer.MIN_VALUE;
    private static float frameOnsetPartial;
    private static float frameOnsetValue;
    private static boolean frameWaterValid;
    private static WorldClient frameWaterWorld;
    private static EntityLivingBase frameWaterView;
    private static float frameWaterPartial;
    private static boolean frameWaterValue;
    /** Set only by fog application; consumed at the world-to-hand boundary. */
    private static boolean worldFogChanged;
    /** Per-object origin fog mode used by Angelica's FFP shader path. */
    private static boolean objectFogUniform;
    private static WorldClient onsetWorld;
    private static boolean onsetActive;
    private static double onsetStart;
    private static float onsetRed, onsetGreen, onsetBlue;
    private static boolean onsetColorKnown;
    private static float horizonRed, horizonGreen, horizonBlue;
    private static boolean horizonColorKnown;
    private static final net.minecraft.util.Vec3 onsetPalette =
            net.minecraft.util.Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private static final net.minecraft.util.Vec3 celestialMistFloor =
            net.minecraft.util.Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);

    /** One deadline per event; repeated render consumers do not advance a counter. */
    private static float onsetStrength(WorldClient world, float partialTicks) {
        if (world == null) return 0.0F;
        float pt = renderPartialTicks(partialTicks);
        int rev = CelestialFogEventClientState.getRevision();
        if (frameCacheOpen && frameOnsetValid && frameOnsetWorld == world
                && frameOnsetRevision == rev && frameOnsetPartial == pt) {
            return frameOnsetValue;
        }
        boolean enabled = CelestialFogEventClientState.isMistActive(world);
        double now = world.getTotalWorldTime() + pt;
        if (onsetWorld != world || onsetActive != enabled) {
            onsetWorld = world;
            onsetActive = enabled;
            onsetStart = now;
            onsetColorKnown = false;
        }
        float result;
        if (!enabled) {
            result = 0.0F;
        } else if (MistConfig.transitionInSeconds <= 0.0F) {
            result = 1.0F;
        } else {
            float t = MathHelper.clamp_float((float)((now - onsetStart) / (MistConfig.transitionInSeconds * 20.0D)), 0.0F, 1.0F);
            result = t * t * (3.0F - 2.0F * t);
        }
        if (frameCacheOpen) {
            frameOnsetWorld = world;
            frameOnsetRevision = rev;
            frameOnsetPartial = pt;
            frameOnsetValue = result;
            frameOnsetValid = true;
        }
        return result;
    }
    private static boolean additiveObjectFog;
    private static boolean preserveObjectFogAlpha;
    private static boolean specialObjectFog;

    public static boolean preservesObjectFogAlpha() {
        return objectFogUniform && preserveObjectFogAlpha;
    }

    /** Single-field check for ModelPartBatcher hot paths. */
    public static boolean hasSpecialObjectFog() {
        return specialObjectFog;
    }
    /** Resolved only by actual world rendering, after FML has populated its mod list.
     * MistRenderer itself is also reached by Angelica's pre-FML shader warmup. */
    private static final class AdditiveFogBackend {
        private static final boolean ANGELICA_LOADED =
                com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
        private static final boolean BEDDIUM_LOADED =
                com.voidsrift.riftflux.util.ModPresence.isLoaded("beddium");
    }

    public static boolean usesAdditiveObjectFog() {
        return objectFogUniform && additiveObjectFog;
    }
    private static final MistShader shader = new MistShader();
    private static final MistShader batchShader = new MistShader("fog_batch");
    private static final MistShader emptyLightShader = new MistShader("fog", true);
    private static final MistShader emptyLightBatchShader = new MistShader("fog_batch", true);
    private static final MistShader halfShader = new MistShader("fog", false, true);
    private static final MistShader halfBatchShader = new MistShader("fog_batch", false, true);
    private static final MistShader halfEmptyShader = new MistShader("fog", true, true);
    private static final MistShader halfEmptyBatchShader = new MistShader("fog_batch", true, true);
    private static final MistRoofTarget roofTarget = new MistRoofTarget();
    private static final MistSinglePassRoof singlePassRoof = new MistSinglePassRoof();
    private static final MistFastVolumetricRoof fastVolumetricRoof = new MistFastVolumetricRoof();
    private static boolean batchRoofUsed;
    private static final MistShader translucentShader = new MistShader("water_fog");

    /** Fixed-function fog preserves surface alpha, exposing the unfogged background
     * through distant water. Fog the vanilla translucent surface toward opaque mist.
     * Optimized terrain renderers and existing shader owners retain their own pipelines. */
    public static boolean beginTranslucentFog(float partialTicks) {
        if (AdditiveFogBackend.ANGELICA_LOADED || AdditiveFogBackend.BEDDIUM_LOADED) return false;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || density(mc.theWorld, mc.renderViewEntity, partialTicks) <= 0.0F) return false;
        if (GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM) != 0) return false;
        translucentShader.bind();
        translucentShader.value("fog_density", density(mc.theWorld, mc.renderViewEntity, partialTicks));
        translucentShader.integer("fog_mode", appearance.exponentialSquared ? 1 : 0);
        translucentShader.color("fog_color", appearance.fog);
        WATER_VIEWPORT_BUFFER.clear();
        GL11.glGetInteger(GL11.GL_VIEWPORT, WATER_VIEWPORT_BUFFER);
        translucentShader.pair("viewport_origin", WATER_VIEWPORT_BUFFER.get(0), WATER_VIEWPORT_BUFFER.get(1));
        translucentShader.pair("viewport_size", WATER_VIEWPORT_BUFFER.get(2), WATER_VIEWPORT_BUFFER.get(3));
        return true;
    }

    public static void endTranslucentFog() {
        GL20.glUseProgram(0);
    }
    private static final MistLightTexture lightTexture = new MistLightTexture();

    private static boolean active(WorldClient world, EntityLivingBase view) {
        if (world == null || view == null) {
            return false;
        }
        int rev = CelestialFogEventClientState.getRevision();
        if (frameCacheOpen && frameActiveValid && frameActiveWorld == world
                && frameActiveView == view && frameActiveRevision == rev) {
            return frameActiveValue;
        }
        onsetStrength(world, 0.0F);
        boolean result = CelestialFogEventClientState.isMistActive(world)
                && !IsometricPhotoModeController.instance().isActive()
                && !view.isPotionActive(Potion.blindness)
                && !view.isInsideOfMaterial(Material.lava);
        if (frameCacheOpen) {
            frameActiveWorld = world;
            frameActiveView = view;
            frameActiveRevision = rev;
            frameActiveValue = result;
            frameActiveValid = true;
        }
        return result;
    }

    static int getMistHeightForRender(WorldClient world) {
        return CelestialFogEventClientState.getMistHeight(world);
    }

    /** Smooth 0 -> 1 upper-entry blend across [0, TOP_TRANSITION_FADE_DEPTH], scaled by onset. */
    private static float upperEntrySmooth(WorldClient world, float partialTicks) {
        float strength = onsetStrength(world, partialTicks);
        if (strength <= 0.0F || appearance.depth <= 0.0F) return 0.0F;
        if (appearance.depth >= TOP_TRANSITION_FADE_DEPTH) return strength;
        float t = MathHelper.clamp_float(appearance.depth / TOP_TRANSITION_FADE_DEPTH, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t) * strength;
    }

    /** Smooth 0 -> 1 fog colour blend across the upper ceiling entry [0, 3.4], matching the cover curve. */
    private static float fogBlend(WorldClient world, EntityLivingBase view, float partialTicks) {
        float strength = onsetStrength(world, partialTicks);
        if (strength <= 0.0F) return 0.0F;
        if (appearance.depth >= TOP_TRANSITION_FADE_DEPTH || isWaterView(world, view, partialTicks)) {
            return strength;
        }
        return upperEntrySmooth(world, partialTicks);
    }

    /** Target colour for terrain/sky fog and bloom masking: avoids cyan getFogUpColor during upper entry. */
    private static net.minecraft.util.Vec3 terrainFogTarget() {
        return (appearance.depth < TOP_TRANSITION_HANDOFF_DEPTH && appearance.border != null)
                ? appearance.border : appearance.fog;
    }

    private static boolean isAnalyticFastRoof() {
        return fastVolumetricRoof.isSupported();
    }

    /** Non-zero while entering the upper Mist ceiling (0 < depth < 3.4) to smoothly shrink linear fog before EXP handoff. */
    public static float entryLinearFogShrink(WorldClient world, EntityLivingBase view, float partialTicks) {
        if (isAnalyticFastRoof() || !active(world, view)) return 0.0F;
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(world, view, partialTicks);
        if (appearance.depth <= 0.0F || appearance.depth >= TOP_TRANSITION_FADE_DEPTH
                || isWaterView(world, view, partialTicks)) {
            return 0.0F;
        }
        return upperEntrySmooth(world, partialTicks);
    }

    /** Active GL_EXP Mist density (non-zero once inside the opaque ceiling band or underwater). */
    public static float density(WorldClient world, EntityLivingBase view, float partialTicks) {
        // All mist components follow the synchronized event switch immediately.
        if (!active(world, view)) return 0;
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(world, view, partialTicks);
        float threshold = isAnalyticFastRoof() ? MistFastVolumetricRoof.SLAB_THICKNESS : TOP_TRANSITION_FADE_DEPTH;
        boolean inside = isAnalyticFastRoof() ? (appearance.depth > threshold) : (appearance.depth >= threshold);
        return inside || isWaterView(world, view, partialTicks)
                ? appearance.density * onsetStrength(world, partialTicks) : 0.0F;
    }

    /**
     * Post-process bloom-mask fog parameter:
     * on the analytic fast roof, smoothly ramps positive radial GL_EXP density across [0, 8]
     * from 0 to 0.08 so close blocks keep bloom while distant mist horizon stays clean;
     * on the legacy path, positive once inside or negative (-coverAlpha) during upper entry.
     */
    public static float postProcessFogParam(WorldClient world, EntityLivingBase view, float partialTicks) {
        if (!active(world, view)) return 0.0F;
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(world, view, partialTicks);
        float strength = onsetStrength(world, partialTicks);
        if (isAnalyticFastRoof()) {
            if (appearance.depth > MistFastVolumetricRoof.SLAB_THICKNESS || isWaterView(world, view, partialTicks)) {
                return appearance.density * strength;
            }
            if (appearance.depth <= 0.0F) return 0.0F;
            return MistFastVolumetricRoof.INTERIOR_DENSITY
                    * (appearance.depth / MistFastVolumetricRoof.SLAB_THICKNESS) * strength;
        }
        if (appearance.depth >= TOP_TRANSITION_FADE_DEPTH || isWaterView(world, view, partialTicks)) {
            return appearance.density * strength;
        }
        if (appearance.depth <= 0.0F) return 0.0F;
        return -upperEntrySmooth(world, partialTicks);
    }

    /** Peak Mist albedo subtracted from combined-sky star bloom so night Mist never blooms like a star. */
    public static net.minecraft.util.Vec3 celestialMistAlbedoFloor(WorldClient world, float partialTicks) {
        float strength = onsetStrength(world, partialTicks);
        if (strength <= 0.0F || appearance.analyticBot == null) {
            celestialMistFloor.xCoord = 0.0D;
            celestialMistFloor.yCoord = 0.0D;
            celestialMistFloor.zCoord = 0.0D;
            return celestialMistFloor;
        }
        double r = appearance.analyticBot.xCoord;
        double g = appearance.analyticBot.yCoord;
        double b = appearance.analyticBot.zCoord;
        if (appearance.analyticTop != null) {
            r = Math.max(r, appearance.analyticTop.xCoord);
            g = Math.max(g, appearance.analyticTop.yCoord);
            b = Math.max(b, appearance.analyticTop.zCoord);
        }
        if (appearance.analyticMid != null) {
            r = Math.max(r, appearance.analyticMid.xCoord);
            g = Math.max(g, appearance.analyticMid.yCoord);
            b = Math.max(b, appearance.analyticMid.zCoord);
        }
        double pad = 0.025D * strength;
        celestialMistFloor.xCoord = Math.min(1.0D, r * strength + pad);
        celestialMistFloor.yCoord = Math.min(1.0D, g * strength + pad);
        celestialMistFloor.zCoord = Math.min(1.0D, b * strength + pad);
        return celestialMistFloor;
    }

    /** Palette from the most recent density sample, shared with bloom extraction. */
    public static net.minecraft.util.Vec3 currentFogColor() {
        Minecraft mc = Minecraft.getMinecraft();
        float strength = (mc != null && mc.theWorld != null)
                ? onsetStrength(mc.theWorld, 0.0F) : 1.0F;
        net.minecraft.util.Vec3 base = (isAnalyticFastRoof() && appearance.analyticBot != null)
                ? appearance.analyticBot : terrainFogTarget();
        return onsetPalette(base, strength);
    }

    public static boolean currentFogIsExponentialSquared() {
        return appearance.exponentialSquared;
    }

    /** True while this client world is inside an active mist event. */
    public static boolean isMistActive(World world) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(world instanceof WorldClient) || mc == null || mc.theWorld != world
                || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        return active((WorldClient) world, (EntityLivingBase) mc.renderViewEntity);
    }

    private static boolean isWaterView(WorldClient world, EntityLivingBase view, float partialTicks) {
        if (world == null || view == null) {
            return false;
        }
        float pt = renderPartialTicks(partialTicks);
        if (frameCacheOpen && frameWaterValid && frameWaterWorld == world
                && frameWaterView == view && frameWaterPartial == pt) {
            return frameWaterValue;
        }
        boolean result;
        if (view.isInsideOfMaterial(Material.water)) {
            result = true;
        } else {
            net.minecraft.block.Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, pt);
            result = block != null && block.getMaterial() == Material.water;
        }
        if (frameCacheOpen) {
            frameWaterWorld = world;
            frameWaterView = view;
            frameWaterPartial = pt;
            frameWaterValue = result;
            frameWaterValid = true;
        }
        return result;
    }

    public static boolean applyFog(WorldClient world, EntityLivingBase view, float partialTicks) {
        partialTicks = renderPartialTicks(partialTicks);
        if (!active(world, view)) return false;
        appearance.update(world, view, partialTicks);
        boolean belowRoof = isAnalyticFastRoof()
                ? (appearance.depth > MistFastVolumetricRoof.SLAB_THICKNESS)
                : (appearance.depth >= TOP_TRANSITION_FADE_DEPTH);
        if (!belowRoof && !isWaterView(world, view, partialTicks)) {
            return false;
        }
        float mistDensity = appearance.density * onsetStrength(world, partialTicks);
        if (mistDensity <= 0.0F) return false;
        // The event owns both density and colour while it is active. Leaving vanilla's
        // water colour here makes the underwater cloud/terrain pass blue and lets that
        // blue layer reach the world edge instead of being absorbed by the white mist.
        setFixedFogColor();
        // Vanilla's default is eye-plane Z distance, which makes an object fade at a
        // different range depending on where it sits in the screen. Misty World uses
        // radial eye distance; reassert it here because optimized renderers can reset it.
        FogStateCompat.fogi(GL_FOG_DISTANCE_MODE_NV, GL_EYE_RADIAL_NV);
        FogStateCompat.fogi(GL11.GL_FOG_MODE, appearance.exponentialSquared ? GL11.GL_EXP2 : GL11.GL_EXP);
        FogStateCompat.fogf(GL11.GL_FOG_DENSITY, mistDensity);
        // Leave radial mode as the final fog parameter. Some optimized renderers reapply
        // their mode/density state while entering the object pass.
        FogStateCompat.fogi(GL_FOG_DISTANCE_MODE_NV, GL_EYE_RADIAL_NV);
        // Optimized renderers can leave fixed-function fog disabled between sky and terrain
        // passes. Misty World relies on this pass to hide geometry outside its horizontal layers.
        FogStateCompat.enableFog();
        worldFogChanged = true;
        return true;
    }

    private static void clearFrameCaches() {
        frameActiveValid = false;
        frameActiveWorld = null;
        frameActiveView = null;
        frameOnsetValid = false;
        frameOnsetWorld = null;
        frameWaterValid = false;
        frameWaterWorld = null;
        frameWaterView = null;
    }

    /** True while EntityRenderer is traversing the world, including RenderWorldLast. */
    public static boolean isWorldRenderPass() {
        return worldRenderPass;
    }

    /** True while EntityRenderer is traversing the world, including RenderWorldLast. */
    public static void beginWorldRender() {
        clearFrameCaches();
        appearance.beginFrame();
        clearObjectFog();
        frameCacheOpen = true;
        worldRenderPass = true;
        objectFogUniform = false;
        refreshWorldRenderMistActive();
    }

    /** Stop object fog before the first-person hand and all HUD/GUI rendering. */
    public static void endWorldRender() {
        clearObjectFog();
        worldRenderPass = false;
        worldRenderMistActive = false;
        objectFogUniform = false;
    }

    /** Close per-frame caches at EntityRenderer.renderWorld RETURN after post-hand PostProcessRenderer. */
    public static void endRenderFrame() {
        endWorldRender();
        frameCacheOpen = false;
        clearFrameCaches();
        appearance.endFrame();
    }

    private static void refreshWorldRenderMistActive() {
        Minecraft mc = Minecraft.getMinecraft();
        worldRenderMistRevision = CelestialFogEventClientState.getRevision();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            worldRenderMistActive = false;
            return;
        }
        worldRenderMistActive = active(mc.theWorld, (EntityLivingBase) mc.renderViewEntity);
    }

    /**
     * Angelica's FFP shader generator reads this state while selecting each vertex variant.
     * Keep its fog coordinate radial only during an active Mist world pass; GUI and normal
     * non-Mist rendering retain Angelica's original distance mode.
     */
    public static boolean shouldUseRadialFog() {
        if (!worldRenderPass) {
            return false;
        }
        if (worldRenderMistRevision != CelestialFogEventClientState.getRevision()) {
            refreshWorldRenderMistActive();
        }
        return worldRenderMistActive;
    }

    /** Returns Angelica's fog distance mode, including RiftFlux's per-object mode 3. */
    public static int fogDistanceMode() {
        // Object rendering already passed the world/mist checks in applyObjectFog().
        // Do not repeat those checks here: Angelica asks for the key while it is
        // committing the draw, and camera/world state can legitimately differ at
        // that point (nested renderers, view changes, or a custom renderer). The
        // active object window itself is the authoritative scope for mode 3.
        if (objectFogUniform) {
            return 3;
        }
        if (!shouldUseRadialFog()) {
            return -1;
        }
        return 0;
    }

    /** True while an entity/TESR shader should use the object fog variant. */
    public static boolean usesUniformObjectFog() {
        return objectFogUniform;
    }


    /**
     * Reapply mist fog immediately before a custom entity/TESR/world-last object draw.
     *
     * RenderManager is also used by inventory screens for the player preview. The
     * world-pass gate is deliberate: it keeps this hook out of those GUI model draws,
     * which was the source of the previous GUI fog/state leak.
     */
    public static boolean applyObjectFog(float partialTicks) {
        objectFogUniform = false;
        preserveObjectFogAlpha = false;
        if (!worldRenderPass) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        WorldClient world = mc.theWorld;
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(world, view)) {
            return false;
        }
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(world, view, partialTicks);
        boolean belowRoof = isAnalyticFastRoof()
                ? (appearance.depth > MistFastVolumetricRoof.SLAB_THICKNESS)
                : (appearance.depth >= TOP_TRANSITION_FADE_DEPTH);
        if (!belowRoof && !isWaterView(world, view, partialTicks)) {
            return false;
        }

        // Object renders use the same event colour as terrain, including when the camera
        // is submerged; vanilla water fog otherwise leaves mobs/TESRs blue on top of mist.
        setFixedFogColor();
        FogStateCompat.fogi(GL11.GL_FOG_MODE,
                appearance.exponentialSquared ? GL11.GL_EXP2 : GL11.GL_EXP);
        float objectDensity = appearance.density * onsetStrength(world, partialTicks) * OBJECT_FOG_DENSITY_SCALE;
        FogStateCompat.fogf(GL11.GL_FOG_DENSITY, objectDensity);
        FogStateCompat.fogi(GL_FOG_DISTANCE_MODE_NV, GL_EYE_RADIAL_NV);
        FogStateCompat.enableFog();
        worldFogChanged = true;
        return true;
    }

    /**
     * Apply object fog and select the object shader variant. The shader evaluates the
     * radial distance from the camera at each fragment; no per-object GL fog endpoint
     * mutation is needed.
     */
    public static boolean applyObjectFog(float partialTicks, double relativeX,
            double relativeY, double relativeZ) {
        if (!applyObjectFog(partialTicks)) {
            return false;
        }
        // Keep the overload used by entity/TESR/fishing hooks. The relative origin is
        // intentionally not converted into GL_FOG_START/END: doing that made the
        // fixed-function state vary between object draws and reintroduced screen-edge
        // brightness through cached shader variants.
        objectFogUniform = true;
        specialObjectFog = additiveObjectFog || preserveObjectFogAlpha;
        return true;
    }

    /** Apply the shared object fog while preserving Hats' own texture alpha. */
    public static boolean applyObjectFog(float partialTicks, Entity entity, double relativeX,
            double relativeY, double relativeZ) {
        if (!applyObjectFog(partialTicks)) {
            return false;
        }
        if (entity != null && HAT_ENTITY_CLASS.equals(entity.getClass().getName())) {
            // Angelica captures this semantic in the draw key. Global fog alpha
            // changes flush the entity batch even when RGB remains identical.
            if (AdditiveFogBackend.ANGELICA_LOADED) {
                preserveObjectFogAlpha = true;
            } else {
                setFixedFogColor(HAT_FOG_MARKER_ALPHA);
            }
        }
        objectFogUniform = true;
        specialObjectFog = additiveObjectFog || preserveObjectFogAlpha;
        return true;
    }

    /** End one entity/TESR object draw. */
    public static void clearObjectFog() {
        objectFogUniform = false;
        additiveObjectFog = false;
        preserveObjectFogAlpha = false;
        specialObjectFog = false;
    }

    /** Additive eye textures must fade toward black, not add the mist color to the body. */
    public static boolean beginAdditiveObjectFog() {
        if (!objectFogUniform) {
            return false;
        }
        if (AdditiveFogBackend.ANGELICA_LOADED) {
            additiveObjectFog = true;
            specialObjectFog = true;
            return true;
        }
        FOG_COLOR_BUFFER.clear();
        FOG_COLOR_BUFFER.put(0.0F).put(0.0F).put(0.0F).put(1.0F).flip();
        FogStateCompat.fog(GL11.GL_FOG_COLOR, FOG_COLOR_BUFFER);
        return true;
    }

    /** Restore ordinary surface fog after the additive eye pass. */
    public static void endAdditiveObjectFog() {
        if (AdditiveFogBackend.ANGELICA_LOADED) {
            additiveObjectFog = false;
            specialObjectFog = objectFogUniform && preserveObjectFogAlpha;
            return;
        }
        setFixedFogColor();
    }

    /** Only mist-owned fog changes need cleanup at the world-to-hand boundary. */
    public static void finishWorldRender() {
        endWorldRender();
        if (!worldFogChanged) return;
        worldFogChanged = false;
        FogStateCompat.disableFog();
    }

    /** Called only after an actual deferred weather draw, whose attribute scope restored other state. */
    public static void finishDeferredWeatherRender() {
        worldFogChanged = false;
        FogStateCompat.disableFog();
    }
    private static void setFixedFogColor() {
        setFixedFogColor(terrainFogTarget(), 1.0F);
    }

    private static void setFixedFogColor(float alpha) {
        setFixedFogColor(terrainFogTarget(), alpha);
    }

    private static void setFixedFogColor(net.minecraft.util.Vec3 color) {
        setFixedFogColor(color, 1.0F);
    }

    private static void setFixedFogColor(net.minecraft.util.Vec3 color, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        float strength = (mc != null && mc.theWorld != null && mc.renderViewEntity instanceof EntityLivingBase)
                ? fogBlend(mc.theWorld, (EntityLivingBase) mc.renderViewEntity, 0.0F)
                : onsetStrength(mc == null ? null : mc.theWorld, 0.0F);
        float r = onsetColorKnown ? onsetRed + ((float)color.xCoord - onsetRed) * strength : (float)color.xCoord;
        float g = onsetColorKnown ? onsetGreen + ((float)color.yCoord - onsetGreen) * strength : (float)color.yCoord;
        float b = onsetColorKnown ? onsetBlue + ((float)color.zCoord - onsetBlue) * strength : (float)color.zCoord;
        if (r != lastFogR || g != lastFogG || b != lastFogB || alpha != lastFogA) {
            FOG_COLOR_BUFFER.clear();
            FOG_COLOR_BUFFER.put(r).put(g).put(b).put(alpha).flip();
            lastFogR = r;
            lastFogG = g;
            lastFogB = b;
            lastFogA = alpha;
        } else {
            FOG_COLOR_BUFFER.rewind();
        }
        FogStateCompat.fog(GL11.GL_FOG_COLOR, FOG_COLOR_BUFFER);
    }

    /** Track camera direction only to choose the top-entry presentation; geometry stays world-pinned. */
    private static void updateTopTransitionDirection(WorldClient world, EntityLivingBase view,
            float partialTicks) {
        double eyeY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks + view.getEyeHeight();
        if (transitionWorld != world || Double.isNaN(transitionEyeY)) {
            transitionWorld = world;
            transitionEyeY = eyeY;
            topTransitionEntering = false;
            topTransitionDirectionKnown = false;
            return;
        }
        if (eyeY < transitionEyeY - 0.0005D) {
            topTransitionEntering = true;
            topTransitionDirectionKnown = true;
        } else if (eyeY > transitionEyeY + 0.0005D) {
            topTransitionEntering = false;
            topTransitionDirectionKnown = true;
        }
        transitionEyeY = eyeY;
    }

    private static void resetTopTransitionDirection() {
        transitionWorld = null;
        transitionEyeY = Double.NaN;
        topTransitionEntering = false;
        topTransitionDirectionKnown = false;
    }

    /** Sky-dome tint override: only once inside the opaque Mist ceiling (depth >= 3.4) or underwater. */
    public static float[] color(WorldClient world, EntityLivingBase view, float partialTicks, float red, float green, float blue) {
        partialTicks = renderPartialTicks(partialTicks);
        if (density(world, view, partialTicks) == 0.0F) return null;
        float strength = onsetStrength(world, partialTicks);
        net.minecraft.util.Vec3 target = terrainFogTarget();
        return new float[] {
                red + ((float)target.xCoord - red) * strength,
                green + ((float)target.yCoord - green) * strength,
                blue + ((float)target.zCoord - blue) * strength
        };
    }

    /** Terrain/clear-color fog blend: smoothly blends across [0, 3.4] on legacy path, or active below depth > 8 on analytic path. */
    public static float[] blendEntryFogColor(WorldClient world, EntityLivingBase view, float partialTicks,
            float red, float green, float blue) {
        partialTicks = renderPartialTicks(partialTicks);
        if (!active(world, view)) return null;
        appearance.update(world, view, partialTicks);
        if (isAnalyticFastRoof() && appearance.depth <= MistFastVolumetricRoof.SLAB_THICKNESS
                && !isWaterView(world, view, partialTicks)) {
            return null;
        }
        float blend = fogBlend(world, view, partialTicks);
        if (blend <= 0.0F) return null;
        net.minecraft.util.Vec3 target = terrainFogTarget();
        return new float[] {
                red + ((float)target.xCoord - red) * blend,
                green + ((float)target.yCoord - green) * blend,
                blue + ((float)target.zCoord - blue) * blend
        };
    }

    /** Capture only EntityRenderer's unfaded fog, never a sky/horizon draw's tint. */
    public static float[] fogColor(WorldClient world, EntityLivingBase view, float partialTicks,
            float red, float green, float blue) {
        horizonRed = red;
        horizonGreen = green;
        horizonBlue = blue;
        horizonColorKnown = true;
        float[] result = blendEntryFogColor(world, view, partialTicks, red, green, blue);
        if (result != null) {
            onsetRed = red;
            onsetGreen = green;
            onsetBlue = blue;
            onsetColorKnown = true;
        }
        return result;
    }

    /** Reused immediately by shader uploads; no per-layer vector allocation. */
    private static net.minecraft.util.Vec3 onsetPalette(net.minecraft.util.Vec3 target, float strength) {
        if (!onsetColorKnown || strength >= 1.0F) return target;
        onsetPalette.xCoord = onsetRed + (target.xCoord - onsetRed) * strength;
        onsetPalette.yCoord = onsetGreen + (target.yCoord - onsetGreen) * strength;
        onsetPalette.zCoord = onsetBlue + (target.zCoord - onsetBlue) * strength;
        return onsetPalette;
    }

    static float onsetAlpha(float alpha, int planes, float strength) {
        if (strength >= 1.0F) return alpha;
        if (strength <= 0.0F) return 0.0F;
        // Applying the event alpha independently to 65 layers made a faint onset
        // almost opaque. Fade each layer against its nominal accumulated opacity.
        // Full-strength rendering takes the exact original alpha, without pow/log.
        double accumulated = -Math.expm1(planes * Math.log1p(-alpha));
        return (float) -Math.expm1(Math.log1p(-accumulated * strength) / planes);
    }

    /** Vanilla's final sky2 list is the same far-horizon pass controlled by Angelica. */
    public static boolean shouldSuppressVanillaHorizon() {
        // Photo mode uses an orthographic camera and its own sky backdrop. Vanilla's
        // perspective horizon plane is invalid there even when the user leaves the
        // normal horizon setting enabled.
        if (ModConfig.disableVanillaHorizon
                || IsometricPhotoModeController.instance().isActive()) {
            return true;
        }
        Minecraft mc = Minecraft.getMinecraft();
        return shouldSuppressMistHorizon(mc);
    }

    /**
     * Weather is drawn before RenderWorldLast in vanilla. During the event that puts
     * precipitation behind the layered ceiling, defer that pass until the volume has
     * finished so rain/snow remains visible through the mist like normal weather.
     */
    public static boolean shouldDeferRainUntilAfterMist() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null
                || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(mc.theWorld, view)) {
            return false;
        }
        // Keep vanilla's water composition when the camera is submerged. Water is a
        // translucent pass that normally follows weather; replaying weather afterward
        // would put rain over the water surface and expose the underwater sky layer.
        if (view.isInsideOfMaterial(Material.water)) {
            return false;
        }
        // Above the actual ceiling there is no mist volume to cover precipitation. Keep
        // vanilla's weather/cloud ordering there; defer only while the camera is inside
        // the ceiling transition or the mist body that can overwrite the rain pass.
        appearance.update(mc.theWorld, view, renderPartialTicks(0.0F));
        return appearance.depth > 0.0F;
    }

    /** Remaining sky/star visibility through the active mist ceiling and interior (1 = clear, 0 = obscured). */
    public static float skyStarVisibilityFactor(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return 1.0F;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(mc.theWorld, view)) {
            return 1.0F;
        }
        float pt = renderPartialTicks(partialTicks);
        appearance.update(mc.theWorld, view, pt);
        if (appearance.depth <= 0.0F) {
            return 1.0F;
        }
        float strength = onsetStrength(mc.theWorld, pt);
        if (strength <= 0.0F) {
            return 1.0F;
        }
        if (isAnalyticFastRoof()) {
            if (appearance.depth >= MistFastVolumetricRoof.SLAB_THICKNESS) {
                return strength >= 1.0F ? 0.0F : (float) Math.exp(-5.12D * strength);
            }
            float s = MathHelper.clamp_float(appearance.depth / MistFastVolumetricRoof.SLAB_THICKNESS, 0.0F, 1.0F);
            float s2 = s * s;
            float tauUp = MistFastVolumetricRoof.SLAB_THICKNESS
                    * (0.5F * MistFastVolumetricRoof.INTERIOR_DENSITY * s2
                            + MistFastVolumetricRoof.SLAB_BUMP_A * s2 * s * (0.33333334F - 0.5F * s + 0.2F * s2));
            float vis = (float) Math.exp(-tauUp * strength);
            return vis < 0.01F ? 0.0F : vis;
        }
        float t = MathHelper.clamp_float(appearance.depth / TOP_TRANSITION_FADE_DEPTH, 0.0F, 1.0F);
        float cover = t * t * (3.0F - 2.0F * t) * strength;
        float rem = Math.max(0.0F, 1.0F - cover);
        return rem * rem;
    }

    /** Normal distance masking is suppressed only inside the active mist ceiling. */
    public static boolean shouldSuppressDistanceGradient(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.renderViewEntity == null
                || !active(mc.theWorld, mc.renderViewEntity)) {
            return false;
        }
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(mc.theWorld, mc.renderViewEntity, partialTicks);
        boolean inside = isAnalyticFastRoof()
                ? (appearance.depth > MistFastVolumetricRoof.SLAB_THICKNESS)
                : (appearance.depth >= TOP_TRANSITION_FADE_DEPTH);
        return onsetStrength(mc.theWorld, partialTicks) >= 1.0F
                && (inside || isWaterView(mc.theWorld, mc.renderViewEntity, partialTicks));
    }

    /**
     * Clouds still need depth testing against terrain, but they must not write a nearer
     * depth value than the final mist wall. Otherwise the wall fails its depth test and
     * vanilla cloud geometry remains visible through the mist.
     */
    public static boolean shouldDisableCloudDepthWrites() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null
                || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(mc.theWorld, view)) {
            return false;
        }
        appearance.update(mc.theWorld, view, renderPartialTicks(0.0F));
        return isAnalyticFastRoof()
                ? (appearance.depth > MistFastVolumetricRoof.SLAB_THICKNESS)
                : (appearance.depth >= TOP_TRANSITION_FADE_DEPTH);
    }

    /** True when the camera is below the Mist ceiling and clouds sit above the opaque roof. */
    public static boolean shouldSuppressCloudsBelowRoof(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(mc.theWorld, view)) {
            return false;
        }
        float pt = renderPartialTicks(partialTicks);
        appearance.update(mc.theWorld, view, pt);
        boolean belowRoof = isAnalyticFastRoof()
                ? (appearance.depth > MistFastVolumetricRoof.SLAB_THICKNESS)
                : (appearance.depth >= TOP_TRANSITION_HANDOFF_DEPTH);
        return onsetStrength(mc.theWorld, pt) >= 1.0F
                && belowRoof
                && mc.theWorld.provider.getCloudHeight() >= appearance.height - 8.0F;
    }

    /** True when deep below the opaque analytic Mist ceiling so RenderGlobal.renderSky can be skipped. */
    public static boolean shouldSkipSkyPass(float partialTicks) {
        if (!isAnalyticFastRoof()) return false;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(mc.theWorld, view)
                || com.voidsrift.riftflux.client.PostProcessRenderer.isSkyRendererDeferred()) {
            return false;
        }
        float pt = renderPartialTicks(partialTicks);
        appearance.update(mc.theWorld, view, pt);
        return onsetStrength(mc.theWorld, pt) >= 1.0F
                && appearance.depth > MistFastVolumetricRoof.SLAB_THICKNESS
                && !isWaterView(mc.theWorld, view, pt);
    }

    /**
     * RiftFlux's mist renderer owns the world-last volume pass. Keep the existing cloud
     * renderer enabled, but let its draw happen after that volume while the event is active.
     * This matches the original Misty World ordering: fog volume first, cloud geometry second,
     * with the cloud draw using the same fog state.
     */
    public static boolean shouldDeferCloudsUntilAfterMist() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null
                || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        // Keep cloud ordering consistent for the entire active event.
        return active(mc.theWorld, view);
    }

    private static boolean shouldSuppressMistHorizon(Minecraft mc) {
        if (mc == null || mc.theWorld == null
                || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        return active(mc.theWorld, (EntityLivingBase) mc.renderViewEntity);
    }

    /** Draw the same solid, fixed-function fog wall used by Misty World's sky renderer. */
    public static void renderSkyFogWall(float suppliedPartialTicks) {
        if (isAnalyticFastRoof()) return;
        renderFogWall(suppliedPartialTicks);
    }

    /** After RenderWorldLast: draw analytic 3D Mist when depth <= 8, or legacy 2D cover otherwise. */
    public static void renderTopTransition() {
        if (isAnalyticFastRoof()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
                return;
            }
            WorldClient world = mc.theWorld;
            EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
            if (!active(world, view)) return;
            float partialTicks = renderPartialTicks(0.0F);
            appearance.update(world, view, partialTicks);
            if (appearance.depth <= MistFastVolumetricRoof.SLAB_THICKNESS) {
                renderAnalyticVolume(mc, world, view, partialTicks, true);
            }
            return;
        }
        renderTopTransitionCover();
    }

    private static boolean renderAnalyticVolume(Minecraft mc, WorldClient world, EntityLivingBase view,
            float partialTicks, boolean includeBelow) {
        float volumeStrength = onsetStrength(world, partialTicks);
        if (volumeStrength <= 0.0F) return true;
        double px = view.lastTickPosX + (view.posX - view.lastTickPosX) * partialTicks;
        double py = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks;
        double pz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partialTicks;
        int cx = MathHelper.floor_double(px / 16.0D), cz = MathHelper.floor_double(pz / 16.0D);
        int offset = mc.gameSettings.renderDistanceChunks + 2;
        int sample = appearance.depth < 4.0F ? MathHelper.floor_float(appearance.height - 0.0025F)
                : MathHelper.ceiling_float_int(appearance.height - 9.0F + 0.0025F);
        int radius = offset * 16 + 8;
        double x = px - cx * 16 - 8, z = pz - cz * 16 - 8;
        float farDist = Math.max(320.0F, (mc.gameSettings.renderDistanceChunks + 2) * 28.0F);
        float upperR = horizonColorKnown ? horizonRed : (float) appearance.fog.xCoord;
        float upperG = horizonColorKnown ? horizonGreen : (float) appearance.fog.yCoord;
        float upperB = horizonColorKnown ? horizonBlue : (float) appearance.fog.zCoord;

        int previousProgram = GlTextureStateCompat.activeProgram();
        int previousTextureUnit = GlTextureStateCompat.activeTexture();
        int previousClientTexture = GlTextureStateCompat.clientActiveTexture();
        boolean previousFog = GL11.glIsEnabled(GL11.GL_FOG);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        if (!fastVolumetricRoof.begin()) {
            GlTextureStateCompat.activate(previousTextureUnit);
            return false;
        }
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        try {
            FogStateCompat.disableFog();
            fastVolumetricRoof.renderAnalytic(world, appearance, lightTexture,
                    cx, cz, offset, sample, appearance.depth < 4.0F ? -1 : 1,
                    volumeStrength, py, radius, x, z, includeBelow, farDist,
                    upperR, upperG, upperB);
            return true;
        } finally {
            fastVolumetricRoof.end();
            GlTextureStateCompat.activate(previousTextureUnit);
            GlTextureStateCompat.activateClient(previousClientTexture);
            if (previousFog) FogStateCompat.enableFog();
            else FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
        }
    }

    private static void renderFogWall(float suppliedPartialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return;
        }
        WorldClient world = mc.theWorld;
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        // The sky wall is the far-side mask used by the original Misty World renderer.
        // The wall and roof share the same immediate event gate.
        if (!active(world, view)) {
            return;
        }

        float partialTicks = renderPartialTicks(suppliedPartialTicks);
        appearance.update(world, view, partialTicks);
        updateTopTransitionDirection(world, view, partialTicks);
        if (isAnalyticFastRoof()) {
            if (appearance.depth <= MistFastVolumetricRoof.SLAB_THICKNESS) {
                return;
            }
            if (renderAnalyticVolume(mc, world, view, partialTicks, false)) {
                return;
            }
        }
        // Keep the shared appearance/transition updates, but omit all wall graphics work.
        if (!MistConfig.renderWalls) return;
        // Keep the wall present for the whole positional handoff. The screen cover handles
        // the transition's opacity, while this pinned wall must still mask the lower sky in
        // the first four blocks below the ceiling; skipping that band creates a visible gap
        // while descending through the top edge. EntityRenderer draws clouds immediately
        // before this callback, so the pinned edge masks their far-side layer.
        if (appearance.depth <= WALL_ENTRY_START_DEPTH) return;
        double eyeY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks + view.getEyeHeight();
        // Sky rendering is camera-relative; pin this edge to the actual world ceiling so
        // descending into the mist cannot drag the top edge down with the camera.
        // Match Misty World's SkyRendererMist: its upper edge is the fogHeight
        // distance scaled by 1.1 and split around the camera. Using the full
        // ceiling distance here put the wall too high and made a separate band
        // visible against the sky.
        double wallTop = (appearance.height - eyeY) * 0.55D;
        double wallDepth = eyeY;
        double distance = (mc.gameSettings.renderDistanceChunks + 2) * 8.0D;
        float wallDepthFade = MathHelper.clamp_float(
                (appearance.depth - WALL_ENTRY_START_DEPTH) / (WALL_ENTRY_END_DEPTH - WALL_ENTRY_START_DEPTH),
                0.0F, 1.0F);
        float wallSmooth = wallDepthFade * wallDepthFade * (3.0F - 2.0F * wallDepthFade);
        float wallStrength = onsetStrength(world, partialTicks) * wallSmooth;
        if (wallStrength <= 0.0F) return;
        net.minecraft.util.Vec3 wallColor = onsetPalette(terrainFogTarget(), onsetStrength(world, partialTicks));
        float red = (float) wallColor.xCoord;
        float green = (float) wallColor.yCoord;
        float blue = (float) wallColor.zCoord;

        int previousMatrixMode = GlTextureStateCompat.matrixMode();
        int previousProgram = GlTextureStateCompat.activeProgram();
        int previousTextureUnit = GlTextureStateCompat.activeTexture();
        int previousClientTexture = GlTextureStateCompat.clientActiveTexture();
        boolean previousFog = GL11.glIsEnabled(GL11.GL_FOG);
        GL20.glUseProgram(0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushAttrib(WALL_ATTRIB_BITS);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        GL11.glPushMatrix();
        try {
            // Original SkyRendererMist draws this wall while fixed-function fog is off.
            // Vanilla RenderGlobal has fog enabled at this call site, so turn it off for
            // the wall; otherwise every panel is fogged a second time and becomes dark.
            FogStateCompat.disableFog();
            // This is an untextured colour pass. Client texture selection only controls
            // vertex arrays; both server texture units must be disabled explicitly.
            GlTextureStateCompat.activate(OpenGlHelper.lightmapTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            // Preserve destination alpha so partial wall opacity never writes into
            // PostProcessShaderSource's [0.015, 0.125) bloom-exclusion marker band.
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
            // RenderGlobal enters this hook with culling enabled. SkyRendererMist disables
            // culling for the wall so every inward-facing panel is rendered; leaving the
            // vanilla state here drops alternating panels and creates radial seams.
            GL11.glDisable(GL11.GL_CULL_FACE);
            // Translucent terrain/weather can leave alpha test enabled at 0.1 or 0.5,
            // which would clip the entry fade and cause a sudden pop at mid-alpha.
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            // Draw the wall at its geometric depth before translucent terrain. It
            // must cover clouds beyond the mist volume, while closer world geometry
            // remains visible. Forcing far-plane depth lets those distant clouds
            // reject the wall. Water draws afterward, so seabed depth cannot cut it.
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_COLOR_MATERIAL);

            if (wallCylinderList == 0) {
                wallCylinderList = net.minecraft.client.renderer.GLAllocation.generateDisplayLists(1);
                GL11.glNewList(wallCylinderList, GL11.GL_COMPILE);
                Tessellator tessellator = Tessellator.instance;
                tessellator.startDrawingQuads();
                for (int side = 0; side < WALL_SIDES; side++) {
                    int next = (side + 1) % WALL_SIDES;
                    double x0 = WALL_X[side], z0 = WALL_Z[side];
                    double x1 = WALL_X[next], z1 = WALL_Z[next];
                    tessellator.addVertex(x0, 1.0D, z0);
                    tessellator.addVertex(x1, 1.0D, z1);
                    tessellator.addVertex(x1, 0.0D, z1);
                    tessellator.addVertex(x0, 0.0D, z0);
                }
                tessellator.draw();
                GL11.glEndList();
            }
            GL11.glTranslated(0.0D, -wallDepth, 0.0D);
            GL11.glScaled(distance, wallTop + wallDepth, distance);
            GL11.glColor4f(red, green, blue, wallStrength);
            GL11.glCallList(wallCylinderList);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GL11.glMatrixMode(previousMatrixMode);
            GlTextureStateCompat.activate(previousTextureUnit);
            GlTextureStateCompat.activateClient(previousClientTexture);
            // Restore the caller's fog state, including Beddium's mirrored fog flag.
            if (previousFog) FogStateCompat.enableFog();
            else FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
        }
    }

    /** Cover the complete top-transition band after world geometry, before hand/HUD rendering. */
    private static void renderTopTransitionCover() {
        // Symmetric two-sided ceiling transition: gently fades 0 -> 1 over depth [0, 3.6] with
        // a squared smoothstep so bright daytime sky does not clip early to white or pop on exit,
        // holds opaque across [3.6, 4.0] to hide the distance-gradient / terrain-fog handoffs,
        // and fades 1 -> 0 over [4.0, 8.0] into the interior mist.
        Minecraft mc = Minecraft.getMinecraft();
        if (!shouldSuppressMistHorizon(mc)
                || appearance.depth <= 0.0F || appearance.depth >= 8.0F) return;
        float strength = onsetStrength(mc.theWorld, 0.0F);
        float alpha;
        if (appearance.depth >= TOP_TRANSITION_HANDOFF_DEPTH) {
            float lowerBand = 8.0F - TOP_TRANSITION_HANDOFF_DEPTH;
            float u = MathHelper.clamp_float((8.0F - appearance.depth) / lowerBand, 0.0F, 1.0F);
            alpha = u * u * (3.0F - 2.0F * u) * strength;
        } else {
            float u = MathHelper.clamp_float(appearance.depth / TOP_TRANSITION_FADE_DEPTH, 0.0F, 1.0F);
            alpha = u * u * (3.0F - 2.0F * u) * strength;
        }
        if (alpha <= 0.0F) return;
        if (mc.displayWidth <= 0 || mc.displayHeight <= 0) return;

        // Match the mist border/roof colour while entering the upper half (depth < 4) so the
        // white mist roof is not tinted cyan before reaching depth 4, then follow appearance.fog
        // seamlessly from border -> down across [4, 8].
        net.minecraft.util.Vec3 rawCoverColor =
                (appearance.depth < TOP_TRANSITION_HANDOFF_DEPTH && appearance.border != null)
                        ? appearance.border : appearance.fog;
        net.minecraft.util.Vec3 coverColor = onsetPalette(rawCoverColor, strength);

        int previousMatrixMode = GlTextureStateCompat.matrixMode();
        int previousProgram = GlTextureStateCompat.activeProgram();
        int previousTextureUnit = GlTextureStateCompat.activeTexture();
        int previousClientTexture = GlTextureStateCompat.clientActiveTexture();
        boolean fogEnabled = GL11.glIsEnabled(GL11.GL_FOG);
        GL20.glUseProgram(0);
        GL11.glPushAttrib(WALL_ATTRIB_BITS);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            FogStateCompat.disableFog();
            GlTextureStateCompat.activate(OpenGlHelper.lightmapTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            // Translucent terrain / RenderWorldLast leave GL_ALPHA_TEST enabled (often at 0.5),
            // which discards the entire quad until alpha crosses the threshold and causes a
            // 0% -> 50% one-frame snap on both entry and exit.
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            // The vanilla sky path normally has lighting disabled, but clouds can leave
            // the fixed-function lighting bit enabled on optimized renderers. The cover's
            // vertex colour is the live mist colour and must not be lightmap-modulated.
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_COLOR_MATERIAL);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            // Preserve destination alpha so partial cover opacity never writes into
            // PostProcessShaderSource's [0.015, 0.125) bloom-exclusion marker band
            // (which previously killed 100% of world bloom in 1 frame at alpha = 0.015).
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0D, mc.displayWidth, mc.displayHeight, 0.0D, -1.0D, 1.0D);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glLoadIdentity();

            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_F(
                    (float) coverColor.xCoord,
                    (float) coverColor.yCoord,
                    (float) coverColor.zCoord,
                    alpha);
            tessellator.addVertex(0.0D, 0.0D, 0.0D);
            tessellator.addVertex(0.0D, mc.displayHeight, 0.0D);
            tessellator.addVertex(mc.displayWidth, mc.displayHeight, 0.0D);
            tessellator.addVertex(mc.displayWidth, 0.0D, 0.0D);
            tessellator.draw();
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GL11.glMatrixMode(previousMatrixMode);
            GlTextureStateCompat.activate(previousTextureUnit);
            GlTextureStateCompat.activateClient(previousClientTexture);
            if (fogEnabled) FogStateCompat.enableFog();
            else FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
        }
    }

    /** Draw the mist volume after opaque terrain and before translucent terrain. */
    public static void renderVolume(float suppliedPartialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        WorldClient world = mc.theWorld;
        EntityLivingBase view = mc.renderViewEntity;
        if (!active(world, view)) {
            resetTopTransitionDirection();
            return;
        }
        float partialTicks = renderPartialTicks(suppliedPartialTicks);
        appearance.update(world, view, partialTicks);
        updateTopTransitionDirection(world, view, partialTicks);
        if (isAnalyticFastRoof()) {
            if (appearance.depth <= MistFastVolumetricRoof.SLAB_THICKNESS) {
                return;
            }
            if (renderAnalyticVolume(mc, world, view, partialTicks, false)) {
                return;
            }
        }
        double px = view.lastTickPosX + (view.posX-view.lastTickPosX)*partialTicks;
        double py = view.lastTickPosY + (view.posY-view.lastTickPosY)*partialTicks;
        double pz = view.lastTickPosZ + (view.posZ-view.lastTickPosZ)*partialTicks;
        float volumeStrength = onsetStrength(world, partialTicks);
        int cx = MathHelper.floor_double(px/16), cz = MathHelper.floor_double(pz/16);
        int offset = mc.gameSettings.renderDistanceChunks+2;
        int sample = appearance.depth<4 ? MathHelper.floor_float(appearance.height-0.0025F)
                : MathHelper.ceiling_float_int(appearance.height-9+0.0025F);
        int radius = offset*16+8;
        double x = px-cx*16-8, z = pz-cz*16-8;
        MistRoofGeometry.prepare(radius,x,z);
        if (volumeStrength <= 0 || MistRoofGeometry.outside(appearance.height-8.01-py,appearance.height+0.01-py)) return;
        int previousProgram = GlTextureStateCompat.activeProgram();
        int previousTextureUnit = GlTextureStateCompat.activeTexture();
        int previousClientTexture = GlTextureStateCompat.clientActiveTexture();
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushClientAttrib(CLIENT_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        try {
            // The volume shader supplies its own fog; fixed-function fog must not
            // also shade the layers at this earlier terrain boundary.
            FogStateCompat.disableFog();
            boolean single = singlePassRoof.begin();
            boolean half = !single && roofTarget.begin();
            lightTexture.bind(world,cx,cz,offset,sample,appearance.depth<4 ? -1 : 1);
            boolean batch = !single && MistConfig.batchRoof && AdditiveFogBackend.ANGELICA_LOADED
                    && AngelicaMistRoofBatch.supported();
            boolean emptyLight = lightTexture.isEmptyLight();
            MistShader shader = batch ? (emptyLight ? emptyLightBatchShader : batchShader)
                    : (emptyLight ? emptyLightShader : MistRenderer.shader);
            if (half) shader = batch ? (emptyLight ? halfEmptyBatchShader : halfBatchShader)
                    : (emptyLight ? halfEmptyShader : halfShader);
            if (single) shader = singlePassRoof.shader(emptyLight);
            if (batch) {
                AngelicaMistRoofBatch.begin();
                batchRoofUsed = true;
            }
            shader.bind();
            if (half) roofTarget.uniforms(shader);
            shader.integer("fog_mode",appearance.exponentialSquared ? 1 : 0);
            // Roof and terrain must use the same onset density and palette. Full-strength
            // roof shading during a partial fade exposed a separate coloured sky band.
            shader.value("fog_density",appearance.density * volumeStrength);
            shader.color("fog_color",onsetPalette(appearance.fog, volumeStrength));
            shader.color("main_color",onsetPalette(appearance.layer, volumeStrength));
            shader.pair("tex_size",lightTexture.size,lightTexture.size);
            shader.pair("center",(float)(x+radius)/(radius*2),(float)(z+radius)/(radius*2));
            shader.value("fog_smooth",1);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER,0);
            // Upper roof writes depth so water underneath stays occluded; lower roof omits scene
            // depth writes so near-eye ceiling planes cannot trigger PostProcessRenderer's 7x
            // close-proximity bloom boost or create a horizon depth discontinuity.
            boolean writeRoofDepth = appearance.depth < TOP_TRANSITION_HANDOFF_DEPTH;
            GL11.glDepthMask(writeRoofDepth);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ZERO,GL11.GL_ONE);
            if (half) GL14.glBlendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,
                    GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA);
            int planeCount = MistConfig.roofLayerCount;
            float layerRange = 4.0F / planeCount;
            float colorRange = 0.65F / planeCount;
            float planeAlpha = Math.min(1.0F, 5.0F / planeCount);
            for (int n=0;n<=planeCount;n++) {
                float layerOffset=-0.0035F+n*layerRange;
                float colorOffset = (0.65F-n*colorRange) * volumeStrength;
                if (!batch && !single) shader.value("offset",colorOffset);
                double y=appearance.height-4-py+layerOffset;
                if (y-view.getEyeHeight() < -0.1) {
                    float alpha = onsetAlpha(planeAlpha, planeCount + 1, volumeStrength);
                    float deep = appearance.height-4+layerOffset-MathHelper.floor_float(appearance.height-0.0025F);
                    if (single) singlePassRoof.plane(y,deep,colorOffset,alpha);
                    else if (batch) AngelicaMistRoofBatch.plane(radius,x,y,z,false,deep,colorOffset,alpha);
                    else {
                        shader.value("alpha",alpha);
                        shader.value("deep",deep);
                        plane(radius,x,y,z,false);
                    }
                }
                // Misty World draws the mirrored set above the camera as the visible
                // ceiling. Keeping its reversed winding preserves the source's depth and
                // light-texture interpolation when the player is below the mist.
                y=appearance.height-4-py-layerOffset;
                if (y-view.getEyeHeight() > 0.1) {
                    float hFade = MathHelper.clamp_float((float) (y - view.getEyeHeight()) / 3.5F, 0.0F, 1.0F);
                    float lowerColorOffset = colorOffset * (hFade * hFade * (3.0F - 2.0F * hFade));
                    if (!batch && !single) shader.value("offset", lowerColorOffset);
                    float alpha = onsetAlpha(Math.min(1.0F,
                            planeAlpha + Math.max(0.0F,(float)y / 100.0F)), planeCount + 1, volumeStrength);
                    float deep = MathHelper.ceiling_float_int(appearance.height-8+0.0025F)
                            -appearance.height+4+layerOffset;
                    if (single) singlePassRoof.plane(y,deep,lowerColorOffset,alpha);
                    else if (batch) AngelicaMistRoofBatch.plane(radius,x,y,z,true,deep,lowerColorOffset,alpha);
                    else {
                        shader.value("alpha",alpha);
                        shader.value("deep",deep);
                        plane(radius,x,y,z,true);
                    }
                }
            }
            if (single) singlePassRoof.draw(shader,radius,x,z,writeRoofDepth);
            else if (batch) AngelicaMistRoofBatch.draw(shader);
            if (half) roofTarget.compose(writeRoofDepth);
            // EntityRenderer completes clouds and the sky mask next, then draws water
            // over the finished atmosphere using the same mist colour and density.
        } finally {
            singlePassRoof.end();
            roofTarget.end();
            // Restore the draw's attribute scope; Angelica's transformed stacks restore its
            // tracked state too. Explicit fog calls below also update Beddium's fog mirror.
            GL11.glPopClientAttrib();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(previousTextureUnit);
            GlTextureStateCompat.activateClient(previousClientTexture);
            // The caller restores terrain fog after the complete atmosphere pass.
            FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
        }
    }

    private static void plane(int radius,double x,double y,double z,boolean reverseWinding) {
        Tessellator t=Tessellator.instance;
        double l=MistRoofGeometry.left, r=MistRoofGeometry.right, b=MistRoofGeometry.back, f=MistRoofGeometry.front;
        float u=MistRoofGeometry.minU, v=MistRoofGeometry.minV, U=MistRoofGeometry.maxU, V=MistRoofGeometry.maxV;
        t.startDrawingQuads();
        t.addVertexWithUV(l,y,b,u,v);
        if (reverseWinding) {
            t.addVertexWithUV(r,y,b,U,v);
            t.addVertexWithUV(r,y,f,U,V);
            t.addVertexWithUV(l,y,f,u,V);
        } else {
            t.addVertexWithUV(l,y,f,u,V);
            t.addVertexWithUV(r,y,f,U,V);
            t.addVertexWithUV(r,y,b,U,v);
        }
        t.draw();
    }

    private static float renderPartialTicks(float supplied) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) return supplied;
        // Angelica's fog service supplies zero; every Mist hook must sample the same camera frame.
        net.minecraft.util.Timer timer = ((MinecraftAccessor) mc).riftflux$getTimer();
        return timer == null ? supplied : timer.renderPartialTicks;
    }

    @Override
    public void onResourceManagerReload(IResourceManager resources) {
        shader.release(); translucentShader.release(); lightTexture.release();
        batchShader.release();
        emptyLightShader.release(); emptyLightBatchShader.release();
        halfShader.release(); halfBatchShader.release(); halfEmptyShader.release(); halfEmptyBatchShader.release();
        roofTarget.release();
        singlePassRoof.release();
        fastVolumetricRoof.release();
        if (wallCylinderList != 0) {
            net.minecraft.client.renderer.GLAllocation.deleteDisplayLists(wallCylinderList);
            wallCylinderList = 0;
        }
        if (batchRoofUsed) {
            AngelicaMistRoofBatch.release();
            batchRoofUsed = false;
        }
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        if(event.world.isRemote) {
            frameCacheOpen = false;
            clearFrameCaches();
            appearance.endFrame();
            onsetWorld = null;
            onsetActive = false;
            onsetColorKnown = false;
            horizonColorKnown = false;
            appearance.unload();
            lightTexture.release();
            roofTarget.release();
            singlePassRoof.release();
            if (batchRoofUsed) {
                AngelicaMistRoofBatch.release();
                batchRoofUsed = false;
            }
            resetTopTransitionDirection();
        }
    }
}
