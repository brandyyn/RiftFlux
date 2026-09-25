package com.voidsrift.riftflux.mixin.late.battlegear;

import net.minecraft.inventory.IInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Battlegear's client container tries to send its inventory-sync packet by
 * casting the client player to EntityPlayerMP.  That cast is only valid on the
 * server and crashes as soon as a bauble slot update reaches the client.
 */
@Pseudo
@Mixin(targets = "mods.battlegear2.gui.ContainerBattle", remap = false)
public abstract class MixinContainerBattle_ClientSync {

    @Inject(
            method = "func_75130_a(Lnet/minecraft/inventory/IInventory;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$skipClientPacket(IInventory inventory, CallbackInfo ci) {
        ci.cancel();
    }
}
