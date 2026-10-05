package com.voidsrift.riftflux.mixin.early.legendgear;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.nmccoy.legendgear.legacy.items.MagicMirror;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Closing any container (the player's own inventory included) is when a mirror can have been moved into Satchels,
 * pouch or rucksack storage, so the Magic Mirror scans that player once instead of every player every interval.
 */
@Mixin(Container.class)
public abstract class MixinContainer_MagicMirrorScan {
    @Inject(method = "onContainerClosed(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("HEAD"))
    private void riftflux$scanMirrorsAfterClose(EntityPlayer player, CallbackInfo ci) {
        MagicMirror.markForScan(player);
    }
}
