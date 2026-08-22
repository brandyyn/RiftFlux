package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.event.EventHandlerEntity;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryBridge;
import com.voidsrift.riftflux.rpginventory.RpgInventoryBaubleBridge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Rebinds normal-inventory slots after Baubles replaces storage during player load. */
@Mixin(value = EventHandlerEntity.class, remap = false)
public abstract class MixinEventHandlerEntity_BaublesInventoryRebind {
    @Inject(method = "playerLoad", at = @At("RETURN"))
    private void rf$rebindAfterPlayerLoad(PlayerEvent.LoadFromFile event, CallbackInfo ci) {
        if (ModConfig.baublesSlotsInInventoryEnabled && event != null) {
            BaublesInventoryBridge.rebindPlayer(event.entityPlayer);
        }
        if (event != null) {
            RpgInventoryBaubleBridge.migrateMisplacedItems(event.entityPlayer);
        }
    }
}
