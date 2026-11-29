package com.voidsrift.riftflux.mixin.early.chromaticraft;

import Reika.ChromatiCraft.Block.BlockCrystalPylon;
import Reika.ChromatiCraft.Block.BlockCrystalTile;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Transparent terrain faces must not occlude the pylon's separately rendered glow. */
@Mixin(BlockCrystalTile.class)
public abstract class MixinBlockCrystalTile_PylonInvisibleFaces {
    @Unique private boolean riftflux$pylonBlock;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$identifyPylon(CallbackInfo ci) {
        riftflux$pylonBlock = (Object) this instanceof BlockCrystalPylon;
    }

    @Inject(method = "shouldSideBeRendered", at = @At("HEAD"), cancellable = true)
    private void riftflux$omitInvisiblePylonFaces(IBlockAccess world, int x, int y, int z, int side,
            CallbackInfoReturnable<Boolean> cir) {
        if (!riftflux$pylonBlock) return;
        // This API receives the neighboring block's coordinates, not this block's.
        ForgeDirection direction = ForgeDirection.VALID_DIRECTIONS[side];
        if (world.getBlockMetadata(x - direction.offsetX, y - direction.offsetY, z - direction.offsetZ) == 0) {
            // Metadata 0 is PYLON; all six icons are TRANSPARENT. Keep its TESR,
            // particles, selection, collision, light emission and other metadata.
            cir.setReturnValue(false);
        }
    }
}
