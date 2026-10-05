package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.sugar.Local;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dropped item render distance and limit, replacing Angelica's dynamic item render distance: ItemRenderMixinPlugin
 * empties Angelica's limiter, and Angelica's Dynamic Item Render Distance video option switches this one on and off.
 * Improves on Angelica's limiter:
 * <ul>
 * <li>droppedItemMaxRenderDistance sets the item render distance, including beyond vanilla's range if something
 * lowered it; items past vanilla's range are still frustum checked, so nothing behind the camera is drawn;</li>
 * <li>the nearest-items limit counts last frame's visible items in 256 distance bands spread over the whole
 * render distance, where Angelica's bands stop at 32 blocks and lump everything farther together;</li>
 * <li>the same per-item cost as Angelica's: one squared distance, one multiply, one array increment.</li>
 * </ul>
 */
// Priority above Angelica's default so ItemRenderMixinPlugin runs after Angelica's limiter is merged in.
@Mixin(value = RenderGlobal.class, priority = 2000)
public abstract class MixinRenderGlobal_ItemRenderDist {
    @Unique
    private static final int RF_BANDS = 256;
    /** Band spread used when there is no distance cap. */
    @Unique
    private static final double RF_UNCAPPED_DISTANCE = 64.0D;

    /** Reads Angelica's Dynamic Item Render Distance video option, the in-game switch for this limiter; null without Angelica. */
    @Unique private static final java.lang.invoke.MethodHandle rf$angelicaToggle = rf$findAngelicaToggle();
    @Unique private static boolean rf$enabled = true;
    @Unique private static final int[] rf$itemCounts = new int[RF_BANDS];
    @Unique private static int rf$lastVisibleBand = RF_BANDS - 1;
    @Unique private static boolean rf$limitActive;
    @Unique private static double rf$maxDistanceSq = Double.POSITIVE_INFINITY;
    /** Converts squared distance to a band; bands have equal area, so counts per band stay even. */
    @Unique private static double rf$bandScale;

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void rf$prepareItemLimit(EntityLivingBase view, ICamera camera, float partialTicks, CallbackInfo ci) {
        rf$enabled = rf$readAngelicaToggle();
        if (!rf$enabled) {
            return;
        }
        int maxDistance = ModConfig.droppedItemMaxRenderDistance;
        rf$maxDistanceSq = maxDistance > 0 ? (double) maxDistance * maxDistance : Double.POSITIVE_INFINITY;
        double spread = maxDistance > 0 ? maxDistance : RF_UNCAPPED_DISTANCE;
        rf$bandScale = RF_BANDS / (spread * spread);

        int limit = ModConfig.droppedItemLimit >= 2048 ? Integer.MAX_VALUE : Math.max(0, ModConfig.droppedItemLimit);
        rf$limitActive = limit != Integer.MAX_VALUE;
        if (!rf$limitActive) {
            return;
        }
        int lastBand = RF_BANDS - 1;
        int seen = 0;
        for (int i = 0; i < RF_BANDS; i++) {
            seen += rf$itemCounts[i];
            rf$itemCounts[i] = 0;
            if (lastBand == RF_BANDS - 1 && seen > limit) {
                lastBand = Math.max(0, i - 1);
            }
        }
        rf$lastVisibleBand = lastBand;
    }

    @ModifyVariable(method = "renderEntities", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private boolean rf$gateItems(boolean flag,
                                 @Local(argsOnly = true) ICamera camera,
                                 @Local(ordinal = 0) Entity entity,
                                 @Local(ordinal = 0) double d0,
                                 @Local(ordinal = 1) double d1,
                                 @Local(ordinal = 2) double d2) {
        if (!rf$enabled || !(entity instanceof EntityItem)) {
            return flag;
        }
        double distSq = entity.getDistanceSq(d0, d1, d2);
        if (distSq > rf$maxDistanceSq) {
            return false;
        }
        // Extends the item render distance: vanilla rejected this item for range or frustum, so render it
        // only if it is within our distance and actually on screen.
        if (!flag && (rf$maxDistanceSq == Double.POSITIVE_INFINITY
                || !camera.isBoundingBoxInFrustum(entity.boundingBox))) {
            return false;
        }
        if (!rf$limitActive) {
            return true;
        }
        int band = Math.min((int) (distSq * rf$bandScale), RF_BANDS - 1);
        rf$itemCounts[band]++;
        return band <= rf$lastVisibleBand;
    }

    @Unique
    private static boolean rf$readAngelicaToggle() {
        if (rf$angelicaToggle == null) {
            return true;
        }
        try {
            return (boolean) rf$angelicaToggle.invokeExact();
        } catch (Throwable e) {
            throw new IllegalStateException("Could not read Angelica dynamicItemRenderDistance", e);
        }
    }

    /**
     * Angelica is an optional dependency without a compile-time API here, so its config field is looked up once by
     * name and read through a method handle (as fast as a direct field read).
     */
    @Unique
    private static java.lang.invoke.MethodHandle rf$findAngelicaToggle() {
        try {
            Class<?> config = Class.forName("com.gtnewhorizons.angelica.config.AngelicaConfig");
            return java.lang.invoke.MethodHandles.publicLookup()
                    .findStaticGetter(config, "dynamicItemRenderDistance", boolean.class);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
