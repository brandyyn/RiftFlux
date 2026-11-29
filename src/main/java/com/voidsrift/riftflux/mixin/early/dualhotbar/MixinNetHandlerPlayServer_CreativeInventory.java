package com.voidsrift.riftflux.mixin.early.dualhotbar;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer_CreativeInventory {
    @ModifyExpressionValue(method = "processCreativeInventoryAction", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;getHotbarSize()I"), require = 1)
    private int riftflux$preserveCreativeContainerLimit(int original) {
        return original - (InventoryPlayer.getHotbarSize() - 9);
    }
}
