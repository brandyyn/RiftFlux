package com.voidsrift.riftflux.mixin.early.dualhotbar;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.dualhotbar.PickupInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Empty-slot choice for ground pickups; see {@link MixinEntityItem_InventoryFirst} for the two passes.
 */
@Mixin(InventoryPlayer.class)
public abstract class MixinInventoryPlayer_InventoryFirst implements PickupInventory {
    @Shadow public ItemStack[] mainInventory;
    @Shadow public EntityPlayer player;
    @Unique private ItemStack riftflux$groundPickup;

    /** Vanilla hotbar size: slots 0-8. */
    @Unique private static final int RIFTFLUX$HOTBAR_SLOTS = 9;
    /**
     * Vanilla main inventory size. Slots past it belong to other mods: Backhand appends its offhand slot at index 36
     * and decides in getFirstEmptyStack itself whether pickups may use it.
     */
    @Unique private static final int RIFTFLUX$VANILLA_MAIN_SLOTS = 36;

    @Override
    public ItemStack riftflux$swapPickup(ItemStack stack) {
        ItemStack previous = riftflux$groundPickup;
        riftflux$groundPickup = stack;
        return previous;
    }

    @Override
    public boolean riftflux$hasEmptyHotbarSlot() {
        ItemStack[] slots = mainInventory;
        int end = Math.min(slots.length, RIFTFLUX$HOTBAR_SLOTS);
        for (int slot = 0; slot < end; slot++) {
            if (slots[slot] == null) return true;
        }
        return false;
    }

    /**
     * First pickup pass: only slots 9-35 (upper DualHotbar row, then the main inventory) count as empty, each checked
     * once, so the hotbar stays free until Satchels and the rucksack, which fill their empty slots after this call
     * returns, are full too. When CreativeKeepsUnstoredItems is off, creative players keep vanilla's rule that an item
     * with no free slot is consumed, so for them the hotbar is searched in the same pass. Damaged items request an
     * empty slot directly; other items go through storePartialItemStack.
     */
    @WrapOperation(method = {"addItemStackToInventory", "storePartialItemStack"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getFirstEmptyStack()I"),
            require = 2)
    private int riftflux$preferInventory(InventoryPlayer inventory, Operation<Integer> original, ItemStack stack) {
        if (stack != riftflux$groundPickup) return original.call(inventory);
        ItemStack[] slots = mainInventory;
        int end = Math.min(slots.length, RIFTFLUX$VANILLA_MAIN_SLOTS);
        for (int slot = RIFTFLUX$HOTBAR_SLOTS; slot < end; slot++) {
            if (slots[slot] == null) return slot;
        }
        if (!player.capabilities.isCreativeMode || ModConfig.creativeKeepsUnstoredItems) return -1;
        int hotbar = Math.min(end, RIFTFLUX$HOTBAR_SLOTS);
        for (int slot = 0; slot < hotbar; slot++) {
            if (slots[slot] == null) return slot;
        }
        return original.call(inventory);
    }
}
