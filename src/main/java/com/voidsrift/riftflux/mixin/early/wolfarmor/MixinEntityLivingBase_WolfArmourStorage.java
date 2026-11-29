package com.voidsrift.riftflux.mixin.early.wolfarmor;

import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.voidsrift.riftflux.wolfarmor.WolfArmorDamageRules;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_WolfArmourStorage {
    @Inject(
            method = "applyArmorCalculations(Lnet/minecraft/util/DamageSource;F)F",
            at = @At("HEAD"), cancellable = true
    )
    private void riftflux$damageWolfArmor(
            DamageSource source,
            float damage,
            CallbackInfoReturnable<Float> cir
    ) {
        if (!((Object) this instanceof EntityWolf) || !((Object) this instanceof WolfArmorCarrier)) {
            return;
        }
        WolfArmorCarrier carrier = (WolfArmorCarrier) (Object) this;
        ItemStack armor = carrier.wolfarmor$getArmor();
        // IInventory setters are also accessible to other mods; only actual wolf armour may absorb a hit.
        if (armor == null || !WolfArmorCarrier.isValidArmor(armor) || !WolfArmorDamageRules.canAbsorb(source)) {
            return;
        }
        // Claim the hit before damaging the item: even a hit that breaks the armour is fully absorbed.
        cir.setReturnValue(0.0F);
        carrier.wolfarmor$damageArmor(damage);
    }
}
