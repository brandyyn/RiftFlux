package com.voidsrift.riftflux.mixin.early;

import de.rinonline.korinrpg.Helper.TeleportStaminaDrain;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Every server-side relocation of a player (waystones, rifts, commands, mod teleports) ends here, so this is the
 * single generic teleport hook for the DSS teleport stamina drain. Registered only when DSS and
 * TeleportStaminaDrainPercent are enabled.
 */
@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer_TeleportStamina {

    @Shadow
    public EntityPlayerMP playerEntity;

    @Inject(method = "setPlayerLocation", at = @At("HEAD"))
    private void riftflux$drainStaminaOnTeleport(double x, double y, double z, float yaw, float pitch,
            CallbackInfo ci) {
        TeleportStaminaDrain.onRelocate(this.playerEntity, x, y, z);
    }
}
