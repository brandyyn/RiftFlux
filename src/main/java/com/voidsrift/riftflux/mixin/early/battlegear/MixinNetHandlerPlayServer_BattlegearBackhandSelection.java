package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearSlotSync;
import com.voidsrift.riftflux.dualhotbar.DualHotbarState;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xonin.backhand.api.core.BackhandUtils;
import xonin.backhand.api.core.IBackhandPlayer;
import xonin.backhand.api.core.IOffhandInventory;

/** Both mods replace the same slot-validation expression with 0/-1, losing the original slot. */
@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer_BattlegearBackhandSelection {
    @Shadow public EntityPlayerMP playerEntity;

    @Inject(method = "processHeldItemChange", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$validateCombinedSelection(C09PacketHeldItemChange packet, CallbackInfo ci) {
        int slot = packet.func_149614_c();
        ci.cancel();
        if (!(slot >= 0 && slot < DualHotbarState.getConfiguredHotbarSize())
                && !IInventoryPlayerBattle.isValidSwitch(slot)
                && !IOffhandInventory.isValidSwitch(slot, playerEntity)) return;
        // Installed only when both mods are present. Keep both inventories' selection state consistent.
        if (slot != BackhandUtils.getOffhandSlot(playerEntity)) {
            ((IBackhandPlayer) playerEntity).setMainhandSlot(slot);
        }
        playerEntity.inventory.currentItem = slot;
        playerEntity.func_143004_u();
        if (slot >= IInventoryPlayerBattle.OFFSET) {
            BattlegearSlotSync.syncToOwner(playerEntity);
        }
    }
}
