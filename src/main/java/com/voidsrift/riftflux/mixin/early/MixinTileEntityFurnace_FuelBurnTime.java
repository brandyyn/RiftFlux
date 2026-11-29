package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.fuel.FuelBurnTimes;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fuel burn times (fuel config). getItemBurnTime already includes Forge-registered fuel handlers, so adjusting its
 * result covers vanilla and modded fuels alike. Only registered when the config changes anything.
 */
@Mixin(TileEntityFurnace.class)
public abstract class MixinTileEntityFurnace_FuelBurnTime {
    @Inject(method = "getItemBurnTime", at = @At("RETURN"), cancellable = true)
    private static void riftflux$adjustBurnTime(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(FuelBurnTimes.apply(stack, cir.getReturnValueI()));
    }
}
