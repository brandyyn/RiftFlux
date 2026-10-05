package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.client.sky.CelestialFogEventClientState;
import com.voidsrift.riftflux.client.sky.FogStateCompat;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.mixin.accessor.MinecraftAccessor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.nio.ByteBuffer;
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
import net.geckominecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.BufferUtils;

/** Native 1.7.10 adaptation of Misty World's advanced fog renderer, without fog damage. */
public final class MistRenderer implements IResourceManagerReloadListener {
    private static final int PLANE_COUNT = 64;
    private static final float LAYER_RANGE = 4.0F / PLANE_COUNT;
    private static final float COLOR_RANGE = 0.65F / PLANE_COUNT;
    private static final float PLANE_ALPHA = Math.min(1.0F, 5.0F / PLANE_COUNT);
    private static final float TOP_TRANSITION_ENTER_FADE_DEPTH = 1.7F;
    private static final float TOP_TRANSITION_HANDOFF_DEPTH = 4.0F;
    // Keep the established upward exit ramp above the handoff: the screen remains white
    // through the ceiling boundary, then fades clear over the final two blocks above it.
    private static final float TOP_TRANSITION_EXIT_FADE_DEPTH = 2.0F;
    private static final int GL_FOG_DISTANCE_MODE_NV = 34138;
    private static final int GL_EYE_RADIAL_NV = 34139;
    // World-last fishing spots and custom entity/TESR renderers do not inherit the
    // terrain pass's fog setup. Their shader path supplies the same radial distance,
    // so the normal object path uses the terrain density exactly.
    private static final float OBJECT_FOG_DENSITY_SCALE = 1.0F;
    private static final String HAT_ENTITY_CLASS = "hats.common.entity.EntityHat";
    /** Internal shader marker only; Hat pixel alpha is never replaced with this value. */
    private static final float HAT_FOG_MARKER_ALPHA = 0.5F;
    private static final int CLIENT_ALL_ATTRIB_BITS = -1;
    private static final int[] TEXTURE_ENV_PARAMS = new int[] {
            GL11.GL_TEXTURE_ENV_MODE,
            GL13.GL_COMBINE_RGB,
            GL13.GL_COMBINE_ALPHA,
            GL13.GL_SOURCE0_RGB,
            GL13.GL_SOURCE1_RGB,
            GL13.GL_SOURCE2_RGB,
            GL13.GL_SOURCE0_ALPHA,
            GL13.GL_SOURCE1_ALPHA,
            GL13.GL_SOURCE2_ALPHA,
            GL13.GL_OPERAND0_RGB,
            GL13.GL_OPERAND1_RGB,
            GL13.GL_OPERAND2_RGB,
            GL13.GL_OPERAND0_ALPHA,
            GL13.GL_OPERAND1_ALPHA,
            GL13.GL_OPERAND2_ALPHA,
            GL13.GL_RGB_SCALE,
            GL11.GL_ALPHA_SCALE
    };
    private static final FloatBuffer FOG_COLOR_BUFFER = BufferUtils.createFloatBuffer(4);
    private static final java.nio.IntBuffer WATER_VIEWPORT_BUFFER = BufferUtils.createIntBuffer(16);
    // LWJGL's glGetBoolean(pname, ByteBuffer) validates the buffer against the
    // maximum 16-element return size even for GL_COLOR_WRITEMASK's four values.
    // A four-byte buffer therefore crashes at the world/HUD boundary.
    private static final ByteBuffer COLOR_MASK_BUFFER = BufferUtils.createByteBuffer(16);
    private static final MistAppearance appearance = new MistAppearance();
    private static WorldClient transitionWorld;
    private static double transitionEyeY = Double.NaN;
    private static boolean topTransitionEntering;
    private static boolean topTransitionDirectionKnown;
    private static boolean worldRenderPass;
    /** Per-object origin fog mode used by Angelica's FFP shader path. */
    private static boolean objectFogUniform;
    private static WorldClient eventFadeWorld;
    private static double eventFadeLastTime = Double.NaN;
    private static float eventFadeProgress;
    private static boolean eventFadeTarget;
    /** Height captured for the current event, retained while its fade-out completes. */
    private static int eventFadeHeight;
    private static final MistShader shader = new MistShader();
    private static final MistShader translucentShader = new MistShader("water_fog");

