package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.baubles.AppendedInventorySlots;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shift-click clearing treats the last nine slots as the hotbar; keep that range on the real hotbar. */
@Mixin(targets = "net.minecraft.client.gui.inventory.GuiContainerCreative$ContainerCreative")
public abstract class MixinContainerCreative_HotbarSlotIndex extends Container {

    // Both List.size() calls in transferStackInSlot are the hotbar range bounds.
    @ModifyExpressionValue(method = "transferStackInSlot", at = @At(value = "INVOKE",
            target = "Ljava/util/List;size()I"), require = 2)
    private int riftflux$hotbarEnd(int original) {
        return original - AppendedInventorySlots.count(this);
    }
}
