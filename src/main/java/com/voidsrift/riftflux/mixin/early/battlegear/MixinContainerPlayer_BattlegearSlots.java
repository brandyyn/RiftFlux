package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the vanilla player container backed by Battlegear's real six slots. */
@Mixin(ContainerPlayer.class)
public abstract class MixinContainerPlayer_BattlegearSlots extends Container {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void rf$addBattlegearSlots(InventoryPlayer inventory, boolean localWorld,
                                       EntityPlayer player, CallbackInfo ci) {
        BattlegearInventoryBridge.install(this, player);
    }
}
