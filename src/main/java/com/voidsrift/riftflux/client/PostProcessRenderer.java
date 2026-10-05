package com.voidsrift.riftflux.client;

import com.gtnewhorizons.angelica.glsm.DisplayListManager;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.sky.SunriseSkyTintHelper;
import com.voidsrift.riftflux.mist.MistRenderer;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

@SideOnly(Side.CLIENT)
public final class PostProcessRenderer {
    private static final File CONFIG_FILE = new File("config/riftflux.cfg");
    private static final PostProcessRenderer INSTANCE = new PostProcessRenderer();
    private static final boolean ANGELICA_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
    private static final int GL_FRAMEBUFFER_BINDING = 36006;
    private static final int GL_COLOR_ATTACHMENT0 = 36064;
    private static final int GL_FRAMEBUFFER_COMPLETE = 36053;
    private static final int GL_RGBA16_INTERNAL_FORMAT = 32859;
    private static final int GL_RGB10_A2_INTERNAL_FORMAT = 32857;
    private static final int GL_UNSIGNED_INT_2_10_10_10_REV = 33640;
    private static final int BLOOM_TEXTURE_UNIT_INDEX = 1;
    private static final int BLOOM_TEXTURE_UNIT = GL13.GL_TEXTURE0 + BLOOM_TEXTURE_UNIT_INDEX;
    private static final int DEPTH_TEXTURE_UNIT_INDEX = 2;
    private static final int DEPTH_TEXTURE_UNIT = GL13.GL_TEXTURE0 + DEPTH_TEXTURE_UNIT_INDEX;
    private static final int CELESTIAL_SKY_TEXTURE_UNIT_INDEX = 3;
    private static final int CELESTIAL_SKY_TEXTURE_UNIT = GL13.GL_TEXTURE0 + CELESTIAL_SKY_TEXTURE_UNIT_INDEX;
    private static final int CLOUD_SCENE_TEXTURE_UNIT = GL13.GL_TEXTURE0 + 4;
    private static final int CLOUD_DEPTH_TEXTURE_UNIT = GL13.GL_TEXTURE0 + 5;

    private int sceneTexture = -1;
    private int celestialSkyTexture = -1;
    private int celestialSkyWidth = -1;
    private int celestialSkyHeight = -1;
    private boolean cloudStarBackgroundBound;
    private int previousCloudSceneTexture;
    private int previousCloudDepthTexture;
    private int cloudBeforeDepthTexture = -1;
    private int cloudAfterDepthTexture = -1;
    private int cloudDepthWidth = -1;
    private int cloudDepthHeight = -1;
    private boolean cloudStarDepthValid;
    private final int[] entityDepthTextures = new int[]{-1, -1, -1, -1};
    private final boolean[] entityDepthValid = new boolean[2];
    private int entityDepthWidth;
    private int entityDepthHeight;
    private int entityCapturePass = -1;
    private int bloomTexture = -1;
    private int bloomFramebuffer = -1;
    private int fullscreenQuadBuffer = -1;
    private boolean fullscreenQuadInitAttempted;
    private int worldFramebuffer = -1;
    private final int[] worldColorTextures = new int[]{-1, -1};
    private int worldDepthTexture = -1;
    private int worldTextureWidth = -1;
    private int worldTextureHeight = -1;
    private int worldColorIndex;
    private int originalFramebuffer;
    private int originalReadBuffer;
    private int originalDrawBuffer;
    private int activeRenderSceneTexture = -1;
    private int activeRenderDepthTexture = -1;
    private boolean persistentWorldRenderActive;
    private boolean persistentWorldPresented;
    private boolean persistentWorldBloomApplied;
    private boolean bloomAppliedBeforeExcludedOverlays;
    private boolean persistentWorldFailed;
    private int depthTexture = -1;
    private int textureWidth = -1;
    private int textureHeight = -1;
    private int bloomTextureWidth = -1;
    private int bloomTextureHeight = -1;
    private boolean bloomTextureHighPrecision;
    private boolean bloomTexturePacked;
    private boolean bloomHighPrecisionUnsupported;
    private boolean bloomPackedUnsupported;
    private int shaderProgram = -1;
    private int uniformScene = -1;
    private int uniformCelestialSky = -1;
    private int uniformCelestialBackground = -1;
    private int uniformCloudBeforeDepth = -1;
    private int uniformCloudAfterDepth = -1;
    private int uniformCloudStarsVisible = -1;
    private int uniformBloomTexture = -1;
    private int uniformDepth = -1;
    private int uniformNearPlane = -1;
    private int uniformFarPlane = -1;
    private int uniformProjectionScaleX = -1;
    private int uniformProjectionScaleY = -1;
    private int uniformProjectionOffsetX = -1;
    private int uniformProjectionOffsetY = -1;
    private int uniformProjectionValid = -1;
    private int uniformFogStart = -1;
    private int uniformFogEnd = -1;
    private int uniformFogValid = -1;
    private int uniformMistFog = -1;
    private int uniformMistFogSquared = -1;
    private int uniformMistBloomHaloFix = -1;
    private int uniformEntityBefore0 = -1;
    private int uniformEntityAfter0 = -1;
    private int uniformEntityBefore1 = -1;
    private int uniformEntityAfter1 = -1;
    private int uniformEntityMaskValid = -1;
    private int uniformTexelSize = -1;
    private int uniformSceneTexelSize = -1;
    private int uniformGamma = -1;
    private int uniformBrightness = -1;
    private int uniformContrast = -1;
    private int uniformExposure = -1;
    private int uniformSaturation = -1;
    private int uniformVibrancy = -1;
    private int uniformLuminosity = -1;
    private int uniformRedMultiplier = -1;
    private int uniformGreenMultiplier = -1;
    private int uniformBlueMultiplier = -1;
    private int uniformColorGradeShadowProtection = -1;
    private int uniformBloomStrength = -1;
    private int uniformBloomThreshold = -1;
    private int uniformBloomRadius = -1;
    private int uniformCelestialBloomStrength = -1;
    private int uniformCelestialBloomThreshold = -1;
    private int uniformCelestialBloomRadius = -1;
    private int uniformSkyStarBrightness = -1;
    private int uniformSkyStarOnlyGate = -1;
    private int uniformCelestialAtmosphereOnly = -1;
    private int uniformCelestialFogMask = -1;
    private int uniformApplyColorGrade = -1;
    private int uniformApplyBloom = -1;
    private int uniformCelestialOnly = -1;
    private int uniformBloomPass = -1;
    private int uniformUseBloomTexture = -1;
    private boolean samplerUniformsUploaded;
    private int cachedUniformWidth = -1;
    private int cachedUniformHeight = -1;
    private float cachedGamma = Float.NaN;
    private float cachedBrightness = Float.NaN;
    private float cachedContrast = Float.NaN;
    private float cachedExposure = Float.NaN;
    private float cachedSaturation = Float.NaN;
    private float cachedVibrancy = Float.NaN;
    private float cachedLuminosity = Float.NaN;
    private float cachedRedMultiplier = Float.NaN;
    private float cachedGreenMultiplier = Float.NaN;
    private float cachedBlueMultiplier = Float.NaN;
    private float cachedColorGradeShadowProtection = Float.NaN;
    private float cachedBloomStrength = Float.NaN;
    private float cachedBloomThreshold = Float.NaN;
    private float cachedBloomRadius = Float.NaN;
    private float cachedCelestialBloomStrength = Float.NaN;
    private float cachedCelestialBloomThreshold = Float.NaN;
    private float cachedCelestialBloomRadius = Float.NaN;
    private float cachedSkyStarBrightness = Float.NaN;
    private float cachedSkyStarOnlyGate = Float.NaN;
    private float cachedApplyColorGrade = Float.NaN;
    private float cachedApplyBloom = Float.NaN;
    private float cachedCelestialOnly = Float.NaN;
    private float cachedUseBloomTexture = Float.NaN;
    private float cachedBloomPass = Float.NaN;
    private long lastConfigCheckMillis;
    private long lastConfigModified = CONFIG_FILE.lastModified();
    private boolean shaderFailed;
    private boolean warnedNoShaderSupport;
    private boolean warnedShaderFailure;
    private boolean warnedConfigReloadFailure;
    private boolean warnedBloomCacheFailure;
    private boolean warnedPersistentWorldFailure;
    private boolean loggedHookReached;
    private boolean loggedFirstRender;
    private boolean lifecycleRegistered;
    private final FloatBuffer projectionMatrix = BufferUtils.createFloatBuffer(16);
    private float projectionNear;
    private float projectionFar;
    private float projectionScaleX;
    private float projectionScaleY;
    private float projectionOffsetX;
    private float projectionOffsetY;
    private boolean projectionValid;
    // Keep the latest non-cloud world fog range. Cloud rendering can replace the GL fog state.
    private float fogStart;
    private float fogEnd;
    private boolean fogValid;
    private boolean deferredCelestialBloomPending;
    private boolean deferredCelestialBloomPassActive;
    // HBM's chainloader can invoke RenderGlobal.renderSky() inside its own pass.
    private int deferredSkyRendererDepth;
    // The outer RenderGlobal return hook follows HBM's renderer return hook.
    private boolean completedDeferredSkyRenderer;

    private PostProcessRenderer() {
    }

    public static void bootstrap() {
        if (!INSTANCE.lifecycleRegistered) {
            INSTANCE.lifecycleRegistered = true;
            MinecraftForge.EVENT_BUS.register(INSTANCE);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null && event.world.isRemote) {
            this.releaseClientResources();
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        this.releaseClientResources();
    }

    public static void beginWorldRender(float partialTicks) {
        INSTANCE.entityDepthValid[0] = false;
        INSTANCE.entityDepthValid[1] = false;
        INSTANCE.entityCapturePass = -1;
        if (!ModConfig.disableEntityBloom && INSTANCE.entityDepthTextures[0] > 0) {
            INSTANCE.releaseEntityDepthTextures();
        }
        INSTANCE.bloomAppliedBeforeExcludedOverlays = false;
        INSTANCE.deferredCelestialBloomPending = false;
        INSTANCE.cloudStarDepthValid = false;
        INSTANCE.deferredSkyRendererDepth = 0;
        INSTANCE.completedDeferredSkyRenderer = false;
        INSTANCE.beginPersistentWorldRender(partialTicks);
    }

    public static void beginEntityBloomCapture() {
        INSTANCE.entityCapturePass = -1;
        Minecraft mc = Minecraft.getMinecraft();
        int pass = MinecraftForgeClient.getRenderPass();
        // Entity passes outside renderWorld, display-list compilation, and disabled
        // post-processing have no bloom source to exclude.
        if (!ModConfig.disableEntityBloom || !ModConfig.enablePostProcessing || pass < 0 || pass > 1
                || isDisplayListRecording() || mc.theWorld == null
                || !ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                || !INSTANCE.currentSettings().enabled || INSTANCE.shaderFailed
                || !GLContext.getCapabilities().OpenGL20 || !INSTANCE.isBloomActive(true, false)) return;
        INSTANCE.ensureEntityDepthTextures(mc.displayWidth, mc.displayHeight);
        INSTANCE.copyDepthTexture(INSTANCE.entityDepthTextures[pass * 2], mc.displayWidth, mc.displayHeight);
        INSTANCE.entityCapturePass = pass;
    }

    public static void endEntityBloomCapture() {
        int pass = INSTANCE.entityCapturePass;
        if (pass < 0) return;
        INSTANCE.copyDepthTexture(INSTANCE.entityDepthTextures[pass * 2 + 1],
                INSTANCE.entityDepthWidth, INSTANCE.entityDepthHeight);
        INSTANCE.entityDepthValid[pass] = true;
        INSTANCE.entityCapturePass = -1;
    }

    private void ensureEntityDepthTextures(int width, int height) {
        if (entityDepthWidth == width && entityDepthHeight == height) return;
        releaseEntityDepthTextures();
        int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            for (int i = 0; i < entityDepthTextures.length; i++) {
                entityDepthTextures[i] = GL11.glGenTextures();
                GlTextureStateCompat.bind(entityDepthTextures[i]);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, 33190, width, height, 0,
                        GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
            }
            entityDepthWidth = width;
            entityDepthHeight = height;
        } finally {
            GlTextureStateCompat.activate(activeTexture);
            GlTextureStateCompat.restore(texture);
        }
    }

    private void releaseEntityDepthTextures() {
        for (int i = 0; i < entityDepthTextures.length; i++) {
            if (entityDepthTextures[i] > 0) GL11.glDeleteTextures(entityDepthTextures[i]);
            entityDepthTextures[i] = -1;
        }
        entityDepthWidth = entityDepthHeight = 0;
        entityDepthValid[0] = entityDepthValid[1] = false;
    }

    public static void finishWorldRender(float partialTicks) {
        INSTANCE.finishPersistentWorldRender(partialTicks);
    }

