package com.voidsrift.riftflux.mixin.early.baubles;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.baubles.RiftFluxBaubleSlot;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.creativetab.CreativeTabs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Places the real Baubles slots correctly when Creative wraps the player inventory. */
@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative_BaublesSlots {
    @Unique
    private int rf$lastBaubleLayoutVersion = Integer.MIN_VALUE;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void rf$layoutBaubleSlots(CallbackInfo ci) {
        rf$layoutCreativeBaubleSlots();
    }

    @Inject(method = "setCurrentCreativeTab(Lnet/minecraft/creativetab/CreativeTabs;)V", at = @At("RETURN"))
    private void rf$layoutAfterTabChange(CreativeTabs tab, CallbackInfo ci) {
        rf$layoutCreativeBaubleSlots();
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("HEAD"))
    private void rf$refreshBaubleSlotLayout(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (rf$lastBaubleLayoutVersion != BaublesInventoryLayout.getSlotLayoutVersion()) {
            rf$layoutCreativeBaubleSlots();
        }
    }

    @Unique
    private void rf$layoutCreativeBaubleSlots() {
        if (!ModConfig.baublesSlotsInInventoryEnabled) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        GuiContainerCreative gui = (GuiContainerCreative) (Object) this;
        if (player == null || player.inventoryContainer == null || gui.inventorySlots == null
                || gui.inventorySlots.inventorySlots == null) {
            return;
        }

        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (slotCount <= 0) {
            rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
            return;
        }

        GuiContainerAccessor guiAccessor = (GuiContainerAccessor) (Object) gui;
        int columns = BaublesInventoryLayout.getColumns(slotCount);
        int actualRows = Math.max(1, (slotCount + columns - 1) / columns);
        int rowOffset = BaublesInventoryLayout.getRowOffset(slotCount);
        // Creative's panel is centered. Bottom-aligning against screen puts
        // this grid over the in-game hotbar, so anchor it below panel instead.
        int actualTop = guiAccessor.getGuiTop() + guiAccessor.getYSize() + 4
                - ModConfig.baublesSlotsY;
        int availableBottom = gui.height - 22;
        if (actualTop + actualRows * 18 > availableBottom) {
            actualTop = availableBottom - actualRows * 18;
        }
        int gridTop = actualTop - rowOffset * 18;
        int guiCenterOffset = Math.max(0, (guiAccessor.getXSize() - 176) / 2);

        List creativeSlots = gui.inventorySlots.inventorySlots;
        int order = 0;
        for (int displayedIndex = 0; displayedIndex < creativeSlots.size(); displayedIndex++) {
            Object creativeValue = creativeSlots.get(displayedIndex);
            if (!(creativeValue instanceof Slot)
                    || rf$getSourceBaubleSlot(gui, (Slot) creativeValue, displayedIndex) == null) {
                continue;
            }
            Slot creativeSlot = (Slot) creativeValue;
            creativeSlot.xDisplayPosition = BaublesInventoryLayout.getSlotX(order, slotCount) + guiCenterOffset;
            creativeSlot.yDisplayPosition = gridTop - guiAccessor.getGuiTop()
                    + (rowOffset + order / columns) * 18;
            order++;
            if (order >= slotCount) {
                break;
            }
        }
        rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
    }

    /**
     * Creative's inventory tab replaces every source Slot with a private
     * CreativeSlot wrapper.  The wrapper is still backed by the real source
     * slot, but is no longer an instanceof RiftFluxBaubleSlot.  Resolve it by
     * the source-container index so the visible copy receives the same layout
     * as the other Creative tabs.
     */
    @Unique
    private RiftFluxBaubleSlot rf$getSourceBaubleSlot(GuiContainerCreative gui,
                                                       Slot displayed, int displayedIndex) {
        if (displayed instanceof RiftFluxBaubleSlot) {
            return (RiftFluxBaubleSlot) displayed;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.inventoryContainer == null
                || displayedIndex < 0
                || displayedIndex >= player.inventoryContainer.inventorySlots.size()) {
            return null;
        }
        Object source = player.inventoryContainer.inventorySlots.get(displayedIndex);
        return source instanceof RiftFluxBaubleSlot
                ? (RiftFluxBaubleSlot) source : null;
    }
}
