package com.voidsrift.riftflux.mixin.early.leaves;

import com.voidsrift.riftflux.leaves.LeafPassage;
import net.minecraft.block.Block;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Leaf passage: mob pathfinding treats natural leaves as open space so mobs path into trees. Registered only when the
 * module, mob passage, and mob pathfinding options are enabled. A plain redirect, not a wrapper: this runs for every
 * non-air block a path search tests, and a wrapper allocates per call.
 */
@Mixin(PathFinder.class)
public abstract class MixinPathFinder_LeafPassage {
    @Redirect(
            method = "func_82565_a",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlocksMovement(Lnet/minecraft/world/IBlockAccess;III)Z")
    )
    private static boolean riftflux$leavesAreOpen(Block block, IBlockAccess world, int x, int y, int z) {
        return block.getBlocksMovement(world, x, y, z)
                || block.isLeaves(world, x, y, z) && LeafPassage.isNaturalLeaf(block, world, x, y, z)
                && !LeafPassage.isPowderSolid(world, x, y, z);
    }
}
