package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.mixinhooks.IMinecartDrag;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Rail movement from modern Minecraft's "Minecart Improvements" experiment (1.21.2+), ported to 1.7.10.
 *
 * <p>Vanilla 1.7.10 moves a cart once per tick and only re-reads the rail at the start of the tick, so it caps carts
 * at 0.4 blocks per tick and fast carts leave curves and slopes. The experiment instead spends the tick's movement
 * walking the track: it moves to the exit of the current rail, reads the next rail, and continues until the
 * distance is used up. Top speed is a setting in blocks per second (the game rule {@code minecartMaxSpeed}), and
 * carts keep their momentum, vertical included, when the track ends.</p>
 *
 * <p>Per tick, as in the experiment: slope gravity, an unpowered powered rail's brake, drag and the speed cap apply
 * once, then a powered rail's boost once, then the cart walks the track. Forge hooks still run for every rail the
 * cart passes, and drag still goes through the cart's own {@code applyDrag}, so furnace carts and modded carts
 * (Railcraft locomotives) keep their behaviour. Only runs on the server thread.</p>
 */
public final class MinecartMovement {
    /** Rail exits per rail metadata, copied from EntityMinecart.matrix. A dy of -1 marks a slope's low end. */
    private static final int[][][] EXITS = {
            {{0, 0, -1}, {0, 0, 1}}, {{-1, 0, 0}, {1, 0, 0}}, {{-1, -1, 0}, {1, 0, 0}}, {{-1, 0, 0}, {1, -1, 0}},
            {{0, 0, -1}, {0, -1, 1}}, {{0, -1, -1}, {0, 0, 1}}, {{0, 0, 1}, {1, 0, 0}}, {{0, 0, 1}, {-1, 0, 0}},
            {{0, 0, -1}, {-1, 0, 0}}, {{0, 0, -1}, {1, 0, 0}}
    };
    private static final double EPSILON = 1.0E-5D;
    private static final double SQRT_2 = Math.sqrt(2.0D);
    private static final double VANILLA_RAIL_SPEED = 0.4D;
    /** Speed lost per tick to rolling resistance, in blocks per tick (0.2 blocks per second, every second). */
    private static final double ROLLING_RESISTANCE = 0.0005D;
    /**
     * Rails visited per tick before giving up. The experiment stops when no distance is left or the cart stops
     * moving; this bound only protects against modded rails whose exits lead back into themselves.
     */
    private static final int MAX_RAILS_PER_TICK = 64;

    private MinecartMovement() {
    }

    /**
     * Upward speed that lifts a cart by {@code height} blocks, given cart gravity (0.04 per tick, applied before the
     * move) and air drag (applied after it). Found by simulating the rise, so it holds for any drag a mod sets.
     */
    public static double jumpVelocity(double height, double drag) {
        double low = 0.0D;
        double high = 4.0D;
        for (int i = 0; i < 40; i++) {
            double velocity = (low + high) * 0.5D;
            if (peakHeight(velocity, drag) < height) {
                low = velocity;
            } else {
                high = velocity;
            }
        }
        return high;
    }

    private static double peakHeight(double velocity, double drag) {
        double height = 0.0D;
        for (int tick = 0; tick < 400; tick++) {
            velocity -= 0.04D;
            if (velocity <= 0.0D) {
                break;
            }
            height += velocity;
            velocity *= drag;
        }
        return height;
    }

    /** Top speed in blocks per tick for a cart with the given speed multiplier. */
    public static double maxSpeed(EntityMinecart cart, float multiplier) {
        double speed = MinecartConfig.maxSpeed / 20.0D * multiplier;
        return cart.isInWater() ? speed * 0.5D : speed;
    }

