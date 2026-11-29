package com.voidsrift.riftflux.mixin.late.netherlicious;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import DelirusCrux.Netherlicious.Biomes.Utility.ColorEventHandler;

/**
 * Netherlicious recomputes the fog colour every frame in every dimension by sampling the biome under every block of
 * Forge's biome blend radius around the camera, and only changes it when one of those biomes is a Netherlicious
 * {@code IBiomeColor} nether biome. Those biomes only generate in hell worlds, so the handler is rejected outside them
 * on a cached provider flag before any biome lookup.
 */
@Mixin(value = ColorEventHandler.class, remap = false)
public abstract class MixinColorEventHandler_NetherOnlyFog {
    @Inject(method = "onGetFogColour", at = @At("HEAD"), cancellable = true)
    private void riftflux$netherOnly(EntityViewRenderEvent.FogColors event, CallbackInfo ci) {
        EntityLivingBase entity = event.entity;
        if (entity == null || entity.worldObj == null || !entity.worldObj.provider.isHellWorld) {
            ci.cancel();
        }
    }
}
