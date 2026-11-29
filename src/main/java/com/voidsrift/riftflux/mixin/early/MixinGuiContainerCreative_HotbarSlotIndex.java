package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.baubles.AppendedInventorySlots;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Creative item tabs map a hotbar click to a C10 slot as {@code slotNumber - size() + 9 + 36}.
 * Appended Baubles/Battlegear slots enlarge {@code size()}, so the server received a wrong slot
 * and the client kept a ghost item (issue #119).
 */
@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative_HotbarSlotIndex extends GuiContainer {
    // inventorySlots is inherited from GuiContainer; @Shadow cannot target an inherited field.
    private MixinGuiContainerCreative_HotbarSlotIndex(Container container) {
        super(container);
    }

    // The earlier clear-inventory loop gets its list through Container#getInventory.
    // The hotbar calculation reads Container.inventorySlots directly.
    @ModifyExpressionValue(method = "handleMouseClick",
            slice = @Slice(from = @At(value = "FIELD",
                    target = "Lnet/minecraft/inventory/Container;inventorySlots:Ljava/util/List;")),
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"), require = 1, allow = 1)
    private int riftflux$hotbarEnd(int original) {
        return original - AppendedInventorySlots.count(this.inventorySlots);
    }
}
