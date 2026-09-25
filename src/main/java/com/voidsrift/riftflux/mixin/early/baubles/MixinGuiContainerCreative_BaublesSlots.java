package com.voidsrift.riftflux.mixin.early.baubles;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.baubles.CreativeBaubleSlotResolver;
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
        int screenWidth = gui.width;
        int screenHeight = gui.height;
        int guiLeft = guiAccessor.getGuiLeft();
        int guiTop = guiAccessor.getGuiTop();

        List creativeSlots = gui.inventorySlots.inventorySlots;
        int order = 0;
        for (int displayedIndex = 0; displayedIndex < creativeSlots.size(); displayedIndex++) {
            Object creativeValue = creativeSlots.get(displayedIndex);
            if (!(creativeValue instanceof Slot)
                    || CreativeBaubleSlotResolver.resolve((Slot) creativeValue) == null) {
                continue;
            }
            Slot creativeSlot = (Slot) creativeValue;
            // Creative's panel is only a wrapper. Use the exact survival
            // GuiInventory screen coordinates for every Baubles slot.
            creativeSlot.xDisplayPosition = BaublesInventoryLayout.getSlotXOnScreen(
                    screenWidth, order, slotCount) - guiLeft;
            creativeSlot.yDisplayPosition = BaublesInventoryLayout.getSlotYOnScreen(
                    screenWidth, screenHeight, order, slotCount) - guiTop;
            order++;
            if (order >= slotCount) {
                break;
            }
        }
        rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
    }
}
