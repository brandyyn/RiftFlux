package com.voidsrift.riftflux.morecreeps.util;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/** Math and placement helpers ported from the 1.12.2 revival {@code CreepsUtil}. */
public final class CreepsUtil {
    private static final float FULL_RADIAN = 3.1415926536F;

    private CreepsUtil() {
    }

    /** Random unit vector on the XZ plane, returned as {x, z} (1.12.2 returned a {@code Vec2f}). */
    public static float[] randomVector2dNormalized(Random rand) {
        float angle = FULL_RADIAN * (float) getRandomUnit(rand);
        return new float[]{MathHelper.cos(angle), MathHelper.sin(angle)};
    }

    public static Vec3 randomVector3dNormalized(Random rand) {
        float horizontal = FULL_RADIAN * (float) getRandomUnit(rand);
        float vertical = FULL_RADIAN * (float) getRandomUnit(rand);
        return Vec3.createVectorHelper(MathHelper.cos(horizontal), MathHelper.cos(vertical), MathHelper.sin(horizontal));
    }

    /** Returns a number between 0 and 1. */
    public static double getRandomUnit(Random rand) {
        return rand.nextInt(100000) * 0.00001D;
    }

    /** Returns a number between -1 and 1. */
    public static double getRandomUnitMinus(Random rand) {
        return (rand.nextInt(200000) - 100000) * 0.00001D;
    }

    public static boolean tryPlaceTorch(World world, int x, int y, int z) {
        return tryPlaceTorchBlock(world, x, y, z, Blocks.torch);
    }

    public static boolean tryPlaceRedstoneTorch(World world, int x, int y, int z) {
        return tryPlaceTorchBlock(world, x, y, z, Blocks.redstone_torch);
    }

    /**
     * Attaches a torch to the last solid neighbour found in the 1.12.2 order (north, south, west, east, below).
     * 1.7.10 torch metadata: 1 attached to the west block, 2 east, 3 north, 4 south, 5 floor.
     */
    private static boolean tryPlaceTorchBlock(World world, int x, int y, int z, Block torch) {
        if (!world.isAirBlock(x, y, z)) {
            return false;
        }

        int meta = 0;
        if (world.isSideSolid(x, y, z + 1, ForgeDirection.NORTH)) {
            meta = 4;
        }
        if (world.isSideSolid(x, y, z - 1, ForgeDirection.SOUTH)) {
            meta = 3;
        }
        if (world.isSideSolid(x + 1, y, z, ForgeDirection.WEST)) {
            meta = 2;
        }
        if (world.isSideSolid(x - 1, y, z, ForgeDirection.EAST)) {
            meta = 1;
        }
        if (world.isSideSolid(x, y - 1, z, ForgeDirection.UP)) {
            meta = 5;
        }

        if (meta == 0) {
            return false;
        }
        world.setBlock(x, y, z, torch, meta, 2);
        return true;
    }
}
