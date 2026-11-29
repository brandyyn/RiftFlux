package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.AngelicaMipmapOptions;
import me.jellysquid.mods.sodium.client.gui.options.OptionPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {
        "me.jellysquid.mods.sodium.client.gui.SodiumGameOptionPages"
}, remap = false)
public abstract class MixinSodiumGameOptionPages_DisableMipmapping {
    @Inject(method = "quality", at = @At("RETURN"), cancellable = true)
    private static void riftflux$removeMipmapControl(CallbackInfoReturnable<OptionPage> cir) {
        cir.setReturnValue(AngelicaMipmapOptions.removeMipmapControl(cir.getReturnValue()));
    }
}
