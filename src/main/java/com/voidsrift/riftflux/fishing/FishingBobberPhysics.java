package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Small, deterministic replacement for the vanilla hook movement loop.
 *
 * Vanilla only considers Material.water and treats every other configured
 * fishable block as a collision.  That is why a hook could hover above a
 * configured fluid or get trapped inside a full fishable block.  This class
 * keeps the normal entity base tick, then applies the same broad shape of
 * gravity, drag, and buoyancy while using FishingWaterRules for the surface.
 */
public final class FishingBobberPhysics {
    private static final Map<EntityFishHook, State> STATES =
            new WeakHashMap<EntityFishHook, State>();

    private static final double AIR_GRAVITY = 0.04D;
    private static final double AIR_DRAG = 0.92D;
    private static final double WATER_HORIZONTAL_DRAG = 0.90D;
    private static final double WATER_VERTICAL_DRAG = 0.80D;
    private static final double FLOAT_SPRING = 0.18D;
    private static final double MAX_FLOAT_ACCELERATION = 0.10D;
    // The bobber's entity position is its visual anchor.  Keep only 1.5px of
    // the hook below the configured surface; the previous 3px sat too low.
    private static final double VISUAL_SUBMERGENCE = 1.5D / 16.0D;
    private static final int SURFACE_SCAN_DEPTH = 32;

    private FishingBobberPhysics() {
    }

    /** True for every bobber tracked by RiftFlux, including secondary hooks. */
    public static boolean isRiftFluxHook(EntityFishHook hook) {
        if (!ModConfig.enableFishingModule || hook == null || hook.field_146042_b == null) {
            return false;
        }
        // The server must identify a hook by the session that spawned it.  A
        // currently held item is not enough: changing hands between ticks can
        // otherwise make a live Jellybean hook fall back to vanilla physics.
        if (!hook.worldObj.isRemote) {
            return FishingServerController.ownsHook(hook);
        }
        ItemStack held = FishingServerController.getActiveRodStack(hook.field_146042_b);
        return FishingRodCompatibility.isSupported(held);
    }

    /** Ticks one RiftFlux hook on either side without invoking EntityFishHook.onUpdate. */
    public static void tick(EntityFishHook hook) {
        if (hook == null || hook.worldObj == null) {
            return;
        }

        State state = STATES.get(hook);
        if (state == null) {
            state = new State();
            STATES.put(hook, state);
        }

        // EntityFishHook.onUpdate starts with this call.  Keep it so portal,
        // fire, water-movement bookkeeping, interpolation history, and the
        // normal entity lifecycle still behave like a vanilla entity.
        hook.onEntityUpdate();
        if (hook.isDead) {
            STATES.remove(hook);
            return;
        }

        EntityPlayer owner = hook.field_146042_b;
        if (!hook.worldObj.isRemote && (owner == null || owner.isDead
                || !owner.isEntityAlive() || !FishingServerController.ownsHook(hook)
                || hook.getDistanceSqToEntity(owner) > 1024.0D)) {
            hook.setDead();
            STATES.remove(hook);
            return;
        }

        if (hook.field_146043_c != null) {
            Entity attached = hook.field_146043_c;
            if (!attached.isDead) {
                hook.motionX = 0.0D;
                hook.motionY = 0.0D;
                hook.motionZ = 0.0D;
                hook.posX = attached.posX;
                hook.posY = attached.boundingBox.minY + (double) attached.height * 0.8D;
                hook.posZ = attached.posZ;
                hook.setPosition(hook.posX, hook.posY, hook.posZ);
                return;
            }
            hook.field_146043_c = null;
        }

        if (state.inGround) {
            Block current = hook.worldObj.getBlock(state.groundX, state.groundY, state.groundZ);
            if (current == state.groundBlock) {
                state.groundTicks++;
                if (state.groundTicks >= 1200) {
                    hook.setDead();
                    STATES.remove(hook);
                    return;
                }
                hook.motionX = 0.0D;
                hook.motionY = 0.0D;
                hook.motionZ = 0.0D;
                return;
            }
            state.inGround = false;
            state.groundBlock = null;
            state.groundTicks = 0;
            state.flightTicks = 0;
            hook.motionX *= hook.worldObj.rand.nextFloat() * 0.2F;
            hook.motionY *= hook.worldObj.rand.nextFloat() * 0.2F;
            hook.motionZ *= hook.worldObj.rand.nextFloat() * 0.2F;
        }

        Surface surface = findSurface(hook);
        boolean floating = surface != null && isAtSurface(hook, surface);
        if (floating) {
            if (!state.inFishableSurface) {
                announceWaterEntry(hook, surface.surfaceY);
            }
            state.inFishableSurface = true;
            applyFloatingMotion(hook, surface.surfaceY);
        } else {
            state.inFishableSurface = false;
            applyAirMotion(hook);
        }

        state.flightTicks++;
        move(hook, state);

        // A fast falling cast can cross the surface in one tick.  Re-check
        // after movement so it settles smoothly instead of sinking through.
        if (!floating) {
            Surface afterMove = findSurface(hook);
            if (afterMove != null && isAtSurface(hook, afterMove)) {
                if (!state.inFishableSurface) {
                    announceWaterEntry(hook, afterMove.surfaceY);
                }
                state.inFishableSurface = true;
                settleAtSurface(hook, afterMove.surfaceY);
            }
        }

        updateRotation(hook);
    }

