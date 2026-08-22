package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.event.KeyHandler;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes Baubles Expanded's alternate-inventory key when slots live in vanilla inventory. */
@Mixin(value = KeyHandler.class, remap = false)
public abstract class MixinKeyHandler_DisableBaublesGuiKey {
    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/client/registry/ClientRegistry;registerKeyBinding(Lnet/minecraft/client/settings/KeyBinding;)V"
            )
    )
    private void rf$skipBaublesKeyRegistration(KeyBinding keyBinding) {
        if (!ModConfig.baublesSlotsInInventoryEnabled) {
            cpw.mods.fml.client.registry.ClientRegistry.registerKeyBinding(keyBinding);
        }
    }

    @Inject(method = "onKeyEvent", at = @At("HEAD"), cancellable = true)
    private void rf$disableBaublesKey(CallbackInfo ci) {
        if (ModConfig.baublesSlotsInInventoryEnabled) {
            ci.cancel();
        }
    }
}
