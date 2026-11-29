package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

/** Explicitly armed, one-shot whole-frame comparison. No handler is registered in normal use. */
public final class PostProcessBenchmark {
    private static final int[] STAGES = {-1, 1, 2, 3, 0, -1};
    private static final String[] NAMES = {"off-start", "copy", "grade", "bloom", "normal", "off-end"};
    private static final int[] PRESENT_STAGES = {-1, 1, 2, 3, 0, 0, 0, -1};
    private static final String[] PRESENT_NAMES = {"off-start", "copy", "grade", "bloom", "normal-direct", "normal-legacy", "normal-direct-repeat", "off-end"};
    private int[] stages = STAGES;
    private String[] names = NAMES;
    private static final long WARMUP = 5_000_000_000L, MEASURE = 30_000_000_000L;
    private static final long SETTLE = 10_000_000_000L;
    private final FrameStats stats = new FrameStats();
    private World world;
    private Entity camera;
    private int width, height, phase;
    private double x, y, z;
    private float yaw, pitch;
    private long phaseStart, previous, stableSince;
    private boolean started, finished, enabled, logging, hotSwap, hotReload;
    private boolean launchRequested;
    private boolean directPresentation;
    private int originalStage;

    static void register() {
        PostProcessBenchmark benchmark = new PostProcessBenchmark();
        FMLCommonHandler.instance().bus().register(benchmark);
        MinecraftForge.EVENT_BUS.register(benchmark);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (finished || event.phase != TickEvent.Phase.START) return;
        try {
            advance();
        } catch (RuntimeException failure) {
            finish("aborted by exception");
            throw failure;
        } catch (Error failure) {
            finish("aborted by error");
            throw failure;
        }
    }