    /** Replaces one tick of vanilla rail movement, starting on the rail at x, y, z. */
    public static void moveAlongTrack(EntityMinecart cart, float multiplier, int x, int y, int z, Block rail, int meta) {
        // RestingCarts: this replaces vanilla's rail movement, so it honours the same skip.
        if (cart instanceof com.voidsrift.riftflux.optimization.CartRestingAccess
                && ((com.voidsrift.riftflux.optimization.CartRestingAccess) cart).riftflux$skipMovement()) {
            return;
        }
        World world = cart.worldObj;
        double movementLeft = 0.0D;
        boolean first = true;
        boolean slopeApplied = false;
        boolean halted = false;
        boolean boosted = false;
        boolean braking = isBraking(cart);
        double normalCap = 0.0D;
        for (int visited = 0; visited < MAX_RAILS_PER_TICK && cart.isEntityAlive(); visited++) {
            if (!first) {
                x = MathHelper.floor_double(cart.posX);
                y = MathHelper.floor_double(cart.posY);
                z = MathHelper.floor_double(cart.posZ);
                if (BlockRailBase.func_150049_b_(world, x, y - 1, z)) {
                    --y;
                }
                rail = world.getBlock(x, y, z);
                if (!BlockRailBase.func_150051_a(rail) || !cart.canUseRail()) {
                    // Off the end of the track: the cart flies on with its momentum next tick.
                    return;
                }
                meta = ((BlockRailBase) rail).getBasicRailMetadata(world, cart, x, y, z);
            }
            if (meta < 0 || meta >= EXITS.length) {
                return;
            }
            cart.fallDistance = 0.0F;
            if (first) {
                snapToRail(cart, x, y, z, meta);
            }
            double speedBefore = horizontalSpeed(cart);
            cart.motionY = 0.0D;

            if (!slopeApplied && meta >= 2 && meta <= 5) {
                double gravity = Math.max(cart.getSlopeAdjustment(), speedBefore * 0.02D);
                if (cart.isInWater()) {
                    gravity *= 0.2D;
                }
                applySlope(cart, meta, gravity);
                slopeApplied = true;
            }
            boolean poweredRail = rail == Blocks.golden_rail;
            boolean powered = poweredRail && (world.getBlockMetadata(x, y, z) & 8) != 0;
            if (first) {
                normalCap = maxSpeed(cart, multiplier) * railSpeedFactor(world, cart, rail, x, y, z);
                driveFromRider(cart, normalCap);
            }
            if (!halted && poweredRail && !powered && cart.shouldDoRailFunctions()) {
                if (horizontalSpeed(cart) < 0.03D) {
                    cart.motionX = 0.0D;
                    cart.motionZ = 0.0D;
                } else {
                    cart.motionX *= 0.5D;
                    cart.motionZ *= 0.5D;
                }
                halted = true;
            }
            if (first) {
                // The cart's own drag: furnace carts push and modded locomotives apply thrust here.
                ((IMinecartDrag) cart).riftflux$applyDrag();
                cart.motionY = 0.0D;
                // A booster rail allows more speed than normal track; above the track's limit the cart eases back down
                // rather than being cut to it, so leaving a run of boosters is smooth.
                double cap = normalCap;
                if (powered) {
                    cap *= MinecartConfig.boosterSpeedMultiplier;
                }
                double speed = horizontalSpeed(cart);
                if (speed > cap) {
                    double eased = MinecartConfig.overspeedDecelerationPerTick > 0.0D
                            ? Math.max(cap, speed - MinecartConfig.overspeedDecelerationPerTick) : cap;
                    cart.motionX *= eased / speed;
                    cart.motionZ *= eased / speed;
                } else if (!powered && speed > 0.0D) {
                    // Rolling resistance on top of drag: drag only takes a share of the speed, so a coasting cart crept
                    // on at a crawl and then snapped to a halt. A small steady loss brings it to a gentle stop.
                    double rolled = Math.max(0.0D, speed - ROLLING_RESISTANCE);
                    cart.motionX *= rolled / speed;
                    cart.motionZ *= rolled / speed;
                }
            }
            if (!boosted && !braking && powered && cart.shouldDoRailFunctions()) {
                boosted = boost(cart, world, x, y, z, meta, multiplier);
            }
            if (first && braking) {
                brake(cart);
            }

            double speed = horizontalSpeed(cart);
            if (first) {
                movementLeft = speed;
            } else {
                movementLeft += speed - speedBefore;
            }
            if (cart.shouldDoRailFunctions()) {
                double passX = cart.posX;
                double passY = cart.posY;
                double passZ = cart.posZ;
                double passMotionX = cart.motionX;
                double passMotionZ = cart.motionZ;
                ((BlockRailBase) rail).onMinecartPass(world, cart, x, y, z);
                if (!cart.canUseRail() || cart.motionY > 0.0D) {
                    // The rail took the cart off the track (Railcraft's launcher track does both); leave its motion alone.
                    return;
                }
                if (cart.posX != passX || cart.posY != passY || cart.posZ != passZ
                        || cart.motionX * passMotionX + cart.motionZ * passMotionZ < 0.0D) {
                    // The rail moved the cart or turned it round (Ars Magica's gold inlay teleports it, its iron inlay
                    // reverses it and sets it past the inlay). Vanilla runs this hook last in the tick, so the rail has
                    // the last word: walking on from this rail would drag the cart back to where it was.
                    return;
                }
            }
            if (!first && rail == Blocks.activator_rail) {
                // The first rail's activator pass is run by the cart's own update.
                cart.onActivatorRailPass(x, y, z, (world.getBlockMetadata(x, y, z) & 8) != 0);
            }
            movementLeft = stepAlongRail(cart, x, y, z, meta, movementLeft);
            first = false;
            if (movementLeft <= EPSILON) {
                return;
            }
        }
    }

