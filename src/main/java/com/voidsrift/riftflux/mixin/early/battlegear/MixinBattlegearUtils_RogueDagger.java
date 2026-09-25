package com.voidsrift.riftflux.mixin.early.battlegear;

import addonMasters.RpgMastersAddon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Allows only the Rogue Dagger into Battlegear's weapon-slot validation. */
@Pseudo
@Mixin(targets = "mods.battlegear2.api.core.BattlegearUtils", remap = false)
public abstract class MixinBattlegearUtils_RogueDagger {
    @Inject(
            method = "isMainHand(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z",
            at = @At("HEAD"), cancellable = true, require = 0
    )
    private static void riftflux$allowDaggerMainhandLegacy(
            ItemStack stack, ItemStack partner, CallbackInfoReturnable<Boolean> cir) {
        if (isRogueDagger(stack)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(
            method = "isMainHand(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;)Z",
            at = @At("HEAD"), cancellable = true, require = 0
    )
    private static void riftflux$allowDaggerMainhand(
            ItemStack stack, ItemStack partner, EntityPlayer player,
            CallbackInfoReturnable<Boolean> cir) {
        if (isRogueDagger(stack)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(
            method = "isOffHand(Lnet/minecraft/item/ItemStack;)Z",
            at = @At("HEAD"), cancellable = true, require = 0
    )
    private static void riftflux$allowDaggerOffhandLegacy(
            ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (isRogueDagger(stack)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(
            method = "isOffHand(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;)Z",
            at = @At("HEAD"), cancellable = true, require = 0
    )
    private static void riftflux$allowDaggerOffhand(
            ItemStack stack, EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (isRogueDagger(stack)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    private static boolean isRogueDagger(ItemStack stack) {
        return stack != null && stack.getItem() == RpgMastersAddon.daggers;
    }
}
