package com.voidsrift.riftflux.mixin.late.geostrata;

import Reika.DragonAPI.Libraries.ReikaEntityHelper;
import Reika.GeoStrata.GeoEvents;
import Reika.GeoStrata.GeoStrata;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GeoEvents.class, remap = false)
public abstract class MixinGeoEvents_DisableArcticSpiresAirOverlay {
    @Inject(method = "fixAirRender", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$disableArcticSpiresAirOverlay(RenderGameOverlayEvent.Pre event, CallbackInfo ci) {
        if (event.type != RenderGameOverlayEvent.ElementType.AIR) {
            return;
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null
                && !player.isInsideOfMaterial(Material.water)
                && ReikaEntityHelper.isInBiome(player, GeoStrata.arcticSpires)
                && ReikaEntityHelper.getSkyLightAt(player) > 0) {
            event.setCanceled(true);
            ci.cancel();
        }
    }
}
