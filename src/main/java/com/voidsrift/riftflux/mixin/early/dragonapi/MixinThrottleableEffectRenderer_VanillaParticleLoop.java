package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps DragonAPI's custom renderer inside Minecraft's render distance without the duplicate frustum test. */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Extras.ThrottleableEffectRenderer", remap = false)
public abstract class MixinThrottleableEffectRenderer_VanillaParticleLoop {

    @Inject(method = "isParticleVisible", at = @At("HEAD"), cancellable = true, require = 0)
    private static void riftflux$filterDragonAPIParticleVisibility(
            EntityFX particle,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ModConfig.limitDragonAPIParticleRenderDistance && particle != null) {
            Minecraft client = Minecraft.getMinecraft();
            if (client.gameSettings != null) {
                // DragonAPI writes these camera coordinates from the Entity passed to its
                // renderParticles call immediately before this visibility check. That is the
                // camera actually used by the particle pass, including freecam/custom cameras.
                float partialTicks = ((MinecraftAccessor) (Object) client)
                        .riftflux$getTimer().renderPartialTicks;
                double particleX = particle.prevPosX
                        + (particle.posX - particle.prevPosX) * (double) partialTicks;
                double particleY = particle.prevPosY
                        + (particle.posY - particle.prevPosY) * (double) partialTicks;
                double particleZ = particle.prevPosZ
                        + (particle.posZ - particle.prevPosZ) * (double) partialTicks;
                double dx = particleX - EntityFX.interpPosX;
                double dy = particleY - EntityFX.interpPosY;
                double dz = particleZ - EntityFX.interpPosZ;
                double renderDistance = Math.max(1, client.gameSettings.renderDistanceChunks) * 16.0D;
                double renderDistanceSq = renderDistance * renderDistance;
                if (dx * dx + dy * dy + dz * dz >= renderDistanceSq) {
                    cir.setReturnValue(Boolean.FALSE);
                    return;
                }
            }
        }

        if (ModConfig.optimizeDragonAPIParticleRenderFastPaths) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
