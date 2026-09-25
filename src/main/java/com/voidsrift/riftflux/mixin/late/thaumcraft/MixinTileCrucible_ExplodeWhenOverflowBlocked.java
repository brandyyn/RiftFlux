package com.voidsrift.riftflux.mixin.late.thaumcraft;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import thaumcraft.common.config.ConfigBlocks;
import thaumcraft.common.tiles.TileCrucible;

@Mixin(value = TileCrucible.class, remap = false)
public abstract class MixinTileCrucible_ExplodeWhenOverflowBlocked {
    @Redirect(
            method = "updateEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lthaumcraft/common/tiles/TileCrucible;spill()V"
            ),
            remap = false
    )
    private static void riftflux$spillWithConfiguredOverflowRange(TileCrucible crucible) {
        if (!ModConfig.thaumcraftCrucibleExplodesWhenOverflowBlocked) {
            crucible.spill();
            return;
        }

        World world = crucible.getWorldObj();
        if (world.rand.nextInt(4) != 0) {
            return;
        }

        int aboveX = crucible.xCoord;
        int aboveY = crucible.yCoord + 1;
        int aboveZ = crucible.zCoord;
        if (world.isAirBlock(aboveX, aboveY, aboveZ)) {
            riftflux$placeFlux(world, aboveX, aboveY, aboveZ);
            return;
        }

        Block above = world.getBlock(aboveX, aboveY, aboveZ);
        int metadata = world.getBlockMetadata(aboveX, aboveY, aboveZ);
        if (above == ConfigBlocks.blockFluxGoo && metadata < 7) {
            world.setBlock(aboveX, aboveY, aboveZ, ConfigBlocks.blockFluxGoo, metadata + 1, 3);
            return;
        }
        if (above == ConfigBlocks.blockFluxGas && metadata < 7) {
            world.setBlock(aboveX, aboveY, aboveZ, ConfigBlocks.blockFluxGas, metadata + 1, 3);
            return;
        }

        if (riftflux$placeFluxInOverflowRange(crucible)) {
            return;
        }

        world.createExplosion(
                null,
                crucible.xCoord + 0.5D,
                crucible.yCoord + 0.5D,
                crucible.zCoord + 0.5D,
                4.0F,
                true
        );
    }

    private static void riftflux$placeFlux(World world, int x, int y, int z) {
        if (world.rand.nextBoolean()) {
            world.setBlock(x, y, z, ConfigBlocks.blockFluxGas, 0, 3);
        } else {
            world.setBlock(x, y, z, ConfigBlocks.blockFluxGoo, 0, 3);
        }
    }

    private static boolean riftflux$placeFluxInOverflowRange(TileCrucible crucible) {
        World world = crucible.getWorldObj();
        int radius = ModConfig.thaumcraftCrucibleOverflowCheckRadius;
        int destinationCount = 0;
        int destinationX = crucible.xCoord;
        int destinationY = crucible.yCoord;
        int destinationZ = crucible.zCoord;
        for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            for (int offsetY = -radius; offsetY <= radius; offsetY++) {
                for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
                    if (offsetX == 0 && offsetY == 0 && offsetZ == 0) {
                        continue;
                    }
                    if (world.isAirBlock(
                            crucible.xCoord + offsetX,
                            crucible.yCoord + offsetY,
                            crucible.zCoord + offsetZ
                    )) {
                        destinationCount++;
                        if (world.rand.nextInt(destinationCount) == 0) {
                            destinationX = crucible.xCoord + offsetX;
                            destinationY = crucible.yCoord + offsetY;
                            destinationZ = crucible.zCoord + offsetZ;
                        }
                    }
                }
            }
        }
        if (destinationCount == 0) {
            return false;
        }

        riftflux$placeFlux(world, destinationX, destinationY, destinationZ);
        return true;
    }
}
