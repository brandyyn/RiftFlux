package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.ExplosionScreenShake;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S27PacketExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Starts an explosion camera shake from the vanilla explosion packet every nearby client already receives. */
@Mixin(NetHandlerPlayClient.class)
public abstract class MixinNetHandlerPlayClient_ExplosionShake {
    @Inject(method = "handleExplosion", at = @At("HEAD"))
    private void riftflux$startExplosionShake(S27PacketExplosion packet, CallbackInfo ci) {
        ExplosionScreenShake.onExplosion(
                packet.func_149148_f(),
                packet.func_149143_g(),
                packet.func_149145_h(),
                packet.func_149146_i(),
                packet.func_149150_j().size()
        );
    }
}
