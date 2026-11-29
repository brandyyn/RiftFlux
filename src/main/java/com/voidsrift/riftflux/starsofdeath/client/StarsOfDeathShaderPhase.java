package com.voidsrift.riftflux.starsofdeath.client;

import com.voidsrift.riftflux.util.ModPresence;

/**
 * Angelica/Iris boundary for the star draws. Iris picks the shader-pack program from its render phase: a sky phase
 * with texturing on selects {@code gbuffers_skytextured}. At the end of {@code renderSky} the phase is usually still a
 * sky phase, but a provider sky renderer can return while it is {@code NONE}, which would route the stars through the
 * pack's default world program. The draws therefore run in {@code CUSTOM_SKY}, the phase packs expect for custom sky
 * textures, and the previous phase is restored afterwards. Without Angelica, or without an active shader pack, this
 * does nothing.
 */
final class StarsOfDeathShaderPhase {
    private static final boolean ANGELICA = ModPresence.isLoaded("angelica");

    private StarsOfDeathShaderPhase() {
    }

    static void begin() {
        if (ANGELICA) {
            Iris.begin();
        }
    }

    static void end() {
        if (ANGELICA) {
            Iris.end();
        }
    }

    /** Loaded only when Angelica is present. */
    private static final class Iris {
        private static net.coderbot.iris.pipeline.WorldRenderingPipeline pipeline;
        private static net.coderbot.iris.pipeline.WorldRenderingPhase previousPhase;

        private Iris() {
        }

        static void begin() {
            if (!net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse()) {
                return;
            }
            net.coderbot.iris.pipeline.WorldRenderingPipeline active =
                    net.coderbot.iris.Iris.getPipelineManager().getPipelineNullable();
            if (active == null) {
                return;
            }
            previousPhase = active.getPhase();
            pipeline = active;
            active.setPhase(net.coderbot.iris.pipeline.WorldRenderingPhase.CUSTOM_SKY);
        }

        static void end() {
            net.coderbot.iris.pipeline.WorldRenderingPipeline active = pipeline;
            if (active == null) {
                return;
            }
            active.setPhase(previousPhase);
            pipeline = null;
            previousPhase = null;
        }
    }
}
