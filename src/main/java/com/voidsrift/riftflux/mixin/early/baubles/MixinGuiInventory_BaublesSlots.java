package com.voidsrift.riftflux.mixin.early.baubles;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.baubles.RiftFluxBaubleSlot;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Places the appended Baubles slots above the NEI footer in the vanilla inventory screen. */
@Mixin(GuiInventory.class)
public abstract class MixinGuiInventory_BaublesSlots {
    @Unique
    private int rf$lastBaubleLayoutVersion = Integer.MIN_VALUE;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void rf$layoutBaubleSlots(CallbackInfo ci) {
        rf$layoutBaubleSlotsNow();
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("HEAD"))
    private void rf$refreshBaubleSlotLayout(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (rf$lastBaubleLayoutVersion != BaublesInventoryLayout.getSlotLayoutVersion()) {
            rf$layoutBaubleSlotsNow();
        }
    }

    @Unique
    private void rf$layoutBaubleSlotsNow() {
        if (!ModConfig.baublesSlotsInInventoryEnabled) {
            return;
        }
        GuiContainer gui = (GuiContainer) (Object) this;
        if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return;
        }
        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (slotCount <= 0) {
            return;
        }

        int desiredGridTop = BaublesInventoryLayout.getGridTopOnScreen(
                ((GuiScreen) (Object) this).height,
                slotCount
        );
        GuiContainerAccessor guiAccessor = (GuiContainerAccessor) (Object) this;
        int guiTop = guiAccessor.getGuiTop();
        int rowOffset = BaublesInventoryLayout.getRowOffset(slotCount);
        int desiredActualTop = desiredGridTop + rowOffset * 18;
        int minimumActualTop = guiTop + guiAccessor.getYSize() + 4;
        int actualTop = Math.max(desiredActualTop, minimumActualTop);
        int gridTop = actualTop - rowOffset * 18;
        int guiCenterOffset = Math.max(0, (guiAccessor.getXSize() - 176) / 2);
        int order = 0;
        List slots = gui.inventorySlots.inventorySlots;
        for (Object value : slots) {
            // Baubles Expanded keeps its original slots in this container
            // for compatibility.  They stay off-screen; only Rift Flux's
            // mirror slots belong in vanilla inventory layout.
            if (!(value instanceof RiftFluxBaubleSlot)) {
                continue;
            }
            if (order >= slotCount) {
                break;
            }
            Slot slot = (Slot) value;
            slot.xDisplayPosition = BaublesInventoryLayout.getSlotX(order, slotCount) + guiCenterOffset;
            slot.yDisplayPosition = gridTop - guiTop
                    + (rowOffset
                    + order / BaublesInventoryLayout.getColumns(slotCount)) * 18;
            order++;
        }
        rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
    }
}
