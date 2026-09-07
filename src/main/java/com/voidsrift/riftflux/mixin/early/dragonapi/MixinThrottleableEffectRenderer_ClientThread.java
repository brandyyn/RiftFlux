package com.voidsrift.riftflux.mixin.early.dragonapi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "Reika.DragonAPI.Extras.ThrottleableEffectRenderer", remap = false)
public abstract class MixinThrottleableEffectRenderer_ClientThread {
    @Inject(method = {"addEffect", "func_78873_a"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$ownParticleInsertion(final EntityFX particle, CallbackInfo ci) {
        final Minecraft client = Minecraft.getMinecraft();
        if (client.func_152345_ab()) return;
        final EffectRenderer renderer = (EffectRenderer) (Object) this;
        // Clay Soldiers' known sender is fixed at packet dispatch. This separate boundary remains
        // necessary for external mods: DragonAPI publicly accepts particles but mutates the same
        // ArrayLists its render iterator reads. Its non-volatile isRendering flag is not a lock.
        client.func_152344_a(new Runnable() {
            @Override
            public void run() {
                if (client.effectRenderer == renderer && (particle == null || particle.worldObj == client.theWorld)) {
                    renderer.addEffect(particle);
                }
            }
        });
        ci.cancel();
    }
}