    public static void captureWorldFogRange(float start, float end) {
        INSTANCE.fogStart = start;
        INSTANCE.fogEnd = end;
        INSTANCE.fogValid = !Float.isNaN(start) && !Float.isInfinite(start)
                && !Float.isNaN(end) && !Float.isInfinite(end)
                && start >= 0.0F && end > start;
    }

    private void beginPersistentWorldRender(float partialTicks) {
        if (persistentWorldRenderActive) {
            finishPersistentWorldRender(partialTicks);
        }
        if (isDisplayListRecording()) {
            return;
        }
        refreshConfigIfChanged();
        Minecraft mc = Minecraft.getMinecraft();
        if (!ModConfig.enablePostProcessPersistentRenderTarget || persistentWorldFailed
                || mc == null || mc.theWorld == null
                || mc.displayWidth <= 0 || mc.displayHeight <= 0 || mc.gameSettings.anaglyph
                || !ModConfig.isPostProcessingActiveForDimension(mc.theWorld.provider.dimensionId)
                || !OpenGlHelper.framebufferSupported
                || MinecraftForgeClient.getStencilBits() != 0 || !GLContext.getCapabilities().OpenGL20) {
            return;
        }
        if (getShaderProgram() <= 0 || !ensurePersistentWorldFramebuffer(mc.displayWidth, mc.displayHeight)) {
            return;
        }

        originalFramebuffer = GL11.glGetInteger(GL_FRAMEBUFFER_BINDING);
        originalReadBuffer = GL11.glGetInteger(GL11.GL_READ_BUFFER);
        originalDrawBuffer = GL11.glGetInteger(GL11.GL_DRAW_BUFFER);
        worldColorIndex = 0;
        persistentWorldPresented = false;
        persistentWorldBloomApplied = false;
        bindPersistentWorldTarget(worldColorIndex);
        GL11.glViewport(0, 0, mc.displayWidth, mc.displayHeight);
        persistentWorldRenderActive = true;
    }

    private void finishPersistentWorldRender(float partialTicks) {
        if (!persistentWorldRenderActive) {
            return;
        }
        PostProcessDimensionSettings settings = currentSettings();
        try {
            if (!persistentWorldPresented) {
                if (!settings.bloomAffectsHeldItem && !persistentWorldBloomApplied) {
                    renderPersistentWorldPass(partialTicks, false, true, false, false);
                }
                if (persistentWorldRenderActive) {
                    renderPersistentWorldPass(partialTicks, true, settings.bloomAffectsHeldItem, false, true);
                }
            }
        } finally {
            if (persistentWorldRenderActive) {
                restoreOriginalFramebuffer();
            }
            persistentWorldRenderActive = false;
            persistentWorldPresented = false;
            activeRenderSceneTexture = -1;
            activeRenderDepthTexture = -1;
        }
    }

    public static void renderSkyBloomAfterSky(float partialTicks) {
        INSTANCE.refreshConfigIfChanged();
        Minecraft mc = Minecraft.getMinecraft();
        PostProcessDimensionSettings settings = mc == null || mc.theWorld == null
                ? ModConfig.getPostProcessSettings(0)
                : ModConfig.getPostProcessSettings(mc.theWorld.provider.dimensionId);
        if (mc == null || mc.theWorld == null || !ModConfig.enablePostProcessing || INSTANCE.shaderFailed
                || !ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                || !settings.enabled
                || !ModConfig.isPostProcessCelestialBloomDimensionAllowed(mc.theWorld.provider.dimensionId)
                || settings.bloomStrengthPercent <= 0.0F
                || settings.celestialBloomStrengthPercent <= 0.0F) {
            return;
        }
        // The atmosphere mask has its own schedule (including AllDay). The
        // star-emission schedule must not prevent its deferred pass from running.
        boolean atmosphereMaskActive = ModConfig.postProcessCelestialBloomAfterAtmosphere
                && isCelestialAtmosphereMaskActive(mc, partialTicks);
        if (settings.celestialBloomThreshold <= 0.0F
                && INSTANCE.computeStarOnlyGate(mc, partialTicks) <= 0.0F
                && !atmosphereMaskActive) {
            return;
        }
        // Inside the ceiling, bloom the sky before mist can occlude it. Above
        // the ceiling, retain the normal deferred atmosphere mask: global event
        // suppression removes its night sky coverage over distant clouds.
        if (ModConfig.postProcessCelestialBloomAfterAtmosphere
                && !MistRenderer.shouldSuppressDistanceGradient(partialTicks)) {
            // Capture the emission source before translucent clouds change its color.
            // Display-list compilation cannot capture the framebuffer for a rendered frame.
            if (isDisplayListRecording() || mc.displayWidth <= 0 || mc.displayHeight <= 0) {
                return;
            }
            INSTANCE.captureCelestialSky(mc.displayWidth, mc.displayHeight);
            INSTANCE.deferredCelestialBloomPending = true;
            return;
        }
        INSTANCE.renderFrame(partialTicks, false, true, true, "after sky", true, false);
        if (ModConfig.enablePostProcessMultipliedExposure
                && INSTANCE.isMultipliedExposureTimeActive(mc, partialTicks)) {
            // Replay the celestial pass to recreate multiplied exposure.
            INSTANCE.renderFrame(partialTicks, false, true, true, "after sky multiplied exposure", true, false);
        }
    }

