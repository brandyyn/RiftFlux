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
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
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
    private static final boolean EXPERIMENTAL_SKY_MRT = ANGELICA_LOADED && ModConfig.angelicaSkyCaptureCompatible
            && (ModConfig.enablePostProcessAngelicaSkyCapture || Boolean.getBoolean("riftflux.experimental.skyMrt"));
    private static final int GL_COLOR_ATTACHMENT0 = 36064;
    private static final int GL_FRAMEBUFFER_COMPLETE = 36053;
    private static final int GL_DEPTH_STENCIL_ATTACHMENT = 33306;
    private static final int GL_RGBA16_INTERNAL_FORMAT = 32859;
    private static final int GL_RGB10_A2_INTERNAL_FORMAT = 32857;
    private static final int GL_R11F_G11F_B10F_INTERNAL_FORMAT = 35898;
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
    private final WorldBloomFilterTarget diffuseSky = new WorldBloomFilterTarget();
    private boolean diffuseSkyValid, diffuseFogEligible, diffuseFogApplied, diffuseFogPass, diffuseCloudBound;
    private int previousDiffuseCloudTexture;
    private float sourceFogRed, sourceFogGreen, sourceFogBlue, diffuseFogDesaturation, diffuseFogDarkness;
    private int celestialSkyTexture = -1;
    private int celestialSkyWidth = -1;
    private int celestialSkyHeight = -1;
    private boolean cloudStarBackgroundBound;
    private float[] cloudStarSkyBackground;
    private int previousCloudSceneTexture;
    private int previousCloudDepthTexture;
    private int cloudBeforeDepthTexture = -1;
    private int cloudAfterDepthTexture = -1;
    private int cloudDepthWidth = -1;
    private int cloudDepthHeight = -1;
    private boolean cloudDepthStencil;
    private boolean cloudStarDepthValid;
    private final int[] entityDepthTextures = new int[]{-1, -1, -1, -1};
    private final boolean[] entityDepthValid = new boolean[2];
    private int entityDepthWidth;
    private int entityDepthHeight;
    private boolean entityDepthStencil;
    private boolean entityDepthCompact;
    private boolean entityDepthCompactUnsupported;
    private int entityMaskFramebuffer = -1;
    private boolean entityMaskRendering;
    private int entityCapturePass = -1;
    private int pendingEntityCapturePass = -1;
    private int worldFrameTiming = -1;
    private boolean compactPassActive;
    private boolean compactBloomReady;
    private boolean compactFrameActive;
    private int combinedProfile;
    private boolean directStarsDrawn;
    private boolean combinedSkyAllowed;
    private float visibilityPartialTicks, frameStarVisibility = -1.0F;
    private byte frameMistSuppressState = -1;
    private float frameMistSuppressPartialTicks = Float.NaN;
    private byte frameAtmosphereMaskState = -1;
    private float frameAtmosphereMaskPartialTicks = Float.NaN;
    private byte openGl20State;

    private boolean isOpenGl20Supported() {
        byte state = openGl20State;
        if (state != 0) return state > 0;
        boolean supported = GLContext.getCapabilities().OpenGL20;
        openGl20State = supported ? (byte) 1 : (byte) -1;
        return supported;
    }

    private boolean isMistDistanceGradientSuppressed(float partialTicks) {
        if (frameMistSuppressState >= 0 && frameMistSuppressPartialTicks == partialTicks) {
            return frameMistSuppressState != 0;
        }
        boolean suppressed = MistRenderer.shouldSuppressDistanceGradient(partialTicks);
        frameMistSuppressPartialTicks = partialTicks;
        frameMistSuppressState = suppressed ? (byte) 1 : (byte) 0;
        return suppressed;
    }

    private boolean isFrameCelestialAtmosphereMaskActive(Minecraft mc, float partialTicks) {
        if (frameAtmosphereMaskState >= 0 && frameAtmosphereMaskPartialTicks == partialTicks) {
            return frameAtmosphereMaskState != 0;
        }
        boolean active = isCelestialAtmosphereMaskActive(mc, partialTicks);
        frameAtmosphereMaskPartialTicks = partialTicks;
        frameAtmosphereMaskState = active ? (byte) 1 : (byte) 0;
        return active;
    }

    // Direct stars, pre-hand depth capture and final composition see the same
    // world frame. Cache zero as well, independently of whether a halo draw ran.
    private float combinedStarVisibility(Minecraft mc, float partialTicks) {
        if (frameStarVisibility >= 0.0F && visibilityPartialTicks == partialTicks) return frameStarVisibility;
        float gate = computeStarOnlyGate(mc, partialTicks);
        float visibility = gate > 0.0F ? gate * smoothstep((resolveSkyStarBrightness(mc, partialTicks) - .04F) / .18F) : 0.0F;
        visibilityPartialTicks = partialTicks;
        frameStarVisibility = visibility;
        return visibility;
    }

    public static boolean canDrawDirectStarHalos(float partialTicks) {
        if (!ModConfig.postProcessDirectStarHalos || !INSTANCE.compactFrameActive
                || INSTANCE.combinedProfile == 0 || !INSTANCE.persistentWorldRenderActive
                || !INSTANCE.useFiveTapFilter(true) || INSTANCE.frameSettings == null
                || INSTANCE.frameSettings.celestialBloomStrengthPercent <= 0.0F
                || INSTANCE.frameSettings.celestialBloomRadiusPixels <= 0.0F) return false;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.theWorld.provider.dimensionId != 0
                || !INSTANCE.combinedSkyAllowed
                || com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController.instance().isActive()) return false;
        return INSTANCE.combinedStarVisibility(mc, partialTicks) > 0.0F;
    }

    public static void markDirectStarsDrawn() {
        INSTANCE.directStarsDrawn = true;
    }
    private int bloomTexture = -1;
    private int bloomFramebuffer = -1;
    private boolean bloomFramebufferValidationAttempted;
    private boolean bloomFramebufferValid;
    private final WorldBloomFilterTarget worldBloomFilterTarget = new WorldBloomFilterTarget();
    private final WorldBloomFilterTarget worldBloomExtractionTarget = new WorldBloomFilterTarget();
    private final WorldBloomFilterTarget celestialBloomFilterTarget = new WorldBloomFilterTarget();
    private final WorldBloomFilterTarget celestialBloomExtractionTarget = new WorldBloomFilterTarget();
    private boolean worldBloomFilterPassActive;
    private boolean worldBloomPrefilteredReady;
    private boolean gpuProfilerUsed;
    private int fullscreenQuadBuffer = -1;
    private boolean fullscreenQuadInitAttempted;
    private int worldFramebuffer = -1;
    private int worldCompositeFramebuffer = -1;
    private final int[] worldFramebuffers = new int[]{-1, -1};
    private final int[] worldCompositeFramebuffers = new int[]{-1, -1};
    private final int[] worldColorTextures = new int[]{-1, -1};
    private int worldDepthTexture = -1;
    private int handDepthTexture = -1;
    private boolean handTargetActive;
    private int worldTextureWidth = -1;
    private int worldTextureHeight = -1;
    private boolean worldDepthStencil;
    private boolean worldTargetsCompact;
    private boolean sceneDepthStencil;
    private int worldColorIndex;
    private boolean additiveCompositionActive;
    private boolean emptyCelestialCompositionActive;
    private int originalFramebuffer;
    private int originalReadFramebuffer;
    private int activeRenderSceneTexture = -1;
    private int activeRenderDepthTexture = -1;
    private boolean persistentWorldRenderActive;
    private boolean persistentWorldPresented;
    private boolean persistentWorldBloomApplied;
    private int worldBloomDrawSerial;
    private boolean bloomAppliedBeforeExcludedOverlays;
    private boolean persistentWorldFailed;
    private int depthTexture = -1;
    private int textureWidth = -1;
    private int textureHeight = -1;
    private int bloomTextureWidth = -1;
    private int bloomTextureHeight = -1;
    private int bloomTextureFormat;
    private boolean bloomFloatSupportChecked;
    private boolean bloomFloatUnsupported;
    private boolean bloomHighPrecisionUnsupported;
    private boolean bloomPackedUnsupported;
    private final PostProcessPassState passState = new PostProcessPassState();
    // Vertex source depends only on geometry. Keep both handles scoped to this program cache.
    private int triangleVertexShader, quadVertexShader;
    // Keys contain only bounded render-pass flags; values own no World or Entity references.
    private final Int2ObjectOpenHashMap<PostProcessProgram> passPrograms = new Int2ObjectOpenHashMap<PostProcessProgram>(16);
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
    // Immutable dimension settings are shared by every consumer within this world frame.
    private PostProcessDimensionSettings frameSettings;
    private boolean frameDeferBloomExcludedOverlays;
    private int experimentalPerformanceMode;
    private boolean fusionResourcesUsed;
    private boolean fusionPassActive;
    private float[] automaticSkyMatchedFogColor;
    private boolean automaticFogMatchingUsed;

    /** Immutable for this world frame; null means the existing atmosphere path retains ownership. */
    public static float[] getAutomaticSkyMatchedFogColor() {
        return ModConfig.celestialFogPostProcessMatching && ModConfig.enablePostProcessing
                ? INSTANCE.automaticSkyMatchedFogColor : null;
    }

    private float[] prepareAutomaticSkyMatchedFog(Minecraft mc, float partialTicks) {
        if (!ModConfig.celestialFogPostProcessMatching || !ModConfig.enablePostProcessing
                || shaderFailed || mc == null || mc.theWorld == null || frameSettings == null
                || !frameSettings.enabled || mc.gameSettings.anaglyph
                || !frameSettings.colorGradeActive && frameSettings.uploadBloomStrength <= 0
                || com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController.instance().isActive()
                || !ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                || !SunriseSkyTintHelper.shouldMatchFogToSky(mc.theWorld)
                || mc.theWorld.provider.getSkyRenderer() != null
                || MistRenderer.shouldSuppressDistanceGradient(partialTicks)
                || ModConfig.enablePostProcessCompactPipeline || ModConfig.enablePostProcessWorldBloomPreblur
                || ModConfig.enablePostProcessCelestialBloomPreblur
                || frameSettings.uploadBloomStrength > 0 && (!ModConfig.enablePostProcessWorldBloomCache
                        || frameSettings.uploadCelestialBloomStrength > 0 && !ModConfig.enablePostProcessCelestialBloomCache
                        || bloomTextureFormat == 0)) return null;
        if (!(mc.renderViewEntity instanceof net.minecraft.entity.EntityLivingBase)) return null;
        net.minecraft.entity.EntityLivingBase view = (net.minecraft.entity.EntityLivingBase) mc.renderViewEntity;
        net.minecraft.block.Block block = net.minecraft.client.renderer.ActiveRenderInfo.getBlockAtEntityViewpoint(mc.theWorld, view, partialTicks);
        net.minecraft.block.material.Material material = block == null ? net.minecraft.block.material.Material.air : block.getMaterial();
        if (material == net.minecraft.block.material.Material.water || material == net.minecraft.block.material.Material.lava
                || view.isPotionActive(net.minecraft.potion.Potion.blindness)) return null;
        float[] sky = SunriseSkyTintHelper.resolveSkyTintedColor(mc.theWorld, mc, partialTicks);
        if (sky == null) return null;
        boolean celestial = frameSettings.uploadBloomStrength > 0 && frameSettings.uploadCelestialBloomStrength > 0
                && ModConfig.isPostProcessCelestialBloomDimensionAllowed(mc.theWorld.provider.dimensionId);
        float star = resolveSkyStarBrightness(mc, partialTicks);
        float visibility = smoothstep(clamp01((star - .04F) / .18F)) * computeStarOnlyGate(mc, partialTicks);
        int passes = celestial ? ModConfig.enablePostProcessMultipliedExposure
                && isMultipliedExposureTimeActive(mc, partialTicks) ? 2 : 1 : 0;
        automaticFogMatchingUsed = true;
        return PostProcessFogColorMatcher.request(frameSettings, sky, visibility,
                SunriseSkyTintHelper.shouldForceFullSunriseTint(mc.theWorld, partialTicks) ? 0
                        : SunriseSkyTintHelper.getConfiguredFogDesaturationAmount(mc.theWorld, partialTicks),
                SunriseSkyTintHelper.getConfiguredFogDarknessAmount(mc.theWorld, partialTicks), passes,
                ModConfig.enablePostProcessLinearGrading, bloomTextureFormat == 0 ? GL11.GL_RGBA8 : bloomTextureFormat,
                mc.theWorld.getTotalWorldTime());
    }
    private final FloatBuffer projectionMatrix = BufferUtils.createFloatBuffer(16);
    private float projectionNear;
    private float projectionFar;
    private float projectionScaleX;
    private float projectionScaleY;
    private float projectionOffsetX;
    private float projectionOffsetY;
    private boolean projectionValid;
    private boolean worldProjectionCaptured;
    private float cloudRayX, cloudRayY, cloudRayZ, cloudRelativeY;
    private float projectionDepthScale, projectionDepthOffset;
    private float projInvX = 1.0F, projInvY = 1.0F, proj2NearFar, projFarMinusNear;
    private float projSceneEdge0, projSceneEdge1, projMaxCornerRayScale;
    private long projectionRevision;
    // Keep the latest non-cloud world fog range. Cloud rendering can replace the GL fog state.
    private float fogStart;
    private float fogEnd;
    private boolean fogValid;
    private boolean deferredCelestialBloomPending;
    private boolean deferredCelestialEmissionEmpty;
    private float deferredStarBrightness = Float.NaN;
    private boolean deferredCelestialBloomPassActive;
    private boolean celestialSingleSampleExtractionActive;
    private boolean celestialNeutralDiscardActive;
    // HBM's chainloader can invoke RenderGlobal.renderSky() inside its own pass.
    private int deferredSkyRendererDepth;
    // The outer RenderGlobal return hook follows HBM's renderer return hook.
    private boolean completedDeferredSkyRenderer;
    // Snapshot at the frame boundary so a config reload cannot split extraction and presentation modes.
    private int compactDiagnosticStage;

    // Shutdown consumes resource ownership before Angelica destroys its graphics device.
    private boolean resourcesReleasedForShutdown;

    private PostProcessRenderer() {
    }

    public static void bootstrap() {
        if (!INSTANCE.lifecycleRegistered) {
            INSTANCE.lifecycleRegistered = true;
            PostProcessPresentation.initialize();
            MinecraftForge.EVENT_BUS.register(INSTANCE);
            if (ModConfig.postProcessCompactDiagnosticStage == 4) PostProcessBenchmark.register();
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
        INSTANCE.directStarsDrawn = false;
        INSTANCE.refreshConfigIfChanged();
        INSTANCE.experimentalPerformanceMode = ModConfig.postProcessExperimentalPerformanceMode > 0
                && ModConfig.enablePostProcessing
                && !com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController.instance().isActive()
                ? ModConfig.postProcessExperimentalPerformanceMode : 0;
        if (INSTANCE.fusionResourcesUsed) {
            PostProcessPassFusion.ready = false;
            if (INSTANCE.experimentalPerformanceMode != 1) {
                PostProcessPassFusion.release();
                INSTANCE.fusionResourcesUsed = false;
            }
        }
        Minecraft mc = Minecraft.getMinecraft();
        INSTANCE.frameSettings = mc == null || mc.theWorld == null ? null
                : ModConfig.getPostProcessSettings(mc.theWorld.provider.dimensionId);
        INSTANCE.frameDeferBloomExcludedOverlays = ModConfig.enablePostProcessing
                && !INSTANCE.shaderFailed
                && mc != null && mc.theWorld != null
                && INSTANCE.frameSettings != null
                && INSTANCE.frameSettings.enabled
                && INSTANCE.frameSettings.bloomStrengthPercent > 0.0F
                && ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId);
        // Experimental transfers need their own calibration; retain the ordinary atmosphere route.
        INSTANCE.automaticSkyMatchedFogColor = INSTANCE.experimentalPerformanceMode == 0
                ? INSTANCE.prepareAutomaticSkyMatchedFog(mc, partialTicks) : null;
        INSTANCE.compactDiagnosticStage = ModConfig.postProcessCompactDiagnosticStage;
        INSTANCE.combinedProfile = ModConfig.postProcessCombinedProfile;
        INSTANCE.compactFrameActive = INSTANCE.experimentalPerformanceMode != 2
                && (INSTANCE.combinedProfile != 0 || ModConfig.enablePostProcessCompactPipeline) && ModConfig.enablePostProcessing
                && mc != null && mc.theWorld != null && !mc.gameSettings.anaglyph
                && ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                && INSTANCE.frameSettings != null && INSTANCE.frameSettings.enabled
                && (INSTANCE.frameSettings.colorGradeActive || INSTANCE.frameSettings.bloomStrengthPercent > 0.0F)
                && OpenGlHelper.framebufferSupported && INSTANCE.isOpenGl20Supported();
        if (INSTANCE.combinedProfile != 0) {
            PostProcessDimensionSettings settings = INSTANCE.frameSettings;
            // Combined presentation preserves world depth alongside a separate hand depth target.
            INSTANCE.compactFrameActive &= INSTANCE.experimentalPerformanceMode == 0
                    && INSTANCE.compactDiagnosticStage == 0 && settings != null && settings.colorGradeActive
                    && !settings.bloomAffectsHeldItem && settings.bloomStrengthPercent > 0.0F
                    && settings.celestialBloomThreshold == 0.0F && ModConfig.enablePostProcessMasks
                    && !ModConfig.enablePostProcessMultipliedExposure
                    && ModConfig.enablePostProcessPrunedShaderResources;
        }
        if (!INSTANCE.persistentWorldRenderActive) INSTANCE.persistentWorldPresented = false;
        INSTANCE.handTargetActive = false;
        INSTANCE.worldProjectionCaptured = false;
        INSTANCE.cloudRelativeY = Float.NaN;
        INSTANCE.frameStarVisibility = -1.0F;
        INSTANCE.frameMistSuppressState = -1;
        INSTANCE.frameAtmosphereMaskState = -1;
        INSTANCE.combinedSkyAllowed = INSTANCE.compactFrameActive && INSTANCE.combinedProfile != 0
                && INSTANCE.frameSettings.celestialBloomStrengthPercent > 0.0F
                && ModConfig.isPostProcessCelestialBloomDimensionAllowed(mc.theWorld.provider.dimensionId);
        INSTANCE.compactBloomReady = false;
        INSTANCE.worldBloomPrefilteredReady = false;
        INSTANCE.worldFrameTiming = -1;
        if (ModConfig.logPostProcessGpuTimings) {
            INSTANCE.gpuProfilerUsed = true;
            INSTANCE.worldFrameTiming = PostProcessGpuProfiler.begin(10);
        }
        INSTANCE.entityDepthValid[0] = false;
        INSTANCE.entityDepthValid[1] = false;
        INSTANCE.entityCapturePass = -1;
        INSTANCE.pendingEntityCapturePass = -1;
        if ((INSTANCE.experimentalPerformanceMode == 2 || INSTANCE.compactFrameActive
                || !ModConfig.enablePostProcessMasks || !ModConfig.disableEntityBloom)
                && INSTANCE.entityDepthTextures[0] > 0) {
            INSTANCE.releaseEntityDepthTextures();
        }
        INSTANCE.bloomAppliedBeforeExcludedOverlays = false;
        INSTANCE.deferredCelestialBloomPending = false;
        INSTANCE.deferredCelestialEmissionEmpty = false;
        INSTANCE.deferredStarBrightness = Float.NaN;
        INSTANCE.cloudStarDepthValid = false;
        INSTANCE.deferredSkyRendererDepth = 0;
        INSTANCE.completedDeferredSkyRenderer = false;
        INSTANCE.beginPersistentWorldRender(partialTicks);
        if (INSTANCE.combinedProfile != 0 && !INSTANCE.persistentWorldRenderActive) INSTANCE.compactFrameActive = false;
    }

    /** Arm the pass without allocating or copying depth until an entity actually draws. */
    public static void prepareEntityBloomCapture() {
        INSTANCE.entityCapturePass = -1;
        INSTANCE.pendingEntityCapturePass = -1;
        // Lowest-cost mode allows entity emission instead of capturing depth solely to exclude it.
        if (INSTANCE.experimentalPerformanceMode == 2 || INSTANCE.compactFrameActive || !ModConfig.enablePostProcessMasks
                || !ModConfig.disableEntityBloom || !ModConfig.enablePostProcessing) return;
        Minecraft mc = Minecraft.getMinecraft();
        int pass = MinecraftForgeClient.getRenderPass();
        // Entity passes outside renderWorld, display-list compilation, and disabled
        // post-processing have no bloom source to exclude.
        if (pass < 0 || pass > 1
                || isDisplayListRecording() || mc.theWorld == null
                || !ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                || !INSTANCE.currentSettings().enabled || INSTANCE.shaderFailed
                || !GLContext.getCapabilities().OpenGL20 || !INSTANCE.isBloomActive(true, false)) return;
        INSTANCE.pendingEntityCapturePass = pass;
    }

    public static void beginEntityBloomCapture() {
        int pass = INSTANCE.pendingEntityCapturePass;
        if (pass < 0) return;
        INSTANCE.pendingEntityCapturePass = -1;
        Minecraft mc = Minecraft.getMinecraft();
        INSTANCE.ensureEntityDepthTextures(mc.displayWidth, mc.displayHeight);
        INSTANCE.copyDepthTexture(INSTANCE.entityDepthTextures[INSTANCE.entityDepthCompact ? 0 : pass * 2],
                mc.displayWidth, mc.displayHeight);
        INSTANCE.entityCapturePass = pass;
    }

    public static void endEntityBloomCapture() {
        int pass = INSTANCE.entityCapturePass;
        if (ModConfig.logPostProcessGpuTimings && (pass >= 0 || INSTANCE.pendingEntityCapturePass >= 0)) {
            PostProcessGpuProfiler.noteEntityPass(pass >= 0);
        }
        INSTANCE.pendingEntityCapturePass = -1;
        if (pass < 0) return;
        // Consume ownership before the draw: exceptional exits must not replay a capture.
        INSTANCE.entityCapturePass = -1;
        if (INSTANCE.entityDepthCompact) {
            INSTANCE.renderEntityDepthMask(pass);
        } else {
            INSTANCE.copyDepthTexture(INSTANCE.entityDepthTextures[pass * 2 + 1],
                    INSTANCE.entityDepthWidth, INSTANCE.entityDepthHeight);
        }
        INSTANCE.entityDepthValid[pass] = true;
    }

    public static void cancelEntityBloomCapture() {
        INSTANCE.pendingEntityCapturePass = -1;
        INSTANCE.entityCapturePass = -1;
    }

    private void ensureEntityDepthTextures(int width, int height) {
        boolean stencil = persistentWorldRenderActive && worldDepthStencil;
        boolean compact = ModConfig.postProcessEntityBloomDepthMask && persistentWorldRenderActive
                && !entityDepthCompactUnsupported
                && (GLContext.getCapabilities().OpenGL30
                    || (GLContext.getCapabilities().GL_ARB_texture_rg && GLContext.getCapabilities().GL_ARB_texture_float));
        if (entityDepthWidth == width && entityDepthHeight == height && entityDepthCompact == compact
                && entityDepthStencil == stencil) return;
        releaseEntityDepthTextures();
        entityDepthCompact = compact;
        entityDepthStencil = stencil;
        int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            for (int i = 0; i < entityDepthTextures.length; i++) {
                if (compact && i == 2) continue; // Both entity passes reuse the same before-depth scratch texture.
                entityDepthTextures[i] = GL11.glGenTextures();
                GlTextureStateCompat.bind(entityDepthTextures[i]);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
                if (compact && (i & 1) != 0) {
                    GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, 33326 /* R32F */, width, height, 0,
                            6403 /* RED */, GL11.GL_FLOAT, (ByteBuffer) null);
                } else {
                    allocateDepthTexture(width, height, stencil);
                }
            }
            entityDepthWidth = width;
            entityDepthHeight = height;
        } finally {
            GlTextureStateCompat.activate(activeTexture);
            GlTextureStateCompat.restore(texture);
        }
        if (compact) {
            int framebuffer = GlTextureStateCompat.drawFramebuffer();
            int readFramebuffer = GlTextureStateCompat.readFramebuffer();
            int status;
            try {
                entityMaskFramebuffer = OpenGlHelper.func_153165_e();
                OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, entityMaskFramebuffer);
                OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, GL_COLOR_ATTACHMENT0,
                        GL11.GL_TEXTURE_2D, entityDepthTextures[1], 0);
                GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
                GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
                status = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e);
            } finally {
                OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, framebuffer);
                if (readFramebuffer != framebuffer) org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER, readFramebuffer);
            }
            if (status != GL_FRAMEBUFFER_COMPLETE) {
                // Float texture support does not guarantee this format is renderable on every driver.
                entityDepthCompactUnsupported = true;
                FMLLog.warning("[RiftFlux] R32F entity bloom mask is not renderable; retaining depth snapshots.");
                ensureEntityDepthTextures(width, height);
            }
        }
    }

    private void renderEntityDepthMask(int pass) {
        int framebuffer = GlTextureStateCompat.drawFramebuffer();
        int readFramebuffer = GlTextureStateCompat.readFramebuffer();
        int previousDepth = activeRenderDepthTexture;
        int previousScene = activeRenderSceneTexture;
        try {
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, entityMaskFramebuffer);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, GL_COLOR_ATTACHMENT0,
                    GL11.GL_TEXTURE_2D, entityDepthTextures[pass * 2 + 1], 0);
            // The private mask FBO selects COLOR_ATTACHMENT0 once when it is created.
            activeRenderDepthTexture = worldDepthTexture;
            activeRenderSceneTexture = worldColorTextures[worldColorIndex];
            entityMaskRendering = true;
            // The output FBO has no depth attachment: sampling worldDepthTexture cannot feed back into it.
            renderFullscreen(entityDepthWidth, entityDepthHeight, 0.0F,
                    false, true, false, false, false);
        } finally {
            entityMaskRendering = false;
            activeRenderDepthTexture = previousDepth;
            activeRenderSceneTexture = previousScene;
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, framebuffer);
            // Buffer selections belong to their FBOs; only the mask FBO's selections changed.
            // Retain a caller's separate read target as well as its draw target.
            if (readFramebuffer != framebuffer) org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER, readFramebuffer);
        }
    }

    private void releaseEntityDepthTextures() {
        if (entityMaskFramebuffer > 0) {
            OpenGlHelper.func_153174_h(entityMaskFramebuffer);
            entityMaskFramebuffer = -1;
        }
        for (int i = 0; i < entityDepthTextures.length; i++) {
            if (entityDepthTextures[i] > 0) GL11.glDeleteTextures(entityDepthTextures[i]);
            entityDepthTextures[i] = -1;
        }
        entityDepthWidth = entityDepthHeight = 0;
        entityDepthValid[0] = entityDepthValid[1] = false;
        entityDepthCompact = false;
    }

    public static void finishWorldRender(float partialTicks) {
        int timing = INSTANCE.worldFrameTiming;
        INSTANCE.worldFrameTiming = -1;
        try {
            INSTANCE.finishPersistentWorldRender(partialTicks);
        } finally {
            try { if (timing >= 0) PostProcessGpuProfiler.end(timing); } finally {
                INSTANCE.compactFrameActive = false;
                INSTANCE.frameSettings = null;
                INSTANCE.frameDeferBloomExcludedOverlays = false;
            }
        }
    }

    /** Angelica's fixed-function setup must retain the world target already selected at renderWorld HEAD. */
    public static boolean retainWorldTargetForPipeline(net.minecraft.client.shader.Framebuffer framebuffer,
                                                       boolean viewport) {
        if (!INSTANCE.persistentWorldRenderActive) return false;
        int target = INSTANCE.compactFrameActive ? INSTANCE.compactSceneFramebuffer() : INSTANCE.worldFramebuffer;
        if (framebuffer.framebufferObject != INSTANCE.originalFramebuffer
                || framebuffer.framebufferWidth != INSTANCE.worldTextureWidth
                || framebuffer.framebufferHeight != INSTANCE.worldTextureHeight
                || GlTextureStateCompat.drawFramebuffer() != target) return false;
        // Preserve bindFramebuffer's viewport side effect, and leave the pipeline's program reset intact.
        if (viewport) GL11.glViewport(0, 0, framebuffer.framebufferWidth, framebuffer.framebufferHeight);
        return true;
    }

    /**
     * Returns the owned world depth texture when the caller is currently drawing to the active
     * persistent world target with a matching full-target viewport. Callers may sample this texture
     * only while bound to a different framebuffer and must unbind it before restoring the world FBO.
     */
    public static int activeWorldDepthTexture(int drawFramebuffer, int originX, int originY, int width, int height) {
        if (!INSTANCE.persistentWorldRenderActive || INSTANCE.worldDepthTexture <= 0
                || originX != 0 || originY != 0
                || width != INSTANCE.worldTextureWidth || height != INSTANCE.worldTextureHeight
                || PostProcessPresentation.borrowedScene()) {
            return 0;
        }
        int target = INSTANCE.compactFrameActive ? INSTANCE.compactSceneFramebuffer() : INSTANCE.worldFramebuffer;
        return drawFramebuffer == target ? INSTANCE.worldDepthTexture : 0;
    }

    /**
     * Returns an immutable depthless framebuffer sharing the active world colour attachment so
     * read-only volumetric passes can sample {@link #activeWorldDepthTexture} directly without
     * copying the depth buffer or triggering a depth-attachment feedback hazard.
     */
    public static int activeWorldColorOnlyFramebuffer(int drawFramebuffer, int originX, int originY, int width, int height) {
        if (activeWorldDepthTexture(drawFramebuffer, originX, originY, width, height) <= 0) {
            return 0;
        }
        int idx = INSTANCE.worldTargetsCompact ? 0 : INSTANCE.worldColorIndex;
        int colorTex = INSTANCE.worldColorTextures[idx];
        if (colorTex <= 0) {
            return 0;
        }
        int fbo = INSTANCE.worldCompositeFramebuffers[idx];
        if (fbo <= 0) {
            int prevRead = GlTextureStateCompat.readFramebuffer();
            fbo = OpenGlHelper.func_153165_e();
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, fbo);
            GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
            GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, GL_COLOR_ATTACHMENT0,
                    GL11.GL_TEXTURE_2D, colorTex, 0);
            int status = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e);
            GlTextureStateCompat.restoreFramebuffers(drawFramebuffer, prevRead);
            if (status != GL_FRAMEBUFFER_COMPLETE) {
                OpenGlHelper.func_153174_h(fbo);
                return 0;
            }
            INSTANCE.worldCompositeFramebuffers[idx] = fbo;
        }
        return fbo;
    }

    public static void captureWorldFogRange(float start, float end, float red, float green, float blue) {
        INSTANCE.sourceFogRed = red;
        INSTANCE.sourceFogGreen = green;
        INSTANCE.sourceFogBlue = blue;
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
        // A special fog branch (water, lava, blindness, cloud or Mist) can omit the
        // ordinary linear range capture. Never use the previous frame's range there.
        fogValid = false;
        diffuseSkyValid = diffuseFogEligible = diffuseFogApplied = false;
        if (EXPERIMENTAL_SKY_MRT) AngelicaSkyMrt.reset();
        PostProcessPresentation.beginWorld();
        if (isDisplayListRecording()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (!ModConfig.enablePostProcessPersistentRenderTarget || persistentWorldFailed
                || mc == null || mc.theWorld == null
                || mc.displayWidth <= 0 || mc.displayHeight <= 0 || mc.gameSettings.anaglyph
                || !ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                || !shouldRender(true, true, false)
                || !OpenGlHelper.framebufferSupported
                || !GLContext.getCapabilities().OpenGL20
                // Packed depth/stencil preserves other mods' stencil rendering on our world target.
                || (MinecraftForgeClient.getStencilBits() != 0 && !GLContext.getCapabilities().OpenGL30
                        && !GLContext.getCapabilities().GL_EXT_packed_depth_stencil)) {
            return;
        }
        if (compactFrameActive && combinedProfile == 0 && ModConfig.enablePostProcessDirectSceneBorrowing
                && PostProcessPresentation.prepare(mc, true)) {
            originalFramebuffer = PostProcessPresentation.framebuffer();
            originalReadFramebuffer = originalFramebuffer;
            persistentWorldPresented = false;
            persistentWorldBloomApplied = false;
            persistentWorldRenderActive = true;
            return;
        }
        if (!ensurePersistentWorldFramebuffer(mc.displayWidth, mc.displayHeight)) {
            return;
        }

        originalFramebuffer = GlTextureStateCompat.drawFramebuffer();
        originalReadFramebuffer = GlTextureStateCompat.readFramebuffer();
        // The non-borrowing route retains its own scene/depth attachments.
        PostProcessPresentation.prepare(mc);
        worldColorIndex = 0;
        persistentWorldPresented = false;
        persistentWorldBloomApplied = false;
        bindPersistentWorldTarget(worldColorIndex);
        GL11.glViewport(0, 0, mc.displayWidth, mc.displayHeight);
        persistentWorldRenderActive = true;
        if (EXPERIMENTAL_SKY_MRT && AngelicaSkyMrt.enabled
                && !compactFrameActive && !com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController.instance().isActive()
                && mc.theWorld.provider.getSkyRenderer() == null
                && ModConfig.enablePostProcessMasks && ModConfig.postProcessCelestialBloomAfterAtmosphere
                && isCelestialAtmosphereMaskActive(mc, partialTicks)
                && currentSettings().bloomStrengthPercent > 0.0F
                && currentSettings().celestialBloomStrengthPercent > 0.0F
                && !MistRenderer.shouldSuppressDistanceGradient(partialTicks)
                && !hasEmptyCachedCelestialEmission(mc, partialTicks)) {
            ensureCelestialSky(mc.displayWidth, mc.displayHeight);
            worldFramebuffer = AngelicaSkyMrt.begin(worldFramebuffer, celestialSkyTexture,
                    worldColorTextures[worldColorIndex], worldDepthTexture, worldDepthStencil,
                    mc.displayWidth, mc.displayHeight);
        }
        if (!loggedFirstRender) {
            loggedFirstRender = true;
            FMLLog.info("[RiftFlux] Post processing using persistent world target (%s).",
                    worldDepthStencil ? "D24S8 depth/stencil" : "D24 depth");
        }
    }

    private void finishPersistentWorldRender(float partialTicks) {
        if (!persistentWorldRenderActive) {
            return;
        }
        PostProcessDimensionSettings settings = currentSettings();
        try {
            if (compactFrameActive && !persistentWorldPresented) {
                renderCompactFinal(partialTicks);
                return;
            }
            if (!persistentWorldPresented) {
                if (!settings.bloomAffectsHeldItem && !persistentWorldBloomApplied) {
                    renderPersistentWorldPass(partialTicks, false, true, false, false);
                }
                if (persistentWorldRenderActive) {
                    renderPersistentWorldPass(partialTicks, true, settings.bloomAffectsHeldItem, false, true);
                }
            }
        } finally {
            if (EXPERIMENTAL_SKY_MRT) {
                AngelicaSkyMrt.end();
                worldFramebuffer = worldFramebuffers[worldColorIndex];
            }
            if (persistentWorldRenderActive && !(persistentWorldPresented && PostProcessPresentation.active())) {
                restoreOriginalFramebuffer();
            }
            persistentWorldRenderActive = false;
            persistentWorldPresented = false;
            activeRenderSceneTexture = -1;
            activeRenderDepthTexture = -1;
        }
    }

    public static void renderSkyBloomAfterSky(float partialTicks) {
        if (EXPERIMENTAL_SKY_MRT) {
            AngelicaSkyMrt.end();
            if (INSTANCE.persistentWorldRenderActive) {
                INSTANCE.worldFramebuffer = INSTANCE.worldFramebuffers[INSTANCE.worldColorIndex];
            }
        }
        if (INSTANCE.compactFrameActive) return;
        if (INSTANCE.frameSettings == null) INSTANCE.refreshConfigIfChanged();
        Minecraft mc = Minecraft.getMinecraft();
        PostProcessDimensionSettings settings = INSTANCE.currentSettings();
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
        boolean atmosphereMaskActive = INSTANCE.automaticSkyMatchedFogColor == null && ModConfig.postProcessCelestialBloomAfterAtmosphere
                && isCelestialAtmosphereMaskActive(mc, partialTicks);
        if (!atmosphereMaskActive && settings.celestialBloomThreshold <= 0.0F
                && computeStarOnlyGate(mc, partialTicks) <= 0.0F) {
            return;
        }
        // Without spatial masks, the source must still contain only the sky.
        // Deferring until after terrain would classify bright terrain as stars,
        // especially at night when the star-only gate opens. Render before terrain
        // instead of reintroducing a depth mask while the master switch is off.
        // With masks enabled, preserve the atmosphere pass above the mist ceiling.
        if (INSTANCE.automaticSkyMatchedFogColor == null && ModConfig.enablePostProcessMasks && ModConfig.postProcessCelestialBloomAfterAtmosphere
                && !MistRenderer.shouldSuppressDistanceGradient(partialTicks)) {
            // Capture the emission source before translucent clouds change its color.
            // Display-list compilation cannot capture the framebuffer for a rendered frame.
            if (isDisplayListRecording() || mc.displayWidth <= 0 || mc.displayHeight <= 0) {
                return;
            }
            INSTANCE.deferredStarBrightness = Float.NaN;
            INSTANCE.deferredCelestialEmissionEmpty = INSTANCE.canElideCelestialEmission()
                    && (computeStarOnlyGate(mc, partialTicks) <= 0.0F
                        || INSTANCE.captureDarkStarSource(mc, partialTicks));
            if (atmosphereMaskActive && !INSTANCE.deferredCelestialEmissionEmpty) {
                INSTANCE.captureCelestialSky(mc.displayWidth, mc.displayHeight);
            }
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

    private void renderDeferredCelestialBloom(float partialTicks, boolean alphaEstablished) {
        if (compactFrameActive) {
            deferredCelestialBloomPending = false;
            return;
        }
        if (!deferredCelestialBloomPending) {
            return;
        }
        deferredCelestialBloomPending = false;
        // A hot reload can disable masks after a sky pass was queued. Its sky-only
        // source is no longer available here; the next frame renders it at the sky stage.
        if (!ModConfig.enablePostProcessMasks) return;
        deferredCelestialBloomPassActive = true;
        celestialNeutralDiscardActive = alphaEstablished;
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
            deferredStarBrightness = Float.NaN;
            celestialNeutralDiscardActive = false;
            deferredCelestialEmissionEmpty = false;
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
        if (INSTANCE.compactFrameActive) {
            if (!bloomAffectsHeldItemForCurrentDimension()) {
                INSTANCE.prepareCompactBloom(partialTicks);
                // The final compact draw runs after Forge switches to the hand projection.
                // Reconstruct world depth with the projection used to render the terrain.
                if (INSTANCE.combinedSkyAllowed && INSTANCE.compactBloomReady
                        && INSTANCE.persistentWorldRenderActive && INSTANCE.handDepthTexture > 0
                        && ModConfig.postProcessCelestialBloomAfterAtmosphere
                        && INSTANCE.combinedStarVisibility(Minecraft.getMinecraft(), partialTicks) > 0.0F
                        && INSTANCE.isFrameCelestialAtmosphereMaskActive(Minecraft.getMinecraft(), partialTicks)
                        && !INSTANCE.isMistDistanceGradientSuppressed(partialTicks)) {
                    INSTANCE.readProjectionParameters();
                    INSTANCE.captureCloudPlane(Minecraft.getMinecraft(), partialTicks);
                    INSTANCE.worldProjectionCaptured = true;
                }
            }
            return;
        }
        boolean alphaEstablished = false;
        if (!bloomAffectsHeldItemForCurrentDimension()) {
            int previousDraw = INSTANCE.worldBloomDrawSerial;
            INSTANCE.renderFrame(partialTicks, false, true, false, "before held item");
            boolean elideEmpty = ModConfig.enablePostProcessElideEmptyCelestialComposition
                    && INSTANCE.deferredCelestialEmissionEmpty;
            boolean discardNeutral = ModConfig.enablePostProcessNeutralCelestialDiscard
                    && ModConfig.enablePostProcessAdditiveComposition && INSTANCE.persistentWorldRenderActive;
            boolean neutralWrite = (elideEmpty || discardNeutral)
                    && previousDraw != INSTANCE.worldBloomDrawSerial && INSTANCE.deferredCelestialBloomPending
                    && GlTextureStateCompat.neutralAdditivePreservesColor();
            if (elideEmpty && neutralWrite) {
                // These calls are adjacent: no game renderer changes colour masks, scissor or
                // pixels between world bloom and this neutral additive draw. World bloom has
                // already written alpha one wherever the same caller state permits an alpha
                // write; elsewhere both leave alpha alone. Consume only this redundant draw.
                INSTANCE.deferredCelestialBloomPending = false;
                INSTANCE.deferredCelestialEmissionEmpty = false;
                return;
            }
            // The two owned passes have identical fullscreen coverage, scissor and colour
            // masks, with no intervening game draw. Alpha-enabled pixels now contain one;
            // alpha-disabled pixels would not be changed by the following neutral write.
            alphaEstablished = discardNeutral && neutralWrite;
        }
        INSTANCE.renderDeferredCelestialBloom(partialTicks, alphaEstablished);
    }

    public static boolean bloomAffectsHeldItemForCurrentDimension() {
        if (INSTANCE.frameSettings != null) return INSTANCE.frameSettings.bloomAffectsHeldItem;
        Minecraft mc = Minecraft.getMinecraft();
        return (mc == null || mc.theWorld == null)
                ? ModConfig.postProcessBloomAffectsHeldItem
                : ModConfig.getPostProcessSettings(mc.theWorld.provider.dimensionId).bloomAffectsHeldItem;
    }

    public static void renderCompactBeforeHand(float partialTicks) {
        if (INSTANCE.compactFrameActive && !bloomAffectsHeldItemForCurrentDimension()) {
            if (INSTANCE.combinedProfile != 0 && INSTANCE.persistentWorldRenderActive
                    && INSTANCE.handDepthTexture > 0 && INSTANCE.compactBloomReady
                    && GlTextureStateCompat.drawFramebuffer() == INSTANCE.worldFramebuffer) {
                // Share the colour attachment, but isolate vanilla's hand depth clear.
                // World depth remains available for celestial occlusion in the final draw.
                INSTANCE.worldFramebuffer = INSTANCE.worldFramebuffers[1];
                OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, INSTANCE.worldFramebuffer);
                // A Forge handler can consume the hand before vanilla clears depth.
                // Start with an empty mask even if it draws nothing this frame.
                if (GlTextureStateCompat.canClearFullDepth()) {
                    GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
                } else {
                    GL11.glPushAttrib(GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_SCISSOR_BIT);
                    try {
                        GL11.glDisable(GL11.GL_SCISSOR_TEST);
                        GL11.glDepthMask(true);
                        GL11.glClearDepth(1.0);
                        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
                    } finally {
                        GL11.glPopAttrib();
                    }
                }
                INSTANCE.handTargetActive = true;
                return;
            }
            // Present the opaque world before either Forge or vanilla draws the hand.
            // Otherwise cached world highlights are added over the hand, revealing their
            // silhouettes through it. This keeps the compact route free of hand masks
            // and depth copies; excluded hands retain their ordinary renderer shading.
            INSTANCE.renderCompactFinal(partialTicks);
        }
    }

    public static boolean shouldDeferBloomExcludedWorldOverlays() {
        if (!ModConfig.enablePostProcessing || INSTANCE.shaderFailed) return false;
        if (INSTANCE.frameSettings != null) {
            return INSTANCE.frameDeferBloomExcludedOverlays && !isDisplayListRecording();
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || isDisplayListRecording()) return false;
        PostProcessDimensionSettings settings = INSTANCE.currentSettings();
        return settings.enabled
                && settings.bloomStrengthPercent > 0.0F
                && ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId);
    }

    public static void prepareBloomExcludedWorldOverlays(float partialTicks) {
        if (INSTANCE.compactFrameActive) {
            if (bloomAffectsHeldItemForCurrentDimension()) {
                INSTANCE.prepareCompactBloom(partialTicks);
            }
            return;
        }
        if (bloomAffectsHeldItemForCurrentDimension() && shouldDeferBloomExcludedWorldOverlays()) {
            INSTANCE.renderFrame(partialTicks, false, true, false, "before bloom-excluded world overlays");
            INSTANCE.bloomAppliedBeforeExcludedOverlays = true;
        }
    }

    public static void renderBeforeHud(float partialTicks) {
        if (INSTANCE.compactFrameActive) {
            INSTANCE.renderCompactFinal(partialTicks);
            return;
        }
        INSTANCE.renderDeferredCelestialBloom(partialTicks, false);
        boolean applyBloom = bloomAffectsHeldItemForCurrentDimension()
                && !INSTANCE.bloomAppliedBeforeExcludedOverlays;
        INSTANCE.renderFrame(partialTicks, true, applyBloom, false, "before GUI overlay", false, true);
        INSTANCE.bloomAppliedBeforeExcludedOverlays = false;
    }

    private void prepareCompactBloom(float partialTicks) {
        // Copy-only and grade-only diagnostics must omit extraction/filter draws as well as composition.
        if (compactDiagnosticStage == 1 || compactDiagnosticStage == 2) return;
        if (compactBloomReady || isDisplayListRecording() || !shouldRender(false, true, false)) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.displayWidth <= 0 || mc.displayHeight <= 0
                || !ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                || !isOpenGl20Supported() || !OpenGlHelper.framebufferSupported) return;
        int oldScene = activeRenderSceneTexture;
        int oldDepth = activeRenderDepthTexture;
        boolean oldCompactPass = compactPassActive;
        boolean scopeEntered = false;
        boolean depthExtraction = combinedProfile == 2 && persistentWorldRenderActive;
        compactPassActive = !depthExtraction;
        try {
            passState.begin();
            scopeEntered = true;
            if (persistentWorldRenderActive) {
                activeRenderSceneTexture = compactSceneTexture();
            } else {
                ensureSceneTexture(mc.displayWidth, mc.displayHeight);
                copySceneTexture(mc.displayWidth, mc.displayHeight);
                activeRenderSceneTexture = -1;
            }
            activeRenderDepthTexture = depthExtraction ? worldDepthTexture : -1;
            worldBloomPrefilteredReady = false;
            // The compact path allocates only its extraction/filter targets. Format
            // negotiation happens there; no unused ordinary bloom cache is needed.
            renderCachedBloom(partialTicks, false, true, false);
            compactBloomReady = true;
        } finally {
            try { if (scopeEntered) passState.end(); } finally {
                compactPassActive = oldCompactPass;
                activeRenderSceneTexture = oldScene;
                activeRenderDepthTexture = oldDepth;
            }
        }
    }

    private void renderCompactFinal(float partialTicks) {
        if (persistentWorldPresented || isDisplayListRecording() || !shouldRender(true, true, false)) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.displayWidth <= 0 || mc.displayHeight <= 0
                || !ModConfig.isPostProcessingDimensionAllowed(mc.theWorld.provider.dimensionId)
                || !isOpenGl20Supported() || !OpenGlHelper.framebufferSupported) return;
        if (persistentWorldRenderActive && GlTextureStateCompat.drawFramebuffer() != compactSceneFramebuffer()) {
            // The same foreign-render-target boundary as the reference renderer.
            persistentWorldFailed = true;
            restoreOriginalFramebuffer();
            PostProcessPresentation.cancel();
            persistentWorldRenderActive = false;
            compactBloomReady = false;
            warnPersistentWorldFailure("another renderer changed framebuffer ownership during compact renderWorld");
        }
        boolean bloom = compactDiagnosticStage != 1 && compactDiagnosticStage != 2
                && isBloomActive(true, false);
        if (bloom) prepareCompactBloom(partialTicks);
        int oldScene = activeRenderSceneTexture;
        int oldDepth = activeRenderDepthTexture;
        boolean oldCompactPass = compactPassActive;
        boolean scopeEntered = false;
        boolean completed = false;
        compactPassActive = true;
        try {
            if (persistentWorldRenderActive) {
                // Only the framebuffer changes before renderFullscreen takes its own
                // texture/program snapshot. The fallback copy needs a wider scope.
                activeRenderSceneTexture = compactSceneTexture();
                if (PostProcessPresentation.active()) PostProcessPresentation.bindWindow();
                else restoreOriginalFramebuffer();
            } else {
                passState.begin();
                scopeEntered = true;
                ensureSceneTexture(mc.displayWidth, mc.displayHeight);
                copySceneTexture(mc.displayWidth, mc.displayHeight);
                activeRenderSceneTexture = -1;
            }
            activeRenderDepthTexture = combinedProfile != 0 && persistentWorldRenderActive ? worldDepthTexture : -1;
            worldBloomPrefilteredReady = bloom && compactBloomReady;
            boolean grade = compactDiagnosticStage != 1 && compactDiagnosticStage != 3 && isColorGradeActive(true);
            if (grade && worldBloomPrefilteredReady && persistentWorldRenderActive && handTargetActive
                    && ModConfig.enablePostProcessPrunedShaderResources && useFullscreenTriangle()) {
                renderCompactPresentation(mc, partialTicks);
            } else {
                renderFullscreen(mc.displayWidth, mc.displayHeight, partialTicks, grade, bloom, false, bloom, false);
            }
            if (PostProcessPresentation.active()) PostProcessPresentation.presented();
            completed = true;
            // Also prevents a second presentation if multiple hand hooks notify the same frame.
            persistentWorldPresented = true;
            // Presentation already restored the caller target. Consume that ownership here;
            // the renderWorld return boundary must not bind it again.
            persistentWorldRenderActive = false;
        } finally {
            try { if (scopeEntered) passState.end(); } finally {
                if (!completed && PostProcessPresentation.active()) {
                    restoreOriginalFramebuffer();
                    PostProcessPresentation.cancel();
                }
                compactPassActive = oldCompactPass;
                activeRenderSceneTexture = oldScene;
                activeRenderDepthTexture = oldDepth;
            }
        }
    }

    private int compactSceneTexture() {
        return PostProcessPresentation.borrowedScene() ? PostProcessPresentation.texture() : worldColorTextures[worldColorIndex];
    }

    private int compactSceneFramebuffer() {
        return PostProcessPresentation.borrowedScene() ? PostProcessPresentation.framebuffer() : worldFramebuffer;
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

        if (!configRefreshed && frameSettings == null) {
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
        if (passPrograms.isEmpty() && !GLContext.getCapabilities().OpenGL20) {
            shaderFailed = true;
            if (!warnedNoShaderSupport) {
                warnedNoShaderSupport = true;
                FMLLog.warning("[RiftFlux] Post processing disabled: OpenGL 2.0 shader support is unavailable.");
            }
            return;
        }

        if (celestialOnly && deferredCelestialBloomPassActive && deferredCelestialEmissionEmpty) {
            // Ownership may have been lost during an earlier world-bloom pass. Retain the
            // alpha operation without attempting to read the deliberately omitted sky image.
            renderEmptyCelestialComposition(mc.displayWidth, mc.displayHeight, partialTicks);
            return;
        }
        ensureSceneTexture(mc.displayWidth, mc.displayHeight);
        copySceneTexture(mc.displayWidth, mc.displayHeight);
        boolean bloomActive = isBloomActive(applyBloom, celestialOnly);
        boolean cacheEnabled = celestialOnly
                ? ModConfig.enablePostProcessCelestialBloomCache
                : ModConfig.enablePostProcessWorldBloomCache;
        boolean preblur = usePreblur(celestialOnly);
        boolean cacheRequested = bloomActive && (preblur || cacheEnabled || getBloomResolutionScale() < 0.9999F);
        boolean needsDepth = ModConfig.enablePostProcessMasks && bloomActive
                && (!celestialOnly || deferredCelestialBloomPassActive);
        if (needsDepth) {
            copyDepthTexture(mc.displayWidth, mc.displayHeight);
        }
        passState.begin();
        try {
            worldBloomPrefilteredReady = false;
            boolean cachedBloom = cacheRequested && (preblur ? OpenGlHelper.framebufferSupported
                    : ensureBloomFramebuffer(mc.displayWidth, mc.displayHeight));
            if (cachedBloom) {
                renderCachedBloom(partialTicks, celestialOnly, preblur, false);
            }
            renderFullscreen(mc.displayWidth, mc.displayHeight, partialTicks,
                    isColorGradeActive(applyColorGrade), bloomActive, celestialOnly, cachedBloom, false);
            if (!loggedFirstRender) {
                loggedFirstRender = true;
                FMLLog.info("[RiftFlux] Post processing rendered first frame %s.", stageName);
            }
        } finally {
            passState.end();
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
        if (frameSettings != null) return frameSettings;
        Minecraft mc = Minecraft.getMinecraft();
        return mc == null || mc.theWorld == null
                ? ModConfig.getPostProcessSettings(0)
                : ModConfig.getPostProcessSettings(mc.theWorld.provider.dimensionId);
    }

    private boolean shouldRender(boolean applyColorGrade, boolean applyBloom, boolean celestialOnly) {
        if (!ModConfig.enablePostProcessing || shaderFailed) return false;
        PostProcessDimensionSettings settings = currentSettings();
        return settings.enabled && ((applyColorGrade && settings.colorGradeActive)
                || (applyBloom && settings.bloomStrengthPercent > 0.0F
                    && (!celestialOnly || settings.celestialBloomStrengthPercent > 0.0F)));
    }

    private boolean isColorGradeActive(boolean applyColorGrade) {
        return applyColorGrade && currentSettings().colorGradeActive;
    }

    private boolean isBloomActive(boolean applyBloom, boolean celestialOnly) {
        if (!applyBloom) return false;
        PostProcessDimensionSettings settings = currentSettings();
        return settings.bloomStrengthPercent > 0.0F
                && (!celestialOnly || settings.celestialBloomStrengthPercent > 0.0F);
    }

    private float getPreblurResolutionScale(boolean celestialOnly) {
        float limit = compactPassActive || experimentalPerformanceMode == 2 ? 0.25F : celestialOnly ? 0.5F
                : ModConfig.getPostProcessWorldBloomPreblurResolutionScale();
        return Math.min(limit, getBloomResolutionScale());
    }

    private boolean usePreblur(boolean celestialOnly) {
        return experimentalPerformanceMode == 2 || (celestialOnly
                ? ModConfig.enablePostProcessCelestialBloomPreblur : ModConfig.enablePostProcessWorldBloomPreblur);
    }

    private boolean useFiveTapFilter(boolean celestialOnly) {
        return experimentalPerformanceMode == 2 || ModConfig.postProcessBloomFiveTapFilter
                || !celestialOnly && compactFrameActive && combinedProfile != 0 && ModConfig.postProcessCombinedWorldFiveTapFilter
                || celestialOnly && ModConfig.postProcessCelestialBloomFiveTapFilter;
    }

    private float getBloomResolutionScale() {
        return currentSettings().bloomResolutionScale;
    }

    private boolean captureDarkStarSource(Minecraft mc, float partialTicks) {
        // Use the same sample for capture and extraction within this world render.
        // At zero threshold the sole emission term contains smoothstep(0.04, 0.22, brightness).
        deferredStarBrightness = resolveSkyStarBrightness(mc, partialTicks);
        return deferredStarBrightness <= 0.04F;
    }

    private boolean hasEmptyCachedCelestialEmission(Minecraft mc, float partialTicks) {
        return canElideCelestialEmission() && computeStarOnlyGate(mc, partialTicks) <= 0.0F;
    }

    private boolean canElideCelestialEmission() {
        // At threshold zero, both shader emission terms are exactly zero when the star gate is zero.
        // Atmosphere coverage only multiplies those terms; it cannot create emission. Keep the
        // additive draw's alpha replacement, but omit its sky copy, extraction and filter reads.
        return persistentWorldRenderActive && ModConfig.enablePostProcessAdditiveComposition
                && (ModConfig.enablePostProcessCelestialBloomCache
                    || ModConfig.enablePostProcessCelestialBloomPreblur || getBloomResolutionScale() < 0.9999F)
                && currentSettings().celestialBloomThreshold <= 0.0F;
    }

    private void renderEmptyCelestialComposition(int width, int height, float partialTicks) {
        try {
            additiveCompositionActive = emptyCelestialCompositionActive = true;
            renderFullscreen(width, height, partialTicks, false, true, true, false, false);
        } finally {
            additiveCompositionActive = emptyCelestialCompositionActive = false;
        }
    }

    private void renderPersistentWorldPass(float partialTicks, boolean applyColorGrade, boolean applyBloom, boolean celestialOnly, boolean finalOutput) {
        if (persistentWorldPresented) {
            return;
        }
        if (GlTextureStateCompat.drawFramebuffer() != worldFramebuffer) {
            boolean emptyCelestial = celestialOnly && !applyColorGrade && !finalOutput
                    && (deferredCelestialEmissionEmpty
                        || hasEmptyCachedCelestialEmission(Minecraft.getMinecraft(), partialTicks));
            persistentWorldFailed = true;
            restoreOriginalFramebuffer();
            persistentWorldRenderActive = false;
            warnPersistentWorldFailure("another renderer changed framebuffer ownership during renderWorld");
            if (emptyCelestial) {
                // This source was deliberately not captured at the sky stage. The recovery target
                // needs the same alpha replacement, never a read from that absent sky texture.
                renderEmptyCelestialComposition(worldTextureWidth, worldTextureHeight, partialTicks);
                return;
            }
            renderFrame(partialTicks, applyColorGrade, applyBloom, celestialOnly, "persistent fallback", true, finalOutput);
            return;
        }

        boolean colorGradeActive = isColorGradeActive(applyColorGrade);
        boolean bloomActive = isBloomActive(applyBloom, celestialOnly);
        if (!colorGradeActive && !bloomActive && !finalOutput) {
            return;
        }
        activeRenderSceneTexture = worldColorTextures[worldColorIndex];
        activeRenderDepthTexture = worldDepthTexture;
        boolean cacheEnabled = celestialOnly
                ? ModConfig.enablePostProcessCelestialBloomCache
                : ModConfig.enablePostProcessWorldBloomCache;
        boolean preblur = usePreblur(celestialOnly);
        boolean reducedResolutionCelestial = celestialOnly && cacheEnabled && !preblur
                && ModConfig.postProcessCelestialHalfResolutionExtraction
                && ModConfig.postProcessCelestialSingleSampleExtractionScale < 1.0F
                && ModConfig.enablePostProcessWorldBloomPreblur && ModConfig.enablePostProcessPrunedShaderResources
                && !ModConfig.starsKeepBrightnessThroughClouds && experimentalPerformanceMode == 0
                && deferredCelestialBloomPassActive && getBloomResolutionScale() == 1.0F
                && useFullscreenTriangle()
                && isCelestialAtmosphereMaskActive(Minecraft.getMinecraft(), partialTicks);
        boolean cacheRequested = bloomActive && (preblur || cacheEnabled || getBloomResolutionScale() < 0.9999F);
        passState.begin();
        boolean sharedDrawEntered = false;
        boolean sharedTriangle = false;
        try {
            worldBloomPrefilteredReady = false;
            boolean emptyCelestial = celestialOnly && bloomActive && !colorGradeActive && !finalOutput
                    && (deferredCelestialBloomPassActive ? deferredCelestialEmissionEmpty
                            : hasEmptyCachedCelestialEmission(Minecraft.getMinecraft(), partialTicks));
            boolean cachedBloom = emptyCelestial
                    || cacheRequested && (preblur ? OpenGlHelper.framebufferSupported
                        : ensureBloomFramebuffer(worldTextureWidth, worldTextureHeight,
                                reducedResolutionCelestial ? ModConfig.postProcessCelestialSingleSampleExtractionScale
                                        : getBloomResolutionScale()));
            // No game renderer runs between extraction and composition. Keep one attribute
            // scope until the owning world target is rebound. Final presentation is excluded:
            // its window draw-buffer state must never inherit a colour-attachment selection.
            if (!finalOutput && cachedBloom && !emptyCelestial && ModConfig.enablePostProcessSharedDrawScope) {
                passState.beginDraw();
                sharedDrawEntered = true;
                // These draws own the same fullscreen VAO until the world target is rebound.
                // Nested preblur batches retain it; Angelica restores the caller once below.
                if (useFullscreenTriangle()) {
                    AngelicaFullscreenTriangle.beginBatch();
                    sharedTriangle = true;
                }
            }
            if (cachedBloom && !emptyCelestial) {
                celestialSingleSampleExtractionActive = reducedResolutionCelestial;
                try {
                    renderCachedBloom(partialTicks, celestialOnly, preblur, true);
                } finally {
                    celestialSingleSampleExtractionActive = false;
                }
            }

            boolean fusion = experimentalPerformanceMode == 1 && ANGELICA_LOADED && useFullscreenTriangle()
                    && !celestialOnly && !colorGradeActive && !finalOutput && cachedBloom && preblur
                    && worldBloomPrefilteredReady
                    && deferredCelestialBloomPending && !deferredCelestialEmissionEmpty
                    && isCelestialAtmosphereMaskActive(Minecraft.getMinecraft(), partialTicks)
                    && ModConfig.enablePostProcessAdditiveComposition && ModConfig.enablePostProcessPrunedShaderResources
                    && ModConfig.postProcessBloomPixelCenterFastPath && getBloomResolutionScale() == 1.0F
                    && !ModConfig.enablePostProcessCelestialBloomPreblur && ModConfig.enablePostProcessCelestialBloomCache
                    && !useFiveTapFilter(true) && !ModConfig.starsKeepBrightnessThroughClouds
                    && !ModConfig.enablePostProcessMultipliedExposure
                    && Minecraft.getMinecraft().theWorld.provider.getSkyRenderer() == null
                    && PostProcessPassFusion.supportsCallerState();
            if (fusion) {
                fusionResourcesUsed = true;
                int format = selectBloomFormat();
                fusion = PostProcessPassFusion.prepare(worldTextureWidth, worldTextureHeight,
                        format, bloomPixelType(format), worldColorTextures);
            }
            boolean additive = ModConfig.enablePostProcessAdditiveComposition && cachedBloom
                    && !colorGradeActive && !finalOutput && !fusion;
            int nextColorIndex = additive ? worldColorIndex : 1 - worldColorIndex;
            if (finalOutput) {
                if (PostProcessPresentation.active()) PostProcessPresentation.bindWindow();
                else restoreOriginalFramebuffer();
            } else {
                // Celestial receivers sample depth, so keep composition on a depthless target.
                // Additive composition retains the current colour image; ordinary composition
                // reads scene colour and must ping-pong into the other image.
                worldCompositeFramebuffer = worldCompositeFramebuffers[nextColorIndex];
                OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldCompositeFramebuffer);
                if (fusion) PostProcessPassFusion.bind(nextColorIndex);
            }
            try {
                additiveCompositionActive = additive;
                emptyCelestialCompositionActive = emptyCelestial;
                fusionPassActive = fusion;
                if (fusion) deferredCelestialBloomPassActive = true;
                renderFullscreen(worldTextureWidth, worldTextureHeight, partialTicks,
                        colorGradeActive, bloomActive, celestialOnly, cachedBloom, false);
                if (fusion) {
                    PostProcessPassFusion.ready = true;
                    PostProcessPassFusion.fused++;
                }
            } finally {
                if (fusion) {
                    deferredCelestialBloomPassActive = false;
                }
                fusionPassActive = false;
                additiveCompositionActive = false;
                emptyCelestialCompositionActive = false;
                if (!finalOutput) {
                    bindPersistentWorldTarget(nextColorIndex);
                }
            }
            if (finalOutput) {
                if (PostProcessPresentation.active()) PostProcessPresentation.presented();
                persistentWorldPresented = true;
            } else {
                worldColorIndex = nextColorIndex;
                if (!celestialOnly && bloomActive) {
                    persistentWorldBloomApplied = true;
                    worldBloomDrawSerial++;
                }
            }
        } finally {
            try {
                try {
                    if (sharedTriangle) AngelicaFullscreenTriangle.endBatch();
                } finally {
                    try { if (sharedDrawEntered) passState.endDraw(); } finally { passState.end(); }
                }
            } finally {
                activeRenderSceneTexture = -1;
                activeRenderDepthTexture = -1;
            }
        }
    }

    private void releaseBloomCacheIfUnused() {
        if (experimentalPerformanceMode == 2
                || ModConfig.enablePostProcessWorldBloomPreblur || ModConfig.enablePostProcessCelestialBloomPreblur
                || ModConfig.enablePostProcessWorldBloomCache || ModConfig.enablePostProcessCelestialBloomCache
                || getBloomResolutionScale() < 0.9999F) {
            return;
        }
        this.releaseBloomResources();
    }

    private void releaseBloomResources() {
        worldBloomFilterTarget.release();
        worldBloomExtractionTarget.release();
        celestialBloomFilterTarget.release();
        celestialBloomExtractionTarget.release();
        worldBloomFilterPassActive = worldBloomPrefilteredReady = false;
        bloomFramebufferValidationAttempted = false;
        bloomFramebufferValid = false;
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
        bloomTextureFormat = 0;
    }

    public static void releaseBeforeGraphicsShutdown() {
        INSTANCE.releaseClientResources();
        INSTANCE.resourcesReleasedForShutdown = true;
    }

    private void releaseClientResources() {
        diffuseSky.release();
        diffuseSkyValid = diffuseFogEligible = diffuseFogApplied = false;
        experimentalPerformanceMode = 0;
        // The later world-unload/disconnect events cannot issue GL calls after device teardown.
        if (resourcesReleasedForShutdown) return;
        frameSettings = null;
        frameDeferBloomExcludedOverlays = false;
        openGl20State = 0;
        automaticSkyMatchedFogColor = null;
        if (automaticFogMatchingUsed) {
            PostProcessFogColorMatcher.clear();
            automaticFogMatchingUsed = false;
        }
        if (EXPERIMENTAL_SKY_MRT) AngelicaSkyMrt.release();
        PostProcessPresentation.release();
        cancelEntityBloomCapture();
        worldFrameTiming = -1;
        compactBloomReady = compactPassActive = compactFrameActive = false;
        celestialNeutralDiscardActive = false;
        if (gpuProfilerUsed) { PostProcessGpuProfiler.release(); gpuProfilerUsed = false; }
        releasePassPrograms();
        if (ANGELICA_LOADED) AngelicaFullscreenTriangle.release();
        releaseEntityDepthTextures();
        if (vanillaCloudStarProgram > 0) GL20.glDeleteProgram(vanillaCloudStarProgram);
        vanillaCloudStarProgram = 0;
        vanillaCloudStarUniforms = null;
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
        boolean stencil = MinecraftForgeClient.getStencilBits() != 0;
        if (worldFramebuffer > 0 && (compactFrameActive || worldCompositeFramebuffer > 0)
                && worldTargetsCompact == compactFrameActive
                && (handDepthTexture > 0) == (compactFrameActive && combinedProfile != 0)
                && worldTextureWidth == width && worldTextureHeight == height && worldDepthStencil == stencil) {
            return true;
        }
        releasePersistentWorldFramebuffer();

        int previousFramebuffer = GlTextureStateCompat.drawFramebuffer();
        int previousReadFramebuffer = GlTextureStateCompat.readFramebuffer();
        worldTextureWidth = width;
        worldTextureHeight = height;
        worldDepthStencil = stencil;
        worldTargetsCompact = compactFrameActive;
        worldColorTextures[0] = createPersistentColorTexture(width, height);
        if (!worldTargetsCompact) worldColorTextures[1] = createPersistentColorTexture(width, height);
        worldDepthTexture = GL11.glGenTextures();
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            GlTextureStateCompat.bind(worldDepthTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            allocateDepthTexture(width, height, stencil);
            if (worldTargetsCompact && combinedProfile != 0) handDepthTexture = createDepthAttachment(width, height, stencil);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }

        int status = GL_FRAMEBUFFER_COMPLETE;
        int compositeStatus = GL_FRAMEBUFFER_COMPLETE;
        // Each color slot has immutable world and depthless-composite attachments.
        // Binding a target then requires no attachment mutation or render-pass reconstruction.
        for (int i = 0; i < (worldTargetsCompact && handDepthTexture <= 0 ? 1 : worldColorTextures.length); i++) {
            boolean hand = worldTargetsCompact && i == 1;
            worldFramebuffers[i] = OpenGlHelper.func_153165_e();
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldFramebuffers[i]);
            GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
            GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, GL_COLOR_ATTACHMENT0,
                    GL11.GL_TEXTURE_2D, worldColorTextures[hand ? 0 : i], 0);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e,
                    stencil ? GL_DEPTH_STENCIL_ATTACHMENT : OpenGlHelper.field_153201_h,
                    GL11.GL_TEXTURE_2D, hand ? handDepthTexture : worldDepthTexture, 0);
            int worldStatus = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e);
            if (worldStatus != GL_FRAMEBUFFER_COMPLETE) status = worldStatus;

            if (worldTargetsCompact) continue; // Compact never ping-pongs or composites back into its source.
            worldCompositeFramebuffers[i] = OpenGlHelper.func_153165_e();
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldCompositeFramebuffers[i]);
            GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
            GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, GL_COLOR_ATTACHMENT0,
                    GL11.GL_TEXTURE_2D, worldColorTextures[i], 0);
            int colorStatus = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e);
            if (colorStatus != GL_FRAMEBUFFER_COMPLETE) compositeStatus = colorStatus;
        }
        worldFramebuffer = worldFramebuffers[0];
        worldCompositeFramebuffer = worldCompositeFramebuffers[1];
        if (stencil && status == GL_FRAMEBUFFER_COMPLETE) {
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldFramebuffer);
            // Texture allocation leaves stencil undefined. Initialize once, retaining the caller's masks.
            GL11.glPushAttrib(GL11.GL_STENCIL_BUFFER_BIT | GL11.GL_SCISSOR_BIT);
            try {
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
                GL11.glStencilMask(-1);
                GL11.glClearStencil(0);
                GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
                if (handDepthTexture > 0) {
                    OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldFramebuffers[1]);
                    GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
                }
            } finally {
                GL11.glPopAttrib();
            }
        }
        GlTextureStateCompat.restoreFramebuffers(previousFramebuffer, previousReadFramebuffer);
        if (status != GL_FRAMEBUFFER_COMPLETE || compositeStatus != GL_FRAMEBUFFER_COMPLETE) {
            releasePersistentWorldFramebuffer();
            persistentWorldFailed = true;
            warnPersistentWorldFailure("scene/composite framebuffer is incomplete (status "
                    + status + "/" + compositeStatus + ")");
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
        worldFramebuffer = worldFramebuffers[colorIndex];
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, worldFramebuffer);
    }

    private void restoreOriginalFramebuffer() {
        GlTextureStateCompat.restoreFramebuffers(originalFramebuffer, originalReadFramebuffer);
    }

    private void releasePersistentWorldFramebuffer() {
        if (fusionResourcesUsed) {
            PostProcessPassFusion.release();
            fusionResourcesUsed = false;
        }
        if (EXPERIMENTAL_SKY_MRT) AngelicaSkyMrt.releaseFramebuffer();
        for (int i = 0; i < worldFramebuffers.length; i++) {
            if (worldCompositeFramebuffers[i] > 0) {
                OpenGlHelper.func_153174_h(worldCompositeFramebuffers[i]);
                worldCompositeFramebuffers[i] = -1;
            }
            if (worldFramebuffers[i] > 0) {
                OpenGlHelper.func_153174_h(worldFramebuffers[i]);
                worldFramebuffers[i] = -1;
            }
        }
        worldCompositeFramebuffer = -1;
        worldFramebuffer = -1;
        for (int i = 0; i < worldColorTextures.length; ++i) {
            if (worldColorTextures[i] > 0) {
                GL11.glDeleteTextures(worldColorTextures[i]);
                worldColorTextures[i] = -1;
            }
        }
        handTargetActive = false;
        if (handDepthTexture > 0) {
            GL11.glDeleteTextures(handDepthTexture);
            handDepthTexture = -1;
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
        boolean stencil = persistentWorldRenderActive && worldDepthStencil;
        if (sceneTexture > 0 && textureWidth == width && textureHeight == height && sceneDepthStencil == stencil) {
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
        sceneDepthStencil = stencil;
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
            allocateDepthTexture(width, height, stencil);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    private boolean ensureBloomFramebuffer(int width, int height) {
        return ensureBloomFramebuffer(width, height, getBloomResolutionScale());
    }

    private boolean ensureBloomFramebuffer(int width, int height, float scale) {
        if (!OpenGlHelper.framebufferSupported) {
            warnBloomCacheFailure("framebuffer objects are unavailable");
            return false;
        }

        int scaledWidth = Math.max(1, Math.round(width * scale));
        int scaledHeight = Math.max(1, Math.round(height * scale));
        // Format negotiation happens only after allocation or a known framebuffer-format failure.
        for (;;) {
            int format = selectBloomFormat();
            if (bloomTexture <= 0 || bloomTextureWidth != scaledWidth || bloomTextureHeight != scaledHeight
                    || bloomTextureFormat != format) {
                createBloomTexture(scaledWidth, scaledHeight, format);
            }
            if (bloomFramebuffer <= 0) {
                bloomFramebuffer = OpenGlHelper.func_153165_e();
                bloomFramebufferValidationAttempted = false;
            }
            if (bloomFramebufferValidationAttempted) return bloomFramebufferValid;
            if (bloomFramebuffer > 0 && attachAndValidateBloomFramebuffer()) return true;
            if (!rejectBloomFormat(format)) {
                warnBloomCacheFailure("cache framebuffer is incomplete");
                return false;
            }
        }
    }

    private int selectBloomFormat() {
        if (ModConfig.postProcessBloomCacheUseFloatFormat) {
            if (!bloomFloatSupportChecked) {
                bloomFloatUnsupported = !(GLContext.getCapabilities().OpenGL30
                        || GLContext.getCapabilities().GL_EXT_packed_float);
                bloomFloatSupportChecked = true;
            }
            if (!bloomFloatUnsupported) return GL_R11F_G11F_B10F_INTERNAL_FORMAT;
        }
        if (ModConfig.postProcessBloomCacheUsePackedFormat && !bloomPackedUnsupported) return GL_RGB10_A2_INTERNAL_FORMAT;
        return ModConfig.postProcessBloomCacheHighPrecision && !bloomHighPrecisionUnsupported
                ? GL_RGBA16_INTERNAL_FORMAT : GL11.GL_RGBA8;
    }

    /** Called only for an incomplete owned framebuffer, never for arbitrary rendering failures. */
    private boolean rejectBloomFormat(int format) {
        if (format == GL_R11F_G11F_B10F_INTERNAL_FORMAT) bloomFloatUnsupported = true;
        else if (format == GL_RGB10_A2_INTERNAL_FORMAT) bloomPackedUnsupported = true;
        else if (format == GL_RGBA16_INTERNAL_FORMAT) bloomHighPrecisionUnsupported = true;
        else return false;
        return true;
    }

    private static int bloomPixelType(int format) {
        return format == GL_R11F_G11F_B10F_INTERNAL_FORMAT ? GL11.GL_FLOAT
                : format == GL_RGB10_A2_INTERNAL_FORMAT ? GL_UNSIGNED_INT_2_10_10_10_REV
                : format == GL_RGBA16_INTERNAL_FORMAT ? GL11.GL_UNSIGNED_SHORT : GL11.GL_UNSIGNED_BYTE;
    }

    private void createBloomTexture(int width, int height, int format) {
        bloomFramebufferValidationAttempted = false;
        bloomFramebufferValid = false;
        if (bloomTexture > 0) {
            GL11.glDeleteTextures(bloomTexture);
        }

        bloomTextureWidth = width;
        bloomTextureHeight = height;
        bloomTextureFormat = format;
        int previousActiveTexture = GlTextureStateCompat.activeTexture();
        int previousTexture = GlTextureStateCompat.bindingForUnit(previousActiveTexture);
        try {
            bloomTexture = GL11.glGenTextures();
            GlTextureStateCompat.bind(bloomTexture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            // Bloom consumers read RGB only. Alpha replacement belongs to the composition draw.
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, format, width, height, 0,
                    format == GL_R11F_G11F_B10F_INTERNAL_FORMAT ? GL11.GL_RGB : GL11.GL_RGBA,
                    bloomPixelType(format), (ByteBuffer) null);
        } finally {
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    private boolean attachAndValidateBloomFramebuffer() {
        int previousFramebuffer = GlTextureStateCompat.drawFramebuffer();
        int previousReadFramebuffer = GlTextureStateCompat.readFramebuffer();
        try {
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, bloomFramebuffer);
            GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);
            GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, OpenGlHelper.field_153200_g, GL11.GL_TEXTURE_2D, bloomTexture, 0);
            bloomFramebufferValid = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e) == GL_FRAMEBUFFER_COMPLETE;
            bloomFramebufferValidationAttempted = true;
            return bloomFramebufferValid;
        } finally {
            GlTextureStateCompat.restoreFramebuffers(previousFramebuffer, previousReadFramebuffer);
        }
    }

    private void copySceneTexture(int width, int height) {
        copyColorTexture(sceneTexture, width, height);
    }

    /** Called after the custom diffuse sky, before sun, moon and star geometry. */
    public static void captureCustomSkyFogBackground(float partialTicks) {
        PostProcessRenderer r = INSTANCE;
        Minecraft mc = Minecraft.getMinecraft();
        if (!ANGELICA_LOADED || !r.persistentWorldRenderActive || r.compactFrameActive || !ModConfig.enablePostProcessMasks
                || !ModConfig.enablePostProcessCelestialAtmosphereMask || !ModConfig.enablePostProcessing
                || mc == null || mc.theWorld == null || mc.renderViewEntity == null
                || com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController.instance().isActive()
                || !isCelestialAtmosphereMaskActive(mc, partialTicks)
                || GlTextureStateCompat.drawFramebuffer() != r.worldFramebuffer
                || mc.theWorld.provider.getSkyRenderer() != null
                || !AngelicaDiffuseSky.available()) return;
        r.diffuseSky.ensure(mc.displayWidth, mc.displayHeight, GL11.GL_RGBA8, GL11.GL_UNSIGNED_BYTE);
        r.copyColorTexture(r.diffuseSky.texture, mc.displayWidth, mc.displayHeight);
        // Celestial extraction always needs the pack's diffuse layers as its background:
        // screen/add-blended custom skies are not light sources and otherwise bloom whole.
        // Only the fog repair depends on the ordinary sky-matched linear fog route.
        r.diffuseSkyValid = true;
        r.diffuseFogEligible = ModConfig.celestialFogMatchesSky && !ModConfig.celestialFogDistanceGradient
                && SunriseSkyTintHelper.shouldMatchFogToSky(mc.theWorld)
                && !mc.renderViewEntity.isInsideOfMaterial(net.minecraft.block.material.Material.water)
                && !mc.renderViewEntity.isInsideOfMaterial(net.minecraft.block.material.Material.lava)
                && !mc.renderViewEntity.isPotionActive(net.minecraft.potion.Potion.blindness)
                && !MistRenderer.shouldSuppressDistanceGradient(partialTicks);
    }

    private static final class AngelicaDiffuseSky {
        static boolean available() {
            return com.prupe.mcpatcher.sky.SkyRenderer.active
                    && !net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
        }
    }

    /** Correct opaque world fog before translucent clouds; never reconstruct it after the hand clears depth. */
    public static void correctCustomSkyFogBeforeClouds(float partialTicks) {
        PostProcessRenderer r = INSTANCE;
        if (!r.diffuseFogEligible || r.diffuseFogApplied || !r.fogValid || !r.persistentWorldRenderActive
                || GlTextureStateCompat.drawFramebuffer() != r.worldFramebuffer) return;
        Minecraft mc = Minecraft.getMinecraft();
        r.diffuseFogDesaturation = SunriseSkyTintHelper.shouldForceFullSunriseTint(mc.theWorld, partialTicks)
                ? 0.0F : SunriseSkyTintHelper.getConfiguredFogDesaturationAmount(mc.theWorld, partialTicks);
        r.diffuseFogDarkness = SunriseSkyTintHelper.getConfiguredFogDarknessAmount(mc.theWorld, partialTicks);
        int oldScene = r.activeRenderSceneTexture, oldDepth = r.activeRenderDepthTexture;
        int oldIndex = r.worldColorIndex, next = 1 - oldIndex;
        r.activeRenderSceneTexture = r.worldColorTextures[oldIndex];
        r.activeRenderDepthTexture = r.worldDepthTexture;
        r.diffuseFogPass = true;
        try {
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, r.worldCompositeFramebuffers[next]);
            r.renderFullscreen(r.worldTextureWidth, r.worldTextureHeight, partialTicks, false, false, false, false, false);
            r.worldColorIndex = next;
            r.diffuseFogApplied = true;
        } finally {
            r.diffuseFogPass = false;
            r.activeRenderSceneTexture = oldScene;
            r.activeRenderDepthTexture = oldDepth;
            r.bindPersistentWorldTarget(r.worldColorIndex);
        }
    }

    private void captureCelestialSky(int width, int height) {
        if (EXPERIMENTAL_SKY_MRT && AngelicaSkyMrt.consume()) return;
        ensureCelestialSky(width, height);
        copyColorTexture(celestialSkyTexture, width, height);
    }

    private void ensureCelestialSky(int width, int height) {
        if (celestialSkyTexture <= 0 || celestialSkyWidth != width || celestialSkyHeight != height) {
            if (EXPERIMENTAL_SKY_MRT) AngelicaSkyMrt.releaseFramebuffer();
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
    }

    private void copyColorTexture(int texture, int width, int height) {
        int timing = -1;
        if (ModConfig.logPostProcessGpuTimings) {
            gpuProfilerUsed = true;
            timing = PostProcessGpuProfiler.begin(7);
        }
        try {
            int currentFramebuffer = GlTextureStateCompat.readFramebuffer();
            boolean ownedSource = persistentWorldRenderActive && currentFramebuffer == worldFramebuffer;
            if (ownedSource
                    && (GLContext.getCapabilities().OpenGL43 || GLContext.getCapabilities().GL_ARB_copy_image)) {
                // Both textures are RGBA8 with matching dimensions. Copy the owned attachment directly;
                // no sampler binding or caller read-buffer selection needs to change or be queried.
                GlTextureStateCompat.copyImage2D(worldColorTextures[worldColorIndex], texture, width, height);
                return;
            }
            // Owned targets select their only colour attachment when created. OpenGL 4.1/older
            // drivers can copy from it without a synchronous query or a read-buffer mutation.
            // A foreign target still needs its caller's selection preserved explicitly.
            int previousReadBuffer = ownedSource ? GL_COLOR_ATTACHMENT0 : GL11.glGetInteger(GL11.GL_READ_BUFFER);
            int previousActiveTexture = GlTextureStateCompat.activeTexture();
            int previousTexture = GlTextureStateCompat.bindingForUnit(previousActiveTexture);
            try {
                GlTextureStateCompat.bind(texture);
                if (!ownedSource) GL11.glReadBuffer(currentFramebuffer == 0 ? GL11.GL_BACK : GL_COLOR_ATTACHMENT0);
                GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
            } finally {
                if (!ownedSource) GL11.glReadBuffer(previousReadBuffer);
                GlTextureStateCompat.activate(previousActiveTexture);
                GlTextureStateCompat.bind(previousTexture);
            }
        } finally {
            if (timing >= 0) PostProcessGpuProfiler.end(timing);
        }
    }

    private void copyDepthTexture(int width, int height) {
        copyDepthTexture(depthTexture, width, height);
    }

    private static final boolean CLOUD_DEPTH_FROM_FRAMEBUFFER =
            Boolean.getBoolean("riftflux.experimental.cloudDepthFromFramebuffer");

    private void copyDepthTexture(int texture, int width, int height) {
        copyDepthTexture(texture, width, height, false);
    }

    private void copyDepthTexture(int texture, int width, int height, boolean preferFramebuffer) {
        int timing = -1;
        if (ModConfig.logPostProcessGpuTimings) {
            gpuProfilerUsed = true;
            timing = PostProcessGpuProfiler.begin(8);
        }
        try {
            if (!preferFramebuffer && persistentWorldRenderActive && GlTextureStateCompat.readFramebuffer() == worldFramebuffer
                    && (GLContext.getCapabilities().OpenGL43 || GLContext.getCapabilities().GL_ARB_copy_image)) {
                // Snapshot allocations use the same D24 or D24S8 format as the owned world depth image.
                // Copy directly without binding a sampler or changing caller texture state.
                GlTextureStateCompat.copyImage2D(worldDepthTexture, texture, width, height);
                return;
            }
            int previousActiveTexture = GlTextureStateCompat.activeTexture();
            int previousTexture = GlTextureStateCompat.bindingForUnit(previousActiveTexture);
            try {
                GlTextureStateCompat.bind(texture);
                GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
            } finally {
                GlTextureStateCompat.activate(previousActiveTexture);
                GlTextureStateCompat.bind(previousTexture);
            }
        } finally {
            if (timing >= 0) PostProcessGpuProfiler.end(timing);
        }
    }

    /** Vanilla clouds share the pre-cloud scene capture with the Angelica path. */
    private int vanillaCloudStarProgram;
    private CloudStarUniforms vanillaCloudStarUniforms;
    private int vanillaCloudNesting;
    private int previousCloudProgram;
    private boolean vanillaCloudStarsActive;
    private final ByteBuffer cloudColorMask = BufferUtils.createByteBuffer(16);

    public static void beginVanillaCloudStars(float partialTicks) {
        if (ANGELICA_LOADED) return;
        if (INSTANCE.vanillaCloudNesting++ != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!ModConfig.enablePostProcessMasks || !ModConfig.starsKeepBrightnessThroughClouds || mc.theWorld == null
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
            INSTANCE.vanillaCloudStarUniforms = new CloudStarUniforms(program);
        }
        GL20.glUseProgram(INSTANCE.vanillaCloudStarProgram);
        beginCloudStarBrightness(INSTANCE.vanillaCloudStarUniforms, partialTicks);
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
            GL20.glUniform1f(INSTANCE.vanillaCloudStarUniforms.alphaRef, alphaRef);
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

    /** Per-program cache. Angelica callers recreate it when program identity changes, not merely its GL handle. */
    public static final class CloudStarUniforms {
        private final int diffuseFog, diffuseSampler, diffuseSize, diffuseTreatment;
        private int lastDiffuseEnabled = -1, diffuseWidth = -1, diffuseHeight = -1;
        private float lastDiffuseDesaturation = Float.NaN, lastDiffuseDarkness = Float.NaN;
        private final int keepBrightness;
        private final int skyBackground;
        private float skyRed = Float.NaN, skyGreen, skyBlue;
        private final int sceneSize;
        private final int cloudScene;
        private final int cloudDepth;
        private final int vanillaTexture;
        private final int alphaRef;
        private int lastEnabled = -1;
        private int width = -1;
        private int height = -1;
        private boolean samplersUploaded;

        public CloudStarUniforms(int program) {
            diffuseFog = GL20.glGetUniformLocation(program, "u_RiftFluxDiffuseFog");
            diffuseSampler = GL20.glGetUniformLocation(program, "u_RiftFluxDiffuseSky");
            diffuseSize = GL20.glGetUniformLocation(program, "u_RiftFluxDiffuseSize");
            diffuseTreatment = GL20.glGetUniformLocation(program, "u_RiftFluxFogTreatment");
            keepBrightness = GL20.glGetUniformLocation(program, "u_KeepStarBrightness");
            skyBackground = GL20.glGetUniformLocation(program, "u_SkyBackground");
            sceneSize = GL20.glGetUniformLocation(program, "u_SceneSize");
            cloudScene = GL20.glGetUniformLocation(program, "u_CloudScene");
            cloudDepth = GL20.glGetUniformLocation(program, "u_CloudDepth");
            vanillaTexture = GL20.glGetUniformLocation(program, "u_Tex");
            alphaRef = GL20.glGetUniformLocation(program, "u_AlphaRef");
        }
    }

    public static void beginCloudStarBrightness(CloudStarUniforms uniforms, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean diffuse = INSTANCE.diffuseSkyValid && INSTANCE.diffuseFogApplied;
        if (uniforms.diffuseFog >= 0) {
            int diffuseEnabled = diffuse ? 1 : 0;
            if (uniforms.lastDiffuseEnabled != diffuseEnabled) {
                GL20.glUniform1i(uniforms.diffuseFog, diffuseEnabled);
                GL20.glUniform1i(uniforms.diffuseSampler, diffuse ? 6 : 0);
                uniforms.lastDiffuseEnabled = diffuseEnabled;
            }
            if (diffuse) {
                if (uniforms.diffuseWidth != mc.displayWidth || uniforms.diffuseHeight != mc.displayHeight) {
                    GL20.glUniform2f(uniforms.diffuseSize, mc.displayWidth, mc.displayHeight);
                    uniforms.diffuseWidth = mc.displayWidth;
                    uniforms.diffuseHeight = mc.displayHeight;
                }
                if (uniforms.lastDiffuseDesaturation != INSTANCE.diffuseFogDesaturation
                        || uniforms.lastDiffuseDarkness != INSTANCE.diffuseFogDarkness) {
                    GL20.glUniform2f(uniforms.diffuseTreatment, INSTANCE.diffuseFogDesaturation, INSTANCE.diffuseFogDarkness);
                    uniforms.lastDiffuseDesaturation = INSTANCE.diffuseFogDesaturation;
                    uniforms.lastDiffuseDarkness = INSTANCE.diffuseFogDarkness;
                }
                if (!INSTANCE.diffuseCloudBound) {
                    int active = GlTextureStateCompat.activeTexture();
                    INSTANCE.previousDiffuseCloudTexture = getTextureBinding(GL13.GL_TEXTURE0 + 6);
                    GlTextureStateCompat.activate(GL13.GL_TEXTURE0 + 6);
                    GlTextureStateCompat.bind(INSTANCE.diffuseSky.texture);
                    GlTextureStateCompat.activate(active);
                    INSTANCE.diffuseCloudBound = true;
                }
            }
        }
        boolean combined = INSTANCE.compactFrameActive && INSTANCE.combinedProfile != 0;
        boolean enabled = (!INSTANCE.compactFrameActive || combined) && ModConfig.enablePostProcessMasks
                && ModConfig.starsKeepBrightnessThroughClouds && mc != null
                && mc.theWorld != null && mc.renderViewEntity != null
                && mc.displayWidth > 0 && mc.displayHeight > 0
                && resolveSkyStarBrightness(mc, partialTicks) > 0.001F
                && !MistRenderer.shouldSuppressDistanceGradient(partialTicks);
        int enabledValue = enabled ? 1 : 0;
        if (uniforms.lastEnabled != enabledValue) {
            GL20.glUniform1i(uniforms.keepBrightness, enabledValue);
            uniforms.lastEnabled = enabledValue;
        }
        if (!enabled) {
            return;
        }
        // All Angelica layers share the background from before the first cloud draw.
        // Recapturing per layer both copies the full screen and feeds earlier clouds back into the effect.
        if (!INSTANCE.cloudStarBackgroundBound) {
            INSTANCE.ensureSceneTexture(mc.displayWidth, mc.displayHeight);
            // Combined presentation samples the owned world depth directly. Its
            // scene scratch depth is free for the duration of the cloud draw.
            if (!combined) INSTANCE.ensureCloudStarDepthTextures(mc.displayWidth, mc.displayHeight);
            INSTANCE.copySceneTexture(mc.displayWidth, mc.displayHeight);
            INSTANCE.copyDepthTexture(combined ? INSTANCE.depthTexture : INSTANCE.cloudBeforeDepthTexture,
                    mc.displayWidth, mc.displayHeight, combined && CLOUD_DEPTH_FROM_FRAMEBUFFER);
            INSTANCE.cloudStarSkyBackground = null;
        }
        // Diffuse cloud programs sample the sky texture directly. Resolve the
        // fallback only for layers that read it, once per cloud group.
        if (uniforms.skyBackground >= 0 && (!diffuse || uniforms.diffuseFog < 0)) {
            float[] background = INSTANCE.cloudStarSkyBackground;
            if (background == null) {
                background = SunriseSkyTintHelper.resolveSkyTintedColor(mc.theWorld, mc, partialTicks);
                INSTANCE.cloudStarSkyBackground = background;
            }
            if (background != null && (uniforms.skyRed != background[0]
                    || uniforms.skyGreen != background[1] || uniforms.skyBlue != background[2])) {
                GL20.glUniform3f(uniforms.skyBackground, background[0], background[1], background[2]);
                uniforms.skyRed = background[0];
                uniforms.skyGreen = background[1];
                uniforms.skyBlue = background[2];
            }
        }
        if (uniforms.width != mc.displayWidth || uniforms.height != mc.displayHeight) {
            GL20.glUniform2f(uniforms.sceneSize, mc.displayWidth, mc.displayHeight);
            uniforms.width = mc.displayWidth;
            uniforms.height = mc.displayHeight;
        }
        if (!uniforms.samplersUploaded) {
            GL20.glUniform1i(uniforms.cloudScene, 4);
            GL20.glUniform1i(uniforms.cloudDepth, 5);
            GL20.glUniform1i(uniforms.vanillaTexture, 0);
            uniforms.samplersUploaded = true;
        }
        if (INSTANCE.cloudStarBackgroundBound) {
            return;
        }
        int activeTexture = GlTextureStateCompat.activeTexture();
        INSTANCE.previousCloudSceneTexture = getTextureBinding(CLOUD_SCENE_TEXTURE_UNIT);
        INSTANCE.previousCloudDepthTexture = getTextureBinding(CLOUD_DEPTH_TEXTURE_UNIT);
        GlTextureStateCompat.activate(CLOUD_SCENE_TEXTURE_UNIT);
        GlTextureStateCompat.bind(INSTANCE.sceneTexture);
        GlTextureStateCompat.activate(CLOUD_DEPTH_TEXTURE_UNIT);
        GlTextureStateCompat.bind(combined ? INSTANCE.depthTexture : INSTANCE.cloudBeforeDepthTexture);
        GlTextureStateCompat.activate(activeTexture);
        INSTANCE.cloudStarBackgroundBound = true;
    }

    public static void finishCloudStarBrightness() {
        if (INSTANCE.diffuseCloudBound) {
            int active = GlTextureStateCompat.activeTexture();
            restoreTextureBinding(GL13.GL_TEXTURE0 + 6, INSTANCE.previousDiffuseCloudTexture);
            GlTextureStateCompat.activate(active);
            INSTANCE.diffuseCloudBound = false;
        }
        if (!INSTANCE.cloudStarBackgroundBound) {
            return;
        }
        // Only the separate celestial extractor compares pre/post cloud depth.
        // The combined shader uses the cloud plane and the final world depth.
        if (!INSTANCE.compactFrameActive) {
            INSTANCE.copyDepthTexture(INSTANCE.cloudAfterDepthTexture, INSTANCE.cloudDepthWidth, INSTANCE.cloudDepthHeight);
            INSTANCE.cloudStarDepthValid = true;
        }
        int activeTexture = GlTextureStateCompat.activeTexture();
        restoreTextureBinding(CLOUD_SCENE_TEXTURE_UNIT, INSTANCE.previousCloudSceneTexture);
        restoreTextureBinding(CLOUD_DEPTH_TEXTURE_UNIT, INSTANCE.previousCloudDepthTexture);
        GlTextureStateCompat.activate(activeTexture);
        INSTANCE.cloudStarBackgroundBound = false;
    }

    private void ensureCloudStarDepthTextures(int width, int height) {
        boolean stencil = persistentWorldRenderActive && worldDepthStencil;
        if (cloudDepthWidth == width && cloudDepthHeight == height && cloudDepthStencil == stencil) return;
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            if (cloudBeforeDepthTexture > 0) GL11.glDeleteTextures(cloudBeforeDepthTexture);
            if (cloudAfterDepthTexture > 0) GL11.glDeleteTextures(cloudAfterDepthTexture);
            cloudBeforeDepthTexture = createCloudDepthTexture(width, height);
            cloudAfterDepthTexture = createCloudDepthTexture(width, height);
            cloudDepthWidth = width;
            cloudDepthHeight = height;
            cloudDepthStencil = stencil;
        } finally {
            GlTextureStateCompat.restore(previousTexture);
        }
    }

    private int createCloudDepthTexture(int width, int height) {
        return createDepthAttachment(width, height, persistentWorldRenderActive && worldDepthStencil);
    }

    private static int createDepthAttachment(int width, int height, boolean stencil) {
        int texture = GL11.glGenTextures();
        GlTextureStateCompat.bind(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        allocateDepthTexture(width, height, stencil);
        return texture;
    }

    /** Depth snapshots must match the source image format for SDL GPU's Vulkan image copies. */
    private static void allocateDepthTexture(int width, int height, boolean stencil) {
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0,
                stencil ? 35056 /* DEPTH24_STENCIL8 */ : 33190 /* DEPTH_COMPONENT24 */,
                width, height, 0,
                stencil ? 34041 /* DEPTH_STENCIL */ : GL11.GL_DEPTH_COMPONENT,
                stencil ? 34042 /* UNSIGNED_INT_24_8 */ : GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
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
        renderBloomPass(partialTicks, celestialOnly, false);
    }

    private void renderBloomPass(float partialTicks, boolean celestialOnly, boolean leaveBoundForComposite) {
        // Persistent callers know the owned source target and immediately bind their composite target.
        int previousFramebuffer = leaveBoundForComposite ? worldFramebuffer : GlTextureStateCompat.drawFramebuffer();
        int previousReadFramebuffer = leaveBoundForComposite ? worldFramebuffer : GlTextureStateCompat.readFramebuffer();
        OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, bloomFramebuffer);
        boolean rendered = false;
        try {
            renderFullscreen(bloomTextureWidth, bloomTextureHeight, partialTicks, false, true, celestialOnly, false, true);
            rendered = true;
        } finally {
            if (!leaveBoundForComposite || !rendered) {
                GlTextureStateCompat.restoreFramebuffers(previousFramebuffer, previousReadFramebuffer);
            }
        }
    }

    private void renderCachedBloom(float partialTicks, boolean celestialOnly, boolean preblur, boolean leaveBoundForComposite) {
        if (celestialOnly && fusionResourcesUsed && PostProcessPassFusion.ready) {
            float filterScale = ModConfig.postProcessCelestialBloomFilterResolutionPercent * 0.01F;
            if (filterScale < 0.9999F) {
                int width = Math.max(1, Math.round(worldTextureWidth * filterScale));
                int height = Math.max(1, Math.round(worldTextureHeight * filterScale));
                celestialBloomFilterTarget.ensure(width, height, bloomTextureFormat, bloomPixelType(bloomTextureFormat));
                renderWorldBloomFilterPass(partialTicks, true, celestialBloomFilterTarget, width, height);
            }
            PostProcessPassFusion.reused++;
            return;
        }
        if (!preblur) {
            float filterScale = (celestialOnly ? ModConfig.postProcessCelestialBloomFilterResolutionPercent
                    : ModConfig.postProcessWorldBloomFilterResolutionPercent) * 0.01F;
            // Only the persistent route owns the target sequence until composition; other callers keep the
            // reference blur. Experimental fusion samples the unfiltered cache, so it keeps the reference route too.
            if (filterScale >= 0.9999F || !leaveBoundForComposite || experimentalPerformanceMode == 2) {
                renderBloomPass(partialTicks, celestialOnly, leaveBoundForComposite);
                return;
            }
            renderBloomPass(partialTicks, celestialOnly, true);
            // Full-resolution extraction keeps its pixel-centre masks; only the blur runs at the reduced size.
            int width = Math.max(1, Math.min(bloomTextureWidth, Math.round(worldTextureWidth * filterScale)));
            int height = Math.max(1, Math.min(bloomTextureHeight, Math.round(worldTextureHeight * filterScale)));
            WorldBloomFilterTarget filterTarget = celestialOnly ? celestialBloomFilterTarget : worldBloomFilterTarget;
            filterTarget.ensure(width, height, bloomTextureFormat, bloomPixelType(bloomTextureFormat));
            renderWorldBloomFilterPass(partialTicks, celestialOnly, filterTarget, width, height);
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        float scale = getPreblurResolutionScale(celestialOnly);
        int width = Math.max(1, Math.round(mc.displayWidth * scale));
        int height = Math.max(1, Math.round(mc.displayHeight * scale));
        // These two targets are sufficient for preblur. The ordinary bloom cache is allocated
        // separately only if a later non-preblur pass (for example night stars) actually needs it.
        WorldBloomFilterTarget extractionTarget = celestialOnly ? celestialBloomExtractionTarget : worldBloomExtractionTarget;
        WorldBloomFilterTarget filterTarget = celestialOnly ? celestialBloomFilterTarget : worldBloomFilterTarget;
        // Keep the source sampling grid and screen-space radius independent of the blur target.
        float filterScale = scale;
        if (experimentalPerformanceMode == 0 && !compactPassActive) {
            float limit = celestialOnly ? ModConfig.postProcessCelestialBloomPreblurFilterResolutionPercent
                    : ModConfig.postProcessWorldBloomPreblurFilterResolutionPercent;
            filterScale = Math.min(scale, limit * 0.01F);
        }
        int filterWidth = Math.max(1, Math.round(mc.displayWidth * filterScale));
        int filterHeight = Math.max(1, Math.round(mc.displayHeight * filterScale));
        ensurePreblurTargets(width, height, filterWidth, filterHeight, extractionTarget, filterTarget);
        int savedTexture = bloomTexture, savedFramebuffer = bloomFramebuffer;
        int savedWidth = bloomTextureWidth, savedHeight = bloomTextureHeight;
        int previousFramebuffer = leaveBoundForComposite ? worldFramebuffer : GlTextureStateCompat.drawFramebuffer();
        int previousReadFramebuffer = leaveBoundForComposite ? worldFramebuffer : GlTextureStateCompat.readFramebuffer();
        boolean triangle = useFullscreenTriangle();
        boolean compactWorld = compactPassActive && triangle && !celestialOnly && activeRenderSceneTexture > 0
                && ModConfig.enablePostProcessPrunedShaderResources;
        if (compactWorld) passState.beginCompactDraw();
        else passState.beginDraw();
        boolean triangleBatch = false;
        boolean completed = false;
        try {
            if (triangle) {
                AngelicaFullscreenTriangle.beginBatch();
                triangleBatch = true;
            }
            bloomTexture = extractionTarget.texture;
            bloomFramebuffer = extractionTarget.framebuffer;
            bloomTextureWidth = width;
            bloomTextureHeight = height;
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, bloomFramebuffer);
            if (compactWorld) {
                renderCompactWorldBloom(filterTarget, filterWidth, filterHeight);
            } else {
                renderFullscreen(width, height, partialTicks, false, true, celestialOnly, false, true);
                renderWorldBloomFilterPass(partialTicks, celestialOnly, filterTarget, filterWidth, filterHeight);
            }
            completed = true;
        } finally {
            bloomTexture = savedTexture;
            bloomFramebuffer = savedFramebuffer;
            bloomTextureWidth = savedWidth;
            bloomTextureHeight = savedHeight;
            // Restore the caller target before popping its color-buffer attributes.
            // No renderer runs between these two draws, so the intermediate restore is unnecessary.
            try {
                if (!leaveBoundForComposite || !completed) {
                    GlTextureStateCompat.restoreFramebuffers(previousFramebuffer, previousReadFramebuffer);
                }
            } finally {
                try { if (triangleBatch) AngelicaFullscreenTriangle.endBatch(); } finally { passState.endDraw(); }
            }
        }
    }

    // Both pruned passes run in the same owned VAO and attribute scope. Keep the
    // original scene dimensions for sampling and radius even at reduced resolution.
    private void renderCompactWorldBloom(WorldBloomFilterTarget target, int width, int height) {
        boolean borrowed = PostProcessPresentation.borrowedScene();
        int sourceWidth = borrowed ? PostProcessPresentation.width() : worldTextureWidth;
        int sourceHeight = borrowed ? PostProcessPresentation.height() : worldTextureHeight;
        PostProcessDimensionSettings settings = currentSettings();
        int extractionKey = PostProcessShaderSource.EXTRACT | PostProcessShaderSource.NO_MIST
                | PostProcessShaderSource.MASKS_DISABLED | PostProcessShaderSource.PRUNED_RESOURCES
                | PostProcessShaderSource.TRIANGLE;
        if (settings.uploadBloomThreshold <= 0.0F) extractionKey |= PostProcessShaderSource.ZERO_BLOOM_THRESHOLD;
        if (ModConfig.postProcessBloomPixelCenterFastPath && bloomTextureWidth == sourceWidth
                && bloomTextureHeight == sourceHeight) extractionKey |= PostProcessShaderSource.PIXEL_CENTER;
        PostProcessProgram extraction = getPassProgram(extractionKey);
        int key = PostProcessShaderSource.BLOOM | PostProcessShaderSource.CACHED
                | PostProcessShaderSource.FILTER_ONLY | PostProcessShaderSource.PRUNED_RESOURCES
                | PostProcessShaderSource.TRIANGLE | (useFiveTapFilter(false) ? PostProcessShaderSource.FIVE_TAP : 0);
        PostProcessProgram program = getPassProgram(key);
        passState.capture(extraction.textureUnits | program.textureUnits);
        passState.viewport(bloomTextureWidth, bloomTextureHeight);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.bind(activeRenderSceneTexture);
        GL20.glUseProgram(extraction.id);
        if (!extraction.samplerUniformsUploaded) {
            setUniform1i(extraction.uniformScene, 0);
            extraction.samplerUniformsUploaded = true;
        }
        uploadSceneTexelSize(extraction, sourceWidth, sourceHeight);
        extraction.uploadSettings(settings);
        drawFullscreenPass(extraction, true, false, true);

        worldBloomFilterPassActive = true;
        try {
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, target.framebuffer);
            passState.viewport(width, height);
            GlTextureStateCompat.activate(BLOOM_TEXTURE_UNIT);
            GlTextureStateCompat.bind(bloomTexture);
            GL20.glUseProgram(program.id);
            if (!program.samplerUniformsUploaded) {
                setUniform1i(program.uniformBloomTexture, BLOOM_TEXTURE_UNIT_INDEX);
                program.samplerUniformsUploaded = true;
            }
            uploadPassTexelSize(program, sourceWidth, sourceHeight);
            program.uploadSettings(settings);
            drawFullscreenPass(program, false, false, true);
            worldBloomPrefilteredReady = true;
        } finally {
            worldBloomFilterPassActive = false;
        }
    }

    private static void uploadSceneTexelSize(PostProcessProgram program, int width, int height) {
        if (program.cachedSourceWidth == width && program.cachedSourceHeight == height) return;
        setUniform2f(program.uniformSceneTexelSize, 1.0F / width, 1.0F / height);
        program.cachedSourceWidth = width;
        program.cachedSourceHeight = height;
    }

    private static void uploadPassTexelSize(PostProcessProgram program, int width, int height) {
        if (program.cachedUniformWidth == width && program.cachedUniformHeight == height) return;
        setUniform2f(program.uniformTexelSize, 1.0F / width, 1.0F / height);
        program.cachedUniformWidth = width;
        program.cachedUniformHeight = height;
    }

    /** Called only inside renderCachedBloom's framebuffer/attribute ownership scope. */
    private void renderWorldBloomFilterPass(float partialTicks, boolean celestialOnly, WorldBloomFilterTarget filterTarget,
                                            int width, int height) {
        worldBloomFilterPassActive = true;
        try {
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, filterTarget.framebuffer);
            renderFullscreen(width, height, partialTicks,
                    false, true, celestialOnly, true, false);
            worldBloomPrefilteredReady = true;
        } finally {
            worldBloomFilterPassActive = false;
        }
    }

    private void ensurePreblurTargets(int width, int height, int filterWidth, int filterHeight,
                                      WorldBloomFilterTarget extractionTarget, WorldBloomFilterTarget filterTarget) {
        // World/celestial and ordinary/preblur caches use the same format policy.
        for (;;) {
            int format = selectBloomFormat();
            try {
                extractionTarget.ensure(width, height, format, bloomPixelType(format));
                filterTarget.ensure(filterWidth, filterHeight, format, bloomPixelType(format));
                return;
            } catch (WorldBloomFilterTarget.IncompleteFramebufferException unsupportedFormat) {
                if (!rejectBloomFormat(format)) throw unsupportedFormat;
            }
        }
    }

    private void warnBloomCacheFailure(String reason) {
        if (!warnedBloomCacheFailure) {
            warnedBloomCacheFailure = true;
            FMLLog.warning("[RiftFlux] Bloom cache disabled: %s. Falling back to direct bloom.", reason);
        }
    }

    private static void bindPassProgram(PostProcessProgram uniforms) {
        GL20.glUseProgram(uniforms.id);
        if (!uniforms.samplerUniformsUploaded) {
            setUniform1i(uniforms.uniformScene, 0);
            setUniform1i(uniforms.uniformDiffuseSky, 6);
            setUniform1i(uniforms.uniformHandDepth, CELESTIAL_SKY_TEXTURE_UNIT_INDEX);
            setUniform1i(uniforms.uniformCelestialSky, CELESTIAL_SKY_TEXTURE_UNIT_INDEX);
            setUniform1i(uniforms.uniformCloudBeforeDepth, 4);
            setUniform1i(uniforms.uniformCloudAfterDepth, 5);
            setUniform1i(uniforms.uniformBloomTexture, BLOOM_TEXTURE_UNIT_INDEX);
            setUniform1i(uniforms.uniformDepth, DEPTH_TEXTURE_UNIT_INDEX);
            setUniform1i(uniforms.uniformEntityBefore0, 4);
            setUniform1i(uniforms.uniformEntityAfter0, 5);
            setUniform1i(uniforms.uniformEntityBefore1, 6);
            setUniform1i(uniforms.uniformEntityAfter1, 7);
            uniforms.samplerUniformsUploaded = true;
        }
    }

    // Recover world Y from screen UV and positive view depth before the hand
    // replaces the world matrices. The inverse Y row includes camera bob and roll.
    private void captureCloudPlane(Minecraft mc, float partialTicks) {
        if (!projectionValid || mc.renderViewEntity == null || mc.theWorld == null) return;
        FloatBuffer m = projectionMatrix;
        m.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, m);
        // Row Y of inverse(modelView) = cross(column Z, column X) / determinant.
        float x = m.get(9) * m.get(2) - m.get(10) * m.get(1);
        float y = m.get(10) * m.get(0) - m.get(8) * m.get(2);
        float z = m.get(8) * m.get(1) - m.get(9) * m.get(0);
        float det = x * m.get(4) + y * m.get(5) + z * m.get(6);
        if (!(Math.abs(det) > 1.0e-8F)) return;
        x /= det;
        y /= det;
        z /= det;
        net.minecraft.entity.Entity view = mc.renderViewEntity;
        double viewY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks;
        cloudRelativeY = (float) (viewY - mc.theWorld.provider.getCloudHeight())
                - (x * m.get(12) + y * m.get(13) + z * m.get(14));
        cloudRayX = 2.0F * x / projectionScaleX;
        cloudRayY = 2.0F * y / projectionScaleY;
        cloudRayZ = (projectionOffsetX - 1.0F) * x / projectionScaleX
                + (projectionOffsetY - 1.0F) * y / projectionScaleY - z;
    }

    private void uploadProjectionAndFog(PostProcessProgram uniforms) {
        if (uniforms.uniformCloudPlane >= 0) {
            if (Float.isNaN(cloudRelativeY) || Float.isInfinite(cloudRelativeY)) {
                // No trustworthy world matrix: keep ordinary distance fog.
                uniforms.uploadCloudPlane(0.0F, 0.0F, 0.0F, -1000.0F);
            } else {
                uniforms.uploadCloudPlane(cloudRayX, cloudRayY, cloudRayZ, cloudRelativeY);
            }
        }
        // Read current projection/fog at the consumer, but upload unchanged values only once per program.
        if (uniforms.projectionRevision != projectionRevision) {
            uniforms.cachedNearPlane = uploadUniformIfChanged(uniforms.uniformNearPlane, projectionNear, uniforms.cachedNearPlane);
            uniforms.cachedFarPlane = uploadUniformIfChanged(uniforms.uniformFarPlane, projectionFar, uniforms.cachedFarPlane);
            uniforms.cachedProjectionScaleX = uploadUniformIfChanged(uniforms.uniformProjectionScaleX, projectionScaleX, uniforms.cachedProjectionScaleX);
            uniforms.cachedProjectionScaleY = uploadUniformIfChanged(uniforms.uniformProjectionScaleY, projectionScaleY, uniforms.cachedProjectionScaleY);
            uniforms.cachedProjectionOffsetX = uploadUniformIfChanged(uniforms.uniformProjectionOffsetX, projectionOffsetX, uniforms.cachedProjectionOffsetX);
            uniforms.cachedProjectionOffsetY = uploadUniformIfChanged(uniforms.uniformProjectionOffsetY, projectionOffsetY, uniforms.cachedProjectionOffsetY);
            uniforms.cachedProjectionValid = uploadUniformIfChanged(uniforms.uniformProjectionValid, projectionValid ? 1.0F : 0.0F, uniforms.cachedProjectionValid);
            uniforms.uploadProjInv(projInvX, projInvY, proj2NearFar, projFarMinusNear);
            uniforms.projectionRevision = projectionRevision;
        }
        uniforms.cachedFogStart = uploadUniformIfChanged(uniforms.uniformFogStart, fogStart, uniforms.cachedFogStart);
        uniforms.cachedFogEnd = uploadUniformIfChanged(uniforms.uniformFogEnd, fogEnd, uniforms.cachedFogEnd);
        if (uniforms.uniformFogDepthBounds >= 0) {
            float invFogRange = 1.0F / Math.max(fogEnd - fogStart, 0.001F);
            float minFogDepth = -1.0F;
            if (projectionValid && projMaxCornerRayScale > 0.0F && projFarMinusNear > 0.0F) {
                float minDist = fogValid ? Math.min(projSceneEdge0, fogStart) : projSceneEdge0;
                if (minDist > projectionNear * projMaxCornerRayScale) {
                    float minViewZ = minDist / projMaxCornerRayScale;
                    float zNdc = (projectionFar + projectionNear - proj2NearFar / minViewZ) / projFarMinusNear;
                    minFogDepth = (zNdc + 1.0F) * 0.5F - 1.0E-5F;
                }
            }
            uniforms.uploadFogDepthBounds(projSceneEdge0, projSceneEdge1, invFogRange, minFogDepth);
        }
        if (uniforms.uniformSourceFog >= 0) {
            uniforms.uploadFogInputs(sourceFogRed, sourceFogGreen, sourceFogBlue,
                    diffuseFogDesaturation, diffuseFogDarkness);
        }
        uniforms.cachedFogValid = uploadUniformIfChanged(uniforms.uniformFogValid, fogValid ? 1.0F : 0.0F, uniforms.cachedFogValid);
    }

    private static void uploadSkyBackground(PostProcessProgram uniforms, Minecraft mc, float partialTicks) {
        if (uniforms.uniformCelestialBackground >= 0 && mc != null && mc.theWorld != null) {
            float[] skyBackground = SunriseSkyTintHelper.resolveSkyTintedColor(mc.theWorld, mc, partialTicks);
            uniforms.uploadCelestialBackground(skyBackground[0], skyBackground[1], skyBackground[2]);
        }
    }

    private int withCombinedSky(int key, Minecraft mc, float partialTicks) {
        key |= PostProcessShaderSource.COMBINED_SKY;
        if (ModConfig.postProcessCelestialBloomAfterAtmosphere && isFrameCelestialAtmosphereMaskActive(mc, partialTicks)
                && !isMistDistanceGradientSuppressed(partialTicks)) key |= PostProcessShaderSource.FOG_MASK;
        if (mc != null && MistRenderer.isMistActive(mc.theWorld)) key |= PostProcessShaderSource.COMBINED_SKY_MIST;
        // World filtering is already complete. Only the sky kernel uses this bit here.
        if (useFiveTapFilter(true)) {
            key |= PostProcessShaderSource.FIVE_TAP;
            if (directStarsDrawn) key |= PostProcessShaderSource.DIRECT_STARS;
        }
        else key &= ~PostProcessShaderSource.FIVE_TAP;
        return key;
    }

    // Only the owned, prefiltered hand path reaches here. Keep the general
    // renderer for capture, diagnostics, mask generation and legacy backends.
    private void renderCompactPresentation(Minecraft mc, float partialTicks) {
        PostProcessDimensionSettings settings = currentSettings();
        int key = PostProcessShaderSource.GRADE | PostProcessShaderSource.BLOOM | PostProcessShaderSource.CACHED
                | PostProcessShaderSource.COMPACT_GRADE | PostProcessShaderSource.PREFILTERED
                | PostProcessShaderSource.PRUNED_RESOURCES | PostProcessShaderSource.TRIANGLE
                | PostProcessShaderSource.HAND_MASK | PostProcessShaderSource.MASKS_DISABLED;
        if (ModConfig.enablePostProcessLinearGrading && settings.linearGradeEligible) key |= PostProcessShaderSource.LINEAR_GRADE;
        boolean fast = settings.fastGammaEligible && ModConfig.enablePostProcessFastGamma;
        if (fast) key |= PostProcessShaderSource.FAST_GAMMA;
        if (ModConfig.enablePostProcessOptimizedTransfers && settings.uploadBloomStrength > 0.0F) {
            key |= PostProcessShaderSource.OPTIMIZED_TRANSFERS;
            if (fast && settings.fastGammaPolynomialEligible) key |= PostProcessShaderSource.CUBIC_GAMMA;
        }
        float visibility = combinedSkyAllowed && activeRenderDepthTexture > 0 ? combinedStarVisibility(mc, partialTicks) : 0.0F;
        if (visibility > 0.0F) key = withCombinedSky(key, mc, partialTicks);
        else if (useFiveTapFilter(false)) key |= PostProcessShaderSource.FIVE_TAP;
        PostProcessProgram program = getPassProgram(key);
        if (program.uniformProjectionValid >= 0 && !(worldProjectionCaptured && visibility > 0.0F)) readProjectionParameters();
        passState.begin();
        boolean entered = false;
        try {
            passState.capture(program.textureUnits);
            passState.beginCompactDraw();
            entered = true;
            passState.viewport(mc.displayWidth, mc.displayHeight);
            if (program.uniformScene >= 0) {
                GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
                GlTextureStateCompat.bind(activeRenderSceneTexture);
            }
            if (program.uniformBloomTexture >= 0) {
                GlTextureStateCompat.activate(BLOOM_TEXTURE_UNIT);
                GlTextureStateCompat.bind(worldBloomFilterTarget.texture);
            }
            if (program.uniformDepth >= 0) {
                GlTextureStateCompat.activate(DEPTH_TEXTURE_UNIT);
                GlTextureStateCompat.bind(activeRenderDepthTexture);
            }
            if (program.uniformHandDepth >= 0) {
                GlTextureStateCompat.activate(CELESTIAL_SKY_TEXTURE_UNIT);
                GlTextureStateCompat.bind(handDepthTexture);
            }
            bindPassProgram(program);
            if (program.uniformTexelSize >= 0) uploadPassTexelSize(program, mc.displayWidth, mc.displayHeight);
            if (program.uniformSceneTexelSize >= 0) {
                boolean borrowed = PostProcessPresentation.borrowedScene();
                uploadSceneTexelSize(program, borrowed ? PostProcessPresentation.width() : worldTextureWidth,
                        borrowed ? PostProcessPresentation.height() : worldTextureHeight);
            }
            program.uploadSettings(settings);
            if (visibility > 0.0F) {
                uploadSkyBackground(program, mc, partialTicks);
                program.cachedSkyStarOnlyGate = uploadUniformIfChanged(program.uniformSkyStarOnlyGate, visibility, program.cachedSkyStarOnlyGate);
                if ((key & PostProcessShaderSource.FOG_MASK) != 0) uploadProjectionAndFog(program);
                if ((key & PostProcessShaderSource.COMBINED_SKY_MIST) != 0 && program.uniformMistFog >= 0) {
                    net.minecraft.util.Vec3 floor = MistRenderer.celestialMistAlbedoFloor(mc.theWorld, partialTicks);
                    setUniform4f(program.uniformMistFog, (float) floor.xCoord, (float) floor.yCoord, (float) floor.zCoord, 1.0F);
                }
            }
            drawFullscreenPass(program, false, false, true);
        } finally {
            try { if (entered) passState.endDraw(); } finally { passState.end(); }
        }
    }

    private void renderFullscreen(int width, int height, float partialTicks, boolean applyColorGrade, boolean applyBloom, boolean celestialOnly, boolean useBloomTexture, boolean bloomPass) {
        boolean masksEnabled = ModConfig.enablePostProcessMasks && !compactPassActive;
        Minecraft mc = Minecraft.getMinecraft();
        // Only extraction or uncached filtering consumes mist. Resolve it once for the shader
        // variant and its upload; a zero-density variant needs no projection reconstruction.
        float mistDensity = masksEnabled && applyBloom && !celestialOnly && !useBloomTexture
                && mc.theWorld != null && mc.renderViewEntity != null
                ? MistRenderer.postProcessFogParam(mc.theWorld, mc.renderViewEntity, partialTicks) : 0.0F;
        PostProcessDimensionSettings settings = currentSettings();
        int sourceWidth = activeRenderSceneTexture > 0
                ? PostProcessPresentation.borrowedScene() ? PostProcessPresentation.width() : worldTextureWidth : textureWidth;
        int sourceHeight = activeRenderSceneTexture > 0
                ? PostProcessPresentation.borrowedScene() ? PostProcessPresentation.height() : worldTextureHeight : textureHeight;
        boolean celestialFogMaskActive = deferredCelestialBloomPassActive
                && isCelestialAtmosphereMaskActive(Minecraft.getMinecraft(), partialTicks);
        boolean cloudStarsVisible = masksEnabled && deferredCelestialBloomPassActive && cloudStarDepthValid
                && ModConfig.starsKeepBrightnessThroughClouds;
        boolean pixelCenterBloomPass = bloomPass && ModConfig.postProcessBloomPixelCenterFastPath
                && width == sourceWidth && height == sourceHeight;
        boolean entityMaskActive = experimentalPerformanceMode != 2
                && masksEnabled && applyBloom && !celestialOnly && ModConfig.disableEntityBloom
                && (entityDepthValid[0] || entityDepthValid[1]);
        // The experimental full-quality grade reads an owned RGB8 scene, so its input
        // has the same [0,1] bound as the compact grader's explicitly clamped input.
        boolean fastGamma = applyColorGrade && settings.fastGammaEligible
                && (compactPassActive && applyBloom && ModConfig.enablePostProcessFastGamma
                    || experimentalPerformanceMode == 2 && persistentWorldRenderActive
                        && activeRenderSceneTexture > 0 && !applyBloom);
        boolean optimizedTransfers = compactPassActive && applyColorGrade && applyBloom && !celestialOnly
                && worldBloomPrefilteredReady && settings.uploadBloomStrength > 0.0F
                && ModConfig.enablePostProcessOptimizedTransfers;
        int key = (fusionPassActive ? PostProcessShaderSource.FUSION : 0)
                | (applyColorGrade ? PostProcessShaderSource.GRADE : 0)
                | (applyColorGrade && ModConfig.enablePostProcessLinearGrading && settings.linearGradeEligible
                        ? PostProcessShaderSource.LINEAR_GRADE : 0)
                | (applyBloom ? PostProcessShaderSource.BLOOM : 0)
                | (celestialOnly ? PostProcessShaderSource.CELESTIAL : 0)
                | (useBloomTexture ? PostProcessShaderSource.CACHED : 0)
                | (ModConfig.enablePostProcessPrunedShaderResources ? PostProcessShaderSource.PRUNED_RESOURCES : 0)
                | (ModConfig.enablePostProcessPrunedShaderResources && bloomPass && !celestialOnly && mistDensity == 0.0F
                        ? PostProcessShaderSource.NO_MIST : 0)
                | (bloomPass && celestialSingleSampleExtractionActive
                        ? PostProcessShaderSource.SINGLE_CELESTIAL_SAMPLE : 0)
                | (bloomPass ? PostProcessShaderSource.EXTRACT : 0)
                | (entityMaskRendering ? PostProcessShaderSource.ENTITY_MASK : 0)
                | (useFiveTapFilter(celestialOnly) ? PostProcessShaderSource.FIVE_TAP : 0)
                | (pixelCenterBloomPass ? PostProcessShaderSource.PIXEL_CENTER : 0)
                | (additiveCompositionActive ? PostProcessShaderSource.ADDITIVE : 0)
                | (emptyCelestialCompositionActive ? PostProcessShaderSource.EMPTY_CELESTIAL : 0)
                | (persistentWorldRenderActive && celestialNeutralDiscardActive && !bloomPass
                        ? PostProcessShaderSource.DISCARD_NEUTRAL : 0)
                | (masksEnabled && deferredCelestialBloomPassActive ? PostProcessShaderSource.ATMOSPHERE : 0)
                | (!masksEnabled ? PostProcessShaderSource.MASKS_DISABLED : 0)
                | (compactPassActive && applyColorGrade && applyBloom ? PostProcessShaderSource.COMPACT_GRADE : 0)
                | (fastGamma ? PostProcessShaderSource.FAST_GAMMA : 0)
                | (optimizedTransfers ? PostProcessShaderSource.OPTIMIZED_TRANSFERS : 0)
                | (optimizedTransfers && fastGamma && settings.fastGammaPolynomialEligible
                        ? PostProcessShaderSource.CUBIC_GAMMA : 0)
                | (worldBloomFilterPassActive ? PostProcessShaderSource.FILTER_ONLY : 0)
                | (!bloomPass && !worldBloomFilterPassActive && worldBloomPrefilteredReady && applyBloom
                        ? PostProcessShaderSource.PREFILTERED : 0)
                | (celestialFogMaskActive ? PostProcessShaderSource.FOG_MASK : 0)
                | (cloudStarsVisible ? PostProcessShaderSource.CLOUD_STARS : 0)
                | (entityMaskActive && entityDepthValid[0] ? PostProcessShaderSource.ENTITY_0 : 0)
                | (entityMaskActive && entityDepthValid[1] ? PostProcessShaderSource.ENTITY_1 : 0)
                | (entityMaskActive && entityDepthCompact ? PostProcessShaderSource.COMPACT_DEPTH : 0)
                | (useFullscreenTriangle() ? PostProcessShaderSource.TRIANGLE : 0);
        if (handTargetActive && persistentWorldRenderActive && compactPassActive && applyColorGrade
                && applyBloom && worldBloomPrefilteredReady) key |= PostProcessShaderSource.HAND_MASK;
        float combinedVisibility = 0.0F;
        // A closed star gate at zero threshold has no emission. Keep the daytime
        // program free of sky texture taps, depth transitions and sky uniforms.
        if (compactPassActive && combinedSkyAllowed && activeRenderDepthTexture > 0
                && worldBloomPrefilteredReady && applyColorGrade && applyBloom) {
            combinedVisibility = combinedStarVisibility(mc, partialTicks);
        }
        if (combinedVisibility > 0.0F) key = withCombinedSky(key, mc, partialTicks);
        if (diffuseFogPass) key = PostProcessShaderSource.FOG_REPAIR
                | (useFullscreenTriangle() ? PostProcessShaderSource.TRIANGLE : 0);
        else if (diffuseSkyValid && bloomPass && (celestialOnly ? celestialFogMaskActive : masksEnabled))
            key |= PostProcessShaderSource.DIFFUSE_SKY;
        PostProcessProgram uniforms = getPassProgram(key);
        int textureUnits = uniforms.textureUnits;
        if (uniforms.uniformProjectionValid >= 0
                && !(handTargetActive && worldProjectionCaptured && combinedVisibility > 0.0F)) {
            readProjectionParameters();
        }
        passState.begin();
        boolean drawEntered = false;
        boolean depthTextureBound = uniforms.uniformDepth >= 0;
        try {
            passState.capture(textureUnits);
            // Extraction/filtering share one attribute scope; standalone draws own their own.
            passState.beginDraw();
            drawEntered = true;
            if (additiveCompositionActive) {
                // The depthless colour FBO permits the sky receiver to sample world depth without
                // feedback. Only bloom is sampled; the active colour attachment is never a source.
                GL11.glEnable(GL11.GL_BLEND);
                org.lwjgl.opengl.GL20.glBlendEquationSeparate(org.lwjgl.opengl.GL14.GL_FUNC_ADD,
                        org.lwjgl.opengl.GL14.GL_FUNC_ADD);
                org.lwjgl.opengl.GL14.glBlendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
            }
            if (diffuseFogPass) {
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
                GL11.glColorMask(true, true, true, true);
            }
            if (entityMaskRendering) {
                // Entity renderers may leave clipping or channel masks set; every mask pixel must be replaced.
                // ENABLE_BIT and COLOR_BUFFER_BIT above restore both states after the draw.
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
                GL11.glColorMask(true, true, true, true);
            }
            passState.viewport(width, height);

            if (uniforms.uniformScene >= 0) {
                GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
                GlTextureStateCompat.bind(activeRenderSceneTexture > 0 ? activeRenderSceneTexture : sceneTexture);
            }
            if (uniforms.uniformBloomTexture >= 0) {
                GlTextureStateCompat.activate(BLOOM_TEXTURE_UNIT);
                GlTextureStateCompat.bind(worldBloomPrefilteredReady && !worldBloomFilterPassActive
                        ? (celestialOnly ? celestialBloomFilterTarget.texture : worldBloomFilterTarget.texture)
                        : (celestialOnly && fusionResourcesUsed && PostProcessPassFusion.ready
                            ? PostProcessPassFusion.emission.texture : bloomTexture));
            }
            if (depthTextureBound) {
                GlTextureStateCompat.activate(DEPTH_TEXTURE_UNIT);
                GlTextureStateCompat.bind(activeRenderDepthTexture > 0 ? activeRenderDepthTexture : depthTexture);
            }
            if (deferredCelestialBloomPassActive || diffuseFogPass) {
                if (uniforms.uniformCelestialSky >= 0) {
                    GlTextureStateCompat.activate(CELESTIAL_SKY_TEXTURE_UNIT);
                    GlTextureStateCompat.bind(diffuseFogPass ? diffuseSky.texture : celestialSkyTexture);
                }
                if (cloudStarsVisible && (textureUnits & 48) != 0) {
                    GlTextureStateCompat.activate(CLOUD_SCENE_TEXTURE_UNIT);
                    GlTextureStateCompat.bind(cloudBeforeDepthTexture);
                    GlTextureStateCompat.activate(CLOUD_DEPTH_TEXTURE_UNIT);
                    GlTextureStateCompat.bind(cloudAfterDepthTexture);
                }
            }
            if (uniforms.uniformHandDepth >= 0) {
                GlTextureStateCompat.activate(CELESTIAL_SKY_TEXTURE_UNIT);
                GlTextureStateCompat.bind(handDepthTexture);
            }
            if (uniforms.uniformDiffuseSky >= 0) {
                GlTextureStateCompat.activate(GL13.GL_TEXTURE0 + 6);
                GlTextureStateCompat.bind(diffuseSky.texture);
            }
            if (entityMaskActive || entityMaskRendering) {
                for (int i = 0; i < entityDepthTextures.length; i++) {
                    if ((textureUnits & (1 << (4 + i))) == 0) continue;
                    GlTextureStateCompat.activate(GL13.GL_TEXTURE0 + 4 + i);
                    // Do not bind the mask output as a sampler while writing it.
                    GlTextureStateCompat.bind(entityMaskRendering
                            ? (i == 0 ? entityDepthTextures[0] : 0)
                            : (entityDepthCompact && i == 2 ? 0 : entityDepthTextures[i]));
                }
            }
            bindPassProgram(uniforms);
            int radiusWidth = worldBloomFilterPassActive ? sourceWidth : width;
            int radiusHeight = worldBloomFilterPassActive ? sourceHeight : height;
            uploadPassTexelSize(uniforms, radiusWidth, radiusHeight);
            uploadSceneTexelSize(uniforms, sourceWidth, sourceHeight);
            uniforms.uploadSettings(settings);
            // Pruned filters only use the bloom sampler, texel size and configured radius.
            // Grade-only and prefiltered compact presentation without sky have
            // no remaining projection, fog, mist or entity inputs after specialization.
            boolean staticComposite = (key & (PostProcessShaderSource.COMPACT_GRADE | PostProcessShaderSource.PREFILTERED))
                    == (PostProcessShaderSource.COMPACT_GRADE | PostProcessShaderSource.PREFILTERED)
                    && combinedVisibility == 0.0F;
            // Once mist and entity switches are specialized out, world extraction
            // needs only its samplers, sizes and immutable settings, even with depth.
            boolean staticExtraction = bloomPass && !celestialOnly && !fusionPassActive
                    && !entityMaskRendering && !diffuseFogPass && !deferredCelestialBloomPassActive
                    && (key & PostProcessShaderSource.DIFFUSE_SKY) == 0
                    && (key & (PostProcessShaderSource.NO_MIST | PostProcessShaderSource.MASKS_DISABLED)) != 0;
            if ((key & PostProcessShaderSource.PRUNED_RESOURCES) != 0
                    && (worldBloomFilterPassActive || staticComposite || staticExtraction || (applyColorGrade && !applyBloom
                        && !entityMaskRendering && !diffuseFogPass && !fusionPassActive))) {
                drawFullscreenPass(uniforms, bloomPass, celestialOnly, applyBloom);
                return;
            }
            float starBrightness = 0.0F;
            if (uniforms.uniformSkyStarBrightness >= 0) {
                starBrightness = deferredCelestialBloomPassActive && !Float.isNaN(deferredStarBrightness)
                        ? deferredStarBrightness : resolveSkyStarBrightness(mc, partialTicks);
            }
            uploadSkyBackground(uniforms, mc, partialTicks);
            uniforms.cachedSkyStarBrightness = uploadUniformIfChanged(uniforms.uniformSkyStarBrightness, clamp01(starBrightness), uniforms.cachedSkyStarBrightness);
            if (uniforms.uniformSkyStarOnlyGate >= 0) {
                float value = combinedVisibility > 0.0F ? combinedVisibility
                        : mc != null && mc.theWorld != null ? computeStarOnlyGate(mc, partialTicks) : 0.0F;
                uniforms.cachedSkyStarOnlyGate = uploadUniformIfChanged(uniforms.uniformSkyStarOnlyGate,
                        value, uniforms.cachedSkyStarOnlyGate);
            }
            // Combined sky has no separate atmosphere, mist or entity-mask pass.
            // With fog disabled, the star gate is its last dynamic input.
            boolean combinedSkyDraw = combinedVisibility > 0.0F
                    && (key & PostProcessShaderSource.PRUNED_RESOURCES) != 0;
            if (combinedSkyDraw && (key & PostProcessShaderSource.FOG_MASK) == 0) {
                drawFullscreenPass(uniforms, bloomPass, celestialOnly, applyBloom);
                return;
            }
            if (uniforms.uniformCelestialAtmosphereOnly >= 0 || uniforms.uniformCloudStarsVisible >= 0
                    || uniforms.uniformCelestialFogMask >= 0) {
                boolean visible = deferredCelestialBloomPassActive && cloudStarDepthValid
                        && ModConfig.starsKeepBrightnessThroughClouds;
                int flags = (deferredCelestialBloomPassActive ? 1 : 0) | (visible ? 2 : 0)
                        | (celestialFogMaskActive ? 4 : 0);
                if (flags != uniforms.cachedAtmosphereFlags) {
                    setUniform1f(uniforms.uniformCelestialAtmosphereOnly, deferredCelestialBloomPassActive ? 1.0F : 0.0F);
                    setUniform1f(uniforms.uniformCloudStarsVisible, visible ? 1.0F : 0.0F);
                    setUniform1f(uniforms.uniformCelestialFogMask, celestialFogMaskActive ? 1.0F : 0.0F);
                    uniforms.cachedAtmosphereFlags = flags;
                }
            }
            uploadProjectionAndFog(uniforms);
            if (combinedSkyDraw) {
                if ((key & PostProcessShaderSource.COMBINED_SKY_MIST) != 0 && uniforms.uniformMistFog >= 0 && mc != null) {
                    net.minecraft.util.Vec3 floor = MistRenderer.celestialMistAlbedoFloor(mc.theWorld, partialTicks);
                    setUniform4f(uniforms.uniformMistFog, (float) floor.xCoord, (float) floor.yCoord, (float) floor.zCoord, 1.0F);
                }
                drawFullscreenPass(uniforms, bloomPass, celestialOnly, applyBloom);
                return;
            }
            if (uniforms.uniformMistFog >= 0) {
                if (mistDensity != 0.0F) {
                    net.minecraft.util.Vec3 mistColor = MistRenderer.currentFogColor();
                    setUniform4f(uniforms.uniformMistFog, (float) mistColor.xCoord,
                            (float) mistColor.yCoord, (float) mistColor.zCoord, mistDensity);
                } else {
                    setUniform4f(uniforms.uniformMistFog, 0.0F, 0.0F, 0.0F, 0.0F);
                }
            }
            uniforms.cachedMistFogSquared = uploadUniformIfChanged(uniforms.uniformMistFogSquared,
                    mistDensity > 0.0F && MistRenderer.currentFogIsExponentialSquared() ? 1.0F : 0.0F, uniforms.cachedMistFogSquared);
            uniforms.cachedMistBloomHaloFix = uploadUniformIfChanged(uniforms.uniformMistBloomHaloFix,
                    ModConfig.postProcessMistBloomHaloFix ? 1.0F : 0.0F, uniforms.cachedMistBloomHaloFix);
            if (uniforms.uniformEntityMaskValid >= 0 || uniforms.uniformEntityDepthCompact >= 0
                    || uniforms.uniformEntityMaskRendering >= 0) {
                int flags = (entityMaskActive && entityDepthValid[0] ? 1 : 0)
                        | (entityMaskActive && entityDepthValid[1] ? 2 : 0)
                        | (entityDepthCompact ? 4 : 0) | (entityMaskRendering ? 8 : 0);
                if (flags != uniforms.cachedEntityFlags) {
                    setUniform2f(uniforms.uniformEntityMaskValid, (flags & 1) != 0 ? 1.0F : 0.0F,
                            (flags & 2) != 0 ? 1.0F : 0.0F);
                    setUniform1f(uniforms.uniformEntityDepthCompact, entityDepthCompact ? 1.0F : 0.0F);
                    setUniform1f(uniforms.uniformEntityMaskRendering, entityMaskRendering ? 1.0F : 0.0F);
                    uniforms.cachedEntityFlags = flags;
                }
            }
            uniforms.cachedApplyColorGrade = uploadUniformIfChanged(uniforms.uniformApplyColorGrade, applyColorGrade ? 1.0F : 0.0F, uniforms.cachedApplyColorGrade);
            uniforms.cachedApplyBloom = uploadUniformIfChanged(uniforms.uniformApplyBloom, applyBloom ? 1.0F : 0.0F, uniforms.cachedApplyBloom);
            uniforms.cachedCelestialOnly = uploadUniformIfChanged(uniforms.uniformCelestialOnly, celestialOnly ? 1.0F : 0.0F, uniforms.cachedCelestialOnly);
            uniforms.cachedUseBloomTexture = uploadUniformIfChanged(uniforms.uniformUseBloomTexture, useBloomTexture ? 1.0F : 0.0F, uniforms.cachedUseBloomTexture);
            uniforms.cachedBloomPass = uploadUniformIfChanged(uniforms.uniformBloomPass, bloomPass ? 1.0F : 0.0F, uniforms.cachedBloomPass);
            uniforms.cachedFiveTapBloom = uploadUniformIfChanged(uniforms.uniformFiveTapBloom,
                    useFiveTapFilter(celestialOnly) ? 1.0F : 0.0F, uniforms.cachedFiveTapBloom);
            // Pixel centers align only at equal source/output sizes and the zero-origin viewport set above.
            uniforms.cachedPixelCenterBloomPass = uploadUniformIfChanged(uniforms.uniformPixelCenterBloomPass,
                    pixelCenterBloomPass ? 1.0F : 0.0F, uniforms.cachedPixelCenterBloomPass);

            drawFullscreenPass(uniforms, bloomPass, celestialOnly, applyBloom);
        } finally {
            try { if (drawEntered) passState.endDraw(); } finally { passState.end(); }
        }
    }

    private void drawFullscreenPass(PostProcessProgram uniforms, boolean bloomPass, boolean celestialOnly, boolean applyBloom) {
        int timing = -1;
        if (ModConfig.logPostProcessGpuTimings) {
            gpuProfilerUsed = true;
            int stage = diffuseFogPass ? 11 : entityMaskRendering ? 6 : bloomPass ? (celestialOnly ? 3 : 0)
                    : worldBloomFilterPassActive ? (celestialOnly ? 9 : 1) : celestialOnly ? 4 : applyBloom ? 2 : 5;
            timing = PostProcessGpuProfiler.begin(stage);
        }
        try {
            if (uniforms.triangle) {
                AngelicaFullscreenTriangle.draw();
            } else if (!ModConfig.enableAngelicaFullscreenQuadVbo || !ANGELICA_LOADED || !renderFullscreenQuadVbo()) {
                renderFullscreenQuadImmediate();
            }
        } finally {
            if (gpuProfilerUsed && ModConfig.logPostProcessGpuTimings) PostProcessGpuProfiler.end(timing);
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
        // Always read the current matrix. Reuse only validated results with the
        // same projection inputs, including asymmetric frusta and perspective terms.
        if (projectionValid && depthScale == projectionDepthScale && depthOffset == projectionDepthOffset
                && scaleX == projectionScaleX && scaleY == projectionScaleY
                && offsetX == projectionOffsetX && offsetY == projectionOffsetY
                && Math.abs(projectionMatrix.get(11) + 1.0F) <= 0.01F
                && Math.abs(projectionMatrix.get(15)) <= 0.01F) return;
        // Every program must observe a changed matrix, including a transition to
        // invalid projection. Fog distances can change independently each frame.
        ++projectionRevision;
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
            projectionDepthScale = depthScale;
            projectionDepthOffset = depthOffset;
            projectionNear = near;
            projectionFar = far;
            projectionScaleX = scaleX;
            projectionScaleY = scaleY;
            projectionOffsetX = offsetX;
            projectionOffsetY = offsetY;
            projInvX = 1.0F / Math.max(scaleX, 0.001F);
            projInvY = 1.0F / Math.max(scaleY, 0.001F);
            proj2NearFar = 2.0F * near * far;
            projFarMinusNear = far - near;
            float sumNF = far + near;
            projSceneEdge0 = proj2NearFar / Math.max(sumNF - (0.9994F * 2.0F - 1.0F) * projFarMinusNear, 0.000001F);
            projSceneEdge1 = proj2NearFar / Math.max(sumNF - (0.99995F * 2.0F - 1.0F) * projFarMinusNear, 0.000001F);
            float maxAbsX = (1.0F + Math.abs(offsetX)) * projInvX;
            float maxAbsY = (1.0F + Math.abs(offsetY)) * projInvY;
            projMaxCornerRayScale = (float) Math.sqrt(1.0D + (double) maxAbsX * maxAbsX + (double) maxAbsY * maxAbsY);
        }
    }

    private static int getTextureBinding(int textureUnit) {
        return GlTextureStateCompat.bindingForUnit(textureUnit);
    }

    private static void restoreTextureBinding(int textureUnit, int texture) {
        GlTextureStateCompat.activate(textureUnit);
        GlTextureStateCompat.bind(texture);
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
        int previousClientTexture = GlTextureStateCompat.clientActiveTexture();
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
        if (location < 0) return cachedValue;
        if (Float.floatToIntBits(value) != Float.floatToIntBits(cachedValue)) {
            GL20.glUniform1f(location, value);
            return value;
        }
        return cachedValue;
    }

    private static void setUniform1i(int location, int value) {
        if (location >= 0) GL20.glUniform1i(location, value);
    }

    private static void setUniform1f(int location, float value) {
        if (location >= 0) GL20.glUniform1f(location, value);
    }

    private static void setUniform2f(int location, float x, float y) {
        if (location >= 0) GL20.glUniform2f(location, x, y);
    }

    private static void setUniform4f(int location, float x, float y, float z, float w) {
        if (location >= 0) GL20.glUniform4f(location, x, y, z, w);
    }

    private boolean useFullscreenTriangle() {
        return ANGELICA_LOADED && ModConfig.enableAngelicaFullscreenQuadVbo
                && GLContext.getCapabilities().OpenGL33;
    }

    // Render-thread only. The low flags separate the usual extract, filter and grade
    // draws. Check all 32 bits on collisions, including the sign-bit sky/threshold flag.
    // Only the pure key mapping is stable across reloads, never linked GL programs.
    private final long[] passKeyCache = new long[32];
    private final PostProcessProgram[] hotPrograms = new PostProcessProgram[passKeyCache.length];

    private int canonicalPassKey(int key) {
        int slot = key & (passKeyCache.length - 1);
        long entry = passKeyCache[slot];
        if ((int) (entry >>> 32) == key) return (int) entry; // canonicalKey(0) == 0
        int result = PostProcessShaderSource.canonicalKey(key);
        hotPrograms[slot] = null;
        passKeyCache[slot] = ((long) key << 32) | (result & 0xffffffffL);
        return result;
    }

    private PostProcessProgram getPassProgram(int key) {
        if ((key & PostProcessShaderSource.EXTRACT) != 0) {
            PostProcessDimensionSettings settings = currentSettings();
            if (((key & PostProcessShaderSource.CELESTIAL) != 0
                    ? settings.uploadCelestialBloomThreshold : settings.uploadBloomThreshold) == 0.0F) {
                key |= PostProcessShaderSource.ZERO_BLOOM_THRESHOLD;
            }
        }
        int slot = key & (passKeyCache.length - 1);
        key = canonicalPassKey(key);
        // One linked program per pass key; immutable settings identity invalidates only
        // the affected compact program, including dimension/config and photo-mode changes.
        PostProcessDimensionSettings constants = ModConfig.enablePostProcessConstantGrading
                && (key & PostProcessShaderSource.COMPACT_GRADE) != 0 ? currentSettings() : null;
        PostProcessProgram cached = hotPrograms[slot];
        if (cached == null) hotPrograms[slot] = cached = passPrograms.get(key);
        if (cached != null && cached.constantSettings == constants) return cached;
        boolean triangle = (key & PostProcessShaderSource.TRIANGLE) != 0;
        int vertex = triangle ? triangleVertexShader : quadVertexShader;
        if (vertex <= 0) {
            vertex = compileShader(GL20.GL_VERTEX_SHADER, PostProcessShaderSource.vertex(triangle));
            if (vertex <= 0) {
                shaderFailed = true;
                throw new IllegalStateException("Post-process vertex shader failed for pass " + key);
            }
            if (triangle) triangleVertexShader = vertex;
            else quadVertexShader = vertex;
        }
        String fragmentSource = PostProcessShaderSource.fragment(key);
        if (constants != null) fragmentSource = PostProcessGradeConstants.specialize(fragmentSource, constants);
        int fragment = compileShader(GL20.GL_FRAGMENT_SHADER, fragmentSource);
        if (fragment <= 0) {
            shaderFailed = true;
            throw new IllegalStateException("Post-process pass " + key + " did not compile; see shader log");
        }
        int program = GL20.glCreateProgram();
        try {
            GL20.glAttachShader(program, vertex);
            GL20.glAttachShader(program, fragment);
            GL20.glLinkProgram(program);
            if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == 0) {
                String log = GL20.glGetProgramInfoLog(program, 4096);
                GL20.glDeleteProgram(program);
                shaderFailed = true;
                throw new IllegalStateException("Post-process pass " + key + " did not link: " + log);
            }
            PostProcessProgram compiled = new PostProcessProgram(program, triangle, constants);
            passPrograms.put(key, compiled);
            if (cached != null) {
                // Multiple raw keys can alias this canonical program after pruning.
                java.util.Arrays.fill(hotPrograms, null);
                GL20.glDeleteProgram(cached.id);
            }
            hotPrograms[slot] = compiled;
            return compiled;
        } finally {
            GL20.glDeleteShader(fragment);
        }
    }

    private void releasePassPrograms() {
        java.util.Arrays.fill(hotPrograms, null);
        for (PostProcessProgram program : passPrograms.values()) GL20.glDeleteProgram(program.id);
        passPrograms.clear();
        if (triangleVertexShader > 0) GL20.glDeleteShader(triangleVertexShader);
        if (quadVertexShader > 0) GL20.glDeleteShader(quadVertexShader);
        triangleVertexShader = quadVertexShader = 0;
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
        float mistFactor = MistRenderer.skyStarVisibilityFactor(partialTicks);
        if (mistFactor <= 0.0F) {
            return 0.0F;
        }
        float start = clampTime(ModConfig.postProcessCelestialBloomStartTime);
        float end = clampTime(ModConfig.postProcessCelestialBloomEndTime);
        float windowLength = wrapTime(end - start);
        if (windowLength <= 0.0F) {
            return mistFactor;
        }

        float elapsed = wrapTime(time - start);
        if (elapsed > windowLength) {
            return 0.0F;
        }

        float fadeInTicks = Math.min(ModConfig.postProcessCelestialBloomFadeInTicks, windowLength * 0.5F);
        float fadeOutTicks = Math.min(ModConfig.postProcessCelestialBloomFadeOutTicks, windowLength * 0.5F);
        float nightIn = fadeInTicks > 0.0F ? smoothstep(elapsed / fadeInTicks) : 1.0F;
        float nightOut = fadeOutTicks > 0.0F ? smoothstep((windowLength - elapsed) / fadeOutTicks) : 1.0F;
        return clamp01(nightIn * nightOut * mistFactor);
    }

    private static boolean isCelestialAtmosphereMaskActive(Minecraft mc, float partialTicks) {
        if (!ModConfig.enablePostProcessMasks || !ModConfig.enablePostProcessCelestialAtmosphereMask) {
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
