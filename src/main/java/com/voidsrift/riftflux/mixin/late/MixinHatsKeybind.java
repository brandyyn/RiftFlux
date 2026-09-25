package com.voidsrift.riftflux.mixin.late;

import com.voidsrift.riftflux.compat.hats.HatsKeybinds;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = hats.client.core.TickHandlerClient.class, remap = false)
public abstract class MixinHatsKeybind {

    @Shadow
    public boolean hasScreen;

    @Inject(method = "worldTick", at = @At("RETURN"))
    private void riftflux$handleHatsKeybind(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        HatsKeybinds.ensureRegistered();

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        if (mc.currentScreen != null || this.hasScreen) {
            return;
        }
        if (!HatsKeybinds.isOpenGuiPressed()) {
            return;
        }

        HatsKeybinds.openGui();
    }
}
