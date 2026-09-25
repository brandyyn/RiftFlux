package com.voidsrift.riftflux.mixin.late.thaumcraft;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import thaumcraft.client.fx.particles.FXEssentiaTrail;

@Mixin(value = FXEssentiaTrail.class, remap = false)
public abstract class MixinFXEssentiaTrail_IgnoreBlocks {
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void riftflux$ignoreBlocks(
            World world,
            double x,
            double y,
            double z,
            double targetX,
            double targetY,
            double targetZ,
            int count,
            int color,
            float scale,
            CallbackInfo ci
    ) {
        if (ModConfig.thaumcraftEssentiaTrailIgnoresBlocks) {
            ((EntityFX) (Object) this).noClip = true;
        }
    }
}
