package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PickupStarClientTracker;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Client: slot changes from the player's own clicks (the server does not send these back), compared before and
 * after each click. A stack that grew this way gains a star like any other growth (ItemPickupStarOnStackIncrease),
 * and a slot whose stack was replaced loses its star.
 */
@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP_PickupStar {
    @Unique
    private boolean riftflux$capturing;
    @Unique
    private Item[] riftflux$items = new Item[0];
    @Unique
    private int[] riftflux$metas = new int[0];
    @Unique
    private int[] riftflux$sizes = new int[0];

    @Inject(method = "windowClick(IIIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"))
    private void riftflux$beforeClick(int windowId, int slot, int button, int mode, EntityPlayer player,
                                      CallbackInfoReturnable<ItemStack> cir) {
        // No snapshot when no slot change can add a star (see PickupStarClientTracker.tracksSlotChanges).
        this.riftflux$capturing = PickupStarClientTracker.tracksSlotChanges();
        if (!this.riftflux$capturing) {
            return;
        }
        List<?> slots = player.openContainer.inventorySlots;
        int count = slots.size();
        if (this.riftflux$items.length < count) {
            this.riftflux$items = new Item[count];
            this.riftflux$metas = new int[count];
            this.riftflux$sizes = new int[count];
        }
        for (int i = 0; i < count; i++) {
            ItemStack stack = ((Slot) slots.get(i)).getStack();
            this.riftflux$items[i] = stack == null ? null : stack.getItem();
            this.riftflux$metas[i] = stack == null ? 0 : stack.getItemDamage();
            this.riftflux$sizes[i] = stack == null ? 0 : stack.stackSize;
        }
    }

    @Inject(method = "windowClick(IIIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("RETURN"))
    private void riftflux$afterClick(int windowId, int slot, int button, int mode, EntityPlayer player,
                                     CallbackInfoReturnable<ItemStack> cir) {
        if (!this.riftflux$capturing) {
            return;
        }
        this.riftflux$capturing = false;
        Container container = player.openContainer;
        List<?> slots = container.inventorySlots;
        int count = Math.min(slots.size(), this.riftflux$items.length);
        for (int i = 0; i < count; i++) {
            Slot changed = (Slot) slots.get(i);
            ItemStack stack = changed.getStack();
            Item item = stack == null ? null : stack.getItem();
            int size = stack == null ? 0 : stack.stackSize;
            int meta = stack == null ? 0 : stack.getItemDamage();
            if (item != this.riftflux$items[i] || size != this.riftflux$sizes[i] || meta != this.riftflux$metas[i]) {
                PickupStarClientTracker.onSlotChanged(
                        changed, this.riftflux$items[i], this.riftflux$metas[i], this.riftflux$sizes[i]);
            }
        }
    }
}
