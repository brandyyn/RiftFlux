package com.voidsrift.riftflux.mixin.late.mousetweaks;

import com.voidsrift.riftflux.baubles.RiftFluxBaubleSlot;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Mouse Tweaks' wheel transfer assumes the last 36 container slots are the
 * player's main inventory. RiftFlux appends Baubles slots and Battlegear
 * weapon slots after that range, which made them the first wheel targets.
 * Report the vanilla-container slot count without that appended tail.
 */
@Pseudo
@Mixin(targets = "yalter.mousetweaks.handlers.ContainerContext", remap = false)
public abstract class MixinMouseTweaksContainerContext_AppendedSlotTail {
    // Mouse Tweaks 2.5+: ordinal 0 is the Constants.MINECRAFT branch; mod-API containers report
    // their own counts through ModCompatibility and are left untouched.
    // Integer boxing: fixed CallbackInfoReturnable type for an int return.
    @Inject(method = "getSlotCount", at = @At(value = "RETURN", ordinal = 0),
            cancellable = true, remap = false, require = 1)
    private void riftflux$excludeAppendedSlots(GuiScreen gui, CallbackInfoReturnable<Integer> cir) {
        if (!(gui instanceof GuiContainer) || ((GuiContainer) gui).inventorySlots == null) {
            return;
        }
        List slots = ((GuiContainer) gui).inventorySlots.inventorySlots;
        int count = cir.getReturnValueI();
        if (count != slots.size()) {
            return;
        }
        int end = count;
        while (end > 0 && riftflux$isAppendedSlot(slots.get(end - 1))) {
            --end;
        }
        if (end != count) {
            cir.setReturnValue(end);
        }
    }

    /** Baubles slots, or player-inventory slots beyond main+armour (Battlegear's 150+ range). */
    private static boolean riftflux$isAppendedSlot(Object value) {
        if (value instanceof RiftFluxBaubleSlot) {
            return true;
        }
        if (!(value instanceof Slot)) {
            return false;
        }
        Slot slot = (Slot) value;
        return slot.inventory instanceof InventoryPlayer && slot.getSlotIndex() >= 40;
    }
}
