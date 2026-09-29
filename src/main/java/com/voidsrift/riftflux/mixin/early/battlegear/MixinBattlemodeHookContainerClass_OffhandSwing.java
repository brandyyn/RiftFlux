package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearOffhandAttack;
import mods.battlegear2.BattlemodeHookContainerClass;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Stops Battlegear's empty-offhand swing from repeating on held right-click callbacks. */
@Pseudo
@Mixin(targets = "mods.battlegear2.BattlemodeHookContainerClass", remap = false)
public abstract class MixinBattlemodeHookContainerClass_OffhandSwing {
    @Redirect(
            method = "playerInteract",
            at = @At(
                    value = "INVOKE",
                    target = "Lmods/battlegear2/BattlemodeHookContainerClass;sendOffSwingEvent(Lnet/minecraftforge/event/entity/player/PlayerInteractEvent;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V"),
            require = 1)
    private void riftflux$swingEmptyOffhandOnce(
            PlayerInteractEvent event, ItemStack offhand, ItemStack mainhand) {
        if (!BattlegearOffhandAttack.isRepeatedUseClick()) {
            BattlemodeHookContainerClass.sendOffSwingEvent(event, offhand, mainhand);
        }
    }
}