    /**
     * Puts the cart on the rail it is on: centred across a straight rail, and on the rail's surface, as vanilla does
     * each tick. Without this a cart placed or landing on a rail would hover where it arrived.
     */
    private static void snapToRail(EntityMinecart cart, int x, int y, int z, int meta) {
        double px = cart.posX;
        double pz = cart.posZ;
        if (meta == 0 || meta == 4 || meta == 5) {
            px = x + 0.5D;
        } else if (meta == 1 || meta == 2 || meta == 3) {
            pz = z + 0.5D;
        }
        double feetOffset = cart.yOffset - cart.ySize;
        cart.setPosition(px, surface(x, y, z, meta, px, pz) + feetOffset, pz);
    }

    /** Height a cart's underside rests at on the rail at x, y, z, at the cart's position along a slope. */
    public static double railSurface(EntityMinecart cart, int x, int y, int z, int meta) {
        return surface(x, y, z, meta, cart.posX, cart.posZ);
    }

    private static double surface(int x, int y, int z, int meta, double px, double pz) {
        double surface = y + 0.1D;
        if (meta == 2) {
            surface += clamp01(px - x);
        } else if (meta == 3) {
            surface += clamp01(x + 1 - px);
        } else if (meta == 4) {
            surface += clamp01(z + 1 - pz);
        } else if (meta == 5) {
            surface += clamp01(pz - z);
        }
        return surface;
    }

    private static double clamp01(double value) {
        return value < 0.0D ? 0.0D : value > 1.0D ? 1.0D : value;
    }

    /** How a rail changes the cart's top speed compared to a normal rail: slower modded rails lower it, faster ones (Railcraft high-speed track) raise it. */
    private static double railSpeedFactor(World world, EntityMinecart cart, Block rail, int x, int y, int z) {
        float railSpeed = ((BlockRailBase) rail).getRailMaxSpeed(world, cart, x, y, z);
        return Math.min(railSpeed, cart.getCurrentCartSpeedCapOnRail()) / VANILLA_RAIL_SPEED;
    }

    private static void applySlope(EntityMinecart cart, int meta, double gravity) {
        if (meta == 2) {
            cart.motionX -= gravity;
        } else if (meta == 3) {
            cart.motionX += gravity;
        } else if (meta == 4) {
            cart.motionZ += gravity;
        } else {
            cart.motionZ -= gravity;
        }
    }

