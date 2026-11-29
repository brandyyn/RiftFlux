package com.voidsrift.riftflux.mixin.early.minecart;

import net.minecraft.block.BlockRailBase;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * FloatingRails: rails (vanilla and every mod rail built on BlockRailBase) can be placed and stay with nothing under
 * them, slopes included. Only the support checks are answered; everything else about placement and updates is vanilla.
 * Loaded only when the option is on.
 */
@Mixin(BlockRailBase.class)
public abstract class MixinBlockRailBase_Floating {
    @Redirect(method = {"canPlaceBlockAt", "onNeighborBlockChange"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean riftflux$alwaysSupported(IBlockAccess world, int x, int y, int z) {
        return true;
    }
}
