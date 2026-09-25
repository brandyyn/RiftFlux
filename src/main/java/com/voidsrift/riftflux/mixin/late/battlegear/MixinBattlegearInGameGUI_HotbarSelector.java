package com.voidsrift.riftflux.mixin.late.battlegear;

import com.voidsrift.riftflux.dualhotbar.HotbarSelectorRenderer;
import mods.battlegear2.client.gui.BattlegearInGameGUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Uses RiftFlux's selector for Battlegear's selected weapon and quiver slots. */
@Pseudo
@Mixin(targets = "mods.battlegear2.client.gui.BattlegearInGameGUI", remap = false)
public abstract class MixinBattlegearInGameGUI_HotbarSelector {

    @Redirect(
            method = {"renderBattleSlots", "renderQuiverBar"},
            at = @At(
                    value = "INVOKE",
                    target = "Lmods/battlegear2/client/gui/BattlegearInGameGUI;func_73729_b(IIIIII)V"
            )
    )
    private void riftflux$drawCustomBattlegearSelector(
            BattlegearInGameGUI instance, int x, int y, int textureX, int textureY, int width, int height) {
        if (textureX == 0 && textureY == 22 && width == 24 && height == 22) {
            HotbarSelectorRenderer.draw(x, y);
            return;
        }
        instance.drawTexturedModalRect(x, y, textureX, textureY, width, height);
    }
}
