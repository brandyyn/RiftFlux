package com.voidsrift.riftflux.mixin.early.geostrata;

import Reika.DragonAPI.Instantiable.Event.EntityDecreaseAirEvent;
import Reika.DragonAPI.Libraries.ReikaEntityHelper;
import Reika.GeoStrata.GeoStrata;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_DisableArcticSpiresAirDrain {
    @Redirect(
            method = "onEntityUpdate()V",
            at = @At(
                    value = "INVOKE",
                    target = "LReika/DragonAPI/Instantiable/Event/EntityDecreaseAirEvent;fire(Lnet/minecraft/entity/EntityLivingBase;)Z",
                    remap = false
            ),
            require = 1
    )
    private static boolean riftflux$skipArcticSpiresAirEvent(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer
                && !entity.isInsideOfMaterial(Material.water)
                && ReikaEntityHelper.isInBiome(entity, GeoStrata.arcticSpires)
                && ReikaEntityHelper.getSkyLightAt(entity) >= 10) {
            return false;
        }
        return EntityDecreaseAirEvent.fire(entity);
    }
}
