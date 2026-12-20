package com.voidsrift.riftflux.client;

import java.util.ArrayList;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

public final class EntityNameTagBloomExclusion {
    // Reusable entry pool eliminates per-entity DeferredNameTag allocations every frame.
    private static final ArrayList<DeferredNameTag> POOL = new ArrayList<DeferredNameTag>(32);
    private static int deferredCount;
    private static boolean renderingDeferred;

    private EntityNameTagBloomExclusion() {
    }

    public static void beginDeferredRenderFrame() {
        clearActiveReferences();
        renderingDeferred = false;
    }

    public static boolean shouldDefer() {
        return !renderingDeferred && PostProcessRenderer.shouldDeferBloomExcludedWorldOverlays();
    }

    public static void defer(
            RendererLivingEntity renderer,
            EntityLivingBase entity,
            double x,
            double y,
            double z
    ) {
        if (renderer == null || entity == null) {
            return;
        }
        DeferredNameTag slot;
        if (deferredCount < POOL.size()) {
            slot = POOL.get(deferredCount);
        } else {
            slot = new DeferredNameTag();
            POOL.add(slot);
        }
        slot.renderer = renderer;
        slot.entity = entity;
        slot.x = x;
        slot.y = y;
        slot.z = z;
        deferredCount++;
    }

    public static void renderDeferred() {
        int count = deferredCount;
        if (count == 0) {
            return;
        }

        renderingDeferred = true;
        try {
            for (int i = 0; i < count; i++) {
                DeferredNameTag deferred = POOL.get(i);
                RendererLivingEntity renderer = deferred.renderer;
                EntityLivingBase entity = deferred.entity;
                deferred.renderer = null;
                deferred.entity = null;
                if (renderer instanceof EntityNameTagRenderBridge && entity != null && !entity.isDead) {
                    ((EntityNameTagRenderBridge) renderer).riftflux$renderDeferredNameTag(
                            entity,
                            deferred.x,
                            deferred.y,
                            deferred.z
                    );
                }
            }
        } finally {
            renderingDeferred = false;
            clearActiveReferences();
        }
    }

    private static void clearActiveReferences() {
        for (int i = 0; i < deferredCount; i++) {
            DeferredNameTag slot = POOL.get(i);
            slot.renderer = null;
            slot.entity = null;
        }
        deferredCount = 0;
    }

    private static final class DeferredNameTag {
        private RendererLivingEntity renderer;
        private EntityLivingBase entity;
        private double x;
        private double y;
        private double z;
    }
}
