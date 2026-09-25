package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryLayout;
import com.voidsrift.riftflux.battlegear.BattlegearSlotHelper;
import com.voidsrift.riftflux.battlegear.CreativeBattlegearSlotResolver;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps Creative's Battlegear copies at the survival inventory coordinates. */
@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative_BattlegearSlots {
    @Unique
    private int rf$lastBattlegearLayoutVersion = Integer.MIN_VALUE;
    @Unique
    private int rf$lastBaubleLayoutVersion = Integer.MIN_VALUE;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void rf$layoutCreativeBattlegearSlots(CallbackInfo ci) {
        rf$layoutCreativeBattlegearSlotsNow();
    }

    @Inject(method = "setCurrentCreativeTab(Lnet/minecraft/creativetab/CreativeTabs;)V", at = @At("RETURN"))
    private void rf$layoutAfterTabChange(CreativeTabs tab, CallbackInfo ci) {
        rf$layoutCreativeBattlegearSlotsNow();
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("HEAD"))
    private void rf$refreshCreativeBattlegearSlotLayout(int mouseX, int mouseY, float partialTicks,
                                                        CallbackInfo ci) {
        if (rf$lastBattlegearLayoutVersion != BattlegearInventoryLayout.getLayoutVersion()
                || rf$lastBaubleLayoutVersion != BaublesInventoryLayout.getSlotLayoutVersion()) {
            rf$layoutCreativeBattlegearSlotsNow();
        }
    }

    @Unique
    private void rf$layoutCreativeBattlegearSlotsNow() {
        if (!ModConfig.battlegearSlotsInInventoryEnabled) {
            return;
        }
        GuiContainerCreative gui = (GuiContainerCreative) (Object) this;
        if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return;
        }
        int baubleCount = BaublesInventoryLayout.getSlotCount();
        if (baubleCount <= 0) {
            rf$lastBattlegearLayoutVersion = BattlegearInventoryLayout.getLayoutVersion();
            rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
            return;
        }
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        for (Object value : gui.inventorySlots.inventorySlots) {
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot displayed = (Slot) value;
            Slot source = CreativeBattlegearSlotResolver.resolve(displayed);
            if (source == null || !BattlegearSlotHelper.isBattlegearSlot(source)) {
                continue;
            }
            int order = BattlegearSlotHelper.getOrder(source);
            displayed.xDisplayPosition = BattlegearInventoryLayout.getSlotXOnScreen(
                    gui.width, order, baubleCount) - accessor.getGuiLeft();
            displayed.yDisplayPosition = BattlegearInventoryLayout.getSlotYOnScreen(
                    gui.width, gui.height, order, baubleCount) - accessor.getGuiTop();
        }
        rf$lastBattlegearLayoutVersion = BattlegearInventoryLayout.getLayoutVersion();
        rf$lastBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
    }
}
