package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.container.SlotBauble;
import com.voidsrift.riftflux.baubles.BaublesInventoryBridge;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Adds the real Baubles Expanded slots to the vanilla player container. */
@Mixin(ContainerPlayer.class)
public abstract class MixinContainerPlayer_BaublesSlots extends Container {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rf$addBaubleSlots(InventoryPlayer inventory, boolean localWorld, EntityPlayer player, CallbackInfo ci) {
        BaublesInventoryBridge.install(this, player);
    }

    @Inject(
            method = "transferStackInSlot",
            at = @At("HEAD"),
            cancellable = true
    )
    private void rf$transferBaubleStack(EntityPlayer player, int slotNumber, CallbackInfoReturnable<ItemStack> cir) {
        if (!ModConfig.baublesSlotsInInventoryEnabled
                || slotNumber < 0 || slotNumber >= inventorySlots.size()) {
            return;
        }
        Slot source = (Slot) inventorySlots.get(slotNumber);
        if (source == null || !source.getHasStack()) {
            return;
        }

        ItemStack stack = source.getStack();
        if (!(source instanceof SlotBauble)) {
            return;
        }

        ItemStack original = stack.copy();
        if (!mergeItemStack(stack, 9, 45, true)) {
            return;
        }
        rf$finishTransfer(source, player, stack, original, cir);
    }

    @Unique
    private void rf$finishTransfer(Slot source, EntityPlayer player, ItemStack remaining,
            ItemStack original, CallbackInfoReturnable<ItemStack> cir) {
        if (remaining.stackSize == 0) {
            source.putStack(null);
        } else {
            source.onSlotChanged();
        }
        source.onPickupFromSlot(player, remaining);
        cir.setReturnValue(original);
    }
}
