package com.voidsrift.riftflux.tweaks.ladder;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;

/**
 * Vine counterpart of the hanging ladder tweaks. Vine metadata is a face bitmask
 * (1 south, 2 west, 4 north, 8 east), so each set bit maps to the ladder shape that
 * sits against the same wall. Metadata 0 (ceiling only) has no side face and keeps
 * vanilla behaviour.
 */
public final class HangingVines {
    /** Vine face bits in the same order as {@link #LADDER_META}. */
    private static final int[] FACE_BITS = {1, 4, 8, 2};
    /** Ladder metadata whose shape lies against the same wall as the matching vine bit. */
    private static final int[] LADDER_META = {2, 3, 4, 5};

    private HangingVines() {
    }

    public static boolean usesThinCollision() {
        return ModConfig.enableHangingVines && (ModConfig.thinVineCollision || ModConfig.vineContactClimbing);
    }

    public static boolean usesContactClimbing() {
        return ModConfig.enableHangingVines && ModConfig.vineContactClimbing;
    }

    /** Ladder metadata (2..5) for a vine face bit (1, 2, 4 or 8). */
    public static int ladderMetaForFace(int faceBit) {
        for (int i = 0; i < FACE_BITS.length; i++) {
            if (FACE_BITS[i] == faceBit) return LADDER_META[i];
        }
        return 0;
    }

    /** Vine face bit for a horizontal block side (2..5) used when placing against that side. */
    public static int faceForSide(int side) {
        switch (side) {
            case 2: return 1;
            case 3: return 4;
            case 4: return 8;
            case 5: return 2;
            default: return 0;
        }
    }

    /** Any-surface support rule shared with ladders: non-air and not another vine. */
    public static boolean isAnySurfaceSupport(World world, int x, int y, int z) {
        return !world.isAirBlock(x, y, z) && !(world.getBlock(x, y, z) instanceof BlockVine);
    }

    public static boolean hasFaces(int metadata) {
        return (metadata & 15) != 0;
    }

    public static void addCollisionBoxes(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list) {
        int metadata = world.getBlockMetadata(x, y, z);
        for (int i = 0; i < FACE_BITS.length; i++) {
            if ((metadata & FACE_BITS[i]) == 0) continue;
            HangingLadderShape shape = HangingLadderShape.forMetadata(LADDER_META[i]);
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                    x + shape.minX, y, z + shape.minZ, x + shape.maxX, y + 1.0D, z + shape.maxZ);
            if (mask.intersectsWith(box)) list.add(box);
        }
    }

    public static boolean isMobInContact(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
        // Players use contact movement; other mobs keep ladder AI on touched faces.
        if (entity instanceof EntityPlayer || entity == null) return false;
        int metadata = world.getBlockMetadata(x, y, z);
        for (int i = 0; i < FACE_BITS.length; i++) {
            if ((metadata & FACE_BITS[i]) != 0
                    && HangingLadderShape.forMetadata(LADDER_META[i]).touches(entity.boundingBox, x, y, z)) {
                return true;
            }
        }
        return false;
    }

    public static void handleContact(World world, int x, int y, int z, Entity entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;
        if (player.ridingEntity != null || player.noClip || player.capabilities.isFlying || player.isDead) return;
        int metadata = world.getBlockMetadata(x, y, z);
        Block block = world.getBlock(x, y, z);
        for (int i = 0; i < FACE_BITS.length; i++) {
            if ((metadata & FACE_BITS[i]) == 0
                    || !HangingLadderShape.forMetadata(LADDER_META[i]).touches(player.boundingBox, x, y, z)) {
                continue;
            }
            player.fallDistance = 0.0F;
            // The client movement handler keeps an ascending face when several faces report.
            if (world.isRemote) riftflux.proxy.onHangingVineContact(player, block, x, y, z, LADDER_META[i]);
        }
    }
}
