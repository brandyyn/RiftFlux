package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.PickupStarClientTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Client: clears pickup stars when the player actually leaves an inventory screen. GuiContainer.onGuiClosed cannot be
 * used for this: inventory tab mods replace the vanilla inventory screen as it opens, which closes it, so stars were
 * cleared by opening the inventory. Switching from one container screen to another is not leaving.
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraft_PickupStarClose {
    @Shadow
    public GuiScreen currentScreen;

    @Shadow
    public EntityClientPlayerMP thePlayer;

    @Inject(method = "displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V", at = @At("HEAD"))
    private void riftflux$clearStarsWhenLeavingInventory(GuiScreen next, CallbackInfo ci) {
        if (!(this.currentScreen instanceof GuiContainer) || next instanceof GuiContainer
                || !ModConfig.enableItemPickupStar) {
            return;
        }
        GuiContainer closing = (GuiContainer) this.currentScreen;
        if (ModConfig.itemPickupStarClearOnInventoryClose && this.thePlayer != null
                && closing.inventorySlots != null && closing.inventorySlots.inventorySlots != null) {
            List<?> slots = closing.inventorySlots.inventorySlots;
            // Stops as soon as the last star is gone (usually immediately: nothing starred).
            for (int i = 0, n = slots.size(); i < n && PickupStarClientTracker.hasAnyStar(); i++) {
                PickupStarClientTracker.clear((Slot) slots.get(i), this.thePlayer);
            }
        }
        PickupStarClientTracker.onContainerClosed();
    }
}
