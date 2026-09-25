package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryLayout;
import com.voidsrift.riftflux.battlegear.BattlegearSlotHelper;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Places Battlegear's three-by-two side slots around the Baubles panel. */
@Mixin(GuiInventory.class)
public abstract class MixinGuiInventory_BattlegearSlots {
    @Unique
    private int rf$lastBattlegearLayoutVersion = Integer.MIN_VALUE;
    @Unique
    private int rf$lastBaubleLayoutVersion = Integer.MIN_VALUE;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void rf$layoutBattlegearSlots(CallbackInfo ci) {
        rf$layoutBattlegearSlotsNow();
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("HEAD"))
    private void rf$refreshBattlegearSlotLayout(int mouseX, int mouseY, float partialTicks,
                                                CallbackInfo ci) {
        if (rf$lastBattlegearLayoutVersion != BattlegearInventoryLayout.getLayoutVersion()
                || rf$lastBaubleLayoutVersion != BaublesInventoryLayout.getSlotLayoutVersion()) {
            rf$layoutBattlegearSlotsNow();
        }
    }

    @Unique
    private void rf$layoutBattlegearSlotsNow() {
        if (!ModConfig.battlegearSlotsInInventoryEnabled) {
            return;
        }
        GuiContainer gui = (GuiContainer) (Object) this;
        if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return;
        }
        int baubleCount = BaublesInventoryLayout.getSlotCount();
        if (baubleCount <= 0) {
            rf$lastBattlegearLayoutVersion = BattlegearInventoryLayout.getLayoutVersion();
            rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
            return;
        }
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) this;
        for (Object value : gui.inventorySlots.inventorySlots) {
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) value;
            int order = BattlegearSlotHelper.getOrder(slot);
            if (order < 0) {
                continue;
            }
            slot.xDisplayPosition = BattlegearInventoryLayout.getSlotXOnScreen(
                    gui.width, order, baubleCount) - accessor.getGuiLeft();
            slot.yDisplayPosition = BattlegearInventoryLayout.getSlotYOnScreen(
                    gui.width, gui.height, order, baubleCount) - accessor.getGuiTop();
        }
        rf$lastBattlegearLayoutVersion = BattlegearInventoryLayout.getLayoutVersion();
        rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
    }
}
