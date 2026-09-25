package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public abstract class MixinNetHandlerPlayClient_WindowItemsClamp {

    @Shadow
    private net.minecraft.client.Minecraft gameController;

    private static final java.lang.reflect.Field ITEM_STACKS_FIELD = findItemStacksField();
    private static final java.lang.reflect.Field SET_SLOT_STACK_FIELD = findSetSlotStackField();

    @Inject(method = "func_147241_a", at = @At("HEAD"))
    private void riftflux$clampWindowItems(S30PacketWindowItems packet, CallbackInfo ci) {
        if (packet == null || this.gameController == null) {
            return;
        }
        Container container = this.gameController.thePlayer != null
                ? this.gameController.thePlayer.openContainer
                : null;
        if (container == null || container.inventorySlots == null) {
            return;
        }
        ItemStack[] stacks = getItemStacks(packet);
        if (stacks == null) {
            return;
        }
        boolean changed = sanitizeStacks(stacks);
        // Backhand's window synchronisation hook indexes the packet with its
        // extended offhand slot, or with currentItem while Battlegear has a
        // weapon-set slot selected. Those indices are valid inventory
        // indices, but they are not necessarily present in this window's
        // compact packet array (normally only 108 entries). Keep enough
        // trailing entries for Backhand before it performs that access.
        // Do not expand to client container size: RiftFlux appends six
        // client-side WeaponSlots to chest windows, and null padding would
        // overwrite the real Battlegear inventory when vanilla applies packet
        // entries.
        EntityPlayer player = this.gameController.thePlayer;
        int required = getBackhandPacketLength(player);
        if (stacks.length < required) {
            ItemStack[] expanded = new ItemStack[required];
            System.arraycopy(stacks, 0, expanded, 0, stacks.length);
            stacks = expanded;
            changed = true;
        }
        int max = Math.max(container.inventorySlots.size(), required);
        if (stacks.length > max) {
            ItemStack[] trimmed = new ItemStack[max];
            System.arraycopy(stacks, 0, trimmed, 0, max);
            stacks = trimmed;
            changed = true;
        }
        if (changed) {
            setItemStacks(packet, stacks);
        }
    }

    private static int getBackhandPacketLength(EntityPlayer player) {
        if (!BackhandCompat.isAvailable() || player == null || player.inventory == null
                || player.inventory.mainInventory == null) {
            return 0;
        }

        int required = 0;
        if (BattlegearCompat.isBattlemode(player)) {
            int currentSlot = player.inventory.mainInventory.length - 1 + player.inventory.currentItem;
            if (currentSlot >= 0 && currentSlot < Integer.MAX_VALUE - 1) {
                required = currentSlot + 1;
            }
        }

        int offhandSlot = BackhandCompat.getOffhandSlot(player);
        if ((BackhandCompat.isOffhandItemInUse(player) || BattlegearCompat.isBattlemode(player))
                && offhandSlot >= 0
                && offhandSlot < Integer.MAX_VALUE - InventoryPlayer.getHotbarSize() - 1) {
            required = Math.max(required, offhandSlot + InventoryPlayer.getHotbarSize() + 1);
        }
        return required;
    }

    @Inject(method = {"handleSetSlot", "func_147266_a"}, at = @At("HEAD"))
    private void riftflux$sanitizeSetSlot(S2FPacketSetSlot packet, CallbackInfo ci) {
        if (packet == null) {
            return;
        }
        ItemStack stack = getSetSlotStack(packet);
        if (isInvalidStack(stack)) {
            setSetSlotStack(packet, null);
        }
    }

    private static ItemStack[] getItemStacks(S30PacketWindowItems packet) {
        if (ITEM_STACKS_FIELD == null) {
            return null;
        }
        try {
            return (ItemStack[]) ITEM_STACKS_FIELD.get(packet);
        } catch (IllegalAccessException ignored) {
            return null;
        }
    }

    private static void setItemStacks(S30PacketWindowItems packet, ItemStack[] stacks) {
        if (ITEM_STACKS_FIELD == null) {
            return;
        }
        try {
            ITEM_STACKS_FIELD.set(packet, stacks);
        } catch (IllegalAccessException ignored) {
        }
    }

    private static boolean sanitizeStacks(ItemStack[] stacks) {
        boolean changed = false;
        for (int i = 0; i < stacks.length; i++) {
            if (isInvalidStack(stacks[i])) {
                stacks[i] = null;
                changed = true;
            }
        }
        return changed;
    }

    private static boolean isInvalidStack(ItemStack stack) {
        return stack != null && stack.getItem() == null;
    }

    private static ItemStack getSetSlotStack(S2FPacketSetSlot packet) {
        if (SET_SLOT_STACK_FIELD == null) {
            return null;
        }
        try {
            return (ItemStack) SET_SLOT_STACK_FIELD.get(packet);
        } catch (IllegalAccessException ignored) {
            return null;
        }
    }

    private static void setSetSlotStack(S2FPacketSetSlot packet, ItemStack stack) {
        if (SET_SLOT_STACK_FIELD == null) {
            return;
        }
        try {
            SET_SLOT_STACK_FIELD.set(packet, stack);
        } catch (IllegalAccessException ignored) {
        }
    }

    private static java.lang.reflect.Field findItemStacksField() {
        try {
            for (java.lang.reflect.Field field : S30PacketWindowItems.class.getDeclaredFields()) {
                if (field.getType().isArray()
                        && ItemStack.class.equals(field.getType().getComponentType())) {
                    field.setAccessible(true);
                    return field;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static java.lang.reflect.Field findSetSlotStackField() {
        try {
            for (java.lang.reflect.Field field : S2FPacketSetSlot.class.getDeclaredFields()) {
                if (ItemStack.class.equals(field.getType())) {
                    field.setAccessible(true);
                    return field;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