    private void renderDeferredCelestialBloom(float partialTicks) {
        if (!deferredCelestialBloomPending) {
            return;
        }
        deferredCelestialBloomPending = false;
        deferredCelestialBloomPassActive = true;
        try {
            renderFrame(partialTicks, false, true, true, "after atmosphere");
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null
                    && ModConfig.enablePostProcessMultipliedExposure
                    && isMultipliedExposureTimeActive(mc, partialTicks)) {
                renderFrame(partialTicks, false, true, true, "after atmosphere multiplied exposure");
            }
        } finally {
            deferredCelestialBloomPassActive = false;
        }
    }

    public static void beginDeferredSkyRenderer() {
        if (INSTANCE.deferredSkyRendererDepth == 0) {
            INSTANCE.completedDeferredSkyRenderer = false;
        }
        INSTANCE.deferredSkyRendererDepth++;
    }

    public static boolean isSkyRendererDeferred() {
        return INSTANCE.deferredSkyRendererDepth > 0;
    }

    public static boolean consumeCompletedDeferredSkyRenderer() {
        if (!INSTANCE.completedDeferredSkyRenderer) {
            return false;
        }
        INSTANCE.completedDeferredSkyRenderer = false;
        return true;
    }

    public static void finishDeferredSkyRenderer(float partialTicks) {
        if (INSTANCE.deferredSkyRendererDepth <= 0) {
            return;
        }
        INSTANCE.deferredSkyRendererDepth--;
        if (INSTANCE.deferredSkyRendererDepth == 0) {
            renderSkyBloomAfterSky(partialTicks);
            INSTANCE.completedDeferredSkyRenderer = true;
        }
    }

    public static void renderWorldBloomBeforeHand(float partialTicks) {
        if (!bloomAffectsHeldItemForCurrentDimension()) {
            INSTANCE.renderFrame(partialTicks, false, true, false, "before held item");
        }
        INSTANCE.renderDeferredCelestialBloom(partialTicks);
    }

    public static boolean bloomAffectsHeldItemForCurrentDimension() {
        Minecraft mc = Minecraft.getMinecraft();
        return (mc == null || mc.theWorld == null)
                ? ModConfig.postProcessBloomAffectsHeldItem
                : ModConfig.getPostProcessSettings(mc.theWorld.provider.dimensionId).bloomAffectsHeldItem;
    }

    public static boolean shouldDeferBloomExcludedWorldOverlays() {
        Minecraft mc = Minecraft.getMinecraft();
        PostProcessDimensionSettings settings = mc == null || mc.theWorld == null
                ? null
                : ModConfig.getPostProcessSettings(mc.theWorld.provider.dimensionId);
        return mc != null
                && mc.theWorld != null
                && !isDisplayListRecording()
                && ModConfig.enablePostProcessing
                && settings.enabled
                && settings.bloomStrengthPercent > 0.0F
                && ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                && !INSTANCE.shaderFailed;
    }

    public static void prepareBloomExcludedWorldOverlays(float partialTicks) {
        if (bloomAffectsHeldItemForCurrentDimension() && shouldDeferBloomExcludedWorldOverlays()) {
            INSTANCE.renderFrame(partialTicks, false, true, false, "before bloom-excluded world overlays");
            INSTANCE.bloomAppliedBeforeExcludedOverlays = true;
        }
    }

    public static void renderBeforeHud(float partialTicks) {
        INSTANCE.renderDeferredCelestialBloom(partialTicks);
        boolean applyBloom = bloomAffectsHeldItemForCurrentDimension()
                && !INSTANCE.bloomAppliedBeforeExcludedOverlays;
        INSTANCE.renderFrame(partialTicks, true, applyBloom, false, "before GUI overlay", false, true);
        INSTANCE.bloomAppliedBeforeExcludedOverlays = false;
    }

    private void renderFrame(float partialTicks, boolean applyColorGrade, boolean applyBloom, boolean celestialOnly, String stageName) {
        renderFrame(partialTicks, applyColorGrade, applyBloom, celestialOnly, stageName, false, false);
    }

    private void renderFrame(float partialTicks, boolean applyColorGrade, boolean applyBloom, boolean celestialOnly, String stageName, boolean configRefreshed, boolean finalOutput) {
        if (isDisplayListRecording()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.renderViewEntity == null || mc.displayWidth <= 0 || mc.displayHeight <= 0) {
            return;
        }
        if (!loggedHookReached) {
            loggedHookReached = true;
            FMLLog.info("[RiftFlux] Post processing hook reached world frame %s.", stageName);
        }

        if (!configRefreshed) {
            refreshConfigIfChanged();
        }
        if (!ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)) {
            return;
        }
        if (celestialOnly && !ModConfig.isPostProcessCelestialBloomDimensionAllowed(mc.theWorld.provider.dimensionId)) {
            return;
        }
        if (persistentWorldRenderActive) {
            renderPersistentWorldPass(partialTicks, applyColorGrade, applyBloom, celestialOnly, finalOutput);
            return;
        }
        releaseBloomCacheIfUnused();
        if (!shouldRender(applyColorGrade, applyBloom, celestialOnly)) {
            return;
        }
        if (shaderProgram <= 0 && !GLContext.getCapabilities().OpenGL20) {
            shaderFailed = true;
            if (!warnedNoShaderSupport) {
                warnedNoShaderSupport = true;
                FMLLog.warning("[RiftFlux] Post processing disabled: OpenGL 2.0 shader support is unavailable.");
            }
            return;
        }

        int program = getShaderProgram();
        if (program <= 0) {
            return;
        }

        ensureSceneTexture(mc.displayWidth, mc.displayHeight);
        copySceneTexture(mc.displayWidth, mc.displayHeight);
        boolean bloomActive = isBloomActive(applyBloom, celestialOnly);
        boolean cacheEnabled = celestialOnly
                ? ModConfig.enablePostProcessCelestialBloomCache
                : ModConfig.enablePostProcessWorldBloomCache;
        boolean cacheRequested = bloomActive && (cacheEnabled || getBloomResolutionScale() < 0.9999F);
        boolean needsDepth = bloomActive && (!celestialOnly || deferredCelestialBloomPassActive);
        if (needsDepth) {
            copyDepthTexture(mc.displayWidth, mc.displayHeight);
        }
        boolean cachedBloom = cacheRequested && ensureBloomFramebuffer(mc.displayWidth, mc.displayHeight);
        if (cachedBloom) {
            renderBloomPass(partialTicks, celestialOnly);
        }
        renderFullscreen(program, mc.displayWidth, mc.displayHeight, partialTicks, applyColorGrade, applyBloom, celestialOnly, cachedBloom, false);
        if (!loggedFirstRender) {
            loggedFirstRender = true;
            FMLLog.info("[RiftFlux] Post processing rendered first frame %s.", stageName);
        }
    }

    private void refreshConfigIfChanged() {
        if (!ModConfig.enableConfigHotReload && !ModConfig.postProcessConfigHotSwap) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastConfigCheckMillis < 1000L) {
            return;
        }
        lastConfigCheckMillis = now;
        if (!CONFIG_FILE.isFile()) {
            return;
        }
        long modified = CONFIG_FILE.lastModified();
        if (modified != lastConfigModified) {
            lastConfigModified = modified;
            if (ModConfig.reload()) {
                lastConfigModified = CONFIG_FILE.lastModified();
                makamys.satchels.ConfigSatchels.reparse();
                warnedConfigReloadFailure = false;
            } else if (!warnedConfigReloadFailure) {
                warnedConfigReloadFailure = true;
                FMLLog.warning("[RiftFlux] Post processing config hot-swap ignored invalid config/riftflux.cfg. Keeping previous config values.");
            }
        }
    }

    private PostProcessDimensionSettings currentSettings() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc == null || mc.theWorld == null
                ? ModConfig.getPostProcessSettings(0)
                : ModConfig.getPostProcessSettings(mc.theWorld.provider.dimensionId);
    }

    private boolean shouldRender(boolean applyColorGrade, boolean applyBloom, boolean celestialOnly) {
        PostProcessDimensionSettings settings = currentSettings();
        if (!ModConfig.enablePostProcessing || !settings.enabled || shaderFailed) {
            return false;
        }
        return isColorGradeActive(applyColorGrade) || isBloomActive(applyBloom, celestialOnly);
    }

    private boolean isColorGradeActive(boolean applyColorGrade) {
        PostProcessDimensionSettings settings = currentSettings();
        return applyColorGrade
                && (Math.abs(settings.gamma - 0.5F) > 0.001F
                        || Math.abs(settings.brightness) > 0.001F
                        || Math.abs(settings.contrast) > 0.001F
                        || Math.abs(settings.exposure) > 0.001F
                        || Math.abs(settings.saturationPercent) > 0.001F
                        || Math.abs(settings.vibrancyPercent) > 0.001F
                        || Math.abs(settings.luminosityPercent) > 0.001F
                        || Math.abs(settings.redMultiplier - 1.0F) > 0.001F
                        || Math.abs(settings.greenMultiplier - 1.0F) > 0.001F
                        || Math.abs(settings.blueMultiplier - 1.0F) > 0.001F);
    }

    private boolean isBloomActive(boolean applyBloom, boolean celestialOnly) {
        PostProcessDimensionSettings settings = currentSettings();
        return applyBloom && settings.bloomStrengthPercent > 0.0F
                && (!celestialOnly || settings.celestialBloomStrengthPercent > 0.0F);
    }

    private float getBloomResolutionScale() {
        return clamp(currentSettings().bloomResolutionPercent / 100.0F, 0.25F, 1.0F);
    }

    private void renderPersistentWorldPass(float partialTicks, boolean applyColorGrade, boolean applyBloom, boolean celestialOnly, boolean finalOutput) {
        if (persistentWorldPresented) {
            return;
        }
        if (GL11.glGetInteger(GL_FRAMEBUFFER_BINDING) != worldFramebuffer) {
            persistentWorldFailed = true;
            restoreOriginalFramebuffer();
            persistentWorldRenderActive = false;
            warnPersistentWorldFailure("another renderer changed framebuffer ownership during renderWorld");
            renderFrame(partialTicks, applyColorGrade, applyBloom, celestialOnly, "persistent fallback", true, finalOutput);
            return;
        }

        boolean colorGradeActive = isColorGradeActive(applyColorGrade);
        boolean bloomActive = isBloomActive(applyBloom, celestialOnly);
        if (!colorGradeActive && !bloomActive && !finalOutput) {
            return;
        }
        int program = getShaderProgram();
        if (program <= 0) {
            return;
        }

        activeRenderSceneTexture = worldColorTextures[worldColorIndex];
        activeRenderDepthTexture = worldDepthTexture;
        boolean cacheEnabled = celestialOnly
                ? ModConfig.enablePostProcessCelestialBloomCache
                : ModConfig.enablePostProcessWorldBloomCache;
        boolean cacheRequested = bloomActive && (cacheEnabled || getBloomResolutionScale() < 0.9999F);
        boolean cachedBloom = cacheRequested && ensureBloomFramebuffer(worldTextureWidth, worldTextureHeight);
        if (cachedBloom) {
            renderBloomPass(partialTicks, celestialOnly);
        }

        int nextColorIndex = 1 - worldColorIndex;
        if (finalOutput) {
            restoreOriginalFramebuffer();
        } else {
            bindPersistentWorldTarget(nextColorIndex);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153201_h, GL11.GL_TEXTURE_2D, 0, 0);
        }
        try {
            renderFullscreen(program, worldTextureWidth, worldTextureHeight, partialTicks,
                    colorGradeActive, bloomActive, celestialOnly, cachedBloom, false);
        } finally {
            if (!finalOutput) {
                OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153201_h, GL11.GL_TEXTURE_2D, worldDepthTexture, 0);
            }
            activeRenderSceneTexture = -1;
            activeRenderDepthTexture = -1;
        }
        if (finalOutput) {
            persistentWorldPresented = true;
        } else {
            worldColorIndex = nextColorIndex;
            if (!celestialOnly && bloomActive) {
                persistentWorldBloomApplied = true;
            }
        }
    }

    private void releaseBloomCacheIfUnused() {
        if (ModConfig.enablePostProcessWorldBloomCache || ModConfig.enablePostProcessCelestialBloomCache
                || getBloomResolutionScale() < 0.9999F) {
            return;
        }
        this.releaseBloomResources();
    }

    private void releaseBloomResources() {
        if (bloomFramebuffer > 0) {
            OpenGlHelper.func_153174_h(bloomFramebuffer);
            bloomFramebuffer = -1;
        }
        if (bloomTexture > 0) {
            GL11.glDeleteTextures(bloomTexture);
            bloomTexture = -1;
        }
        bloomTextureWidth = -1;
        bloomTextureHeight = -1;
        bloomTextureHighPrecision = false;
        bloomTexturePacked = false;
    }

    private void releaseClientResources() {
        releaseEntityDepthTextures();
        if (vanillaCloudStarProgram > 0) GL20.glDeleteProgram(vanillaCloudStarProgram);
        vanillaCloudStarProgram = 0;
        if (cloudBeforeDepthTexture > 0) GL11.glDeleteTextures(cloudBeforeDepthTexture);
        if (cloudAfterDepthTexture > 0) GL11.glDeleteTextures(cloudAfterDepthTexture);
        cloudBeforeDepthTexture = -1;
        cloudAfterDepthTexture = -1;
        cloudDepthWidth = -1;
        cloudDepthHeight = -1;
        cloudStarDepthValid = false;
        if (persistentWorldRenderActive) {
            restoreOriginalFramebuffer();
        }
        persistentWorldRenderActive = false;
        persistentWorldPresented = false;
        persistentWorldBloomApplied = false;
        bloomAppliedBeforeExcludedOverlays = false;
        activeRenderSceneTexture = -1;
        activeRenderDepthTexture = -1;
        releasePersistentWorldFramebuffer();
        releaseBloomResources();
        if (sceneTexture > 0) {
            GL11.glDeleteTextures(sceneTexture);
            sceneTexture = -1;
        }
        if (celestialSkyTexture > 0) {
            GL11.glDeleteTextures(celestialSkyTexture);
            celestialSkyTexture = -1;
        }
        celestialSkyWidth = -1;
        celestialSkyHeight = -1;
        if (depthTexture > 0) {
            GL11.glDeleteTextures(depthTexture);
            depthTexture = -1;
        }
        releaseFullscreenQuadBuffer();
        textureWidth = -1;
        textureHeight = -1;
    }

    private boolean ensurePersistentWorldFramebuffer(int width, int height) {
        if (worldFramebuffer > 0 && worldTextureWidth == width && worldTextureHeight == height) {
            return true;
        }
        releasePersistentWorldFramebuffer();

        int previousFramebuffer = GL11.glGetInteger(GL_FRAMEBUFFER_BINDING);
        int previousReadBuffer = GL11.glGetInteger(GL11.GL_READ_BUFFER);
        int previousDrawBuffer = GL11.glGetInteger(GL11.GL_DRAW_BUFFER);
        worldTextureWidth = width;
        worldTextureHeight = height;
        worldFramebuffer = OpenGlHelper.func_153165_e();
        worldColorTextures[0] = createPersistentColorTexture(width, height);
        worldColorTextures[1] = createPersistentColorTexture(width, height);
        worldDepthTexture = GL11.glGenTextures();
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            GlTextureStateCompat.bind(worldDepthTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, 33190, width, height, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }

        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldFramebuffer);
        GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
        GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
        OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153200_g, GL11.GL_TEXTURE_2D, worldColorTextures[0], 0);
        OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153201_h, GL11.GL_TEXTURE_2D, worldDepthTexture, 0);
        int status = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e);
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, previousFramebuffer);
        GL11.glReadBuffer(previousReadBuffer);
        GL11.glDrawBuffer(previousDrawBuffer);
        if (status != GL_FRAMEBUFFER_COMPLETE) {
            releasePersistentWorldFramebuffer();
            persistentWorldFailed = true;
            warnPersistentWorldFailure("scene framebuffer is incomplete (status " + status + ")");
            return false;
        }
        return true;
    }

    private int createPersistentColorTexture(int width, int height) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int texture = GL11.glGenTextures();
        try {
            GlTextureStateCompat.bind(texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }
        return texture;
    }

    private void bindPersistentWorldTarget(int colorIndex) {
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldFramebuffer);
        GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
        GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
        OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153200_g, GL11.GL_TEXTURE_2D, worldColorTextures[colorIndex], 0);
        OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153201_h, GL11.GL_TEXTURE_2D, worldDepthTexture, 0);
    }

    private void restoreOriginalFramebuffer() {
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, originalFramebuffer);
        GL11.glReadBuffer(originalReadBuffer);
        GL11.glDrawBuffer(originalDrawBuffer);
    }

    private void releasePersistentWorldFramebuffer() {
        if (worldFramebuffer > 0) {
            OpenGlHelper.func_153174_h(worldFramebuffer);
            worldFramebuffer = -1;
        }
        for (int i = 0; i < worldColorTextures.length; ++i) {
            if (worldColorTextures[i] > 0) {
                GL11.glDeleteTextures(worldColorTextures[i]);
                worldColorTextures[i] = -1;
            }
        }
        if (worldDepthTexture > 0) {
            GL11.glDeleteTextures(worldDepthTexture);
            worldDepthTexture = -1;
        }
        worldTextureWidth = -1;
        worldTextureHeight = -1;
    }

    private void warnPersistentWorldFailure(String reason) {
        if (!warnedPersistentWorldFailure) {
            warnedPersistentWorldFailure = true;
            FMLLog.warning("[RiftFlux] Persistent post-process render target disabled: %s. Falling back to framebuffer copies.", reason);
        }
    }

    private void ensureSceneTexture(int width, int height) {
        if (sceneTexture > 0 && textureWidth == width && textureHeight == height) {
            return;
        }
        if (sceneTexture > 0) {
            GL11.glDeleteTextures(sceneTexture);
        }
        if (depthTexture > 0) {
            GL11.glDeleteTextures(depthTexture);
        }

        textureWidth = width;
        textureHeight = height;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            sceneTexture = GL11.glGenTextures();
            GlTextureStateCompat.bind(sceneTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);

            depthTexture = GL11.glGenTextures();
            GlTextureStateCompat.bind(depthTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_DEPTH_COMPONENT, width, height, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, (ByteBuffer) null);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    private boolean ensureBloomFramebuffer(int width, int height) {
        if (!OpenGlHelper.framebufferSupported) {
            warnBloomCacheFailure("framebuffer objects are unavailable");
            return false;
        }

        int scaledWidth = Math.max(1, Math.round(width * getBloomResolutionScale()));
        int scaledHeight = Math.max(1, Math.round(height * getBloomResolutionScale()));
        boolean packed = ModConfig.postProcessBloomCacheUsePackedFormat && !bloomPackedUnsupported;
        boolean highPrecision = !packed && ModConfig.postProcessBloomCacheHighPrecision && !bloomHighPrecisionUnsupported;
        if (bloomTexture <= 0 || bloomTextureWidth != scaledWidth || bloomTextureHeight != scaledHeight
                || bloomTextureHighPrecision != highPrecision || bloomTexturePacked != packed) {
            createBloomTexture(scaledWidth, scaledHeight, highPrecision, packed);
        }
        if (bloomFramebuffer <= 0) {
            bloomFramebuffer = OpenGlHelper.func_153165_e();
        }
        if (bloomFramebuffer <= 0 || !attachAndValidateBloomFramebuffer()) {
            if (packed) {
                bloomPackedUnsupported = true;
                highPrecision = ModConfig.postProcessBloomCacheHighPrecision && !bloomHighPrecisionUnsupported;
                createBloomTexture(scaledWidth, scaledHeight, highPrecision, false);
                if (bloomFramebuffer > 0 && attachAndValidateBloomFramebuffer()) {
                    return true;
                }
            }
            if (highPrecision) {
                bloomHighPrecisionUnsupported = true;
                createBloomTexture(scaledWidth, scaledHeight, false, false);
                if (bloomFramebuffer > 0 && attachAndValidateBloomFramebuffer()) {
                    return true;
                }
            }
            warnBloomCacheFailure("cache framebuffer is incomplete");
            return false;
        }
        return true;
    }

    private void createBloomTexture(int width, int height, boolean highPrecision, boolean packed) {
        if (bloomTexture > 0) {
            GL11.glDeleteTextures(bloomTexture);
        }

        bloomTextureWidth = width;
        bloomTextureHeight = height;
        bloomTextureHighPrecision = highPrecision;
        bloomTexturePacked = packed;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            bloomTexture = GL11.glGenTextures();
            GlTextureStateCompat.bind(bloomTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            int internalFormat = packed ? GL_RGB10_A2_INTERNAL_FORMAT : highPrecision ? GL_RGBA16_INTERNAL_FORMAT : GL11.GL_RGBA8;
            int pixelType = packed ? GL_UNSIGNED_INT_2_10_10_10_REV : highPrecision ? GL11.GL_UNSIGNED_SHORT : GL11.GL_UNSIGNED_BYTE;
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, internalFormat, width, height, 0, GL11.GL_RGBA, pixelType, (ByteBuffer) null);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    private boolean attachAndValidateBloomFramebuffer() {
        int previousFramebuffer = GL11.glGetInteger(GL_FRAMEBUFFER_BINDING);
        int previousReadBuffer = GL11.glGetInteger(GL11.GL_READ_BUFFER);
        int previousDrawBuffer = GL11.glGetInteger(GL11.GL_DRAW_BUFFER);
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, bloomFramebuffer);
        GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
        GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
        OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153200_g, GL11.GL_TEXTURE_2D, bloomTexture, 0);
        int status = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e);
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, previousFramebuffer);
        GL11.glReadBuffer(previousReadBuffer);
        GL11.glDrawBuffer(previousDrawBuffer);
        return status == GL_FRAMEBUFFER_COMPLETE;
    }

    private void copySceneTexture(int width, int height) {
        copyColorTexture(sceneTexture, width, height);
    }

    private void captureCelestialSky(int width, int height) {
        if (celestialSkyTexture <= 0 || celestialSkyWidth != width || celestialSkyHeight != height) {
            int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
            int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            try {
                if (celestialSkyTexture > 0) {
                    GL11.glDeleteTextures(celestialSkyTexture);
                }
                celestialSkyTexture = GL11.glGenTextures();
                GlTextureStateCompat.bind(celestialSkyTexture);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0,
                        GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
                celestialSkyWidth = width;
                celestialSkyHeight = height;
            } finally {
                GlTextureStateCompat.activate(previousActiveTexture);
                GlTextureStateCompat.restore(previousTexture);
            }
        }
        copyColorTexture(celestialSkyTexture, width, height);
    }

    private void copyColorTexture(int texture, int width, int height) {
        int previousReadBuffer = GL11.glGetInteger(GL11.GL_READ_BUFFER);
        int currentFramebuffer = GL11.glGetInteger(GL_FRAMEBUFFER_BINDING);
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            GlTextureStateCompat.bind(texture);
            GL11.glReadBuffer(currentFramebuffer == 0 ? GL11.GL_BACK : GL_COLOR_ATTACHMENT0);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
        } finally {
            GL11.glReadBuffer(previousReadBuffer);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    private void copyDepthTexture(int width, int height) {
        copyDepthTexture(depthTexture, width, height);
    }

    private void copyDepthTexture(int texture, int width, int height) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            GlTextureStateCompat.bind(texture);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    /** Vanilla clouds share the pre-cloud scene capture with the Angelica path. */
    private int vanillaCloudStarProgram;
    private int vanillaCloudNesting;
    private int previousCloudProgram;
    private boolean vanillaCloudStarsActive;
    private final ByteBuffer cloudColorMask = BufferUtils.createByteBuffer(16);

    public static void beginVanillaCloudStars(float partialTicks) {
        if (ANGELICA_LOADED) return;
        if (INSTANCE.vanillaCloudNesting++ != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!ModConfig.starsKeepBrightnessThroughClouds || mc.theWorld == null
                || resolveSkyStarBrightness(mc, partialTicks) <= 0.001F
                || MistRenderer.shouldSuppressDistanceGradient(partialTicks)) return;
        INSTANCE.previousCloudProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        // Do not replace a shader pack's cloud program.
        if (INSTANCE.previousCloudProgram != 0) return;
        if (INSTANCE.vanillaCloudStarProgram == 0) {
            // A fragment-only compatibility program retains vanilla's generated
            // vertex pipeline, including both face colours and fog coordinates.
            int fragment = INSTANCE.compileShader(GL20.GL_FRAGMENT_SHADER,
                    "#version 120\nuniform sampler2D u_Tex,u_CloudScene,u_CloudDepth; uniform vec2 u_SceneSize; uniform bool u_KeepStarBrightness; uniform float u_AlphaRef;\n"
                    // Use the rendered local sky, not a pre-bloom uniform colour. A
                    // uniform mismatch would add the whole blue sky to every cloud.
                    + "vec3 skyNeighbour(vec2 uv,vec3 center){return texture2D(u_CloudDepth,uv).r==1.0 ? texture2D(u_CloudScene,uv).rgb : center;}\n"
                    + "void main(){float alpha=texture2D(u_Tex,gl_TexCoord[0].xy).a*gl_Color.a; if(alpha<=u_AlphaRef)discard; vec3 added=vec3(0.0);"
                    + "vec2 uv=gl_FragCoord.xy/u_SceneSize; if(u_KeepStarBrightness && texture2D(u_CloudDepth,uv).r==1.0){vec3 scene=texture2D(u_CloudScene,uv).rgb; vec2 stepUV=vec2(3.0)/u_SceneSize; vec3 background=min(min(skyNeighbour(uv+vec2(stepUV.x,0.0),scene),skyNeighbour(uv-vec2(stepUV.x,0.0),scene)),min(skyNeighbour(uv+vec2(0.0,stepUV.y),scene),skyNeighbour(uv-vec2(0.0,stepUV.y),scene))); vec3 detail=max(scene-background,vec3(0.0)); added=alpha*detail*smoothstep(0.03,0.15,max(detail.r,max(detail.g,detail.b)));} gl_FragColor=vec4(added,1.0);}");
            if (fragment < 0) {
                throw new IllegalStateException("Vanilla cloud star shader compilation failed; see shader log");
            }
            int program = GL20.glCreateProgram();
            GL20.glAttachShader(program, fragment);
            GL20.glLinkProgram(program);
            GL20.glDeleteShader(fragment);
            if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                String log = GL20.glGetProgramInfoLog(program, 4096);
                GL20.glDeleteProgram(program);
                throw new IllegalStateException("Vanilla cloud star shader failed: " + log);
            }
            INSTANCE.vanillaCloudStarProgram = program;
        }
        GL20.glUseProgram(INSTANCE.vanillaCloudStarProgram);
        GL20.glUniform1i(GL20.glGetUniformLocation(INSTANCE.vanillaCloudStarProgram, "u_Tex"), 0);
        beginCloudStarBrightness(INSTANCE.vanillaCloudStarProgram, partialTicks);
        GL20.glUseProgram(INSTANCE.previousCloudProgram);
        INSTANCE.vanillaCloudStarsActive = true;
    }

    public static void drawVanillaCloudStarDetail(int mode, int first, int count) {
        if (!INSTANCE.vanillaCloudStarsActive) return;
        INSTANCE.cloudColorMask.clear();
        GL11.glGetBoolean(GL11.GL_COLOR_WRITEMASK, INSTANCE.cloudColorMask);
        // Fancy clouds first draw depth only. Never add star light in that prepass.
        if (INSTANCE.cloudColorMask.get(0) == 0 && INSTANCE.cloudColorMask.get(1) == 0
                && INSTANCE.cloudColorMask.get(2) == 0) return;
        int program = INSTANCE.vanillaCloudStarProgram;
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        float alphaRef = GL11.glIsEnabled(GL11.GL_ALPHA_TEST) ? GL11.glGetFloat(GL11.GL_ALPHA_TEST_REF) : -1.0F;
        GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        try {
            GL20.glUseProgram(program);
            GL20.glUniform1f(GL20.glGetUniformLocation(program, "u_AlphaRef"), alphaRef);
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE);
            GL11.glDepthMask(false);
            // The original cloud draw owns colour, fog, alpha cutouts and depth.
            // This second draw adds only the star contribution lost to its alpha.
            GL11.glDrawArrays(mode, first, count);
        } finally {
            GL20.glUseProgram(previousProgram);
            GL11.glPopAttrib();
        }
    }

    public static void endVanillaCloudStars() {
        if (ANGELICA_LOADED || --INSTANCE.vanillaCloudNesting != 0) return;
        if (!INSTANCE.vanillaCloudStarsActive) return;
        finishCloudStarBrightness();
        GL20.glUseProgram(INSTANCE.previousCloudProgram);
        INSTANCE.vanillaCloudStarsActive = false;
    }

    public static void beginCloudStarBrightness(int program, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean enabled = ModConfig.starsKeepBrightnessThroughClouds && mc != null
                && mc.theWorld != null && mc.renderViewEntity != null
                && mc.displayWidth > 0 && mc.displayHeight > 0
                && resolveSkyStarBrightness(mc, partialTicks) > 0.001F
                && !MistRenderer.shouldSuppressDistanceGradient(partialTicks);
        GL20.glUniform1i(GL20.glGetUniformLocation(program, "u_KeepStarBrightness"), enabled ? 1 : 0);
        if (!enabled) {
            return;
        }
        INSTANCE.ensureSceneTexture(mc.displayWidth, mc.displayHeight);
        INSTANCE.ensureCloudStarDepthTextures(mc.displayWidth, mc.displayHeight);
        INSTANCE.copySceneTexture(mc.displayWidth, mc.displayHeight);
        INSTANCE.copyDepthTexture(INSTANCE.cloudBeforeDepthTexture, mc.displayWidth, mc.displayHeight);
        float[] background = SunriseSkyTintHelper.resolveSkyTintedColor(mc.theWorld, mc, partialTicks);
        GL20.glUniform3f(GL20.glGetUniformLocation(program, "u_SkyBackground"), background[0], background[1], background[2]);
        GL20.glUniform2f(GL20.glGetUniformLocation(program, "u_SceneSize"), mc.displayWidth, mc.displayHeight);
        GL20.glUniform1i(GL20.glGetUniformLocation(program, "u_CloudScene"), 4);
        GL20.glUniform1i(GL20.glGetUniformLocation(program, "u_CloudDepth"), 5);
        int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        INSTANCE.previousCloudSceneTexture = getTextureBinding(CLOUD_SCENE_TEXTURE_UNIT);
        INSTANCE.previousCloudDepthTexture = getTextureBinding(CLOUD_DEPTH_TEXTURE_UNIT);
        GlTextureStateCompat.activate(CLOUD_SCENE_TEXTURE_UNIT);
        GlTextureStateCompat.bind(INSTANCE.sceneTexture);
        GlTextureStateCompat.activate(CLOUD_DEPTH_TEXTURE_UNIT);
        GlTextureStateCompat.bind(INSTANCE.cloudBeforeDepthTexture);
        GlTextureStateCompat.activate(activeTexture);
        INSTANCE.cloudStarBackgroundBound = true;
    }

    public static void finishCloudStarBrightness() {
        if (!INSTANCE.cloudStarBackgroundBound) {
            return;
        }
        INSTANCE.copyDepthTexture(INSTANCE.cloudAfterDepthTexture, INSTANCE.cloudDepthWidth, INSTANCE.cloudDepthHeight);
        INSTANCE.cloudStarDepthValid = true;
        int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        restoreTextureBinding(CLOUD_SCENE_TEXTURE_UNIT, INSTANCE.previousCloudSceneTexture);
        restoreTextureBinding(CLOUD_DEPTH_TEXTURE_UNIT, INSTANCE.previousCloudDepthTexture);
        GlTextureStateCompat.activate(activeTexture);
        INSTANCE.cloudStarBackgroundBound = false;
    }

    private void ensureCloudStarDepthTextures(int width, int height) {
        if (cloudDepthWidth == width && cloudDepthHeight == height) return;
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            if (cloudBeforeDepthTexture > 0) GL11.glDeleteTextures(cloudBeforeDepthTexture);
            if (cloudAfterDepthTexture > 0) GL11.glDeleteTextures(cloudAfterDepthTexture);
            cloudBeforeDepthTexture = createCloudDepthTexture(width, height);
            cloudAfterDepthTexture = createCloudDepthTexture(width, height);
            cloudDepthWidth = width;
            cloudDepthHeight = height;
        } finally {
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    private int createCloudDepthTexture(int width, int height) {
        int texture = GL11.glGenTextures();
        GlTextureStateCompat.bind(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, 33190, width, height, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
        return texture;
    }

    private static boolean isDisplayListRecording() {
        return ANGELICA_LOADED && AngelicaDisplayListState.isRecording();
    }

    /** This nested class is never loaded when Angelica is absent. */
    private static final class AngelicaDisplayListState {

        private AngelicaDisplayListState() {
        }

        private static boolean isRecording() {
            return DisplayListManager.isRecording();
        }
    }

    private void renderBloomPass(float partialTicks, boolean celestialOnly) {
        int program = getBloomProgram();
        if (program > 0) {
            int previousFramebuffer = GL11.glGetInteger(GL_FRAMEBUFFER_BINDING);
            int previousReadBuffer = GL11.glGetInteger(GL11.GL_READ_BUFFER);
            int previousDrawBuffer = GL11.glGetInteger(GL11.GL_DRAW_BUFFER);
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, bloomFramebuffer);
            GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
            GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
            try {
                renderFullscreen(program, bloomTextureWidth, bloomTextureHeight, partialTicks, false, true, celestialOnly, false, true);
            } finally {
                OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, previousFramebuffer);
                GL11.glReadBuffer(previousReadBuffer);
                GL11.glDrawBuffer(previousDrawBuffer);
            }
        }
    }

    private void warnBloomCacheFailure(String reason) {
        if (!warnedBloomCacheFailure) {
            warnedBloomCacheFailure = true;
            FMLLog.warning("[RiftFlux] Bloom cache disabled: %s. Falling back to direct bloom.", reason);
        }
    }

    private void renderFullscreen(int program, int width, int height, float partialTicks, boolean applyColorGrade, boolean applyBloom, boolean celestialOnly, boolean useBloomTexture, boolean bloomPass) {
        PostProcessDimensionSettings settings = currentSettings();
        readProjectionParameters();
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousDefaultTexture = getTextureBinding(OpenGlHelper.defaultTexUnit);
        int previousBloomTexture = getTextureBinding(BLOOM_TEXTURE_UNIT);
        int previousDepthTexture = getTextureBinding(DEPTH_TEXTURE_UNIT);
        int previousCelestialSkyTexture = getTextureBinding(CELESTIAL_SKY_TEXTURE_UNIT);
        int previousCloudBeforeDepth = getTextureBinding(CLOUD_SCENE_TEXTURE_UNIT);
        int previousCloudAfterDepth = getTextureBinding(CLOUD_DEPTH_TEXTURE_UNIT);
        int previousEntityBefore1 = getTextureBinding(GL13.GL_TEXTURE0 + 6);
        int previousEntityAfter1 = getTextureBinding(GL13.GL_TEXTURE0 + 7);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_VIEWPORT_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glViewport(0, 0, width, height);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0D, 1.0D, 0.0D, 1.0D, -1.0D, 1.0D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        boolean depthTextureBound = applyBloom && (!celestialOnly || deferredCelestialBloomPassActive);
        boolean entityMaskActive = applyBloom && !celestialOnly && ModConfig.disableEntityBloom
                && (entityDepthValid[0] || entityDepthValid[1]);
        try {
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GlTextureStateCompat.bind(activeRenderSceneTexture > 0 ? activeRenderSceneTexture : sceneTexture);
            if (useBloomTexture) {
                GlTextureStateCompat.activate(BLOOM_TEXTURE_UNIT);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GlTextureStateCompat.bind(bloomTexture);
            }
            if (depthTextureBound) {
                GlTextureStateCompat.activate(DEPTH_TEXTURE_UNIT);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GlTextureStateCompat.bind(activeRenderDepthTexture > 0 ? activeRenderDepthTexture : depthTexture);
            }
            if (deferredCelestialBloomPassActive) {
                GlTextureStateCompat.activate(CELESTIAL_SKY_TEXTURE_UNIT);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GlTextureStateCompat.bind(celestialSkyTexture);
                if (cloudStarDepthValid && ModConfig.starsKeepBrightnessThroughClouds) {
                    GlTextureStateCompat.activate(CLOUD_SCENE_TEXTURE_UNIT);
                    GlTextureStateCompat.bind(cloudBeforeDepthTexture);
                    GlTextureStateCompat.activate(CLOUD_DEPTH_TEXTURE_UNIT);
                    GlTextureStateCompat.bind(cloudAfterDepthTexture);
                }
            }
            if (entityMaskActive) {
                for (int i = 0; i < entityDepthTextures.length; i++) {
                    GlTextureStateCompat.activate(GL13.GL_TEXTURE0 + 4 + i);
                    GlTextureStateCompat.bind(entityDepthTextures[i]);
                }
            }
            if (useBloomTexture || depthTextureBound) {
                GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            }

            GL20.glUseProgram(program);
            if (!samplerUniformsUploaded) {
                GL20.glUniform1i(uniformScene, 0);
                GL20.glUniform1i(uniformCelestialSky, CELESTIAL_SKY_TEXTURE_UNIT_INDEX);
                GL20.glUniform1i(uniformCloudBeforeDepth, 4);
                GL20.glUniform1i(uniformCloudAfterDepth, 5);
                GL20.glUniform1i(uniformBloomTexture, BLOOM_TEXTURE_UNIT_INDEX);
                GL20.glUniform1i(uniformDepth, DEPTH_TEXTURE_UNIT_INDEX);
                GL20.glUniform1i(uniformEntityBefore0, 4);
                GL20.glUniform1i(uniformEntityAfter0, 5);
                GL20.glUniform1i(uniformEntityBefore1, 6);
                GL20.glUniform1i(uniformEntityAfter1, 7);
                samplerUniformsUploaded = true;
            }
            if (cachedUniformWidth != width || cachedUniformHeight != height) {
                GL20.glUniform2f(uniformTexelSize, 1.0F / (float) width, 1.0F / (float) height);
                cachedUniformWidth = width;
                cachedUniformHeight = height;
            }
            int sourceWidth = activeRenderSceneTexture > 0 ? worldTextureWidth : textureWidth;
            int sourceHeight = activeRenderSceneTexture > 0 ? worldTextureHeight : textureHeight;
            GL20.glUniform2f(uniformSceneTexelSize, 1.0F / sourceWidth, 1.0F / sourceHeight);
            cachedGamma = uploadUniformIfChanged(uniformGamma, clamp01(settings.gamma), cachedGamma);
            cachedBrightness = uploadUniformIfChanged(uniformBrightness, clamp(settings.brightness, -1.0F, 1.0F), cachedBrightness);
            cachedContrast = uploadUniformIfChanged(uniformContrast, clamp(settings.contrast, -1.0F, 1.0F), cachedContrast);
            cachedExposure = uploadUniformIfChanged(uniformExposure, clamp(settings.exposure, -1.0F, 1.0F), cachedExposure);
            cachedSaturation = uploadUniformIfChanged(uniformSaturation, clamp(settings.saturationPercent / 100.0F, -1.0F, 1.0F), cachedSaturation);
            cachedVibrancy = uploadUniformIfChanged(uniformVibrancy, clamp(settings.vibrancyPercent / 100.0F, -1.0F, 1.0F), cachedVibrancy);
            cachedLuminosity = uploadUniformIfChanged(uniformLuminosity, clamp(settings.luminosityPercent / 100.0F, -1.0F, 1.0F), cachedLuminosity);
            cachedRedMultiplier = uploadUniformIfChanged(uniformRedMultiplier, clamp(settings.redMultiplier, 0.0F, 3.0F), cachedRedMultiplier);
            cachedGreenMultiplier = uploadUniformIfChanged(uniformGreenMultiplier, clamp(settings.greenMultiplier, 0.0F, 3.0F), cachedGreenMultiplier);
            cachedBlueMultiplier = uploadUniformIfChanged(uniformBlueMultiplier, clamp(settings.blueMultiplier, 0.0F, 3.0F), cachedBlueMultiplier);
            cachedColorGradeShadowProtection = uploadUniformIfChanged(uniformColorGradeShadowProtection, clamp01(settings.shadowProtectionPercent / 100.0F), cachedColorGradeShadowProtection);
            cachedBloomStrength = uploadUniformIfChanged(uniformBloomStrength, clamp01(settings.bloomStrengthPercent / 100.0F), cachedBloomStrength);
            cachedBloomThreshold = uploadUniformIfChanged(uniformBloomThreshold, clamp01(settings.bloomThreshold), cachedBloomThreshold);
            cachedBloomRadius = uploadUniformIfChanged(uniformBloomRadius, Math.max(0.25F, settings.bloomRadiusPixels), cachedBloomRadius);
            cachedCelestialBloomStrength = uploadUniformIfChanged(uniformCelestialBloomStrength, Math.max(0.0F, settings.celestialBloomStrengthPercent / 100.0F), cachedCelestialBloomStrength);
            cachedCelestialBloomThreshold = uploadUniformIfChanged(uniformCelestialBloomThreshold, clamp01(settings.celestialBloomThreshold / 100.0F), cachedCelestialBloomThreshold);
            cachedCelestialBloomRadius = uploadUniformIfChanged(uniformCelestialBloomRadius, Math.max(0.25F, settings.celestialBloomRadiusPixels), cachedCelestialBloomRadius);
            Minecraft mc = Minecraft.getMinecraft();
            float starBrightness = resolveSkyStarBrightness(mc, partialTicks);
            if (deferredCelestialBloomPassActive) {
                float[] skyBackground = SunriseSkyTintHelper.resolveSkyTintedColor(mc.theWorld, mc, partialTicks);
                GL20.glUniform3f(uniformCelestialBackground, skyBackground[0], skyBackground[1], skyBackground[2]);
            }
            cachedSkyStarBrightness = uploadUniformIfChanged(uniformSkyStarBrightness, clamp01(starBrightness), cachedSkyStarBrightness);
            cachedSkyStarOnlyGate = uploadUniformIfChanged(uniformSkyStarOnlyGate, mc != null && mc.theWorld != null ? computeStarOnlyGate(mc, partialTicks) : 0.0F, cachedSkyStarOnlyGate);
            GL20.glUniform1f(uniformCelestialAtmosphereOnly, deferredCelestialBloomPassActive ? 1.0F : 0.0F);
            GL20.glUniform1f(uniformCloudStarsVisible,
                    deferredCelestialBloomPassActive && cloudStarDepthValid && ModConfig.starsKeepBrightnessThroughClouds ? 1.0F : 0.0F);
            GL20.glUniform1f(uniformCelestialFogMask,
                    deferredCelestialBloomPassActive && isCelestialAtmosphereMaskActive(mc, partialTicks) ? 1.0F : 0.0F);
            GL20.glUniform1f(uniformNearPlane, projectionNear);
            GL20.glUniform1f(uniformFarPlane, projectionFar);
            GL20.glUniform1f(uniformProjectionScaleX, projectionScaleX);
            GL20.glUniform1f(uniformProjectionScaleY, projectionScaleY);
            GL20.glUniform1f(uniformProjectionOffsetX, projectionOffsetX);
            GL20.glUniform1f(uniformProjectionOffsetY, projectionOffsetY);
            GL20.glUniform1f(uniformProjectionValid, projectionValid ? 1.0F : 0.0F);
            GL20.glUniform1f(uniformFogStart, fogStart);
            GL20.glUniform1f(uniformFogEnd, fogEnd);
            GL20.glUniform1f(uniformFogValid, fogValid ? 1.0F : 0.0F);
            float mistDensity = applyBloom && !celestialOnly && mc.theWorld != null
                    && mc.renderViewEntity != null
                    ? MistRenderer.density(mc.theWorld, mc.renderViewEntity, partialTicks) : 0.0F;
            if (mistDensity > 0.0F) {
                net.minecraft.util.Vec3 mistColor = MistRenderer.currentFogColor();
                GL20.glUniform4f(uniformMistFog, (float) mistColor.xCoord,
                        (float) mistColor.yCoord, (float) mistColor.zCoord, mistDensity);
            } else {
                GL20.glUniform4f(uniformMistFog, 0.0F, 0.0F, 0.0F, 0.0F);
            }
            GL20.glUniform1f(uniformMistFogSquared,
                    mistDensity > 0.0F && MistRenderer.currentFogIsExponentialSquared() ? 1.0F : 0.0F);
            GL20.glUniform1f(uniformMistBloomHaloFix, ModConfig.postProcessMistBloomHaloFix ? 1.0F : 0.0F);
            GL20.glUniform2f(uniformEntityMaskValid,
                    entityMaskActive && entityDepthValid[0] ? 1.0F : 0.0F,
                    entityMaskActive && entityDepthValid[1] ? 1.0F : 0.0F);
            cachedApplyColorGrade = uploadUniformIfChanged(uniformApplyColorGrade, applyColorGrade ? 1.0F : 0.0F, cachedApplyColorGrade);
            cachedApplyBloom = uploadUniformIfChanged(uniformApplyBloom, applyBloom ? 1.0F : 0.0F, cachedApplyBloom);
            cachedCelestialOnly = uploadUniformIfChanged(uniformCelestialOnly, celestialOnly ? 1.0F : 0.0F, cachedCelestialOnly);
            cachedUseBloomTexture = uploadUniformIfChanged(uniformUseBloomTexture, useBloomTexture ? 1.0F : 0.0F, cachedUseBloomTexture);
            cachedBloomPass = uploadUniformIfChanged(uniformBloomPass, bloomPass ? 1.0F : 0.0F, cachedBloomPass);

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (!ModConfig.enableAngelicaFullscreenQuadVbo || !ANGELICA_LOADED || !renderFullscreenQuadVbo()) {
                renderFullscreenQuadImmediate();
            }
        } finally {
            GL20.glUseProgram(previousProgram);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPopMatrix();
            GL11.glMatrixMode(previousMatrixMode);
            GL11.glPopAttrib();
            restoreTextureBinding(OpenGlHelper.defaultTexUnit, previousDefaultTexture);
            restoreTextureBinding(BLOOM_TEXTURE_UNIT, previousBloomTexture);
            restoreTextureBinding(DEPTH_TEXTURE_UNIT, previousDepthTexture);
            restoreTextureBinding(CELESTIAL_SKY_TEXTURE_UNIT, previousCelestialSkyTexture);
            restoreTextureBinding(CLOUD_SCENE_TEXTURE_UNIT, previousCloudBeforeDepth);
            restoreTextureBinding(CLOUD_DEPTH_TEXTURE_UNIT, previousCloudAfterDepth);
            restoreTextureBinding(GL13.GL_TEXTURE0 + 6, previousEntityBefore1);
            restoreTextureBinding(GL13.GL_TEXTURE0 + 7, previousEntityAfter1);
            GlTextureStateCompat.activate(previousActiveTexture);
        }
    }

    private void readProjectionParameters() {
        projectionMatrix.clear();
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projectionMatrix);
        float scaleX = projectionMatrix.get(0);
        float scaleY = projectionMatrix.get(5);
        float depthScale = projectionMatrix.get(10);
        float depthOffset = projectionMatrix.get(14);
        float offsetX = projectionMatrix.get(8);
        float offsetY = projectionMatrix.get(9);
        float near = depthOffset / (depthScale - 1.0F);
        float far = depthOffset / (depthScale + 1.0F);
        projectionValid = Math.abs(projectionMatrix.get(11) + 1.0F) <= 0.01F
                && Math.abs(projectionMatrix.get(15)) <= 0.01F
                && scaleX > 0.0F && scaleY > 0.0F
                && near > 0.0F && far > near
                && !Float.isNaN(scaleX) && !Float.isInfinite(scaleX)
                && !Float.isNaN(scaleY) && !Float.isInfinite(scaleY)
                && !Float.isNaN(near) && !Float.isInfinite(near)
                && !Float.isNaN(far) && !Float.isInfinite(far)
                && !Float.isNaN(offsetX) && !Float.isInfinite(offsetX)
                && !Float.isNaN(offsetY) && !Float.isInfinite(offsetY);
        if (projectionValid) {
            projectionNear = near;
            projectionFar = far;
            projectionScaleX = scaleX;
            projectionScaleY = scaleY;
            projectionOffsetX = offsetX;
            projectionOffsetY = offsetY;
        }
    }

    private static int getTextureBinding(int textureUnit) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        GlTextureStateCompat.activate(textureUnit);
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(previousActiveTexture);
        return texture;
    }

    private static void restoreTextureBinding(int textureUnit, int texture) {
        GlTextureStateCompat.activate(textureUnit);
        GlTextureStateCompat.restore(texture);
    }

    private void renderFullscreenQuadImmediate() {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex2f(0.0F, 0.0F);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex2f(1.0F, 0.0F);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex2f(1.0F, 1.0F);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex2f(0.0F, 1.0F);
        GL11.glEnd();
    }

    /**
     * Draws the fixed post-process quad through Angelica's tracked client-array path.
     * Raw GL15/GL11 client-array calls were intentionally not used here: Angelica must see
     * the VBO binding, pointer setup, draw, and client-state stack operations or later
     * entity/item renderers can inherit stale vertex-pointer state.
     */
    private boolean renderFullscreenQuadVbo() {
        if (!ensureFullscreenQuadBuffer()) {
            return false;
        }

        int previousArrayBuffer = AngelicaFullscreenQuad.getBoundVbo();
        int previousClientTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        boolean clientAttribPushed = false;
        try {
            AngelicaFullscreenQuad.pushClientAttrib();
            clientAttribPushed = true;
            AngelicaFullscreenQuad.bindBuffer(GL15.GL_ARRAY_BUFFER, fullscreenQuadBuffer);
            AngelicaFullscreenQuad.enableClientState(GL11.GL_VERTEX_ARRAY);
            GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
            AngelicaFullscreenQuad.enableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            AngelicaFullscreenQuad.vertexPointer(3, GL11.GL_FLOAT, 20, 0L);
            AngelicaFullscreenQuad.texCoordPointer(2, GL11.GL_FLOAT, 20, 12L);
            AngelicaFullscreenQuad.drawArrays(GL11.GL_TRIANGLE_STRIP, 0, 4);
            return true;
        } finally {
            AngelicaFullscreenQuad.bindBuffer(GL15.GL_ARRAY_BUFFER, previousArrayBuffer);
            GlTextureStateCompat.activateClient(previousClientTexture);
            if (clientAttribPushed) {
                AngelicaFullscreenQuad.popClientAttrib();
            }
        }
    }

    private boolean ensureFullscreenQuadBuffer() {
        if (fullscreenQuadBuffer > 0) {
            return true;
        }
        if (fullscreenQuadInitAttempted || !GLContext.getCapabilities().OpenGL15) {
            return false;
        }
        fullscreenQuadInitAttempted = true;

        int previousArrayBuffer = AngelicaFullscreenQuad.getBoundVbo();
        int candidateBuffer = -1;
        boolean initialized = false;
        try {
            candidateBuffer = AngelicaFullscreenQuad.genBuffers();
            if (candidateBuffer <= 0) {
                return false;
            }
            AngelicaFullscreenQuad.bindBuffer(GL15.GL_ARRAY_BUFFER, candidateBuffer);
            FloatBuffer vertices = BufferUtils.createFloatBuffer(20);
            vertices.put(new float[]{
                    0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                    1.0F, 0.0F, 0.0F, 1.0F, 0.0F,
                    0.0F, 1.0F, 0.0F, 0.0F, 1.0F,
                    1.0F, 1.0F, 0.0F, 1.0F, 1.0F
            }).flip();
            AngelicaFullscreenQuad.bufferData(GL15.GL_ARRAY_BUFFER, vertices, GL15.GL_STATIC_DRAW);
            fullscreenQuadBuffer = candidateBuffer;
            initialized = true;
            return true;
        } finally {
            AngelicaFullscreenQuad.bindBuffer(GL15.GL_ARRAY_BUFFER, previousArrayBuffer);
            if (!initialized && candidateBuffer > 0) {
                AngelicaFullscreenQuad.deleteBuffer(candidateBuffer);
            }
        }
    }

    private void releaseFullscreenQuadBuffer() {
        if (fullscreenQuadBuffer > 0 && ANGELICA_LOADED) {
            AngelicaFullscreenQuad.deleteBuffer(fullscreenQuadBuffer);
        }
        fullscreenQuadBuffer = -1;
        fullscreenQuadInitAttempted = false;
    }

    /** Loaded only when Angelica is present; all calls update Angelica's GLSM state tracker. */
    private static final class AngelicaFullscreenQuad {

        private AngelicaFullscreenQuad() {
        }

        private static int getBoundVbo() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getBoundVBO();
        }

        private static int genBuffers() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.glGenBuffers();
        }

        private static void deleteBuffer(int buffer) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glDeleteBuffers(buffer);
        }

        private static void bindBuffer(int target, int buffer) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glBindBuffer(target, buffer);
        }

        private static void bufferData(int target, FloatBuffer data, int usage) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glBufferData(target, data, usage);
        }

        private static void pushClientAttrib() {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glPushClientAttrib(GL11.GL_CLIENT_VERTEX_ARRAY_BIT);
        }

        private static void popClientAttrib() {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glPopClientAttrib();
        }

        private static void enableClientState(int state) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glEnableClientState(state);
        }

        private static void vertexPointer(int size, int type, int stride, long pointer) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glVertexPointer(size, type, stride, pointer);
        }

        private static void texCoordPointer(int size, int type, int stride, long pointer) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glTexCoordPointer(size, type, stride, pointer);
        }

        private static void drawArrays(int mode, int first, int count) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glDrawArrays(mode, first, count);
        }
    }

    private float uploadUniformIfChanged(int location, float value, float cachedValue) {
        if (Float.floatToIntBits(value) != Float.floatToIntBits(cachedValue)) {
            GL20.glUniform1f(location, value);
            return value;
        }
        return cachedValue;
    }

    private int getShaderProgram() {
        if (shaderProgram > 0) {
            return shaderProgram;
        }

        int vertex = compileShader(GL20.GL_VERTEX_SHADER,
                "#version 120\n" +
                        "varying vec2 vTexCoord;\n" +
                        "void main() {\n" +
                        "    vTexCoord = gl_MultiTexCoord0.xy;\n" +
                        "    gl_Position = ftransform();\n" +
                        "}\n");
        String fragmentSource = "#version 120\n" +
                        "uniform sampler2D uScene;\n" +
                        "uniform sampler2D uCelestialSky;\n" +
                        "uniform vec3 uCelestialBackground;\n" +
                        "uniform sampler2D uCloudBeforeDepth;\n" +
                        "uniform sampler2D uCloudAfterDepth;\n" +
                        "uniform float uCloudStarsVisible;\n" +
                        "uniform sampler2D uBloomTexture;\n" +
                        "uniform sampler2D uDepth;\n" +
                        "uniform float uNearPlane;\n" +
                        "uniform float uFarPlane;\n" +
                        "uniform float uProjectionScaleX;\n" +
                        "uniform float uProjectionScaleY;\n" +
                        "uniform float uProjectionOffsetX;\n" +
                        "uniform float uProjectionOffsetY;\n" +
                        "uniform float uProjectionValid;\n" +
                        "uniform float uFogStart;\n" +
                        "uniform float uFogEnd;\n" +
                        "uniform float uFogValid;\n" +
                        "uniform vec4 uMistFog;\n" +
                        "uniform float uMistFogSquared;\n" +
                        "uniform float uMistBloomHaloFix;\n" +
                        "uniform sampler2D uEntityBefore0;\n" +
                        "uniform sampler2D uEntityAfter0;\n" +
                        "uniform sampler2D uEntityBefore1;\n" +
                        "uniform sampler2D uEntityAfter1;\n" +
                        "uniform vec2 uEntityMaskValid;\n" +
                        "uniform vec2 uTexelSize;\n" +
                        "uniform vec2 uSceneTexelSize;\n" +
                        "uniform float uGamma;\n" +
                        "uniform float uBrightness;\n" +
                        "uniform float uContrast;\n" +
                        "uniform float uExposure;\n" +
                        "uniform float uSaturation;\n" +
                        "uniform float uVibrancy;\n" +
                        "uniform float uLuminosity;\n" +
                        "uniform float uRedMultiplier;\n" +
                        "uniform float uGreenMultiplier;\n" +
                        "uniform float uBlueMultiplier;\n" +
                        "uniform float uColorGradeShadowProtection;\n" +
                        "uniform float uBloomStrength;\n" +
                        "uniform float uBloomThreshold;\n" +
                        "uniform float uBloomRadius;\n" +
                        "uniform float uCelestialBloomStrength;\n" +
                        "uniform float uCelestialBloomThreshold;\n" +
                        "uniform float uCelestialBloomRadius;\n" +
                        "uniform float uSkyStarBrightness;\n" +
                        "uniform float uSkyStarOnlyGate;\n" +
                        "uniform float uCelestialAtmosphereOnly;\n" +
                        "uniform float uCelestialFogMask;\n" +
                        "uniform float uApplyColorGrade;\n" +
                        "uniform float uApplyBloom;\n" +
                        "uniform float uCelestialOnly;\n" +
                        "uniform float uUseBloomTexture;\n" +
                        "uniform float uBloomPass;\n" +
                        "varying vec2 vTexCoord;\n" +
                        "float luma(vec3 color) {\n" +
                        "    return dot(color, vec3(0.2126, 0.7152, 0.0722));\n" +
                        "}\n" +
                        "float linearViewZ(float depth) {\n" +
                        "    float z = depth * 2.0 - 1.0;\n" +
                        "    return (2.0 * uNearPlane * uFarPlane) / max(uFarPlane + uNearPlane - z * (uFarPlane - uNearPlane), 0.000001);\n" +
                        "}\n" +
                        "float radialDistance(float depth, vec2 uv) {\n" +
                        "    vec2 ndc = uv * 2.0 - 1.0;\n" +
                        "    float x = (ndc.x + uProjectionOffsetX) / max(uProjectionScaleX, 0.001);\n" +
                        "    float y = (ndc.y + uProjectionOffsetY) / max(uProjectionScaleY, 0.001);\n" +
                        "    float rayScale = sqrt(1.0 + x * x + y * y);\n" +
                        "    return linearViewZ(depth) * rayScale;\n" +
                        "}\n" +
                        "float celestialDepthMask(float depth, vec2 uv) {\n" +
                        "    if (uProjectionValid < 0.5) return step(0.999999, depth);\n" +
                        "    return smoothstep(linearViewZ(0.9994), linearViewZ(0.99995), radialDistance(depth, uv));\n" +
                        "}\n" +
                        "float fogAmount(float depth, vec2 uv) {\n" +
                        "    if (uFogValid < 0.5 || uProjectionValid < 0.5) return 0.0;\n" +
                        "    float distance = radialDistance(depth, uv);\n" +
                        "    float amount = clamp((distance - uFogStart) / max(uFogEnd - uFogStart, 0.001), 0.0, 1.0);\n" +
                        "    return amount * amount * (3.0 - 2.0 * amount);\n" +
                        "}\n" +
                        "float fogAwareCelestialMask(float depth, vec2 uv) {\n" +
                        "    float sceneMask = celestialDepthMask(depth, uv);\n" +
                        "    float skyMask = celestialDepthMask(1.0, uv);\n" +
                        "    return mix(sceneMask, skyMask, fogAmount(depth, uv));\n" +
                        "}\n" +
                        "vec3 graded(vec2 uv) {\n" +
                        "    vec3 original = texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0))).rgb;\n" +
                        "    if (uApplyColorGrade <= 0.5) {\n" +
                        "        return original;\n" +
                        "    }\n" +
                        "    float grey = luma(original);\n" +
                        "    float protect = clamp(uColorGradeShadowProtection, 0.0, 1.0);\n" +
                        "    float gradeMask = smoothstep(protect * 0.35, max(protect, 0.001), grey);\n" +
                        "    vec3 color = pow(max(original, vec3(0.0)), vec3(1.5 - clamp(uGamma, 0.0, 1.0)));\n" +
                        "    color += vec3(uBrightness);\n" +
                        "    color = 0.5 + (1.0 + uContrast) * (color - 0.5);\n" +
                        "    color *= 1.0 + uExposure;\n" +
                        "    if (abs(uSaturation) > 0.00001) {\n" +
                        "        color = mix(vec3(luma(color)), color, 1.0 + uSaturation);\n" +
                        "    }\n" +
                        "    if (abs(uVibrancy) > 0.00001) {\n" +
                        "        float chroma = max(max(color.r, color.g), color.b) - min(min(color.r, color.g), color.b);\n" +
                        "        float vibrancyScale = max(0.0, 1.0 + uVibrancy * (1.0 - clamp(chroma, 0.0, 1.0)));\n" +
                        "        color = mix(vec3(luma(color)), color, vibrancyScale);\n" +
                        "    }\n" +
                        "    if (abs(uLuminosity) > 0.00001) {\n" +
                        "        color = uLuminosity > 0.0 ? mix(color, vec3(1.0), uLuminosity) : mix(color, vec3(0.0), -uLuminosity);\n" +
                        "    }\n" +
                        "    color *= vec3(uRedMultiplier, uGreenMultiplier, uBlueMultiplier);\n" +
                        "    return mix(original, color, gradeMask);\n" +
                        "}\n" +
                        "vec3 bloomSampleAt(vec2 uv) {\n" +
                        "    if (uCelestialAtmosphereOnly > 0.5) uv = clamp(uv, uSceneTexelSize * 0.5, vec2(1.0) - uSceneTexelSize * 0.5);\n" +
                        "    vec4 sceneSample = texture2D(uScene, clamp(uv, vec2(0.0), vec2(1.0)));\n" +
                        "    vec3 raw = sceneSample.rgb;\n" +
                        // Keep the atmosphere mask's fog coverage, but exclude celestial point detail
                        // at geometry depth. A fogged solid surface must receive sky background colour,
                        // rather than using the bright star behind that surface as its emission limit.
                        "    if (uCelestialAtmosphereOnly > 0.5) {\n" +
                        "        float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        "        bool cloudSky = uCloudStarsVisible > 0.5 && texture2D(uCloudBeforeDepth, uv).r == 1.0 && texture2D(uCloudAfterDepth, uv).r == depth;\n" +
                        "        if (depth < 1.0 && !cloudSky) raw = min(raw, uCelestialBackground);\n" +
                        "        else if (uCelestialFogMask > 0.5) raw = min(raw, texture2D(uCelestialSky, clamp(uv, vec2(0.0), vec2(1.0))).rgb);\n" +
                        // Keep the ordinary star-free atmospheric source intact.
                        // Only the additional point light restored through clouds
                        // is gated; suppressing the whole source removes cloud fog.
                        "        if (cloudSky && depth < 1.0) { vec3 sky = texture2D(uCelestialSky, uv).rgb; vec3 atmosphere = min(raw, uCelestialBackground); raw = atmosphere + max(raw - atmosphere, vec3(0.0)) * smoothstep(0.15, 0.5, max(sky.r, max(sky.g, sky.b))); }\n" +
                        "    }\n" +
                        "    float bright = max(max(raw.r, raw.g), raw.b);\n" +
                        "    if (uCelestialOnly > 0.5) {\n" +
                        "        float blueLead = raw.b - max(raw.r, raw.g);\n" +
                        "        float notBlueSky = 1.0 - smoothstep(0.03, 0.18, blueLead);\n" +
                        "        float warmOrWhite = smoothstep(-0.12, 0.18, raw.r - raw.b) * smoothstep(-0.12, 0.18, raw.g - raw.b);\n" +
                        "        float starVisibility = smoothstep(0.04, 0.22, uSkyStarBrightness) * uSkyStarOnlyGate;\n" +
                        "        float starMask = smoothstep(0.006, 0.09, bright) * mix(warmOrWhite, 1.0, starVisibility) * mix(starVisibility, 1.0, uCelestialBloomThreshold);\n" +
                        "        float broadThreshold = mix(1.05, 0.48, uCelestialBloomThreshold);\n" +
                        "        float broadMask = smoothstep(broadThreshold, 1.0, bright) * mix(notBlueSky, 1.0, uCelestialBloomThreshold) * warmOrWhite;\n" +
                        "        float celestialMask = max(starMask, broadMask * uCelestialBloomThreshold);\n" +
                        "        vec3 celestialBloom = clamp(raw * celestialMask * uCelestialBloomStrength, vec3(0.0), vec3(1.0));\n" +
                        "        if (uCelestialAtmosphereOnly > 0.5) {\n" +
                        "            float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        // The blur output takes a 1/2.2 power. Encode coverage in that same domain
                        // so faint mask coverage is not amplified into a bright rim.
                        "            float coverage = mix(1.0, fogAwareCelestialMask(depth, uv), uCelestialFogMask);\n" +
                        "            celestialBloom *= pow(coverage, 2.2);\n" +
                        "        }\n" +
                        "        return celestialBloom;\n" +
                        "    }\n" +
                        "    float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        "    float closeAmount = 1.0 - smoothstep(0.985, 0.9998, depth);\n" +
                        // Only pixels still occupied by an entity are excluded. A later
                        // tile entity or opaque cloud with different depth keeps its bloom.
                        "    if (uEntityMaskValid.x > 0.5) {\n" +
                        "        float before = texture2D(uEntityBefore0, uv).r;\n" +
                        "        float after = texture2D(uEntityAfter0, uv).r;\n" +
                        "        if (after < before && abs(depth - after) < 0.00000012) return vec3(0.0);\n" +
                        "    }\n" +
                        "    if (uEntityMaskValid.y > 0.5) {\n" +
                        "        float before = texture2D(uEntityBefore1, uv).r;\n" +
                        "        float after = texture2D(uEntityAfter1, uv).r;\n" +
                        "        if (after < before && abs(depth - after) < 0.00000012) return vec3(0.0);\n" +
                        "    }\n" +
                        "    closeAmount = closeAmount * closeAmount * (3.0 - 2.0 * closeAmount);\n" +
                        "    float depthBoost = mix(1.0, 7.0, closeAmount);\n" +
                        "    vec3 surfaceLight = raw;\n" +
                        "    if (uMistFog.a > 0.0 && uProjectionValid > 0.5) {\n" +
                        // Bloom through mist is excess radiance over the atmosphere.
                        // Subtracting only scattered fog leaves ordinary lit surfaces
                        // as bright-pass sources, even when they are darker than the
                        // surrounding daytime mist. The proximity boost then gives
                        // those silhouettes a white halo. Positive contrast retains
                        // lights brighter than the mist without blooming its albedo.
                        "        if (uMistBloomHaloFix > 0.5) {\n" +
                        "            surfaceLight = max(raw - uMistFog.rgb, vec3(0.0));\n" +
                        "        } else {\n" +
                        "            float opticalDepth = radialDistance(depth, uv) * uMistFog.a;\n" +
                        "            float visibility = exp(-mix(opticalDepth, opticalDepth * opticalDepth, uMistFogSquared));\n" +
                        "            surfaceLight = max(raw - uMistFog.rgb * (1.0 - visibility), vec3(0.0));\n" +
                        "        }\n" +
                        "    }\n" +
                        "    float surfaceBright = max(max(surfaceLight.r, surfaceLight.g), surfaceLight.b);\n" +
                        "    float surfaceGate = smoothstep(uBloomThreshold, 1.0, surfaceBright);\n" +
                        "    vec3 surfaceExcess = max(surfaceLight - vec3(uBloomThreshold), vec3(0.0)) / max(1.0 - uBloomThreshold, 0.001);\n" +
                        "    vec3 normalBloom = surfaceExcess * surfaceExcess * surfaceGate * surfaceGate * depthBoost;\n" +
                        "    vec3 normalLinear = pow(clamp(normalBloom, vec3(0.0), vec3(1.0)), vec3(2.2));\n" +
                        "    float highlightMarker = step(0.015, sceneSample.a) * (1.0 - step(0.125, sceneSample.a));\n" +
                        "    float highlightBloomScale = clamp((sceneSample.a - 0.02) / 0.10, 0.0, 1.0);\n" +
                        "    float sourceBloomScale = mix(1.0, highlightBloomScale, highlightMarker);\n" +
                        "    return clamp(normalLinear * sourceBloomScale, vec3(0.0), vec3(1.0));\n" +
                        "}\n" +
                        // Interpolate bloom after extracting it at matching color/depth pixel centers.
                        // Sampling filtered color against nearest depth mixes fog/sky colour
                        // with foreground depth and amplifies it into bright geometry rims.
                        "vec3 bloomSample(vec2 uv) {\n" +
                        "    vec2 pixel = clamp(uv, vec2(0.0), vec2(1.0)) / uSceneTexelSize - vec2(0.5);\n" +
                        "    vec2 fraction = fract(pixel);\n" +
                        "    vec2 origin = (floor(pixel) + vec2(0.5)) * uSceneTexelSize;\n" +
                        "    vec3 bottom = mix(bloomSampleAt(origin), bloomSampleAt(origin + vec2(uSceneTexelSize.x, 0.0)), fraction.x);\n" +
                        "    vec3 top = mix(bloomSampleAt(origin + vec2(0.0, uSceneTexelSize.y)), bloomSampleAt(origin + uSceneTexelSize), fraction.x);\n" +
                        "    return mix(bottom, top, fraction.y);\n" +
                        "}\n" +
                        "void main() {\n" +
                        "    vec2 uv = vTexCoord;\n" +
                        "    if (uBloomPass > 0.5) {\n" +
                        "        gl_FragColor = vec4(bloomSample(uv), 1.0);\n" +
                        "        return;\n" +
                        "    }\n" +
                        "    if (uApplyBloom > 0.5) {\n" +
                        "        float activeBloomRadius = mix(uBloomRadius, uCelestialBloomRadius, uCelestialOnly);\n" +
                        "        vec2 step1 = uTexelSize * max(activeBloomRadius, 0.25);\n" +
                        "        vec2 step2 = step1 * 2.0;\n" +
                        "        vec3 bloom;\n" +
                        "        if (uUseBloomTexture > 0.5) {\n" +
                        "            bloom = texture2D(uBloomTexture, clamp(uv, vec2(0.0), vec2(1.0))).rgb * 0.12;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(step1.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(step1.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(0.0, step1.y), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(0.0, step1.y), vec2(0.0), vec2(1.0))).rgb * 0.11;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + step1, vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - step1, vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(step1.x, -step1.y), vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(-step1.x, step1.y), vec2(0.0), vec2(1.0))).rgb * 0.075;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(step2.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(step2.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv + vec2(0.0, step2.y), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom += texture2D(uBloomTexture, clamp(uv - vec2(0.0, step2.y), vec2(0.0), vec2(1.0))).rgb * 0.035;\n" +
                        "            bloom = pow(max(bloom, vec3(0.0)), vec3(1.0 / 2.2));\n" +
                        "        } else {\n" +
                        "            bloom = bloomSample(uv) * 0.12;\n" +
                        "            bloom += bloomSample(uv + vec2(step1.x, 0.0)) * 0.11;\n" +
                        "            bloom += bloomSample(uv - vec2(step1.x, 0.0)) * 0.11;\n" +
                        "            bloom += bloomSample(uv + vec2(0.0, step1.y)) * 0.11;\n" +
                        "            bloom += bloomSample(uv - vec2(0.0, step1.y)) * 0.11;\n" +
                        "            bloom += bloomSample(uv + step1) * 0.075;\n" +
                        "            bloom += bloomSample(uv - step1) * 0.075;\n" +
                        "            bloom += bloomSample(uv + vec2(step1.x, -step1.y)) * 0.075;\n" +
                        "            bloom += bloomSample(uv + vec2(-step1.x, step1.y)) * 0.075;\n" +
                        "            bloom += bloomSample(uv + vec2(step2.x, 0.0)) * 0.035;\n" +
                        "            bloom += bloomSample(uv - vec2(step2.x, 0.0)) * 0.035;\n" +
                        "            bloom += bloomSample(uv + vec2(0.0, step2.y)) * 0.035;\n" +
                        "            bloom += bloomSample(uv - vec2(0.0, step2.y)) * 0.035;\n" +
                        "            bloom = pow(max(bloom, vec3(0.0)), vec3(1.0 / 2.2));\n" +
                        "        }\n" +
                        "        vec3 color = graded(uv);\n" +
                        "        float outputBloomStrength = mix(uBloomStrength * 0.22, 1.15, uCelestialOnly);\n" +
                        "        float bloomReceiver = 1.0;\n" +
                        "        if (uCelestialAtmosphereOnly > 0.5) {\n" +
                        "            float depth = texture2D(uDepth, clamp(uv, vec2(0.0), vec2(1.0))).r;\n" +
                        // Fogged geometry receives the same atmospheric colour as the sky.
                        "            bloomReceiver = mix(1.0, fogAwareCelestialMask(depth, uv), uCelestialFogMask);\n" +
                        "        }\n" +
                        "        color += bloom * uApplyBloom * outputBloomStrength * bloomReceiver;\n" +
                        "        gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);\n" +
                        "        return;\n" +
                        "    }\n" +
                        "    gl_FragColor = vec4(clamp(graded(uv), 0.0, 1.0), 1.0);\n" +
                        "}\n";

        int fragment = compileShader(GL20.GL_FRAGMENT_SHADER, fragmentSource);
        if (vertex <= 0 || fragment <= 0) {
            shaderFailed = true;
            warnShaderFailure("compile");
            return -1;
        }

        shaderProgram = GL20.glCreateProgram();
        GL20.glAttachShader(shaderProgram, vertex);
        GL20.glAttachShader(shaderProgram, fragment);
        GL20.glLinkProgram(shaderProgram);
        if (GL20.glGetProgrami(shaderProgram, GL20.GL_LINK_STATUS) == 0) {
            String log = GL20.glGetProgramInfoLog(shaderProgram, GL20.glGetProgrami(shaderProgram, GL20.GL_INFO_LOG_LENGTH));
            shaderFailed = true;
            GL20.glDeleteProgram(shaderProgram);
            shaderProgram = -1;
            warnShaderFailure("link: " + log);
            return -1;
        }
        cacheUniforms(shaderProgram);
        GL20.glDeleteShader(vertex);
        GL20.glDeleteShader(fragment);
        return shaderProgram;
    }

    private void cacheUniforms(int program) {
        uniformScene = GL20.glGetUniformLocation(program, "uScene");
        uniformCelestialSky = GL20.glGetUniformLocation(program, "uCelestialSky");
        uniformCelestialBackground = GL20.glGetUniformLocation(program, "uCelestialBackground");
        uniformCloudBeforeDepth = GL20.glGetUniformLocation(program, "uCloudBeforeDepth");
        uniformCloudAfterDepth = GL20.glGetUniformLocation(program, "uCloudAfterDepth");
        uniformCloudStarsVisible = GL20.glGetUniformLocation(program, "uCloudStarsVisible");
        uniformBloomTexture = GL20.glGetUniformLocation(program, "uBloomTexture");
        uniformDepth = GL20.glGetUniformLocation(program, "uDepth");
        uniformNearPlane = GL20.glGetUniformLocation(program, "uNearPlane");
        uniformFarPlane = GL20.glGetUniformLocation(program, "uFarPlane");
        uniformProjectionScaleX = GL20.glGetUniformLocation(program, "uProjectionScaleX");
        uniformProjectionScaleY = GL20.glGetUniformLocation(program, "uProjectionScaleY");
        uniformProjectionOffsetX = GL20.glGetUniformLocation(program, "uProjectionOffsetX");
        uniformProjectionOffsetY = GL20.glGetUniformLocation(program, "uProjectionOffsetY");
        uniformProjectionValid = GL20.glGetUniformLocation(program, "uProjectionValid");
        uniformFogStart = GL20.glGetUniformLocation(program, "uFogStart");
        uniformFogEnd = GL20.glGetUniformLocation(program, "uFogEnd");
        uniformFogValid = GL20.glGetUniformLocation(program, "uFogValid");
        uniformMistFog = GL20.glGetUniformLocation(program, "uMistFog");
        uniformMistFogSquared = GL20.glGetUniformLocation(program, "uMistFogSquared");
        uniformMistBloomHaloFix = GL20.glGetUniformLocation(program, "uMistBloomHaloFix");
        uniformEntityBefore0 = GL20.glGetUniformLocation(program, "uEntityBefore0");
        uniformEntityAfter0 = GL20.glGetUniformLocation(program, "uEntityAfter0");
        uniformEntityBefore1 = GL20.glGetUniformLocation(program, "uEntityBefore1");
        uniformEntityAfter1 = GL20.glGetUniformLocation(program, "uEntityAfter1");
        uniformEntityMaskValid = GL20.glGetUniformLocation(program, "uEntityMaskValid");
        uniformTexelSize = GL20.glGetUniformLocation(program, "uTexelSize");
        uniformSceneTexelSize = GL20.glGetUniformLocation(program, "uSceneTexelSize");
        uniformGamma = GL20.glGetUniformLocation(program, "uGamma");
        uniformBrightness = GL20.glGetUniformLocation(program, "uBrightness");
        uniformContrast = GL20.glGetUniformLocation(program, "uContrast");
        uniformExposure = GL20.glGetUniformLocation(program, "uExposure");
        uniformSaturation = GL20.glGetUniformLocation(program, "uSaturation");
        uniformVibrancy = GL20.glGetUniformLocation(program, "uVibrancy");
        uniformLuminosity = GL20.glGetUniformLocation(program, "uLuminosity");
        uniformRedMultiplier = GL20.glGetUniformLocation(program, "uRedMultiplier");
        uniformGreenMultiplier = GL20.glGetUniformLocation(program, "uGreenMultiplier");
        uniformBlueMultiplier = GL20.glGetUniformLocation(program, "uBlueMultiplier");
        uniformColorGradeShadowProtection = GL20.glGetUniformLocation(program, "uColorGradeShadowProtection");
        uniformBloomStrength = GL20.glGetUniformLocation(program, "uBloomStrength");
        uniformBloomThreshold = GL20.glGetUniformLocation(program, "uBloomThreshold");
        uniformBloomRadius = GL20.glGetUniformLocation(program, "uBloomRadius");
        uniformCelestialBloomStrength = GL20.glGetUniformLocation(program, "uCelestialBloomStrength");
        uniformCelestialBloomThreshold = GL20.glGetUniformLocation(program, "uCelestialBloomThreshold");
        uniformCelestialBloomRadius = GL20.glGetUniformLocation(program, "uCelestialBloomRadius");
        uniformSkyStarBrightness = GL20.glGetUniformLocation(program, "uSkyStarBrightness");
        uniformSkyStarOnlyGate = GL20.glGetUniformLocation(program, "uSkyStarOnlyGate");
        uniformCelestialAtmosphereOnly = GL20.glGetUniformLocation(program, "uCelestialAtmosphereOnly");
        uniformCelestialFogMask = GL20.glGetUniformLocation(program, "uCelestialFogMask");
        uniformApplyColorGrade = GL20.glGetUniformLocation(program, "uApplyColorGrade");
        uniformApplyBloom = GL20.glGetUniformLocation(program, "uApplyBloom");
        uniformCelestialOnly = GL20.glGetUniformLocation(program, "uCelestialOnly");
        uniformUseBloomTexture = GL20.glGetUniformLocation(program, "uUseBloomTexture");
        uniformBloomPass = GL20.glGetUniformLocation(program, "uBloomPass");
    }

    private int getBloomProgram() {
        return getShaderProgram();
    }

    private int compileShader(int type, String source) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0) {
            String log = GL20.glGetShaderInfoLog(shader, GL20.glGetShaderi(shader, GL20.GL_INFO_LOG_LENGTH));
            GL20.glDeleteShader(shader);
            warnShaderFailure("shader compile: " + log);
            return -1;
        }
        return shader;
    }

    private void warnShaderFailure(String reason) {
        if (!warnedShaderFailure) {
            warnedShaderFailure = true;
            FMLLog.warning("[RiftFlux] Post processing shader failed (%s).", reason);
        }
    }

    private static float clamp01(float value) {
        return clamp(value, 0.0F, 1.0F);
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    private static float computeStarOnlyGate(Minecraft mc, float partialTicks) {
        if (isTwilightForestSky(mc) && ModConfig.suppressTwilightForestStars) {
            return 1.0F;
        }
        long worldTime = mc.theWorld.getWorldTime() % 24000L;
        float time = (float) worldTime + partialTicks;
        if (time < 0.0F) {
            time += 24000.0F;
        }
        float start = clampTime(ModConfig.postProcessCelestialBloomStartTime);
        float end = clampTime(ModConfig.postProcessCelestialBloomEndTime);
        float windowLength = wrapTime(end - start);
        if (windowLength <= 0.0F) {
            return 1.0F;
        }

        float elapsed = wrapTime(time - start);
        if (elapsed > windowLength) {
            return 0.0F;
        }

        float fadeTicks = Math.min(1500.0F, windowLength * 0.5F);
        if (fadeTicks <= 0.0F) {
            return 1.0F;
        }
        float nightIn = smoothstep(elapsed / fadeTicks);
        float nightOut = smoothstep((windowLength - elapsed) / fadeTicks);
        return clamp01(nightIn * nightOut);
    }

    private static boolean isCelestialAtmosphereMaskActive(Minecraft mc, float partialTicks) {
        if (!ModConfig.enablePostProcessCelestialAtmosphereMask) {
            return false;
        }
        if (ModConfig.postProcessCelestialAtmosphereMaskAllDay) {
            return true;
        }
        if (mc == null || mc.theWorld == null) {
            return false;
        }
        float start = clampTime(ModConfig.postProcessCelestialAtmosphereMaskStartTime);
        float end = clampTime(ModConfig.postProcessCelestialAtmosphereMaskEndTime);
        float windowLength = wrapTime(end - start);
        if (windowLength <= 0.0F) {
            return true;
        }
        float time = wrapTime((float) (mc.theWorld.getWorldTime() % 24000L) + partialTicks);
        return wrapTime(time - start) <= windowLength;
    }

    private boolean isMultipliedExposureTimeActive(Minecraft mc, float partialTicks) {
        if (mc == null || mc.theWorld == null) {
            return false;
        }
        long worldTime = mc.theWorld.getWorldTime() % 24000L;
        float time = (float) worldTime + partialTicks;
        if (time < 0.0F) {
            time += 24000.0F;
        }

        float start = clampTime(ModConfig.postProcessMultipliedExposureStartTime);
        float end = clampTime(ModConfig.postProcessMultipliedExposureEndTime);
        float windowLength = wrapTime(end - start);
        if (windowLength <= 0.0F) {
            return true;
        }
        return wrapTime(time - start) <= windowLength;
    }

    private static float resolveSkyStarBrightness(Minecraft mc, float partialTicks) {
        if (mc == null || mc.theWorld == null) {
            return 0.0F;
        }
        float brightness = mc.theWorld.getStarBrightness(partialTicks);
        if (isTwilightForestSky(mc) && ModConfig.suppressTwilightForestStars) {
            brightness = Math.max(brightness, 1.0F - mc.theWorld.getRainStrength(partialTicks));
        }
        return clamp01(brightness);
    }

    private static boolean isTwilightForestSky(Minecraft mc) {
        return mc != null
                && mc.theWorld != null
                && mc.theWorld.provider != null
                && "twilightforest.world.WorldProviderTwilightForest".equals(
                        mc.theWorld.provider.getClass().getName());
    }

    private static float clampTime(int time) {
        if (time < 0) {
            return 0.0F;
        }
        if (time > 23999) {
            return 23999.0F;
        }
        return (float)time;
    }

    private static float wrapTime(float time) {
        float wrapped = time % 24000.0F;
        return wrapped < 0.0F ? wrapped + 24000.0F : wrapped;
    }

    private static float smoothstep(float value) {
        float t = clamp01(value);
        return t * t * (3.0F - 2.0F * t);
    }
}