    private static Surface findSurface(EntityFishHook hook) {
        World world = hook.worldObj;
        int x = MathHelper.floor_double(hook.posX);
        int z = MathHelper.floor_double(hook.posZ);
        int topY = MathHelper.floor_double(hook.posY) + 2;
        int bottomY = topY - SURFACE_SCAN_DEPTH;

        // Scan top-down.  For a water column this selects its actual top
        // surface, rather than making a bobber float on an interior block.
        for (int y = topY; y >= bottomY; y--) {
            if (FishingWaterRules.isFishable(world, x, y, z)) {
                return new Surface(FishingWaterRules.surfaceY(world, x, y, z));
            }
        }
        return null;
    }

    private static boolean isAtSurface(EntityFishHook hook, Surface surface) {
        int x = MathHelper.floor_double(hook.posX);
        int y = MathHelper.floor_double(hook.posY);
        int z = MathHelper.floor_double(hook.posZ);
        boolean insideFishableVolume = FishingWaterRules.isFishable(hook.worldObj, x, y, z);
        return insideFishableVolume || hook.posY <= surface.surfaceY + 0.125D;
    }

    private static void applyAirMotion(EntityFishHook hook) {
        hook.motionY -= AIR_GRAVITY;
        hook.motionX *= AIR_DRAG;
        hook.motionY *= AIR_DRAG;
        hook.motionZ *= AIR_DRAG;
    }

    private static void applyFloatingMotion(EntityFishHook hook, double surfaceY) {
        double targetY = surfaceY - VISUAL_SUBMERGENCE;
        double error = targetY - hook.posY;
        double acceleration = clamp(error * FLOAT_SPRING, -MAX_FLOAT_ACCELERATION, MAX_FLOAT_ACCELERATION);
        hook.motionY += acceleration;
        hook.motionX *= WATER_HORIZONTAL_DRAG;
        hook.motionY *= WATER_VERTICAL_DRAG;
        hook.motionZ *= WATER_HORIZONTAL_DRAG;
    }

    private static void settleAtSurface(EntityFishHook hook, double surfaceY) {
        double targetY = surfaceY - VISUAL_SUBMERGENCE;
        double error = targetY - hook.posY;
        if (Math.abs(error) > 0.75D) {
            hook.setPosition(hook.posX, targetY, hook.posZ);
            hook.motionY = 0.0D;
        } else {
            hook.motionY += clamp(error * FLOAT_SPRING, -MAX_FLOAT_ACCELERATION, MAX_FLOAT_ACCELERATION);
            hook.motionY *= WATER_VERTICAL_DRAG;
        }
        hook.motionX *= WATER_HORIZONTAL_DRAG;
        hook.motionZ *= WATER_HORIZONTAL_DRAG;
    }

    private static void move(EntityFishHook hook, State state) {
        if (hook.motionX == 0.0D && hook.motionY == 0.0D && hook.motionZ == 0.0D) {
            return;
        }

        Vec3 start = Vec3.createVectorHelper(hook.posX, hook.posY, hook.posZ);
        Vec3 end = Vec3.createVectorHelper(
                hook.posX + hook.motionX,
                hook.posY + hook.motionY,
                hook.posZ + hook.motionZ
        );
        MovingObjectPosition blockHit = hook.worldObj.rayTraceBlocks(start, end);
        boolean hitFishable = blockHit != null && blockHit.entityHit == null
                && FishingWaterRules.isFishable(
                hook.worldObj,
                blockHit.blockX,
                blockHit.blockY,
                blockHit.blockZ
        );
        if (hitFishable) {
            // A configured full block is a fishing medium, not a wall.  Let
            // the hook pass through it so its surface calculation can float it
            // just below the configured block's top face.
            blockHit = null;
        }

        Vec3 entityEnd = blockHit == null
                ? end
                : blockHit.hitVec;
        Entity entityHit = findEntityHit(hook, start, entityEnd);
        if (entityHit != null) {
            MovingObjectPosition hit = new MovingObjectPosition(entityHit);
            // Fishing hooks are utility attachments, not attack projectiles.
            // Vanilla sends a zero-damage attack event here; that still lets
            // mods trigger hurt effects, aggro, shields, or other damage-side
            // behavior.  Attach directly after the collision test instead.
            hook.field_146043_c = hit.entityHit;

            // Vanilla still advances the hook for this tick after an entity
            // intercept.  Preserve that movement, including configured media.
            if (hitFishable) {
                boolean oldNoClip = hook.noClip;
                hook.noClip = true;
                try {
                    hook.moveEntity(hook.motionX, hook.motionY, hook.motionZ);
                } finally {
                    hook.noClip = oldNoClip;
                }
            } else {
                hook.moveEntity(hook.motionX, hook.motionY, hook.motionZ);
            }
            return;
        }

        if (blockHit != null) {
            state.inGround = true;
            state.groundTicks = 0;
            state.groundX = blockHit.blockX;
            state.groundY = blockHit.blockY;
            state.groundZ = blockHit.blockZ;
            state.groundBlock = hook.worldObj.getBlock(
                    blockHit.blockX,
                    blockHit.blockY,
                    blockHit.blockZ
            );
            hook.motionX = 0.0D;
            hook.motionY = 0.0D;
            hook.motionZ = 0.0D;
            return;
        }

        if (hitFishable) {
            // The ray hit was a configured medium.  moveEntity would still
            // apply normal solid-block collision, so bypass only that collision
            // for this single movement step.
            boolean oldNoClip = hook.noClip;
            hook.noClip = true;
            try {
                hook.moveEntity(hook.motionX, hook.motionY, hook.motionZ);
            } finally {
                hook.noClip = oldNoClip;
            }
        } else {
            hook.moveEntity(hook.motionX, hook.motionY, hook.motionZ);
        }
    }

