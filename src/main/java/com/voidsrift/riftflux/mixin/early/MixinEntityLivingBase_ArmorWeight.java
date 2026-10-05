package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla already compares every living entity's equipment each server tick and sends an equipment packet
 * only when a slot changes. Recalculating armor weight at that packet means it runs only on actual changes,
 * including the first tick after joining or respawning, with no polling.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_ArmorWeight {
    @Inject(method = "onUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityTracker;func_151247_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/network/Packet;)V"))
    private void riftflux$equipmentChanged(CallbackInfo ci) {
        SurvivalTweaks.updateArmorWeight((EntityLivingBase) (Object) this);
    }
}