    /** True while the cart's rider, a player, holds back and braking is on. Mobs never steer carts. */
    public static boolean isBraking(EntityMinecart cart) {
        return MinecartConfig.riderBrakePerTick > 0.0D && cart.riddenByEntity instanceof EntityPlayer
                && ((EntityPlayer) cart.riddenByEntity).moveForward < 0.0F;
    }

    /** Slows the cart by a fixed amount per tick, so braking is steady and ends in a gentle stop. */
    public static void brake(EntityMinecart cart) {
        double speed = horizontalSpeed(cart);
        if (speed <= MinecartConfig.riderBrakePerTick) {
            cart.motionX = 0.0D;
            cart.motionZ = 0.0D;
        } else {
            double scale = (speed - MinecartConfig.riderBrakePerTick) / speed;
            cart.motionX *= scale;
            cart.motionZ *= scale;
        }
    }

    /**
     * A player holding forward speeds the cart up smoothly, up to the track's normal top speed, starting the way they
     * face. With RiderAcceleration 0 it is vanilla 1.7.10's single nudge from standstill. Mobs never steer carts:
     * their walking would drive the cart they sit in.
     */
    private static void driveFromRider(EntityMinecart cart, double normalCap) {
        if (!(cart.riddenByEntity instanceof EntityPlayer) || ((EntityPlayer) cart.riddenByEntity).moveForward <= 0.0F) {
            return;
        }
        double speed = horizontalSpeed(cart);
        double accel = MinecartConfig.riderAccelerationPerTick;
        if (accel <= 0.0D) {
            if (speed < 0.1D) {
                float yaw = cart.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F;
                cart.motionX += -Math.sin(yaw) * 0.1D;
                cart.motionZ += Math.cos(yaw) * 0.1D;
            }
            return;
        }
        if (speed >= normalCap) {
            return;
        }
        if (speed < 1.0E-3D) {
            float yaw = cart.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F;
            cart.motionX = -Math.sin(yaw) * accel;
            cart.motionZ = Math.cos(yaw) * accel;
            return;
        }
        double faster = Math.min(normalCap, speed + accel);
        cart.motionX *= faster / speed;
        cart.motionZ *= faster / speed;
    }

    /**
     * A powered rail adds 0.06 to a moving cart (scaled by the cart's speed multiplier with ScalePoweredRailBoost); a
     * stopped cart is pushed away from a solid block beside the rail.
     */
    private static boolean boost(EntityMinecart cart, World world, int x, int y, int z, int meta, float multiplier) {
        double speed = horizontalSpeed(cart);
        if (speed > 0.01D) {
            double boosted = speed + 0.06D * (MinecartConfig.scalePoweredRailBoost ? multiplier : 1.0F);
            cart.motionX = cart.motionX / speed * boosted;
            cart.motionZ = cart.motionZ / speed * boosted;
            return true;
        }
        double kick = speed + 0.2D;
        if (meta == 1) {
            if (world.getBlock(x - 1, y, z).isNormalCube()) {
                cart.motionX = kick;
                return true;
            }
            if (world.getBlock(x + 1, y, z).isNormalCube()) {
                cart.motionX = -kick;
                return true;
            }
        } else if (meta == 0) {
            if (world.getBlock(x, y, z - 1).isNormalCube()) {
                cart.motionZ = kick;
                return true;
            }
            if (world.getBlock(x, y, z + 1).isNormalCube()) {
                cart.motionZ = -kick;
                return true;
            }
        }
        return false;
    }

