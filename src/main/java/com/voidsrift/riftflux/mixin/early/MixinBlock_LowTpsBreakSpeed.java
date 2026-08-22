package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class MixinBlock_LowTpsBreakSpeed {
    @Inject(method = "getPlayerRelativeBlockHardness", at = @At("RETURN"), cancellable = true)
    private void riftflux$compensateBreakProgress(EntityPlayer player, World world, int x, int y, int z,
            CallbackInfoReturnable<Float> cir) {
        if (!ModConfig.lowTpsBlockBreaking || world.isRemote) return;
        int elapsedTicks = 1 + LowTpsCompensator.extraTicks();
        if (elapsedTicks > 1) {
            cir.setReturnValue(cir.getReturnValueF() * elapsedTicks);
        }
    }
}
