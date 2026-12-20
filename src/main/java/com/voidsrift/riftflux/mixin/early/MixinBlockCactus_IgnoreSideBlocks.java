package com.voidsrift.riftflux.mixin.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cactus no longer breaks when a solid block is placed beside it; it still breaks when its support below is lost.
 * Growth calls onNeighborBlockChange on the new top segment with the cactus itself as the neighbour (vanilla and
 * AppleCore's updateTick overwrite both do), so that call keeps the full vanilla side check and cactus farms that
 * pop grown segments against a block keep working. Placement rules (canPlaceBlockAt) are unchanged.
 */
@Mixin(BlockCactus.class)
public abstract class MixinBlockCactus_IgnoreSideBlocks {

    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void riftflux$ignoreSideBlocks(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        if (neighbor == (Object) this) {
            return;
        }
        ci.cancel();
        Block self = (Block) (Object) this;
        if (!world.getBlock(x, y - 1, z).canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, (BlockCactus) self)) {
            world.func_147480_a(x, y, z, true);
        }
    }
}
