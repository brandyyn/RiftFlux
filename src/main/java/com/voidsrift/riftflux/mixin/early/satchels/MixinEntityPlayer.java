package com.voidsrift.riftflux.mixin.early.satchels;

import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import makamys.satchels.Satchels;
import net.minecraft.entity.player.EntityPlayer;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer {
    
    @Inject(method = "<init>*", at=@At("RETURN"))
    public void postPlayerConstructor(CallbackInfo ci) {
        Satchels.postPlayerConstructor((EntityPlayer)(Object)this);
    }

    @Inject(method = "setCurrentItemOrArmor", at = @At("RETURN"))
    private void rf$refreshArmorEquipment(int slot, net.minecraft.item.ItemStack stack, CallbackInfo ci) {
        if (slot == 3) Satchels.onEquipmentChanged((EntityPlayer) (Object) this);
    }
    
}
