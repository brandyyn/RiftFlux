package com.voidsrift.riftflux.client;

import com.gtnewhorizons.angelica.config.AngelicaConfig;
import com.gtnewhorizons.angelica.mixins.interfaces.IBatchEligibility;
import com.gtnewhorizons.angelica.rendering.tesr.BatchEligibility;
import com.gtnewhorizons.angelica.rendering.tesr.TesrBatchRenderer;
import com.gtnewhorizons.angelica.rendering.tesr.TesrProviderDispatch;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;

/**
 * Bridges Angelica's entity and TESR batch eligibility / provider dispatch through DragonAPI's
 * EntityRenderEvent.fire and TileEntityRenderEvent.fire hooks.
 *
 * DragonAPI's ENTITYRENDER and TILEENTITYRENDER ASM patchers replace Render.doRender and
 * TileEntitySpecialRenderer.renderTileEntityAt inside RenderManager and TileEntityRendererDispatcher
 * before Sponge Mixin runs, causing Angelica's redirects on those vanilla calls to miss completely.
 */
public final class AngelicaDragonApiBatchBridge {
    private static final MethodHandle DRAW_CALLS_GETTER;
    private static final MethodHandle SHADOW_REPLAY_ENABLED;
    private static final MethodHandle SHADOW_BEGIN_RENDERER;
    private static final MethodHandle SHADOW_END_RENDERER;
    private static final MethodHandle TESR_BEGIN_SCOPE;
    private static final MethodHandle TESR_END_SCOPE;
    private static final MethodHandle ENABLE_ENTITY_BATCHING;
    private static final MethodHandle ENABLE_TESR_PROVIDER;

    static {
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        DRAW_CALLS_GETTER = findDrawCallsGetter(lookup);
        SHADOW_REPLAY_ENABLED = findOptionalStatic(lookup,
                "com.gtnewhorizons.angelica.config.AngelicaConfig",
                "entityShadowReplayEnabled", MethodType.methodType(boolean.class));
        SHADOW_BEGIN_RENDERER = findOptionalStatic(lookup,
                "com.gtnewhorizons.angelica.rendering.tesr.EntityShadowReplay",
                "beginRenderer", MethodType.methodType(boolean.class, Render.class, Entity.class, float.class, byte.class));
        SHADOW_END_RENDERER = findOptionalStatic(lookup,
                "com.gtnewhorizons.angelica.rendering.tesr.EntityShadowReplay",
                "endRenderer", MethodType.methodType(void.class, boolean.class, byte.class));
        TESR_BEGIN_SCOPE = findOptionalVirtual(lookup, TesrBatchRenderer.class,
                "beginScope", MethodType.methodType(void.class));
        TESR_END_SCOPE = findOptionalVirtual(lookup, TesrBatchRenderer.class,
                "endScope", MethodType.methodType(void.class));
        ENABLE_ENTITY_BATCHING = findOptionalStaticField(lookup, AngelicaConfig.class, "enableEntityBatching", boolean.class);
        ENABLE_TESR_PROVIDER = findOptionalStaticField(lookup, AngelicaConfig.class, "enableTESRProviderDispatch", boolean.class);
    }

    private AngelicaDragonApiBatchBridge() {}

