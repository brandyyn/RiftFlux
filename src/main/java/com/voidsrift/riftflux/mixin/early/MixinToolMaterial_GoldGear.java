package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.goldgear.GoldGearConfig;
import net.minecraft.item.Item.ToolMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ToolMaterial.class)
public abstract class MixinToolMaterial_GoldGear {
    @Inject(method = "getHarvestLevel", at = @At("HEAD"), cancellable = true)
    private void riftflux$goldMiningLevel(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == ToolMaterial.GOLD) {
            cir.setReturnValue(GoldGearConfig.miningLevel);
        }
    }

    @Inject(method = "getDamageVsEntity", at = @At("HEAD"), cancellable = true)
    private void riftflux$goldAttackDamage(CallbackInfoReturnable<Float> cir) {
        if ((Object) this == ToolMaterial.GOLD) {
            cir.setReturnValue(GoldGearConfig.attackDamageBonus);
        }
    }
}
