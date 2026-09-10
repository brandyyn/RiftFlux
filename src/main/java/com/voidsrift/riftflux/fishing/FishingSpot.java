package com.voidsrift.riftflux.fishing;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Server-selected fish shadow route. Position changes are deterministic between sync packets. */
public final class FishingSpot {
    public final int id;
    public final int blockX;
    public final int blockY;
    public final int blockZ;
    public final int targetBlockX;
    public final int targetBlockY;
    public final int targetBlockZ;
    public final double startX;
    public final double startZ;
    public final double targetX;
    public final double targetZ;
    public final float movementSpeed;
    public final long movementStartTick;
    public final long movementEndTick;
    public final long pauseUntilTick;
    public final boolean moving;

    public FishingSpot(
            int id,
            int blockX,
            int blockY,
            int blockZ,
            int targetBlockX,
            int targetBlockY,
            int targetBlockZ,
            double startX,
            double startZ,
            double targetX,
            double targetZ,
            float movementSpeed,
            long movementStartTick,
            long movementEndTick,
            long pauseUntilTick,
            boolean moving
    ) {
        this.id = id;
        this.blockX = blockX;
        this.blockY = blockY;
        this.blockZ = blockZ;
        this.targetBlockX = targetBlockX;
        this.targetBlockY = targetBlockY;
        this.targetBlockZ = targetBlockZ;
        this.startX = startX;
        this.startZ = startZ;
        this.targetX = targetX;
        this.targetZ = targetZ;
        this.movementSpeed = Math.max(0.0F, movementSpeed);
        this.movementStartTick = movementStartTick;
        this.movementEndTick = Math.max(movementStartTick, movementEndTick);
        this.pauseUntilTick = Math.max(this.movementEndTick, pauseUntilTick);
        this.moving = moving && this.movementEndTick > this.movementStartTick;
    }

    public double getX(double worldTime) {
        float progress = getMovementProgress(worldTime);
        return this.startX + (this.targetX - this.startX) * smoothStep(progress);
    }

    public double getZ(double worldTime) {
        float progress = getMovementProgress(worldTime);
        return this.startZ + (this.targetZ - this.startZ) * smoothStep(progress);
    }

    public double getY(World world) {
        return getY(world, world == null ? 0.0D : world.getTotalWorldTime());
    }

    public double getY(World world, double worldTime) {
        if (world == null) {
            return this.blockY + 1.015D;
        }
        float progress = smoothStep(getMovementProgress(worldTime));
        double startY = FishingWaterRules.surfaceY(world, this.blockX, this.blockY, this.blockZ);
        double targetY = FishingWaterRules.surfaceY(
                world,
                this.targetBlockX,
                this.targetBlockY,
                this.targetBlockZ
        );
        return startY + (targetY - startY) * progress + 0.015D;
    }

    /** Water cell currently under the moving shadow, used for liquid-specific loot. */
    public int getWaterBlockX(double worldTime) {
        return MathHelper.floor_double(getX(worldTime));
    }

    public int getWaterBlockZ(double worldTime) {
        return MathHelper.floor_double(getZ(worldTime));
    }

    public int getWaterBlockY(World world, double worldTime) {
        int x = getWaterBlockX(worldTime);
        int z = getWaterBlockZ(worldTime);
        int y = MathHelper.floor_double(getY(world, worldTime));
        if (FishingWaterRules.isFishable(world, x, y, z)) {
            return y;
        }
        if (FishingWaterRules.isFishable(world, x, y - 1, z)) {
            return y - 1;
        }
        if (FishingWaterRules.isFishable(world, x, y + 1, z)) {
            return y + 1;
        }
        return this.targetBlockY;
    }

    public double distanceSq(World world, double worldTime, double x, double y, double z) {
        double dx = getX(worldTime) - x;
        double dy = getY(world, worldTime) - y;
        double dz = getZ(worldTime) - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public boolean hasReachedTarget(long worldTime) {
        return !this.moving || worldTime >= this.movementEndTick;
    }

    private float getMovementProgress(double worldTime) {
        if (!this.moving || worldTime <= this.movementStartTick) {
            return 0.0F;
        }
        if (worldTime >= this.movementEndTick) {
            return 1.0F;
        }
        return (float) ((worldTime - this.movementStartTick)
                / (double) (this.movementEndTick - this.movementStartTick));
    }

    private static float smoothStep(float amount) {
        return amount * amount * (3.0F - 2.0F * amount);
    }
}
