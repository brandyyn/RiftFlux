package com.voidsrift.riftflux.mixin.late.xaero.worldmap;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.client.ScaledResolutionCache;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.FutureTask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces Xaero WorldMap's per-frame queue.toArray() + queue.clear() + queue.add(head) + re-add
 * copy with O(1) ArrayDeque.addFirst(head), caches ScaledResolution, and throttles background
 * gameplay RenderTickEvent processing (when no GUI screen is open) to 100 Hz (10 ms) after
 * world-join warmup so high-FPS gameplay does not allocate ListenableFutureTask and lock
 * Minecraft.scheduledTasks 1000+ times per second.
 */
@Pseudo
@Mixin(targets = "xaero.map.events.FMLEvents", remap = false)
public abstract class MixinXaeroWorldMapFMLEvents_FastQueuePrepend {
    @Unique
    private static final FutureTask<?>[] RIFTFLUX_EMPTY_TASKS = new FutureTask<?>[0];

    @Unique
    private static final long RIFTFLUX_MIN_GAMEPLAY_END_INTERVAL_NS = 10_000_000L;

    @Unique
    private long riftflux$lastGameplayEndNs;

    @Unique
    private int riftflux$lastWorldId;

    @Unique
    private int riftflux$warmupEndFrames;

    @WrapMethod(method = "renderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V")
    private void riftflux$throttleBackgroundRenderTick(
            TickEvent.RenderTickEvent event, Operation<Void> original) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.currentScreen == null) {
            if (event.phase == TickEvent.Phase.START) {
                // Phase.START only handles screens that skip world rendering; no-op when currentScreen == null.
                return;
            }
            if (event.phase == TickEvent.Phase.END && mc.thePlayer != null && mc.theWorld != null) {
                int worldId = System.identityHashCode(mc.theWorld);
                if (worldId != this.riftflux$lastWorldId) {
                    this.riftflux$lastWorldId = worldId;
                    this.riftflux$warmupEndFrames = 0;
                    this.riftflux$lastGameplayEndNs = 0L;
                }
                if (this.riftflux$warmupEndFrames < 8) {
                    // Let initial frames run unthrottled so Xaero's testingFreeFrame calibration completes cleanly.
                    this.riftflux$warmupEndFrames++;
                } else {
                    long now = System.nanoTime();
                    if (now - this.riftflux$lastGameplayEndNs < RIFTFLUX_MIN_GAMEPLAY_END_INTERVAL_NS) {
                        return;
                    }
                    this.riftflux$lastGameplayEndNs = now;
                }
            }
        }
        original.call(event);
    }

    @Redirect(
            method = "renderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At(
                    value = "NEW",
                    target = "(Lnet/minecraft/client/Minecraft;II)Lnet/minecraft/client/gui/ScaledResolution;"
            ),
            require = 0
    )
    private ScaledResolution riftflux$cacheScaledResolution(Minecraft mc, int width, int height) {
        return ScaledResolutionCache.get(mc, width, height);
    }

    @Redirect(
            method = "renderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Queue;toArray([Ljava/lang/Object;)[Ljava/lang/Object;"
            ),
            require = 1
    )
    private Object[] riftflux$skipArrayDequeCopy(Queue<?> queue, Object[] target) {
        if (queue instanceof ArrayDeque) {
            return RIFTFLUX_EMPTY_TASKS;
        }
        return queue.toArray(target);
    }

    @Redirect(
            method = "renderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Queue;clear()V"
            ),
            require = 1
    )
    private void riftflux$skipArrayDequeClear(Queue<?> queue) {
        if (queue instanceof ArrayDeque) {
            return;
        }
        queue.clear();
    }

    @SuppressWarnings("unchecked")
    @Redirect(
            method = "renderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Queue;add(Ljava/lang/Object;)Z",
                    ordinal = 0
            ),
            require = 1
    )
    private boolean riftflux$prependViaAddFirst(Queue queue, Object task) {
        if (queue instanceof ArrayDeque) {
            ((ArrayDeque<Object>) queue).addFirst(task);
            return true;
        }
        return queue.add(task);
    }
}
