package com.voidsrift.riftflux.mixin.early.backhand;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.voidsrift.riftflux.mixin.accessor.GuiContainerCreativeSlotAccessor;

import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.Container;

/** Hides Backhand's wrapped slot from Creative's player-inventory grid. */
@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative_BackhandSlot {

    @Inject(method = "setCurrentCreativeTab", at = @At("RETURN"))
    private void rf$hideBackhandCreativeSlot(CreativeTabs tab, CallbackInfo ci) {
        // inventorySlots is declared by GuiContainer, the superclass of the
        // mixin target. Read the public inherited field directly; shadowing it
        // on GuiContainerCreative fails Mixin's exact-field lookup at runtime.
        GuiContainerCreative gui = (GuiContainerCreative) (Object) this;
        Container container = gui.inventorySlots;
        if (container == null || container.inventorySlots == null) {
            return;
        }
        List slots = container.inventorySlots;
        for (Object value : slots) {
            if (!(value instanceof Slot) || !(value instanceof GuiContainerCreativeSlotAccessor)) {
                continue;
            }
            Slot source = ((GuiContainerCreativeSlotAccessor) value).getSourceSlot();
            if (source != null && "xonin.backhand.api.core.BackhandSlot".equals(source.getClass().getName())) {
                Slot displayed = (Slot) value;
                displayed.xDisplayPosition = -2000;
                displayed.yDisplayPosition = -2000;
            }
        }
    }
}
