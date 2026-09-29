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

@Mixin(Block.class)
public abstract class MixinBlock_TerraArtsFluidWalking {
    @Inject(method = "addCollisionBoxesToList", at = @At("TAIL"))
    private void riftflux$addTerraArtsFluidWalkingSurface(World world, int x, int y, int z,
                                                           AxisAlignedBB mask, List collisions, Entity entity,
                                                           CallbackInfo ci) {
        if (!(entity instanceof EntityPlayer)) return;

        Block block = (Block) (Object) this;
        Material material = block.getMaterial();
        if (material != Material.water && material != Material.lava) return;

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
        if (entity.boundingBox.minY < surfaceY) return;

        AxisAlignedBB surface = AxisAlignedBB.getBoundingBox(x, surfaceY - 0.001D, z,
                x + 1.0D, surfaceY, z + 1.0D);
        if (mask.intersectsWith(surface)
                && TAPlayerTickHandler.canWalkOnFluid((EntityPlayer) entity, material)) {
            collisions.add(surface);
        }
    }
}
