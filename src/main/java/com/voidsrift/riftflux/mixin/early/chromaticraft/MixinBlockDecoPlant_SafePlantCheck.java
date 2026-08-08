package com.voidsrift.riftflux.mixin.early.chromaticraft;

import Reika.ChromatiCraft.Base.TileEntity.TileEntityMagicPlant;
import Reika.ChromatiCraft.Block.BlockDecoPlant;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockDecoPlant.class)
public abstract class MixinBlockDecoPlant_SafePlantCheck {

    @Inject(method = "canBlockStay", at = @At("HEAD"), cancellable = true)
    private void riftflux$rejectMissingMagicPlantTile(
            World world,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityMagicPlant)) {
            cir.setReturnValue(false);
        }
    }
}