    /**
     * Moves the cart towards the exit of this rail it is heading for, spending up to {@code movementLeft}. Returns
     * the distance left over once it reaches the exit, or 0 if it stopped within this rail.
     */
    private static double stepAlongRail(EntityMinecart cart, int x, int y, int z, int meta, double movementLeft) {
        if (movementLeft < EPSILON) {
            return 0.0D;
        }
        double speed = horizontalSpeed(cart);
        if (speed < EPSILON) {
            cart.motionX = 0.0D;
            cart.motionZ = 0.0D;
            return 0.0D;
        }
        int[] a = EXITS[meta][0];
        int[] b = EXITS[meta][1];
        boolean ascending = a[1] != b[1];
        // Head for whichever exit the cart is moving towards.
        int[] exit = cart.motionX * a[0] + cart.motionZ * a[2] < cart.motionX * b[0] + cart.motionZ * b[2] ? b : a;
        boolean descending = ascending && exit[1] < 0;
        double exitLength = Math.sqrt(exit[0] * exit[0] + exit[2] * exit[2]);
        // Aim just past the rail edge so the next block is entered, slightly above the rail like the experiment.
        double targetX = x + 0.5D + exit[0] * 0.5D + exit[0] / exitLength * EPSILON;
        double targetZ = z + 0.5D + exit[2] * 0.5D + exit[2] / exitLength * EPSILON;
        double targetY = y + 0.1D + (ascending && !descending ? 1.0D : 0.0D);

        double feetOffset = cart.yOffset - cart.ySize;
        double px = cart.posX;
        double py = cart.posY - feetOffset;
        double pz = cart.posZ;
        double dx = targetX - px;
        double dy = targetY - py;
        double dz = targetZ - pz;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < EPSILON) {
            cart.motionX = 0.0D;
            cart.motionZ = 0.0D;
            return 0.0D;
        }
        // New velocity: towards the exit, keeping the horizontal speed.
        double scale = speed / horizontal;
        double vx = dx * scale;
        double vy = dy * scale;
        double vz = dz * scale;
        double length = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double travel = movementLeft * (ascending ? SQRT_2 : 1.0D);
        double nx = px + vx / length * travel;
        double ny = py + vy / length * travel;
        double nz = pz + vz / length * travel;
        double toTarget = dx * dx + dy * dy + dz * dz;
        double toNext = (nx - px) * (nx - px) + (ny - py) * (ny - py) + (nz - pz) * (nz - pz);
        double left;
        if (toTarget <= toNext) {
            left = Math.sqrt((targetX - nx) * (targetX - nx) + (targetZ - nz) * (targetZ - nz));
            nx = targetX;
            ny = targetY;
            nz = targetZ;
        } else {
            left = 0.0D;
        }

        if (ascending) {
            // On a slope the rail sets the path. Block collision would stop a slow cart against the block the slope
            // climbs onto (its front edge reaches that block before its underside clears the top); fast carts only
            // got past by covering the rest of the slope in one move.
            cart.setPosition(nx, ny + feetOffset, nz);
        } else {
            cart.moveEntity(nx - px, ny - py, nz - pz);
        }
        if (ascending) {
            // Keep the cart on the slope's surface rather than below it.
            double remaining = Math.sqrt((targetX - cart.posX) * (targetX - cart.posX) + (targetZ - cart.posZ) * (targetZ - cart.posZ));
            double surface = targetY + (descending ? remaining : -remaining);
            if (cart.posY - feetOffset < surface) {
                cart.setPosition(cart.posX, surface + feetOffset, cart.posZ);
            }
        }
        double moved = (cart.posX - px) * (cart.posX - px) + (cart.posY - feetOffset - py) * (cart.posY - feetOffset - py)
                + (cart.posZ - pz) * (cart.posZ - pz);
        if (moved < EPSILON && toNext > EPSILON) {
            // Blocked by something solid.
            cart.motionX = 0.0D;
            cart.motionZ = 0.0D;
            return 0.0D;
        }
        cart.motionX = vx;
        cart.motionY = vy;
        cart.motionZ = vz;
        return left;
    }

    private static double horizontalSpeed(EntityMinecart cart) {
        return Math.sqrt(cart.motionX * cart.motionX + cart.motionZ * cart.motionZ);
    }
}
