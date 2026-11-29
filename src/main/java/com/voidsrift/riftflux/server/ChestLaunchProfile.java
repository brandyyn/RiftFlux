package com.voidsrift.riftflux.server;

/**
 * Per-physics launch vectors that make every launched entity land the same
 * distance away, without touching any entity's drag.
 *
 * <p>Items fall at half the gravity of living entities and keep 0.98 of their
 * horizontal speed per airborne tick instead of 0.91, so one shared impulse
 * throws items much further than players and mobs. Living entities also apply
 * ground friction on their first tick because their drag is chosen from the
 * previous tick's {@code onGround}. This class replays vanilla's per-tick
 * motion rules once per configuration change and solves the impulse each
 * physics class needs to match the living-on-ground reference.</p>
 *
 * <p>Items keep far more horizontal speed late in flight, so matching a single
 * landing height leaves them overshooting lower ground and falling short of
 * higher ground. The item impulse therefore uses both of its components to
 * minimise the worst landing-distance difference across several ground
 * heights around the chest.</p>
 *
 * <p>Pure arithmetic with no Minecraft imports, so {@code ModConfig} can
 * rebuild it during coremod-time configuration loading.</p>
 */
public final class ChestLaunchProfile {

    /** {@code S12PacketEntityVelocity} clamps each component to this, so players cannot receive more. */
    private static final double PACKET_LIMIT = 3.9D;
    /** Feet start on a 0.875-high chest lid; the floor beside the chest is 0.875 below that. */
    private static final double FLOOR = -0.875D;
    /** Landing heights matched for items: ground from three blocks below the chest's base to one above it. */
    private static final double[] MATCH_FLOORS = {FLOOR - 3D, FLOOR - 2D, FLOOR - 1D, FLOOR, FLOOR + 1D};
    private static final int MAX_TICKS = 600;
    private static final int SOLVE_STEPS = 50;
    private static final int UPWARD_SCAN_STEPS = 200;

    private static final int LIVING = 0;
    private static final int ITEM = 1;

    private static volatile ChestLaunchProfile current = new ChestLaunchProfile(0D, 0D, 0D, 0D, 0D, 0D);

    /** Living entity standing on the chest; the reference trajectory. */
    public final double livingGroundHorizontal;
    public final double livingGroundUpward;
    /** Living entity already airborne (for example mid-jump). */
    public final double livingAirHorizontal;
    public final double livingAirUpward;
    public final double itemHorizontal;
    public final double itemUpward;

    private ChestLaunchProfile(double livingGroundHorizontal, double livingGroundUpward,
                               double livingAirHorizontal, double livingAirUpward,
                               double itemHorizontal, double itemUpward) {
        this.livingGroundHorizontal = livingGroundHorizontal;
        this.livingGroundUpward = livingGroundUpward;
        this.livingAirHorizontal = livingAirHorizontal;
        this.livingAirUpward = livingAirUpward;
        this.itemHorizontal = itemHorizontal;
        this.itemUpward = itemUpward;
    }

    public static ChestLaunchProfile current() {
        return current;
    }

    /** Rebuilds the vectors; called whenever the chest-launch configuration is read. */
    public static void configure(double horizontal, double upward) {
        current = build(horizontal, upward);
    }

