package com.voidsrift.riftflux.mixin.early.battlegear;

import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps Backhand's legacy Battlegear NBT import from emptying live Battlegear stacks. */
@Mixin(value = InventoryPlayer.class, priority = 500)
public abstract class MixinInventoryPlayer_BattlegearBackhandNbt {
    @Inject(method = "addItemStackToInventory", at = @At("HEAD"), cancellable = true)
    private void riftflux$keepBattlegearNbtStacks(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || !((Object) this instanceof IInventoryPlayerBattle)) {
            return;
        }

        InventoryPlayer inventory = (InventoryPlayer) (Object) this;
        for (int slot = IInventoryPlayerBattle.OFFSET;
                slot < IInventoryPlayerBattle.OFFSET + IInventoryPlayerBattle.EXTRA_INV_SIZE;
                slot++) {
            // Backhand passes the same object Battlegear just stored in its extended array.
            // Keep that stack private regardless of mixin injector ordering; otherwise
            // Backhand's post-readFromNBT import duplicates it into the normal inventory.
            if (inventory.getStackInSlot(slot) == stack) {
                cir.setReturnValue(Boolean.TRUE);
                return;
            }
        }
    }
}
