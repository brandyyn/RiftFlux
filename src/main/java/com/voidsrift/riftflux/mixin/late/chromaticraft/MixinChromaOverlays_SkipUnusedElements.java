package com.voidsrift.riftflux.mixin.late.chromaticraft;

import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.voidsrift.riftflux.compat.chromaticraft.ChromaHudCacheRate;

import Reika.ChromatiCraft.Auxiliary.Render.ChromaOverlays;

/**
 * ChromaOverlays.renderHUD runs for every RenderGameOverlayEvent.Pre element (a dozen or more per frame), and for each
 * one pushes and pops the full attribute stack, the matrix stack and reads the held item, although it only draws for
 * HELMET, CROSSHAIRS and HEALTH. Other elements are rejected before that work. The handler's tick counter advances
 * once per Pre event and drives its animations, so it is still advanced for skipped elements.
 * <p>
 * With {@link ChromaHudCacheRate#ENABLED}, the helmet-layer overlays (all of ChromatiCraft's HUD panels) are drawn into
 * Angelica's HUD cache instead of every frame. Angelica skips the helmet layer while rendering the cache and replays
 * it every frame afterwards, so the overlays are driven from the cache pass's first event (ALL, which precedes the
 * helmet layer) and the per-frame helmet replay is skipped. They then update at the HUD cache rate.
 */
@Mixin(value = ChromaOverlays.class, remap = false)
public abstract class MixinChromaOverlays_SkipUnusedElements {
    @Shadow
    private int tick;

    @Shadow
    public abstract void renderHUD(RenderGameOverlayEvent.Pre event);

    @Inject(method = "renderHUD", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipUnusedElements(RenderGameOverlayEvent.Pre event, CallbackInfo ci) {
        RenderGameOverlayEvent.ElementType type = event.type;
        if (type == RenderGameOverlayEvent.ElementType.CROSSHAIRS || type == RenderGameOverlayEvent.ElementType.HEALTH) {
            return;
        }
        if (type == RenderGameOverlayEvent.ElementType.HELMET) {
            if (ChromaHudCacheRate.ENABLED && ChromaHudCacheRate.cacheActive() && !ChromaHudCacheRate.renderingCache()) {
                this.tick++;
                ci.cancel();
            }
            return;
        }
        ci.cancel();
        if (type == RenderGameOverlayEvent.ElementType.ALL && ChromaHudCacheRate.ENABLED
                && ChromaHudCacheRate.renderingCache()) {
            // The drawing call advances the tick itself; the frame's helmet replay adds the usual second step.
            this.renderHUD(new RenderGameOverlayEvent.Pre(event, RenderGameOverlayEvent.ElementType.HELMET));
            return;
        }
        this.tick++;
    }
}
