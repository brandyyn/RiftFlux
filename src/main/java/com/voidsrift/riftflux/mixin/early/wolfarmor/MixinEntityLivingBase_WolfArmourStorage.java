package com.voidsrift.riftflux.mixin.early.wolfarmor;

import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.attributestudios.wolfarmor.item.ItemWolfArmor;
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
    @Inject(method = "getTotalArmorValue()I", at = @At("RETURN"), cancellable = true)
    private void riftflux$addWolfArmorValue(CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof EntityWolf) || !((Object) this instanceof WolfArmorCarrier)) {
            return;
        }
        ItemStack stack = ((WolfArmorCarrier) (Object) this).wolfarmor$getArmor();
        if (stack != null && stack.getItem() instanceof ItemWolfArmor) {
            int armor = ((ItemWolfArmor) stack.getItem()).getDamageReductionAmount();
            cir.setReturnValue(Integer.valueOf(cir.getReturnValueI() + armor));
        }
    }

    @Inject(
            method = "applyArmorCalculations(Lnet/minecraft/util/DamageSource;F)F",
            at = @At("HEAD")
    )
    private void riftflux$damageWolfArmor(
            DamageSource source,
            float damage,
            CallbackInfoReturnable<Float> cir
    ) {
        if (!source.isUnblockable()
                && (Object) this instanceof EntityWolf
                && (Object) this instanceof WolfArmorCarrier) {
            ((WolfArmorCarrier) (Object) this).wolfarmor$damageArmor(damage);
        }
    }
}
