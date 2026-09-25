package com.voidsrift.riftflux.mixin.early;

import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Clears the client sprint state before vanilla movement/FOV processing. */
@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP_DssSprintLock {
    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void riftflux$clearSprintDuringDssRecovery(CallbackInfo ci) {
        EntityPlayerSP player = (EntityPlayerSP)(Object)this;
        if (player.capabilities.isCreativeMode) {
            return;
        }
        RINPlayer2 props = RINPlayer2.get(player);
        if (props != null && (props.isOvercharged() || props.getRetime() > 0.0D)
                && player.isSprinting()) {
            player.setSprinting(false);
        }
    }
}
