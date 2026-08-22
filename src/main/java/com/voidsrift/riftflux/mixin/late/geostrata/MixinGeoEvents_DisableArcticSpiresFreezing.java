package com.voidsrift.riftflux.mixin.late.geostrata;

import Reika.DragonAPI.Instantiable.Event.EntityDecreaseAirEvent;
import Reika.DragonAPI.Libraries.ReikaEntityHelper;
import Reika.GeoStrata.GeoEvents;
import Reika.GeoStrata.GeoStrata;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GeoEvents.class, remap = false)
public abstract class MixinGeoEvents_DisableArcticSpiresFreezing {
    @Inject(method = "applyArctic", at = @At("HEAD"), cancellable = true)
    private void riftflux$disableArcticSpiresFreezing(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "smokeVentAir", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$disableArcticSpiresAirDrain(EntityDecreaseAirEvent event, CallbackInfo ci) {
        if (event.entityLiving instanceof EntityPlayer
                && ReikaEntityHelper.isInBiome(event.entityLiving, GeoStrata.arcticSpires)
                && ReikaEntityHelper.getSkyLightAt(event.entityLiving) >= 10
                && event.entityLiving.getAir() >= 40) {
            ci.cancel();
        }
    }
}
