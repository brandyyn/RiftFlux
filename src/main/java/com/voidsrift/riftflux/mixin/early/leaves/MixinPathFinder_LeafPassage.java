package com.voidsrift.riftflux.mixin.early.leaves;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.leaves.LeafPassage;
import net.minecraft.block.Block;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Leaf passage: mob pathfinding treats natural leaves as open space so mobs path into trees. Registered only when the
 * module, mob passage, and mob pathfinding options are enabled.
 */
@Mixin(PathFinder.class)
public abstract class MixinPathFinder_LeafPassage {
    @WrapOperation(
            method = "func_82565_a",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlocksMovement(Lnet/minecraft/world/IBlockAccess;III)Z")
    )
    private static boolean riftflux$leavesAreOpen(Block block, IBlockAccess world, int x, int y, int z,
            Operation<Boolean> original) {
        return original.call(block, world, x, y, z)
                || block.isLeaves(world, x, y, z) && LeafPassage.isNaturalLeaf(block, world, x, y, z);
    }
}
