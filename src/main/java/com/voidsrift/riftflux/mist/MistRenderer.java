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
    private static final java.nio.IntBuffer WATER_VIEWPORT_BUFFER = BufferUtils.createIntBuffer(16);
    private static final MistAppearance appearance = new MistAppearance();
    private static WorldClient transitionWorld;
    private static double transitionEyeY = Double.NaN;
    private static boolean topTransitionEntering;
    private static boolean topTransitionDirectionKnown;
    private static boolean worldRenderPass;
    /** Set only by fog application; consumed at the world-to-hand boundary. */
    private static boolean worldFogChanged;
    /** Per-object origin fog mode used by Angelica's FFP shader path. */
    private static boolean objectFogUniform;
    private static WorldClient onsetWorld;
    private static boolean onsetActive;
    private static double onsetStart;
    private static float onsetRed, onsetGreen, onsetBlue;
    private static boolean onsetColorKnown;
    private static final net.minecraft.util.Vec3 onsetPalette =
            net.minecraft.util.Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);

    /** One deadline per event; repeated render consumers do not advance a counter. */
    private static float onsetStrength(WorldClient world, float partialTicks) {
        if (world == null) return 0.0F;
        boolean enabled = CelestialFogEventClientState.isMistActive(world);
        double now = world.getTotalWorldTime() + renderPartialTicks(partialTicks);
        if (onsetWorld != world || onsetActive != enabled) {
            onsetWorld = world;
            onsetActive = enabled;
            onsetStart = now;
            onsetColorKnown = false;
        }
        if (!enabled) return 0.0F;
        if (MistConfig.transitionInSeconds <= 0.0F) return 1.0F;
        float t = MathHelper.clamp_float((float)((now - onsetStart) / (MistConfig.transitionInSeconds * 20.0D)), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }
    private static boolean additiveObjectFog;
    private static boolean preserveObjectFogAlpha;

    public static boolean preservesObjectFogAlpha() {
        return objectFogUniform && preserveObjectFogAlpha;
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
        onsetStrength(world, 0.0F);
        return CelestialFogEventClientState.isMistActive(world)
                && !IsometricPhotoModeController.instance().isActive()
                && !view.isPotionActive(Potion.blindness)
                && !view.isInsideOfMaterial(Material.lava);
    }

    static int getMistHeightForRender(WorldClient world) {
        return CelestialFogEventClientState.getMistHeight(world);
    }

    public static float density(WorldClient world, EntityLivingBase view, float partialTicks) {
        // All mist components follow the synchronized event switch immediately.
        if (!active(world, view)) return 0;
        appearance.update(world, view, renderPartialTicks(partialTicks));
        // Keep vanilla sky rendering above the visible ceiling; the top-entry cover below
        // handles the fixed four-block transition once the camera crosses into the mist.
        // A water viewpoint is different: vanilla switches to its blue water fog before
        // the mist wall/ceiling pass can cover the sky. Keep the event fog active there so
        // the underwater sky and terrain use the same white mist as the dry-world pass.
        return appearance.depth > 4.0F || isWaterView(world, view, partialTicks)
                ? appearance.density * onsetStrength(world, partialTicks) : 0.0F;
    }

    /** Palette from the most recent density sample, shared with bloom extraction. */
    public static net.minecraft.util.Vec3 currentFogColor() {
        return onsetPalette(appearance.fog, onsetStrength(Minecraft.getMinecraft().theWorld, 0.0F));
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
        worldFogChanged = true;
        return true;
    }

    /** True while EntityRenderer is traversing the world, including RenderWorldLast. */
    public static void beginWorldRender() {
        appearance.beginFrame();
        clearObjectFog();
        worldRenderPass = true;
        objectFogUniform = false;
    }

    /** Stop object fog before the first-person hand and all HUD/GUI rendering. */
    public static void endWorldRender() {
        appearance.endFrame();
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
        return active(mc.theWorld, view);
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
        // Keep object fog active through the four-block ceiling transition. A custom
        // world-last renderer can run after the screen cover, so relying on draw order
        // alone would leave fishing spots/TESRs visible on top of the transition.
        if (appearance.depth <= 0.0F) {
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
        return true;
    }

    /** End one entity/TESR object draw. */
    public static void clearObjectFog() {
        objectFogUniform = false;
        additiveObjectFog = false;
        preserveObjectFogAlpha = false;
    }

    /** Additive eye textures must fade toward black, not add the mist color to the body. */
    public static boolean beginAdditiveObjectFog() {
        if (!objectFogUniform) {
            return false;
        }
        if (AdditiveFogBackend.ANGELICA_LOADED) {
            additiveObjectFog = true;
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
        setFixedFogColor(appearance.fog, 1.0F);
    }

    private static void setFixedFogColor(float alpha) {
        setFixedFogColor(appearance.fog, alpha);
    }

    private static void setFixedFogColor(net.minecraft.util.Vec3 color) {
        setFixedFogColor(color, 1.0F);
    }

    private static void setFixedFogColor(net.minecraft.util.Vec3 color, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        float strength = onsetStrength(mc.theWorld, 0.0F);
        FOG_COLOR_BUFFER.clear();
        FOG_COLOR_BUFFER.put(onsetColorKnown ? onsetRed + ((float)color.xCoord - onsetRed) * strength : (float)color.xCoord)
                .put(onsetColorKnown ? onsetGreen + ((float)color.yCoord - onsetGreen) * strength : (float)color.yCoord)
                .put(onsetColorKnown ? onsetBlue + ((float)color.zCoord - onsetBlue) * strength : (float)color.zCoord)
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

    public static float[] color(WorldClient world, EntityLivingBase view, float partialTicks, float red, float green, float blue) {
        partialTicks = renderPartialTicks(partialTicks);
        if (density(world, view, partialTicks) == 0) return null;
        float strength = onsetStrength(world, partialTicks);
        return new float[] {
                red + ((float)appearance.fog.xCoord - red) * strength,
                green + ((float)appearance.fog.yCoord - green) * strength,
                blue + ((float)appearance.fog.zCoord - blue) * strength
        };
    }

    /** Capture only EntityRenderer's unfaded fog, never a sky/horizon draw's tint. */
    public static float[] fogColor(WorldClient world, EntityLivingBase view, float partialTicks,
            float red, float green, float blue) {
        float[] result = color(world, view, partialTicks, red, green, blue);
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

    private static float onsetAlpha(float alpha, int planes, float strength) {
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

    /** Normal distance masking is suppressed only inside the active mist ceiling. */
    public static boolean shouldSuppressDistanceGradient(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.renderViewEntity == null
                || !active(mc.theWorld, mc.renderViewEntity)) {
            return false;
        }
        partialTicks = renderPartialTicks(partialTicks);
        appearance.update(mc.theWorld, mc.renderViewEntity, partialTicks);
        // Retain the ordinary far-sky mask until the short roll-in is complete.
        // Suppressing it at the event switch exposed a clear horizon while the
        // roof and terrain were still only partially fogged.
        return onsetStrength(mc.theWorld, partialTicks) >= 1.0F
                && (appearance.depth > 0.0F || isWaterView(mc.theWorld, mc.renderViewEntity, partialTicks));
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
        // The wall and roof share the same immediate event gate.
        if (!active(world, view)) {
            return;
        }

        float partialTicks = renderPartialTicks(suppliedPartialTicks);
        appearance.update(world, view, partialTicks);
        updateTopTransitionDirection(world, view, partialTicks);
        // Keep the shared appearance/transition updates, but omit all wall graphics work.
        if (!MistConfig.renderWalls) return;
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
        float wallStrength = onsetStrength(world, partialTicks);
        float red = (float) appearance.fog.xCoord;
        float green = (float) appearance.fog.yCoord;
        float blue = (float) appearance.fog.zCoord;

        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousTextureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientTexture = GlTextureStateCompat.clientActiveTexture();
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
            GL11.glEnable(GL11.GL_BLEND);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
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
            // One transform and identical shared vertex inputs avoid both cracks from
            // separately rotated panels and double blending in their old overlap strips.
            tessellator.startDrawingQuads();
            GL11.glColor4f(red, green, blue, 1.0F);
            tessellator.setColorRGBA_F(red, green, blue, wallStrength);
            for (int side = 0; side < WALL_SIDES; side++) {
                int next = (side + 1) % WALL_SIDES;
                double x0 = WALL_X[side] * distance, z0 = WALL_Z[side] * distance;
                double x1 = WALL_X[next] * distance, z1 = WALL_Z[next] * distance;
                tessellator.addVertex(x0, wallTop, z0);
                tessellator.addVertex(x1, wallTop, z1);
                tessellator.addVertex(x1, -wallDepth, z1);
                tessellator.addVertex(x0, -wallDepth, z0);
            }
            tessellator.draw();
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
        }
    }

    /** Cover the complete top-transition band after world geometry, before hand/HUD rendering. */
    private static void renderTopTransitionCover() {
        // The ceiling is one continuous two-sided transition. The lower half is positional,
        // so descending through it fades back out at the lower edge instead of staying opaque
        // until the cover disappears. The upper half keeps separate speed ramps: descending
        // uses the established fast entry, while ascending reverses it.
        if (!shouldSuppressMistHorizon(Minecraft.getMinecraft()) || !topTransitionDirectionKnown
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

        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousTextureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientTexture = GlTextureStateCompat.clientActiveTexture();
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
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousTextureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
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
            // Active mist owns cloud occlusion; no volume is drawn once it ends.
            GL11.glDepthMask(true);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ZERO);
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
                    float alpha = onsetAlpha(Math.min(1.0F,
                            planeAlpha + Math.max(0.0F,(float)y / 100.0F)), planeCount + 1, volumeStrength);
                    float deep = MathHelper.ceiling_float_int(appearance.height-8+0.0025F)
                            -appearance.height+4+layerOffset;
                    if (single) singlePassRoof.plane(y,deep,colorOffset,alpha);
                    else if (batch) AngelicaMistRoofBatch.plane(radius,x,y,z,true,deep,colorOffset,alpha);
                    else {
                        shader.value("alpha",alpha);
                        shader.value("deep",deep);
                        plane(radius,x,y,z,true);
                    }
                }
            }
            if (single) singlePassRoof.draw(shader,radius,x,z);
            else if (batch) AngelicaMistRoofBatch.draw(shader);
            if (half) roofTarget.compose();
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
        if (batchRoofUsed) {
            AngelicaMistRoofBatch.release();
            batchRoofUsed = false;
        }
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        if(event.world.isRemote) {
            onsetWorld = null;
            onsetActive = false;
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