    /** Fixed-function fog preserves surface alpha, exposing the unfogged background
     * through distant water. Fog the vanilla translucent surface toward opaque mist.
     * Optimized terrain renderers and existing shader owners retain their own pipelines. */
    public static boolean beginTranslucentFog(float partialTicks) {
        if (com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica")
                || com.voidsrift.riftflux.util.ModPresence.isLoaded("beddium")
                || GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM) != 0) return false;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || density(mc.theWorld, mc.renderViewEntity, partialTicks) <= 0.0F) return false;
        translucentShader.bind();
        translucentShader.value("fog_density", appearance.density * eventFadeStrength(mc.theWorld));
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
        updateEventFade(world, renderPartialTicks(0.0F));
        return eventFadeProgress > 0.0001F
                && !IsometricPhotoModeController.instance().isActive()
                && !view.isPotionActive(Potion.blindness)
                && !view.isInsideOfMaterial(Material.lava);
    }

    private static void updateEventFade(WorldClient world, float partialTicks) {
        if (eventFadeWorld != world) {
            eventFadeWorld = world;
            eventFadeLastTime = world.getTotalWorldTime() + partialTicks;
            eventFadeProgress = 0.0F;
            eventFadeTarget = false;
            eventFadeHeight = CelestialFogEventClientState.getMistHeight(world);
        }

        boolean target = CelestialFogEventClientState.isMistActive(world);
        if (target != eventFadeTarget) {
            eventFadeTarget = target;
            if (target) {
                // The event height is rolled once per event period. Pin it for the whole
                // visual transition so a fade-out cannot move the ceiling under the camera.
                eventFadeHeight = CelestialFogEventClientState.getMistHeight(world);
            }
        }

        double now = world.getTotalWorldTime() + partialTicks;
        double elapsed = now - eventFadeLastTime;
        if (elapsed > 0.0D) {
            float durationTicks = (target ? MistConfig.transitionInSeconds : MistConfig.transitionOutSeconds) * 20.0F;
            if (durationTicks <= 0.0001F) {
                eventFadeProgress = target ? 1.0F : 0.0F;
            } else {
                float step = MathHelper.clamp_float((float)(elapsed / durationTicks), 0.0F, 1.0F);
                eventFadeProgress = target
                        ? Math.min(1.0F, eventFadeProgress + step)
                        : Math.max(0.0F, eventFadeProgress - step);
            }
        }
        eventFadeLastTime = now;
    }

    private static float eventFadeStrength(WorldClient world) {
        if (world == null) {
            return 0.0F;
        }
        updateEventFade(world, renderPartialTicks(0.0F));
        float t = MathHelper.clamp_float(eventFadeProgress, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    static int getMistHeightForRender(WorldClient world) {
        if (world == eventFadeWorld && eventFadeProgress > 0.0001F) {
            return eventFadeHeight;
        }
        return CelestialFogEventClientState.getMistHeight(world);
    }

    private static void resetEventFade() {
        eventFadeWorld = null;
        eventFadeLastTime = Double.NaN;
        eventFadeProgress = 0.0F;
        eventFadeTarget = false;
        eventFadeHeight = 0;
    }

    public static float density(WorldClient world, EntityLivingBase view, float partialTicks) {
        // Only the ceiling volume fades out. Normal terrain/sky fog resumes as
        // soon as the server ends the event, together with the sky wall below.
        if (!active(world, view) || !eventFadeTarget) return 0;
        appearance.update(world, view, renderPartialTicks(partialTicks));
        float fade = eventFadeStrength(world);
        // Keep vanilla sky rendering above the visible ceiling; the top-entry cover below
        // handles the fixed four-block transition once the camera crosses into the mist.
        // A water viewpoint is different: vanilla switches to its blue water fog before
        // the mist wall/ceiling pass can cover the sky. Keep the event fog active there so
        // the underwater sky and terrain use the same white mist as the dry-world pass.
        return appearance.depth > 4.0F || isWaterView(world, view, partialTicks)
                ? appearance.density * fade : 0.0F;
    }

    /** Palette from the most recent density sample, shared with bloom extraction. */
    public static net.minecraft.util.Vec3 currentFogColor() {
        return appearance.fog;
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
        if (view.isInsideOfMaterial(Material.water)) {
            return true;
        }
        net.minecraft.block.Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(
                world, view, renderPartialTicks(partialTicks));
        return block != null && block.getMaterial() == Material.water;
    }

    public static boolean applyFog(WorldClient world, EntityLivingBase view, float partialTicks) {
        partialTicks = renderPartialTicks(partialTicks);
        float mistDensity = density(world, view, partialTicks);
        if (mistDensity == 0) return false;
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
        return true;
    }

    /** True while EntityRenderer is traversing the world, including RenderWorldLast. */
    public static void beginWorldRender() {
        clearObjectFog();
        worldRenderPass = true;
        objectFogUniform = false;
    }

    /** Stop object fog before the first-person hand and all HUD/GUI rendering. */
    public static void endWorldRender() {
        clearObjectFog();
        worldRenderPass = false;
        objectFogUniform = false;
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
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        return active(mc.theWorld, view) && eventFadeTarget;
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
        if (!worldRenderPass) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        WorldClient world = mc.theWorld;
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(world, view) || !eventFadeTarget) {
            return false;
        }
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(world, view, partialTicks);
        // Keep object fog active through the four-block ceiling transition. A custom
        // world-last renderer can run after the screen cover, so relying on draw order
        // alone would leave fishing spots/TESRs visible on top of the transition.
        if (appearance.depth <= 0.0F) {
            return false;
        }

        // Object renders use the same event colour as terrain, including when the camera
        // is submerged; vanilla water fog otherwise leaves mobs/TESRs blue on top of mist.
        setFixedFogColor();
        FogStateCompat.fogi(GL_FOG_DISTANCE_MODE_NV, GL_EYE_RADIAL_NV);
        FogStateCompat.fogi(GL11.GL_FOG_MODE,
                appearance.exponentialSquared ? GL11.GL_EXP2 : GL11.GL_EXP);
        float objectDensity = appearance.density * eventFadeStrength(world) * OBJECT_FOG_DENSITY_SCALE;
        FogStateCompat.fogf(GL11.GL_FOG_DENSITY, objectDensity);
        FogStateCompat.fogi(GL_FOG_DISTANCE_MODE_NV, GL_EYE_RADIAL_NV);
        FogStateCompat.enableFog();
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
        return true;
    }

    /** Apply the shared object fog while preserving Hats' own texture alpha. */
    public static boolean applyObjectFog(float partialTicks, Entity entity, double relativeX,
            double relativeY, double relativeZ) {
        if (!applyObjectFog(partialTicks)) {
            return false;
        }
        if (entity != null && HAT_ENTITY_CLASS.equals(entity.getClass().getName())) {
            // The fog colour alpha is an internal shader-path marker. It does not alter
            // the Hat texture or the rendered pixel alpha.
            setFixedFogColor(HAT_FOG_MARKER_ALPHA);
        }
        objectFogUniform = true;
        return true;
    }

    /** End one entity/TESR object draw. */
    public static void clearObjectFog() {
        objectFogUniform = false;
    }

    /** Additive eye textures must fade toward black, not add the mist color to the body. */
    public static boolean beginAdditiveObjectFog() {
        if (!objectFogUniform) {
            return false;
        }
        FOG_COLOR_BUFFER.clear();
        FOG_COLOR_BUFFER.put(0.0F).put(0.0F).put(0.0F).put(1.0F).flip();
        FogStateCompat.fog(GL11.GL_FOG_COLOR, FOG_COLOR_BUFFER);
        return true;
    }

    /** Restore ordinary surface fog after the additive eye pass. */
    public static void endAdditiveObjectFog() {
        setFixedFogColor();
    }

    /** Clear fixed-function fog and cached fog state at the world-to-hand boundary. */
    public static void finishWorldRender() {
        clearObjectFog();
        worldRenderPass = false;
        objectFogUniform = false;
        FogStateCompat.disableFog();
        GlStateManager.disableFog();
        GL11.glDisable(GL11.GL_FOG);
        GlStateManager.resetColor();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        synchronizeCachedRenderState(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),
                GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE));
    }

    /** Restore GLSM's cached state after a weather pass replayed after the mist volume. */
    public static void finishDeferredWeatherRender() {
        FogStateCompat.disableFog();
        synchronizeCachedRenderState(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),
                GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE));
    }

    private static void setFixedFogColor() {
        setFixedFogColor(appearance.fog, 1.0F);
    }

    private static void setFixedFogColor(float alpha) {
        setFixedFogColor(appearance.fog, alpha);
    }

    private static void setFixedFogColor(net.minecraft.util.Vec3 color) {
        setFixedFogColor(color, 1.0F);
    }

    private static void setFixedFogColor(net.minecraft.util.Vec3 color, float alpha) {
        FOG_COLOR_BUFFER.clear();
        FOG_COLOR_BUFFER.put((float) color.xCoord)
                .put((float) color.yCoord)
                .put((float) color.zCoord)
                .put(alpha)
                .flip();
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

    /**
     * Raw Tessellator calls bypass Angelica's cached GlStateManager values. Synchronize those
     * caches with the restored driver state before the hand/HUD renderer runs.
     */
    private static void synchronizeCachedRenderState(int activeTextureUnit, int clientActiveTexture) {
        syncBooleanState(GL11.GL_ALPHA_TEST, GL11.glIsEnabled(GL11.GL_ALPHA_TEST));
        GlStateManager.alphaFunc(GL11.glGetInteger(GL11.GL_ALPHA_TEST_FUNC),
                GL11.glGetFloat(GL11.GL_ALPHA_TEST_REF));
        syncBooleanState(GL11.GL_DEPTH_TEST, GL11.glIsEnabled(GL11.GL_DEPTH_TEST));
        GlStateManager.depthFunc(GL11.glGetInteger(GL11.GL_DEPTH_FUNC));
        GlStateManager.depthMask(GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK));
        syncBooleanState(GL11.GL_BLEND, GL11.glIsEnabled(GL11.GL_BLEND));
        GlStateManager.glBlendEquation(GL11.glGetInteger(GL14.GL_BLEND_EQUATION));
        GlStateManager.tryBlendFuncSeparate(
                GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),
                GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),
                GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),
                GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA));
        syncBooleanState(GL11.GL_CULL_FACE, GL11.glIsEnabled(GL11.GL_CULL_FACE));
        syncBooleanState(GL11.GL_LIGHTING, GL11.glIsEnabled(GL11.GL_LIGHTING));
        syncBooleanState(GL11.GL_COLOR_MATERIAL, GL11.glIsEnabled(GL11.GL_COLOR_MATERIAL));
        syncBooleanState(GL12.GL_RESCALE_NORMAL, GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL));
        syncBooleanState(GL11.GL_NORMALIZE, GL11.glIsEnabled(GL11.GL_NORMALIZE));
        syncBooleanState(GL11.GL_POLYGON_OFFSET_FILL, GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL));
        float polygonOffsetFactor = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_FACTOR);
        float polygonOffsetUnits = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_UNITS);
        GL11.glPolygonOffset(polygonOffsetFactor, polygonOffsetUnits);
        GlStateManager.doPolygonOffset(polygonOffsetFactor, polygonOffsetUnits);
        syncBooleanState(GL11.GL_COLOR_LOGIC_OP, GL11.glIsEnabled(GL11.GL_COLOR_LOGIC_OP));
        int shadeModel = GL11.glGetInteger(GL11.GL_SHADE_MODEL);
        GL11.glShadeModel(shadeModel);
        GlStateManager.shadeModel(shadeModel);
        COLOR_MASK_BUFFER.clear();
        GL11.glGetBoolean(GL11.GL_COLOR_WRITEMASK, COLOR_MASK_BUFFER);
        boolean colorMaskRed = COLOR_MASK_BUFFER.get(0) != 0;
        boolean colorMaskGreen = COLOR_MASK_BUFFER.get(1) != 0;
        boolean colorMaskBlue = COLOR_MASK_BUFFER.get(2) != 0;
        boolean colorMaskAlpha = COLOR_MASK_BUFFER.get(3) != 0;
        GL11.glColorMask(colorMaskRed, colorMaskGreen, colorMaskBlue, colorMaskAlpha);
        GlStateManager.colorMask(colorMaskRed, colorMaskGreen, colorMaskBlue, colorMaskAlpha);
        syncBooleanState(GL11.GL_FOG, GL11.glIsEnabled(GL11.GL_FOG));

        syncTextureUnit(OpenGlHelper.defaultTexUnit);
        syncTextureUnit(OpenGlHelper.lightmapTexUnit);
        GlTextureStateCompat.activate(activeTextureUnit);

        syncClientTextureArrays(OpenGlHelper.defaultTexUnit);
        syncClientTextureArrays(OpenGlHelper.lightmapTexUnit);
        GlTextureStateCompat.activateClient(clientActiveTexture);

        // HUD and GUI draws use the fixed-function current color; never leave the mist alpha
        // in the cached value even if a driver ignores the attribute stack's current-color bit.
        GlStateManager.resetColor();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Import the restored atmosphere caller state before terrain resumes. */
    public static void synchronizeAtmosphereRenderState() {
        synchronizeCachedRenderState(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),
                GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE));
    }

    private static void syncTextureUnit(int textureUnit) {
        GlTextureStateCompat.activate(textureUnit);
        syncBooleanState(GL11.GL_TEXTURE_2D, GL11.glIsEnabled(GL11.GL_TEXTURE_2D));
        GlTextureStateCompat.restore(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D));
        for (int i = 0; i < TEXTURE_ENV_PARAMS.length; i++) {
            int parameter = TEXTURE_ENV_PARAMS[i];
            int value = GL11.glGetTexEnvi(GL11.GL_TEXTURE_ENV, parameter);
            GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, parameter, value);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, parameter, value);
        }
    }

    private static void syncClientTextureArrays(int textureUnit) {
        GlTextureStateCompat.activateClient(textureUnit);
        syncClientArray(GL11.GL_TEXTURE_COORD_ARRAY);
        if (textureUnit == OpenGlHelper.defaultTexUnit) {
            syncClientArray(GL11.GL_VERTEX_ARRAY);
            syncClientArray(GL11.GL_NORMAL_ARRAY);
            syncClientArray(GL11.GL_COLOR_ARRAY);
        }
    }

    private static void syncClientArray(int array) {
        if (GL11.glIsEnabled(array)) {
            GlStateManager.glEnableClientState(array);
        } else {
            GlStateManager.glDisableClientState(array);
        }
    }

    private static void syncBooleanState(int capability, boolean enabled) {
        if (capability == GL11.GL_ALPHA_TEST) {
            if (enabled) GlStateManager.enableAlpha();
            else GlStateManager.disableAlpha();
        } else if (capability == GL11.GL_DEPTH_TEST) {
            if (enabled) GlStateManager.enableDepth();
            else GlStateManager.disableDepth();
        } else if (capability == GL11.GL_BLEND) {
            if (enabled) GlStateManager.enableBlend();
            else GlStateManager.disableBlend();
        } else if (capability == GL11.GL_CULL_FACE) {
            if (enabled) GlStateManager.enableCull();
            else GlStateManager.disableCull();
        } else if (capability == GL11.GL_LIGHTING) {
            if (enabled) GlStateManager.enableLighting();
            else GlStateManager.disableLighting();
        } else if (capability == GL11.GL_COLOR_MATERIAL) {
            if (enabled) GlStateManager.enableColorMaterial();
            else GlStateManager.disableColorMaterial();
        } else if (capability == GL12.GL_RESCALE_NORMAL) {
            if (enabled) GlStateManager.enableRescaleNormal();
            else GlStateManager.disableRescaleNormal();
        } else if (capability == GL11.GL_NORMALIZE) {
            if (enabled) GlStateManager.enableNormalize();
            else GlStateManager.disableNormalize();
        } else if (capability == GL11.GL_POLYGON_OFFSET_FILL) {
            if (enabled) GlStateManager.enablePolygonOffset();
            else GlStateManager.disablePolygonOffset();
        } else if (capability == GL11.GL_COLOR_LOGIC_OP) {
            if (enabled) GlStateManager.enableColorLogic();
            else GlStateManager.disableColorLogic();
        } else if (capability == GL11.GL_FOG) {
            if (enabled) GlStateManager.enableFog();
            else GlStateManager.disableFog();
        } else if (capability == GL11.GL_TEXTURE_2D) {
            if (enabled) GlStateManager.enableTexture2D();
            else GlStateManager.disableTexture2D();
        }
    }

    public static float[] color(WorldClient world, EntityLivingBase view, float partialTicks, float red, float green, float blue) {
        partialTicks = renderPartialTicks(partialTicks);
        if (density(world, view, partialTicks) == 0) return null;
        float fade = eventFadeStrength(world);
        return new float[] {
                red + ((float)appearance.fog.xCoord - red) * fade,
                green + ((float)appearance.fog.yCoord - green) * fade,
                blue + ((float)appearance.fog.zCoord - blue) * fade
        };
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

    /** Normal distance masking is suppressed only inside the active mist ceiling. */
    public static boolean shouldSuppressDistanceGradient(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.renderViewEntity == null
                || !active(mc.theWorld, mc.renderViewEntity) || !eventFadeTarget) {
            return false;
        }
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(mc.theWorld, mc.renderViewEntity, partialTicks);
        // The entry cover and wall own the first four blocks too, even before
        // density() enables terrain fog. Above the ceiling, retain normal masking.
        return appearance.depth > 0.0F || isWaterView(mc.theWorld, mc.renderViewEntity, partialTicks);
    }

    /**
     * Clouds still need depth testing against terrain, but they must not write a nearer
     * depth value than the final mist wall. Otherwise the wall fails its depth test and
     * vanilla cloud geometry remains visible through the mist.
     */
    public static boolean shouldDisableCloudDepthWrites() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null
                || !(mc.renderViewEntity instanceof EntityLivingBase)
                || !eventFadeTarget) {
            return false;
        }
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(mc.theWorld, view)) {
            return false;
        }
        appearance.update(mc.theWorld, view, renderPartialTicks(0.0F));
        return appearance.depth > 0.0F;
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
        // Keep the pass deferred for the whole fade, including fade-out. Switching
        // back to vanilla ordering while the volume is still visible exposes the
        // cloud layer through the fading mist and recreates the horizon seam.
        return active(mc.theWorld, view);
    }

    private static boolean shouldSuppressMistHorizon(Minecraft mc) {
        if (mc == null || mc.theWorld == null
                || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return false;
        }
        return active(mc.theWorld, (EntityLivingBase) mc.renderViewEntity) && eventFadeTarget;
    }

    /** Draw the same solid, fixed-function fog wall used by Misty World's sky renderer. */
    public static void renderSkyFogWall(float suppliedPartialTicks) {
        renderFogWall(suppliedPartialTicks);
    }

    /** The screen-space transition stays after terrain so entering mist remains opaque. */
    public static void renderTopTransition() {
        renderTopTransitionCover();
    }

    private static void renderFogWall(float suppliedPartialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return;
        }
        WorldClient world = mc.theWorld;
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        // The sky wall is the far-side mask used by the original Misty World renderer.
        // Keep its visibility tied to the event switch itself: the layered ceiling can
        // animate its opacity, but this mask must snap on/off with that same event so it
        // never drifts out of sync or follows the photo camera during a fade.
        if (!active(world, view) || !eventFadeTarget) {
            return;
        }

        float partialTicks = renderPartialTicks(suppliedPartialTicks);
        appearance.update(world, view, partialTicks);
        updateTopTransitionDirection(world, view, partialTicks);
        // Keep the wall present for the whole positional handoff. The screen cover handles
        // the transition's opacity, while this pinned wall must still mask the lower sky in
        // the first four blocks below the ceiling; skipping that band creates a visible gap
        // while descending through the top edge. EntityRenderer draws clouds immediately
        // before this callback, so the pinned edge masks their far-side layer.
        if (appearance.depth <= 0.0F) return;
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
        float red = (float) appearance.fog.xCoord;
        float green = (float) appearance.fog.yCoord;
        float blue = (float) appearance.fog.zCoord;

        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousTextureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        boolean previousFog = GL11.glIsEnabled(GL11.GL_FOG);
        GL20.glUseProgram(0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushClientAttrib(CLIENT_ALL_ATTRIB_BITS);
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
            // SkyRendererMist disables blending before drawing its wall. Keep its fixed
            // function state instead of compositing a custom overlay over the sky.
            GL11.glDisable(GL11.GL_BLEND);
            // RenderGlobal enters this hook with culling enabled. SkyRendererMist disables
            // culling for the wall so every inward-facing panel is rendered; leaving the
            // vanilla state here drops alternating panels and creates radial seams.
            GL11.glDisable(GL11.GL_CULL_FACE);
            // Draw the wall at its geometric depth before translucent terrain. It
            // must cover clouds beyond the mist volume, while closer world geometry
            // remains visible. Forcing far-plane depth lets those distant clouds
            // reject the wall. Water draws afterward, so seabed depth cannot cut it.
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_COLOR_MATERIAL);

            Tessellator tessellator = Tessellator.instance;
            int sides = 16;
            // The source renderer's panels share exact mathematical edges. Core-profile
            // rasterizers can leave a one-pixel crack at those shared edges; overlap the
            // tangential edge by half a block so the wall remains a continuous cover.
            double width = Math.sin(Math.toRadians(180.0D / sides)) * distance + 0.5D;
            double offset = Math.cos(Math.toRadians(180.0D / sides)) * distance;
            for (int side = 0; side < sides; side++) {
                GL11.glRotatef(360.0F / sides, 0.0F, 1.0F, 0.0F);
                tessellator.startDrawingQuads();
                // Match SkyRendererMist: the wall itself is not animated. Event timing is
                // shared through eventFadeTarget above; only the volumetric ceiling fades.
                GL11.glColor4f(red, green, blue, 1.0F);
                tessellator.setColorRGBA_F(red, green, blue, 0.5F);
                tessellator.addVertex(-offset, wallTop, -width);
                tessellator.addVertex(-offset, wallTop, width);
                tessellator.setColorRGBA_F(red, green, blue, 0.5F);
                tessellator.addVertex(-offset, -wallDepth, width);
                tessellator.setColorRGBA_F(red, green, blue, 1.0F);
                tessellator.addVertex(-offset, -wallDepth, -width);
                tessellator.draw();
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopClientAttrib();
            GL11.glPopAttrib();
            // GL_TRANSFORM_BIT restores matrix mode saved at push time. Restore caller mode
            // after popping attributes, otherwise a projection-mode caller is left in modelview.
            GL11.glMatrixMode(previousMatrixMode);
            GlTextureStateCompat.activate(previousTextureUnit);
            GlTextureStateCompat.activateClient(previousClientTexture);
            // Restore the caller's fog state, including Beddium's mirrored fog flag.
            if (previousFog) FogStateCompat.enableFog();
            else FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
            synchronizeCachedRenderState(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),
                    GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE));
        }
    }

    /** Cover the complete top-transition band after world geometry, before hand/HUD rendering. */
    private static void renderTopTransitionCover() {
        // The ceiling is one continuous two-sided transition. The lower half is positional,
        // so descending through it fades back out at the lower edge instead of staying opaque
        // until the cover disappears. The upper half keeps separate speed ramps: descending
        // uses the established fast entry, while ascending reverses it.
        if (!eventFadeTarget || !topTransitionDirectionKnown
                || appearance.depth <= 0.0F || appearance.depth >= 8.0F) return;
        float transition;
        if (appearance.depth >= TOP_TRANSITION_HANDOFF_DEPTH) {
            float lowerBand = 8.0F - TOP_TRANSITION_HANDOFF_DEPTH;
            transition = MathHelper.clamp_float(
                    (8.0F - appearance.depth) / lowerBand, 0.0F, 1.0F);
        } else {
            float fadeDepth = topTransitionEntering
                    ? TOP_TRANSITION_ENTER_FADE_DEPTH : TOP_TRANSITION_EXIT_FADE_DEPTH;
            transition = MathHelper.clamp_float(
                    appearance.depth / fadeDepth, 0.0F, 1.0F);
        }
        float alpha = transition * transition * (3.0F - 2.0F * transition);
        if (alpha <= 0.0F) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.displayWidth <= 0 || mc.displayHeight <= 0) return;
        alpha *= eventFadeStrength(mc.theWorld);
        if (alpha <= 0.0F) return;

        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousTextureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        boolean fogEnabled = GL11.glIsEnabled(GL11.GL_FOG);
        GL20.glUseProgram(0);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushClientAttrib(CLIENT_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            FogStateCompat.disableFog();
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            // The vanilla sky path normally has lighting disabled, but clouds can leave
            // the fixed-function lighting bit enabled on optimized renderers. The cover's
            // vertex colour is the live mist colour and must not be lightmap-modulated.
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_COLOR_MATERIAL);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0D, mc.displayWidth, mc.displayHeight, 0.0D, -1.0D, 1.0D);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glLoadIdentity();

            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_F(
                    (float) appearance.fog.xCoord,
                    (float) appearance.fog.yCoord,
                    (float) appearance.fog.zCoord,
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
            GL11.glPopClientAttrib();
            GL11.glPopAttrib();
            GL11.glMatrixMode(previousMatrixMode);
            GlTextureStateCompat.activate(previousTextureUnit);
            GlTextureStateCompat.activateClient(previousClientTexture);
            if (fogEnabled) FogStateCompat.enableFog();
            else FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
            synchronizeCachedRenderState(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),
                    GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE));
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
        float fade = eventFadeStrength(world);
        updateTopTransitionDirection(world, view, partialTicks);
        double px = view.lastTickPosX + (view.posX-view.lastTickPosX)*partialTicks;
        double py = view.lastTickPosY + (view.posY-view.lastTickPosY)*partialTicks;
        double pz = view.lastTickPosZ + (view.posZ-view.lastTickPosZ)*partialTicks;
        int cx = MathHelper.floor_double(px/16), cz = MathHelper.floor_double(pz/16);
        int offset = mc.gameSettings.renderDistanceChunks+2;
        int sample = appearance.depth<4 ? MathHelper.floor_float(appearance.height-0.0025F)
                : MathHelper.ceiling_float_int(appearance.height-9+0.0025F);
        int radius = offset*16+8;
        double x = px-cx*16-8, z = pz-cz*16-8;
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousTextureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushClientAttrib(CLIENT_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        try {
            // The volume shader supplies its own fog; fixed-function fog must not
            // also shade the layers at this earlier terrain boundary.
            FogStateCompat.disableFog();
            lightTexture.bind(world,cx,cz,offset,sample,appearance.depth<4 ? -1 : 1);
            shader.bind();
            shader.integer("fog_mode",appearance.exponentialSquared ? 1 : 0);
            // Fade the volume through its layer alpha. Keeping the shader's distance
            // curve intact avoids multiplying the fade twice (which made the mist look
            // absent until the event transition was almost complete).
            // Normal world fog resumes when the event ends. The ceiling can still
            // fade, but must stop adding its own full-strength distance fog then.
            shader.value("fog_density",eventFadeTarget ? appearance.density : 0.0F);
            shader.color("fog_color",appearance.fog);
            shader.color("main_color",appearance.layer);
            shader.pair("tex_size",lightTexture.size,lightTexture.size);
            shader.pair("center",(float)(x+radius)/(radius*2),(float)(z+radius)/(radius*2));
            shader.value("fog_smooth",1);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER,0);
            // Active mist owns cloud occlusion. Once it ends, keep only the fading
            // color contribution: its planes must not replace terrain depth used
            // by the restored normal fog and cloud passes.
            GL11.glDepthMask(eventFadeTarget);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ZERO);
            for (int n=0;n<=PLANE_COUNT;n++) {
                float layerOffset=-0.0035F+n*LAYER_RANGE;
                shader.value("offset",0.65F-n*COLOR_RANGE);
                double y=appearance.height-4-py+layerOffset;
                if (y-view.getEyeHeight() < -0.1) {
                    shader.value("alpha",PLANE_ALPHA * fade);
                    shader.value("deep",appearance.height-4+layerOffset-MathHelper.floor_float(appearance.height-0.0025F));
                    plane(radius,x,y,z,false);
                }
                // Misty World draws the mirrored set above the camera as the visible
                // ceiling. Keeping its reversed winding preserves the source's depth and
                // light-texture interpolation when the player is below the mist.
                y=appearance.height-4-py-layerOffset;
                if (y-view.getEyeHeight() > 0.1) {
                    shader.value("alpha",Math.min(1.0F,
                            PLANE_ALPHA + Math.max(0.0F,(float)y / 100.0F)) * fade);
                    shader.value("deep",MathHelper.ceiling_float_int(appearance.height-8+0.0025F)
                            -appearance.height+4+layerOffset);
                    plane(radius,x,y,z,true);
                }
            }
            // EntityRenderer completes clouds and the sky mask next, then draws water
            // over the finished atmosphere using the same mist colour and density.
        } finally {
            // Match the original renderer's explicit cleanup. Attribute stacks alone do not
            // reliably restore GLSM-tracked color/alpha/fog state for later HUD rendering.
            GL11.glPopClientAttrib();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(previousTextureUnit);
            GlTextureStateCompat.activateClient(previousClientTexture);
            // The caller restores terrain fog after the complete atmosphere pass.
            FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
            synchronizeCachedRenderState(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),
                    GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE));
        }
    }

    private static void plane(int radius,double x,double y,double z,boolean reverseWinding) {
        Tessellator t=Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(-radius-x,y,-radius-z,0,0);
        if (reverseWinding) {
            t.addVertexWithUV(radius-x,y,-radius-z,1,0);
            t.addVertexWithUV(radius-x,y,radius-z,1,1);
            t.addVertexWithUV(-radius-x,y,radius-z,0,1);
        } else {
            t.addVertexWithUV(-radius-x,y,radius-z,0,1);
            t.addVertexWithUV(radius-x,y,radius-z,1,1);
            t.addVertexWithUV(radius-x,y,-radius-z,1,0);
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
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        if(event.world.isRemote) {
            lightTexture.release();
            resetTopTransitionDirection();
            resetEventFade();
        }
    }
}
