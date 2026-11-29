package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.goldgear.GoldGearConfig;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorMaterial.class)
public abstract class MixinArmorMaterial_GoldGear {
    @Inject(method = "getDamageReductionAmount", at = @At("HEAD"), cancellable = true)
    private void riftflux$goldArmorPoints(int slot, CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == ArmorMaterial.GOLD) {
            cir.setReturnValue(GoldGearConfig.armorPoints[slot]);
        }
    }
}
