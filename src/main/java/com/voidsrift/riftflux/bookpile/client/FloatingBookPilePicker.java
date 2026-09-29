package com.voidsrift.riftflux.bookpile.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.bookpile.BlockBookPile;
import com.voidsrift.riftflux.bookpile.TileEntityBookPile;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Lets the crosshair target books floating above a pile's own block space.
 *
 * <p>Vanilla block ray tracing only tests a block while the ray walks through
 * that block's own voxel, so the part of an enchanted pile hovering in the
 * space above is never hit even though its selection box covers it. This
 * re-tests piles directly below each voxel the look ray crosses.
 */
public final class FloatingBookPilePicker {
    private static final double SAMPLES_PER_BLOCK = 4.0D;

    private FloatingBookPilePicker() {
    }

    public static void pick(Minecraft mc, float partialTicks) {
        if (!ModConfig.enableBookPiles || !ModConfig.bookPileMagicFloatEnabled
                || mc.theWorld == null || mc.renderViewEntity == null || mc.playerController == null) {
            return;
        }
        MovingObjectPosition current = mc.objectMouseOver;
        if (current != null && current.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
            return;
        }

        World world = mc.theWorld;
        EntityLivingBase viewer = mc.renderViewEntity;
        double reach = mc.playerController.getBlockReachDistance();
        Vec3 eye = viewer.getPosition(partialTicks);
        Vec3 look = viewer.getLook(partialTicks);
        Vec3 end = eye.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        double bestDistance = current != null && current.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
                ? current.hitVec.distanceTo(eye)
                : Double.MAX_VALUE;

        MovingObjectPosition best = null;
        int lastX = Integer.MIN_VALUE;
        int lastY = Integer.MIN_VALUE;
        int lastZ = Integer.MIN_VALUE;
        int samples = (int)Math.ceil(reach * SAMPLES_PER_BLOCK);
        for (int i = 0; i <= samples; i++) {
            double step = i / SAMPLES_PER_BLOCK;
            int x = floor(eye.xCoord + look.xCoord * step);
            int y = floor(eye.yCoord + look.yCoord * step) - 1;
            int z = floor(eye.zCoord + look.zCoord * step);
            if (x == lastX && y == lastY && z == lastZ) {
                continue;
            }
            lastX = x;
            lastY = y;
            lastZ = z;

            Block block = world.getBlock(x, y, z);
            if (!(block instanceof BlockBookPile)) {
                continue;
            }
            TileEntity tile = world.getTileEntity(x, y, z);
            if (!(tile instanceof TileEntityBookPile) || !((TileEntityBookPile)tile).isFloating()) {
                continue;
            }
            block.setBlockBoundsBasedOnState(world, x, y, z);
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                    x + block.getBlockBoundsMinX(), y + block.getBlockBoundsMinY(), z + block.getBlockBoundsMinZ(),
                    x + block.getBlockBoundsMaxX(), y + block.getBlockBoundsMaxY(), z + block.getBlockBoundsMaxZ());
            MovingObjectPosition hit = box.calculateIntercept(eye, end);
            if (hit == null) {
                continue;
            }
            double distance = hit.hitVec.distanceTo(eye);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = new MovingObjectPosition(x, y, z, hit.sideHit, hit.hitVec);
            }
        }
        if (best != null) {
            mc.objectMouseOver = best;
        }
    }

    private static int floor(double value) {
        int truncated = (int)value;
        return value < truncated ? truncated - 1 : truncated;
    }
}
