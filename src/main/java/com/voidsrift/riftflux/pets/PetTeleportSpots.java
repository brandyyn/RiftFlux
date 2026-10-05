package com.voidsrift.riftflux.pets;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Where a teleporting pet may land: on top of leaves is fine, inside a tree's leaves is not. */
public final class PetTeleportSpots {
    private PetTeleportSpots() {
    }

    public static boolean isLeaves(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block instanceof BlockLeavesBase
                || block.getMaterial() == Material.leaves
                || block.isLeaves(world, x, y, z);
    }

    /** A solid top surface, or leaves, which a pet can stand on although they are not a full block. */
    public static boolean canStandOn(IBlockAccess world, int x, int y, int z) {
        return World.doesBlockHaveSolidTopSurface(world, x, y, z) || isLeaves(world, x, y, z);
    }
}
