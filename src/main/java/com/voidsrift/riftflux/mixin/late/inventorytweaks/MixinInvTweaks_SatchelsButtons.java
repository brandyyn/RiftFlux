package com.voidsrift.riftflux.mixin.late.inventorytweaks;

import java.util.List;
import makamys.satchels.inventory.ContainerPlayerExtended;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Omits Satchels' chest-sort buttons at creation while retaining the settings button. */
@Mixin(targets = "invtweaks.InvTweaks", remap = false)
public abstract class MixinInvTweaks_SatchelsButtons {
    @Redirect(method = "handleGUILayout", at = @At(value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean rf$omitChestSortButton(List buttons, Object button, GuiContainer gui) {
        if (gui.inventorySlots instanceof ContainerPlayerExtended && button instanceof GuiButton) {
            int id = ((GuiButton) button).id;
            if (id > 54696386 && id < 54696390) {
                return false;
            }
        }
        return buttons.add(button);
    }
}
