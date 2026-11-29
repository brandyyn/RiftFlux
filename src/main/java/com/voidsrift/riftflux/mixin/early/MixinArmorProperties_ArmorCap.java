package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.ISpecialArmor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Armor cap for Forge's armor calculation (players, and anything else using it such as pet pigs): whatever the armor
 * and protectionMultiplier (EnableArmorMixin) give, at least 1 - cap of the damage gets through. Players use
 * PlayerArmorCap, other entities MobArmorCap.
 */
@Mixin(value = ISpecialArmor.ArmorProperties.class, remap = false)
public abstract class MixinArmorProperties_ArmorCap {
    @Inject(method = "ApplyArmor", at = @At("HEAD"))
    private static void riftflux$captureIncomingDamage(EntityLivingBase entity, ItemStack[] inventory,
            DamageSource source, double damage, CallbackInfoReturnable<Float> cir,
            @Share("riftflux$incomingDamage") LocalDoubleRef incomingDamage) {
        // Forge scales and reduces its damage argument in place. Retain the
        // original health-point amount for the cap, independently per invocation.
        incomingDamage.set(damage);
    }

    @Inject(method = "ApplyArmor", at = @At("RETURN"), cancellable = true)
    private static void riftflux$capArmor(EntityLivingBase entity, ItemStack[] inventory, DamageSource source,
                                          double damage, CallbackInfoReturnable<Float> cir,
                                          @Share("riftflux$incomingDamage") LocalDoubleRef incomingDamage) {
        double cap = entity instanceof EntityPlayer ? ModConfig.playerArmorCap : ModConfig.mobArmorCap;
        float minimum = (float) (incomingDamage.get() * (1.0D - cap));
        if (cir.getReturnValueF() < minimum) {
            cir.setReturnValue(Float.valueOf(minimum));
        }
    }
}
