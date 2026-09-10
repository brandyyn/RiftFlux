package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tk.nukeduck.hearts.item.ItemHeartCrystal;

/** Prevents vanilla duplicate crumbs; ItemHeartCrystal emits its coloured fragments from onUsingTick. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_HeartEatParticles {
    @Inject(method = "updateItemUse", at = @At("HEAD"), cancellable = true)
    private void riftflux$useColoredHeartItemParticles(ItemStack stack, int iterations, CallbackInfo ci) {
        if (stack == null
                || !(stack.getItem() instanceof ItemHeartCrystal)
                || stack.getItemUseAction() != EnumAction.eat) {
            return;
        }
        if (((EntityPlayer)(Object)this).worldObj.isRemote) {
            ci.cancel();
        }
    }
}
