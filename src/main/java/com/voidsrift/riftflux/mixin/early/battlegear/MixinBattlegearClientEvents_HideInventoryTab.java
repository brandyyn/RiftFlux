package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import mods.battlegear2.client.BattlegearClientEvents;
import mods.battlegear2.client.gui.controls.GuiBGInventoryButton;
import mods.battlegear2.client.gui.controls.GuiPlaceableButton;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.List;

/** Removes Battlegear's inventory tab after its GUI event handler inserts it. */
@Pseudo
@Mixin(value = BattlegearClientEvents.class, remap = false)
public abstract class MixinBattlegearClientEvents_HideInventoryTab {
    @Inject(method = "postInitGui", at = @At("RETURN"), remap = false)
    private void rf$hideBattlegearInventoryTab(
            GuiScreenEvent.InitGuiEvent.Post event,
            CallbackInfo ci
    ) {
        if (!ModConfig.battlegearSlotsInInventoryEnabled
                || !ModConfig.battlegearHideInventoryTab
                || event == null
                || event.buttonList == null) {
            return;
        }

        List<GuiButton> buttons = event.buttonList;
        boolean removed = false;
        for (Iterator<GuiButton> iterator = buttons.iterator(); iterator.hasNext();) {
            if (iterator.next() instanceof GuiBGInventoryButton) {
                iterator.remove();
                removed = true;
            }
        }
        if (!removed || !(event.gui instanceof InventoryEffectRenderer)) {
            return;
        }

        int guiLeft = BattlegearClientEvents.guessGuiLeft((InventoryEffectRenderer) event.gui) - 30;
        int guiTop = BattlegearClientEvents.guessGuiTop(event.gui);
        int count = 0;
        for (GuiButton button : buttons) {
            if (button instanceof GuiPlaceableButton) {
                ((GuiPlaceableButton) button).place(count++, guiLeft, guiTop);
            }
        }
    }
}
