package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.bookpile.client.FloatingBookPilePicker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_FloatingBookPilePick {

    @Shadow
    private Minecraft mc;

    @Inject(method = "getMouseOver(F)V", at = @At("TAIL"))
    private void riftflux$pickFloatingBookPiles(float partialTicks, CallbackInfo ci) {
        FloatingBookPilePicker.pick(this.mc, partialTicks);
    }
}