    private static ChestLaunchProfile build(double horizontal, double upward) {
        final double sign = horizontal < 0D ? -1D : 1D;
        final double h = Math.min(Math.abs(horizontal), PACKET_LIMIT);
        final double u = Math.min(upward, PACKET_LIMIT);
        if (h == 0D || u <= 0D) {
            // Nothing leaves the lid, so there is no flight to match.
            return new ChestLaunchProfile(sign * h, u, sign * h, u, sign * h, u);
        }

        final double[] peak = new double[1];
        final double distance = simulate(LIVING, true, h, u, FLOOR, peak);

        // Vertical motion of an airborne living entity is identical to the
        // reference; only its first-tick horizontal drag differs.
        final double livingAirH = solveHorizontal(LIVING, false, u, distance);

        // Reference distances at each matched ground height the player's arc can reach.
        final double referencePeak = peak[0];
        final double[] floors = new double[MATCH_FLOORS.length];
        final double[] targets = new double[MATCH_FLOORS.length];
        int count = 0;
        for (double floor : MATCH_FLOORS) {
            if (floor < referencePeak - 0.25D) {
                floors[count] = floor;
                targets[count] = simulate(LIVING, true, h, u, floor, peak);
                count++;
            }
        }

        // For each upward speed, the horizontal speed matching the chest's own ground level;
        // keep the pair with the smallest worst-case landing difference across all heights.
        double bestU = u;
        double bestH = solveHorizontal(ITEM, true, u, distance);
        double bestError = Double.MAX_VALUE;
        final double maxU = u * 2D + 1D;
        for (int i = 1; i <= UPWARD_SCAN_STEPS; i++) {
            final double candidateU = maxU * i / UPWARD_SCAN_STEPS;
            final double candidateH = solveHorizontal(ITEM, true, candidateU, distance);
            double error = 0D;
            for (int f = 0; f < count && error < bestError; f++) {
                final double reached = simulate(ITEM, true, candidateH, candidateU, floors[f], peak);
                // An arc that cannot clear this ground height is not a usable match.
                error = peak[0] < floors[f] ? Double.MAX_VALUE : Math.max(error, Math.abs(reached - targets[f]));
            }
            if (error < bestError) {
                bestError = error;
                bestU = candidateU;
                bestH = candidateH;
            }
        }

        return new ChestLaunchProfile(sign * h, u, sign * livingAirH, u, sign * bestH, bestU);
    }

    /** Horizontal speed whose total travel (flight plus ground slide) to the chest's ground level matches {@code distance}. */
    private static double solveHorizontal(int kind, boolean grounded, double upward, double distance) {
        final double[] peak = new double[1];
        double lo = 0D;
        double hi = PACKET_LIMIT * 4D;
        for (int i = 0; i < SOLVE_STEPS; i++) {
            double mid = (lo + hi) * 0.5D;
            if (simulate(kind, grounded, mid, upward, FLOOR, peak) < distance) lo = mid;
            else hi = mid;
        }
        return (lo + hi) * 0.5D;
    }

    /**
     * Replays vanilla's 1.7.10 motion order over flat grass-slipperiness
     * ground at {@code floor}: {@code EntityLivingBase.moveEntityWithHeading}
     * (drag from the previous tick's ground state, move, gravity 0.08) and
     * {@code EntityItem.onUpdate} (gravity 0.04, move, drag from the new
     * ground state). Returns horizontal travel and stores the arc's highest
     * point in {@code peak[0]}.
     */
    private static double simulate(int kind, boolean grounded, double h, double u, double floor, double[] peak) {
        double x = 0D;
        double y = 0D;
        double top = 0D;
        double vx = h;
        double vy = u;
        boolean onGround = grounded;
        boolean landed = false;

        for (int t = 0; t < MAX_TICKS; t++) {
            if (kind == LIVING) {
                // EntityLivingBase.onLivingUpdate zeroes tiny motion before moving.
                if (Math.abs(vx) < 0.005D) vx = 0D;
                double drag = onGround ? 0.6D * 0.91D : 0.91D;
                x += vx;
                double ny = y + vy;
                if (ny <= floor && vy < 0D) {
                    landed = true;
                    y = floor;
                    vy = 0D;
                    onGround = true;
                } else {
                    y = ny;
                    onGround = false;
                }
                vy = (vy - 0.08D) * 0.98D;
                vx *= drag;
            } else {
                vy -= 0.04D;
                x += vx;
                double ny = y + vy;
                if (ny <= floor && vy < 0D) {
                    landed = true;
                    y = floor;
                    vy = 0D;
                    onGround = true;
                } else {
                    y = ny;
                    onGround = false;
                }
                vx *= onGround ? 0.6D * 0.98D : 0.98D;
                vy *= 0.98D;
            }
            if (y > top) top = y;
            if (landed && onGround && Math.abs(vx) < 1.0E-4D) break;
        }
        peak[0] = top;
        return x;
    }
}
