package com.voidsrift.riftflux.mixin.late.erc;

import net.minecraftforge.client.event.MouseEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "erc.handler.ERC_InputEventHandler", remap = false)
public abstract class MixinERCInputEventHandler {
    @Redirect(method = "interceptMouseInput(Lnet/minecraftforge/client/event/MouseEvent;)V",
            at = @At(value = "INVOKE", target = "Lerc/_core/ERC_Reflection;setMouseDHweel(I)V"),
            require = 1)
    private void riftflux$consumeWheelEvent(int replacementDelta, MouseEvent event) {
        // Forge skips cancelled events in the vanilla mouse loop. ERC still reads the original delta.
        if (event.dwheel != 0) {
            event.setCanceled(true);
        }
    }
}
