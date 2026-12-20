package com.voidsrift.riftflux.mixin.early.dualhotbar;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.dualhotbar.PickupInventory;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Ground pickups fill the hotbar last. Pass 1 runs addItemStackToInventory with the hotbar's empty slots hidden:
 * existing stacks merge everywhere as usual (Satchels and rucksack merges at HEAD, vanilla merges including the
 * hotbar), new stacks go to slots 9-35, then Satchels and the rucksack fill their empty slots at RETURN. Only when
 * something is left and a hotbar slot is free does pass 2 run the unmodified call, which can only land in the hotbar
 * (or Backhand's offhand, under Backhand's own rule). A player whose inventory is full therefore pays for one call,
 * as in vanilla, plus a nine-slot null check.
 */
@Mixin(EntityItem.class)
public abstract class MixinEntityItem_InventoryFirst {
    @WrapOperation(method = "onCollideWithPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;addItemStackToInventory(Lnet/minecraft/item/ItemStack;)Z"),
            require = 1)
    private boolean riftflux$insertPickup(InventoryPlayer inventory, ItemStack stack, Operation<Boolean> original) {
        PickupInventory pickups = (PickupInventory) inventory;
        ItemStack previous = pickups.riftflux$swapPickup(stack);
        boolean stored;
        try {
            stored = original.call(inventory, stack);
        } finally {
            pickups.riftflux$swapPickup(previous);
        }
        if (stack.stackSize > 0 && pickups.riftflux$hasEmptyHotbarSlot()) {
            stored |= original.call(inventory, stack);
        }
        return stored;
    }
}