    private void advance() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!started) {
            String folder = ModConfig.postProcessBenchmarkWorld;
            if (!launchRequested && mc.theWorld == null && mc.currentScreen instanceof GuiMainMenu
                    && !folder.isEmpty()) {
                launchRequested = true;
                // This explicit diagnostic option may open an existing direct child of saves only.
                if (folder.indexOf('/') >= 0 || folder.indexOf('\\') >= 0 || folder.equals(".")
                        || folder.equals("..") || mc.getSaveLoader().getWorldInfo(folder) == null) {
                    finish("configured benchmark save does not exist or is not a direct save-folder name");
                    return;
                }
                mc.launchIntegratedServer(folder, folder, null);
                return;
            }
            if (mc.theWorld == null || mc.renderViewEntity == null || mc.currentScreen != null
                    || !mc.inGameHasFocus) {
                stableSince = 0;
                world = null;
                camera = null;
                return;
            }
            if (!ModConfig.enablePostProcessing || !ModConfig.enablePostProcessCompactPipeline
                    || !ModConfig.isPostProcessingActiveForDimension(mc.theWorld.provider.dimensionId)
                    || mc.gameSettings.anaglyph) {
                finish("requires active compact post-processing and non-stereo rendering");
                return;
            }
            long now = System.nanoTime();
            if (stableSince == 0 || viewChanged(mc)) {
                world = mc.theWorld;
                camera = mc.renderViewEntity;
                width = mc.displayWidth;
                height = mc.displayHeight;
                x = camera.posX; y = camera.posY; z = camera.posZ;
                yaw = camera.rotationYaw; pitch = camera.rotationPitch;
                stableSince = now;
                return;
            }
            if (now - stableSince < SETTLE) return;
            enabled = ModConfig.enablePostProcessing;
            logging = ModConfig.logPostProcessGpuTimings;
            hotSwap = ModConfig.postProcessConfigHotSwap;
            hotReload = ModConfig.enableConfigHotReload;
            originalStage = ModConfig.postProcessCompactDiagnosticStage;
            directPresentation = ModConfig.enablePostProcessDirectPresentation;
            stages = directPresentation ? PRESENT_STAGES : STAGES;
            names = directPresentation ? PRESENT_NAMES : NAMES;
            started = true;
            ModConfig.logPostProcessGpuTimings = false;
            // A reload during a diagnostic phase would overwrite the owned temporary settings.
            ModConfig.postProcessConfigHotSwap = false;
            ModConfig.enableConfigHotReload = false;
            startPhase(System.nanoTime());
            return;
        }
        if (mc.theWorld != world) {
            finish("aborted: world changed");
            return;
        }
        if (mc.currentScreen != null || !mc.inGameHasFocus || viewChanged(mc)) {
            // Discard the whole attempt, not only this phase: earlier phases no longer share this view.
            restoreSettings();
            started = false;
            stableSince = 0;
            phase = 0;
            stats.clear();
            world = null;
            camera = null;
            FMLLog.info("[RiftFlux benchmark] Attempt discarded: focus, GUI, camera or window changed. Waiting for ten stable seconds before restarting the entire comparison.");
            return;
        }
        long now = System.nanoTime();
        // START-to-START includes the preceding complete client frame, HUD and presentation.
        if (previous >= phaseStart + WARMUP) stats.add(now - previous);
        previous = now;
        if (now - phaseStart < WARMUP + MEASURE) return;
        FMLLog.info("[RiftFlux benchmark] %s: frames=%d FPS=%.2f mean=%.4f ms p50~%.4f ms p95~%.4f ms p99~%.4f ms max=%.4f ms worldTime=%d rain=%.3f directPresentation=%s",
                names[phase], stats.count, stats.fps(), stats.meanMs(), stats.percentileMs(50),
                stats.percentileMs(95), stats.percentileMs(99), stats.maximum / 1_000_000.0,
                world.getWorldTime(), world.getRainStrength(1.0F), PostProcessPresentation.usedLastFrame());
        if (++phase == stages.length) finish("complete; compare off-start/off-end for drift before attributing differences");
        else startPhase(now);
    }

    private boolean viewChanged(Minecraft mc) {
        return mc.theWorld != world || mc.renderViewEntity != camera
                || mc.displayWidth != width || mc.displayHeight != height
                || Math.abs(camera.posX - x) > 0.01 || Math.abs(camera.posY - y) > 0.01
                || Math.abs(camera.posZ - z) > 0.01 || camera.rotationYaw != yaw || camera.rotationPitch != pitch;
    }

    private void startPhase(long now) {
        int stage = stages[phase];
        ModConfig.enablePostProcessDirectPresentation = directPresentation && phase != 5;
        ModConfig.enablePostProcessing = stage >= 0;
        ModConfig.postProcessCompactDiagnosticStage = Math.max(0, stage);
        stats.clear();
        phaseStart = previous = now;
        FMLLog.info("[RiftFlux benchmark] Starting %s: 5 seconds warmup, 30 seconds measurement. Keep the view unchanged.", names[phase]);
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world == world) finish("aborted: world unloaded");
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        finish("aborted: disconnected");
    }

    private void finish(String reason) {
        if (finished) return;
        finished = true;
        if (started) restoreSettings();
        FMLCommonHandler.instance().bus().unregister(this);
        MinecraftForge.EVENT_BUS.unregister(this);
        world = null;
        camera = null;
        FMLLog.info("[RiftFlux benchmark] %s. Original settings restored; config file unchanged.", reason);
    }

    private void restoreSettings() {
        ModConfig.enablePostProcessing = enabled;
        ModConfig.logPostProcessGpuTimings = logging;
        ModConfig.postProcessCompactDiagnosticStage = originalStage;
        ModConfig.postProcessConfigHotSwap = hotSwap;
        ModConfig.enableConfigHotReload = hotReload;
        ModConfig.enablePostProcessDirectPresentation = directPresentation;
    }

    /** Bounded primitive histogram: 5 microsecond bins, final bin includes frames >=100 ms. */
    static final class FrameStats {
        private final long[] bins = new long[20001];
        long count, total, maximum;
        void add(long nanos) {
            ++count;
            total += nanos;
            maximum = Math.max(maximum, nanos);
            ++bins[(int) Math.min(bins.length - 1, nanos / 5000L)];
        }
        void clear() {
            java.util.Arrays.fill(bins, 0L);
            count = total = maximum = 0;
        }
        double fps() { return total == 0 ? 0 : count * 1_000_000_000.0 / total; }
        double meanMs() { return count == 0 ? 0 : total / (count * 1_000_000.0); }
        double percentileMs(int percentile) {
            if (count == 0) return 0;
            long rank = (count * percentile + 99) / 100, seen = 0;
            for (int i = 0; i < bins.length; ++i) {
                seen += bins[i];
                if (seen >= rank) return i == bins.length - 1 ? maximum / 1_000_000.0 : i * 0.005;
            }
            throw new IllegalStateException("Frame histogram count mismatch");
        }
    }
}
