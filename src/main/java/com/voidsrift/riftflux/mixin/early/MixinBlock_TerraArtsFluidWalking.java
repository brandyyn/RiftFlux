package com.voidsrift.riftflux.mixin.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import terraWorld.terraArts.Utils.TAPlayerTickHandler;

import java.util.List;

/**
 * Adds a one-way support surface on top of water/lava for players wearing
 * fluid-walking accessories.  This runs for every block of every entity
 * collision query, so the checks are ordered cheapest first: entity type,
 * block material, equipped walker for that fluid, and only then world reads
 * and the box allocation.
 */
@Mixin(Block.class)
public abstract class MixinBlock_TerraArtsFluidWalking {
    private static final double SURFACE_TOLERANCE = 1.0E-4D;

    @Inject(method = "addCollisionBoxesToList", at = @At("TAIL"))
    private void riftflux$addTerraArtsFluidWalkingSurface(World world, int x, int y, int z,
                                                           AxisAlignedBB mask, List collisions, Entity entity,
                                                           CallbackInfo ci) {
        if (!(entity instanceof EntityPlayer)) return;

        Block block = (Block) (Object) this;
        Material material = block.getMaterial();
        if (material != Material.water && material != Material.lava) return;
        EntityPlayer player = (EntityPlayer) entity;
        if (!TAPlayerTickHandler.hasFluidWalker(player, material)) return;

        // A continuous liquid column gets one support surface, at its top.
        // This uses ordinary collision clipping so gravity and movement settle
        // the player naturally instead of correcting their position each tick.
        if (y + 1 < world.getHeight() && world.getBlock(x, y + 1, z).getMaterial() == material) return;
        double airHeight = block instanceof BlockLiquid
                ? BlockLiquid.getLiquidHeightPercent(world.getBlockMetadata(x, y, z))
                : 0.0D;
        double surfaceY = y + 1.0D - airHeight;
        // Treat the fluid surface as a one-way platform. If the player's feet
        // are already below it, including the platform in the collision list
        // can trap their body against the thin slab and prevent swimming up.
        //
        // Landing offsets the box by (surface - minY), which can leave minY one
        // ulp below the surface.  Vanilla's downward clip requires
        // minY >= surface top, so an exact top would drop the player on the
        // next tick.  Within the tolerance, the top follows the feet instead.
        double feetY = entity.boundingBox.minY;
        if (feetY < surfaceY - SURFACE_TOLERANCE) return;
        double topY = Math.min(surfaceY, feetY);
        // Same bounds test as AxisAlignedBB#intersectsWith, without allocating
        // a box that the mask may not even touch.
        if (mask.maxX <= x || mask.minX >= x + 1.0D || mask.maxZ <= z || mask.minZ >= z + 1.0D
                || mask.maxY <= topY - 0.001D || mask.minY >= topY) return;
        if (TAPlayerTickHandler.consumeFluidWalkingTime(player, material)) {
            collisions.add(AxisAlignedBB.getBoundingBox(x, topY - 0.001D, z, x + 1.0D, topY, z + 1.0D));
        }
    }
}
