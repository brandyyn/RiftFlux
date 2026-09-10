package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents milk and compatible mod items from clearing a player's potion
 * effects through the standard EntityLivingBase curative-item API.
 *
 * The mixin is only registered when MilkDoesNotClearPotionEffects is enabled.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_NoMilkPotionClear {

    @Inject(
            method = "curePotionEffects(Lnet/minecraft/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$skipPotionClear(ItemStack curativeItem, CallbackInfo ci) {
        if ((Object) this instanceof EntityPlayer) {
            ci.cancel();
        }
    }
}
