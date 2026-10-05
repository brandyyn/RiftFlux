package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetTeleportSpots;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Vanilla's follow-owner emergency teleport only refuses a spot whose feet or head block is a full normal cube, so
 * pets landed inside tree canopies (leaves are not normal cubes), and it needs a solid top surface below, so they
 * never landed on top of leaves. Leaves now count as an obstacle at feet and head and as ground below.
 */
@Mixin(EntityAIFollowOwner.class)
public abstract class MixinEntityAIFollowOwner_LeafTeleport {
    @Redirect(
            method = "updateTask",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z")
    )
    private boolean riftflux$standOnLeaves(IBlockAccess world, int x, int y, int z) {
        return PetTeleportSpots.canStandOn(world, x, y, z);
    }

    @Redirect(
            method = "updateTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z")
    )
    private boolean riftflux$leavesBlockTeleport(Block block) {
        return block.isNormalCube() || block.getMaterial() == Material.leaves
                || block instanceof net.minecraft.block.BlockLeavesBase;
    }
}
