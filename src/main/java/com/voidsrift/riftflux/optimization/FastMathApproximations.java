package com.voidsrift.riftflux.optimization;

/**
 * FastCraft's bounded atan approximations, with exact handling for values where
 * the polynomial would not preserve Java Math's special-value semantics.
 */
public final class FastMathApproximations {
    private static final double HALF_PI = Math.PI * 0.5D;
    private static final double ATAN_CUBIC = -0.327622764D;
    private static final double ATAN_QUINTIC = 0.15931422D;
    private static final double ATAN_SEPTIC = -0.0464964749D;

    private FastMathApproximations() {
    }

    public static double atan(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value == 0.0D) {
            return Math.atan(value);
        }

        double absolute = Math.abs(value);
        double ratio = absolute <= 1.0D ? absolute : 1.0D / absolute;
        double ratioSquared = ratio * ratio;
        double result = polynomial(ratio, ratioSquared);
        if (absolute > 1.0D) {
            result = HALF_PI - result;
        }
        return value < 0.0D ? -result : result;
    }

    public static double atan2(double y, double x) {
        if (Double.isNaN(x) || Double.isNaN(y)) {
            return Math.atan2(y, x);
        }
        // Results on the axes are exact in fdlibm (StrictMath), so return them directly. These are common, not
        // edge cases: EntityAILookIdle looks at eye height, so EntityLookHelper's pitch is atan2(0, distance) for
        // every idle mob every tick. Only +-0/+-0 keeps the JDK path for its signed-zero quadrant rules.
        if (y == 0.0D) {
            if (x > 0.0D) return y; // +-0, sign of y
            if (x < 0.0D) return Math.copySign(Math.PI, y);
            return Math.atan2(y, x);
        }
        if (x == 0.0D) {
            return Math.copySign(HALF_PI, y);
        }
        if (Double.isInfinite(x) || Double.isInfinite(y)) {
            return Math.atan2(y, x);
        }

        double absoluteX = Math.abs(x);
        double absoluteY = Math.abs(y);
        double ratio = absoluteY <= absoluteX
                ? absoluteY / absoluteX
                : absoluteX / absoluteY;
        double ratioSquared = ratio * ratio;
        double result = polynomial(ratio, ratioSquared);
        if (absoluteY > absoluteX) {
            result = HALF_PI - result;
        }
        if (x < 0.0D) {
            result = Math.PI - result;
        }
        if (y < 0.0D) {
            result = -result;
        }
        return result;
    }

    private static double polynomial(double ratio, double ratioSquared) {
        return ((ratioSquared * ATAN_SEPTIC + ATAN_QUINTIC) * ratioSquared + ATAN_CUBIC)
                * ratioSquared * ratio + ratio;
    }
}
