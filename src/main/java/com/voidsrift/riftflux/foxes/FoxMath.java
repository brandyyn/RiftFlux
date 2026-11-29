package com.voidsrift.riftflux.foxes;

/** Interpolation helpers from later Minecraft versions used by the fox model and AI. */
public final class FoxMath {
    /** EntityAIBase mutex bits, named as in later versions. */
    public static final int MUTEX_MOVE = 1;
    public static final int MUTEX_LOOK = 2;
    public static final int MUTEX_JUMP = 4;

    private FoxMath() {
    }

    public static float lerp(float delta, float start, float end) {
        return start + delta * (end - start);
    }

    public static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }

    public static float lerpAngle(float start, float end, float delta) {
        float f = end - start;
        while (f < -180.0F) {
            f += 360.0F;
        }
        while (f >= 180.0F) {
            f -= 360.0F;
        }
        return start + delta * f;
    }
}
