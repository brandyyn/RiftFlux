package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.inventory.GuiInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * GuiInventory.initGui and updateScreen replace themselves with GuiContainerCreative whenever the player is in
 * creative. Reporting survival there keeps the player's ordinary inventory screen (and subclasses such as Satchels'
 * GuiSatchelsInventory, which call super) in every game mode. Its slot clicks go through the player's server-side
 * inventory container like in survival, instead of the creative screen's client-authoritative slot packets.
 * Registered only on the client when CreativeUsesSurvivalInventory is enabled.
 */
@Mixin(GuiInventory.class)
public abstract class MixinGuiInventory_CreativeUsesSurvival {
    @ModifyExpressionValue(method = {"initGui", "updateScreen"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;isInCreativeMode()Z"),
            require = 2)
    private boolean riftflux$survivalScreen(boolean creative) {
        return false;
    }
}
