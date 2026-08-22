package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryBridge;
import com.voidsrift.riftflux.rpginventory.RpgInventoryBaubleBridge;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Covers external Baubles integrations that replace a player's inventory object. */
@Mixin(value = PlayerHandler.class, remap = false)
public abstract class MixinPlayerHandler_BaublesInventoryRebind {
    @Inject(method = "setPlayerBaubles", at = @At("RETURN"))
    private static void rf$rebindAfterReplacement(EntityPlayer player, InventoryBaubles baubles, CallbackInfo ci) {
        if (ModConfig.baublesSlotsInInventoryEnabled) {
            BaublesInventoryBridge.rebindPlayer(player);
        }
        RpgInventoryBaubleBridge.migrateMisplacedItems(player);
    }
}
