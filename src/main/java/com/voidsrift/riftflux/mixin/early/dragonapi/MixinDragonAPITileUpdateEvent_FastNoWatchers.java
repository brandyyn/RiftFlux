package com.voidsrift.riftflux.mixin.early.dragonapi;

import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Short-circuits DragonAPI's TileUpdateEvent.fire(TileEntity) when no TileUpdateWatchers are
 * registered, avoiding a redundant world.blockExists chunk lookup on every ticking tile entity
 * (World.updateEntities already verifies blockExists immediately before firing this hook).
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.TileUpdateEvent", remap = false)
public abstract class MixinDragonAPITileUpdateEvent_FastNoWatchers {

    @Shadow(remap = false)
    private static int watcherSize;

    @Inject(
            method = "fire(Lnet/minecraft/tileentity/TileEntity;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void riftflux$fastReturnWhenNoWatchers(TileEntity te, CallbackInfoReturnable<Boolean> cir) {
        if (watcherSize == 0 && te != null && !te.isInvalid() && te.hasWorldObj()) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
