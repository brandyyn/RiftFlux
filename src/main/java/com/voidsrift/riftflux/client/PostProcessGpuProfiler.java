package com.voidsrift.riftflux.client;

import cpw.mods.fml.common.FMLLog;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GLContext;

/** Opt-in asynchronous draw/copy timing. No result is read until both timestamps are available. */
final class PostProcessGpuProfiler {
    private static final int SLOTS = 64;
    // Odd interval samples both entity passes instead of repeatedly timing the same pass.
    private static final int SAMPLE_INTERVAL = 17;
    private static final String[] NAMES = {"world extraction", "world filter", "world composite", "sky extraction", "sky composite", "grade/present", "entity mask", "color snapshot", "depth snapshot", "sky filter", "world frame", "atmosphere fog"};
    private static final int[] START = new int[SLOTS], END = new int[SLOTS], STAGE = new int[SLOTS];
    private static final boolean[] PENDING = new boolean[SLOTS];
    private static final long[] TOTAL = new long[NAMES.length];
    private static final int[] COUNT = new int[NAMES.length];
    private static final int[] SAMPLE_PHASE = new int[NAMES.length];
    private static int next, dropped;
    private static int entityPasses, emptyEntityPasses;
    private static boolean warned;
    private static int timerSupport;
    private static long reportAt;
    private PostProcessGpuProfiler() {}
    static void noteEntityPass(boolean captured) {
        entityPasses++;
        if (!captured) emptyEntityPasses++;
    }
    static int begin(int stage) {
        if (timerSupport == 0) {
            boolean supported = GLContext.getCapabilities().OpenGL33 || GLContext.getCapabilities().GL_ARB_timer_query;
            if (supported && com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica")) {
                supported = AngelicaTimers.supported();
            }
            timerSupport = supported ? 1 : -1;
        }
        if (timerSupport < 0) {
            if (!warned) {
                FMLLog.warning("[RiftFlux] Active renderer does not support GPU timestamp queries; post-process GPU timings are unavailable. Rendering is unchanged.");
                warned = true;
            }
            return -1;
        }
        int phase = SAMPLE_PHASE[stage] + 1;
        SAMPLE_PHASE[stage] = phase == SAMPLE_INTERVAL ? 0 : phase;
        if (phase != SAMPLE_INTERVAL) return -1;
        int slot = next;
        next = (next + 1) % SLOTS;
        if (PENDING[slot]) {
            if (GL15.glGetQueryObjecti(END[slot], GL15.GL_QUERY_RESULT_AVAILABLE) == 0
                    || GL15.glGetQueryObjecti(START[slot], GL15.GL_QUERY_RESULT_AVAILABLE) == 0) {
                dropped++;
                return -1;
            }
            long elapsed = GL33.glGetQueryObjectui64(END[slot], GL15.GL_QUERY_RESULT)
                    - GL33.glGetQueryObjectui64(START[slot], GL15.GL_QUERY_RESULT);
            TOTAL[STAGE[slot]] += elapsed;
            COUNT[STAGE[slot]]++;
            PENDING[slot] = false;
        }
        if (START[slot] == 0) { START[slot] = GL15.glGenQueries(); END[slot] = GL15.glGenQueries(); }
        STAGE[slot] = stage;
        GL33.glQueryCounter(START[slot], GL33.GL_TIMESTAMP);
        return slot;
    }
    static void end(int slot) {
        if (slot < 0) return;
        GL33.glQueryCounter(END[slot], GL33.GL_TIMESTAMP);
        PENDING[slot] = true;
        long now = System.nanoTime();
        if (reportAt == 0) { reportAt = now + 2000000000L; return; }
        if (now < reportAt) return;
        for (int stage = 0; stage < NAMES.length; stage++) {
            if (COUNT[stage] != 0) FMLLog.info("[RiftFlux] GPU draw timing: %s %.4f ms/draw (%d samples)",
                    NAMES[stage], TOTAL[stage] / (COUNT[stage] * 1000000.0), COUNT[stage]);
            TOTAL[stage] = 0; COUNT[stage] = 0;
        }
        if (dropped != 0) FMLLog.info("[RiftFlux] GPU timing skipped %d draws whose query slots were still pending.", dropped);
        if (entityPasses != 0) FMLLog.info("[RiftFlux] Entity bloom capture avoided %d of %d entity passes with no capture.", emptyEntityPasses, entityPasses);
        entityPasses = emptyEntityPasses = 0;
        dropped = 0; reportAt = now + 2000000000L;
    }
    static void release() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (START[slot] != 0) GL15.glDeleteQueries(START[slot]);
            if (END[slot] != 0) GL15.glDeleteQueries(END[slot]);
            START[slot] = END[slot] = 0; PENDING[slot] = false;
        }
        for (int stage = 0; stage < NAMES.length; stage++) {
            COUNT[stage] = SAMPLE_PHASE[stage] = 0;
            TOTAL[stage] = 0;
        }
        next = dropped = timerSupport = 0; reportAt = 0; warned = false;
        entityPasses = emptyEntityPasses = 0;
    }

    /** Optional boundary: SDL can advertise emulated GL capabilities without timestamp support. */
    private static final class AngelicaTimers {
        static boolean supported() {
            return com.gtnewhorizons.angelica.glsm.backend.BackendManager.RENDER_BACKEND.supportsGpuProfiling();
        }
    }
}