    private static MethodHandle findDrawCallsGetter(MethodHandles.Lookup lookup) {
        for (String cls : new String[] {
                "com.gtnewhorizons.angelica.glsm.GLSMDraws",
                "com.gtnewhorizons.angelica.glsm.GLStateManager"
        }) {
            try {
                return lookup.findStaticGetter(Class.forName(cls), "drawCalls", long.class);
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static MethodHandle findOptionalStatic(MethodHandles.Lookup lookup, String cls, String name, MethodType type) {
        try {
            return lookup.findStatic(Class.forName(cls), name, type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static MethodHandle findOptionalVirtual(MethodHandles.Lookup lookup, Class<?> cls, String name, MethodType type) {
        try {
            return lookup.findVirtual(cls, name, type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static MethodHandle findOptionalStaticField(MethodHandles.Lookup lookup, Class<?> cls, String name, Class<?> type) {
        try {
            return lookup.findStaticGetter(cls, name, type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static long drawCalls() {
        if (DRAW_CALLS_GETTER == null) return 0L;
        try {
            return (long) DRAW_CALLS_GETTER.invokeExact();
        } catch (Throwable t) {
            return 0L;
        }
    }

    private static boolean entityBatchingEnabled() {
        if (ENABLE_ENTITY_BATCHING == null) return true;
        try {
            return (boolean) ENABLE_ENTITY_BATCHING.invokeExact();
        } catch (Throwable t) {
            return true;
        }
    }

    private static boolean tesrProviderEnabled() {
        if (ENABLE_TESR_PROVIDER == null) return false;
        try {
            return (boolean) ENABLE_TESR_PROVIDER.invokeExact();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void renderEntity(Render render, Entity entity, double x, double y, double z,
            float yaw, float partialTicks) {
        if (!entityBatchingEnabled() || !(render instanceof IBatchEligibility)) {
            render.doRender(entity, x, y, z, yaw, partialTicks);
            return;
        }
        IBatchEligibility elig = (IBatchEligibility) render;
        byte state = elig.angelica$batchState();
        boolean shadowRecording = false;
        if (SHADOW_REPLAY_ENABLED != null && SHADOW_BEGIN_RENDERER != null) {
            try {
                if ((boolean) SHADOW_REPLAY_ENABLED.invokeExact()) {
                    shadowRecording = (boolean) SHADOW_BEGIN_RENDERER.invokeExact(render, entity, partialTicks, state);
                }
            } catch (Throwable ignored) {}
        }
        BatchEligibility.begin(state, drawCalls());
        boolean completed = false;
        try {
            render.doRender(entity, x, y, z, yaw, partialTicks);
            completed = true;
        } finally {
            byte next = BatchEligibility.end(state, drawCalls());
            if (shadowRecording && SHADOW_END_RENDERER != null) {
                try {
                    SHADOW_END_RENDERER.invokeExact(completed, next);
                } catch (Throwable ignored) {}
            }
            if (next != state) {
                elig.angelica$setBatchState(next);
                BatchEligibility.onStateChange(render, next);
            }
        }
    }

    public static void renderTileEntity(TileEntitySpecialRenderer tesr, TileEntity te,
            double x, double y, double z, float partialTicks) {
        TesrBatchRenderer renderer = TesrBatchRenderer.INSTANCE;
        boolean scoped = false;
        if (TESR_BEGIN_SCOPE != null) {
            try {
                TESR_BEGIN_SCOPE.invokeExact(renderer);
                scoped = true;
            } catch (Throwable ignored) {}
        }
        try {
            if (tesrProviderEnabled() && TesrProviderDispatch.tryRender(tesr, te, x, y, z)) {
                return;
            }
            if (!entityBatchingEnabled() || !(tesr instanceof IBatchEligibility)) {
                tesr.renderTileEntityAt(te, x, y, z, partialTicks);
                return;
            }
            IBatchEligibility elig = (IBatchEligibility) tesr;
            byte state = elig.angelica$batchState();
            BatchEligibility.begin(state, drawCalls());
            try {
                tesr.renderTileEntityAt(te, x, y, z, partialTicks);
            } finally {
                byte next = BatchEligibility.end(state, drawCalls());
                if (next != state) {
                    elig.angelica$setBatchState(next);
                    BatchEligibility.onStateChange(tesr, next);
                }
            }
        } finally {
            if (scoped && TESR_END_SCOPE != null) {
                try {
                    TESR_END_SCOPE.invokeExact(renderer);
                } catch (Throwable ignored) {}
            }
        }
    }
}
