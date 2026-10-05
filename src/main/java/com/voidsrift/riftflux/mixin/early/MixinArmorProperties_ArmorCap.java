package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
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
    @Inject(method = "ApplyArmor", at = @At("RETURN"), cancellable = true)
    private static void riftflux$capArmor(EntityLivingBase entity, ItemStack[] inventory, DamageSource source,
                                          double damage, CallbackInfoReturnable<Float> cir) {
        double cap = entity instanceof EntityPlayer ? ModConfig.playerArmorCap : ModConfig.mobArmorCap;
        float minimum = (float) (damage * (1.0D - cap));
        if (cir.getReturnValueF() < minimum) {
            cir.setReturnValue(Float.valueOf(minimum));
        }
    }
}