    /**
     * Vanilla's hook checks entities along the cast segment before moving.  The
     * custom fluid path used to omit that pass, so field_146043_c was never set
     * and reeling could not pull a mob.  Keep the same expanded-AABB test,
     * excluding the owner entirely, while retaining configured-fluid block handling.
     */
    private static Entity findEntityHit(
            EntityFishHook hook,
            Vec3 start,
            Vec3 end
    ) {
        Entity nearest = null;
        double nearestDistance = 0.0D;
        List<?> entities = hook.worldObj.getEntitiesWithinAABBExcludingEntity(
                hook,
                hook.boundingBox.addCoord(hook.motionX, hook.motionY, hook.motionZ)
                        .expand(1.0D, 1.0D, 1.0D)
        );
        for (Object candidate : entities) {
            Entity entity = (Entity) candidate;
            // Never hook the owner. Vanilla only skips the owner for five
            // ticks, so a short cast landing near the player's expanded box
            // attached to the player and snapped back as if recalled.
            if (!entity.canBeCollidedWith() || entity == hook.field_146042_b) {
                continue;
            }

            AxisAlignedBB expanded = entity.boundingBox.expand(0.3F, 0.3F, 0.3F);
            MovingObjectPosition intercept = expanded.calculateIntercept(start, end);
            if (intercept == null) {
                continue;
            }

            double distance = start.distanceTo(intercept.hitVec);
            if (nearestDistance == 0.0D || distance < nearestDistance) {
                nearest = entity;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private static void updateRotation(EntityFishHook hook) {
        float horizontal = MathHelper.sqrt_double(hook.motionX * hook.motionX + hook.motionZ * hook.motionZ);
        if (horizontal < 1.0E-4F) {
            return;
        }
        float targetYaw = (float) (Math.atan2(hook.motionX, hook.motionZ) * 180.0D / Math.PI);
        float targetPitch = (float) (Math.atan2(hook.motionY, horizontal) * 180.0D / Math.PI);
        hook.rotationYaw = smoothAngle(hook.prevRotationYaw, targetYaw, 0.2F);
        hook.rotationPitch = smoothAngle(hook.prevRotationPitch, targetPitch, 0.2F);
    }

    private static float smoothAngle(float previous, float target, float amount) {
        float delta = MathHelper.wrapAngleTo180_float(target - previous);
        return previous + delta * amount;
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static void announceWaterEntry(EntityFishHook hook, double surfaceY) {
        // Entity.onEntityUpdate already performs vanilla water entry effects.
        // Only add the server broadcast for configured non-Material.water
        // media, which vanilla cannot see.
        if (hook.isInWater() || hook.worldObj.isRemote || !(hook.worldObj instanceof WorldServer)) {
            return;
        }
        hook.playSound(
                "random.splash",
                0.25F,
                1.0F + (hook.worldObj.rand.nextFloat() - hook.worldObj.rand.nextFloat()) * 0.4F
        );
        WorldServer world = (WorldServer) hook.worldObj;
        int particleCount = (int) (1.0F + hook.width * 20.0F);
        world.func_147487_a(
                "bubble",
                hook.posX,
                surfaceY,
                hook.posZ,
                particleCount,
                hook.width,
                0.0D,
                hook.width,
                0.2D
        );
        world.func_147487_a(
                "splash",
                hook.posX,
                surfaceY,
                hook.posZ,
                particleCount,
                hook.width,
                0.0D,
                hook.width,
                0.2D
        );
    }

    private static final class Surface {
        private final double surfaceY;

        private Surface(double surfaceY) {
            this.surfaceY = surfaceY;
        }
    }

    private static final class State {
        private boolean inFishableSurface;
        private boolean inGround;
        private int flightTicks;
        private int groundTicks;
        private int groundX;
        private int groundY;
        private int groundZ;
        private Block groundBlock;
    }
}
