package com.voidsrift.riftflux.mixin.late.chocolatequest;

import com.chocolate.chocolateQuest.utils.PlayerManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.compat.CQStaminaActivity;
import com.voidsrift.riftflux.compat.CQStaminaClock;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerManager.class, remap = false)
public abstract class MixinPlayerManager_LazyStamina {
    @Coerce
    @WrapMethod(method = {"getPlayerInfo", "getClientPlayerInfo"})
    private static Object riftflux$recoverOnRead(EntityPlayer player, Operation<Object> original) {
        Object info = original.call(player);
        ((CQStaminaClock) info).riftflux$recoverStamina(player);
        return info;
    }

    @Inject(method = "addStamina", at = @At("RETURN"))
    private static void riftflux$markStaminaUse(EntityPlayer player, float amount, CallbackInfo ci) {
        // Consumers retain their original clamping, hunger fallback and resource costs.
        if (amount < 0.0F) ((CQStaminaActivity) player).riftflux$setStaminaDeficit(true);
    }
}
