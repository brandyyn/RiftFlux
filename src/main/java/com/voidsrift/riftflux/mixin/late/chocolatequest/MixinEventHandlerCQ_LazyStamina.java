package com.voidsrift.riftflux.mixin.late.chocolatequest;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.chocolate.chocolateQuest.EventHandlerCQ", remap = false)
public abstract class MixinEventHandlerCQ_LazyStamina {
    @Redirect(method = "onLivingUpdate", at = @At(value = "INVOKE",
            target = "Lcom/chocolate/chocolateQuest/utils/PlayerManager;addStamina(Lnet/minecraft/entity/player/EntityPlayer;F)V"))
    private void riftflux$recoverAtConsumer(EntityPlayer player, float amount) {
        // PlayerInfo's clock supplies these tick additions when stamina is next consumed/read.
        // The rest of CQ's living update (including builder bookkeeping) still runs.
    }
}
