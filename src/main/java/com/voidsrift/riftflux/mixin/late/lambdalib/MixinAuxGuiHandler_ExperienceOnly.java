package com.voidsrift.riftflux.mixin.late.lambdalib;

import java.util.List;

import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * LambdaLib's AuxGuiHandler (AcademyCraft HUD panels) subscribes to every RenderGameOverlayEvent subtype and, for each
 * one, rewrites depth/alpha/blend state and pushes/pops the texture state, but it only draws registered panels, and
 * only for EXPERIENCE. Other events, and every event while no panel is registered, are skipped entirely, which also
 * stops it from forcing depth test, blend and alpha state onto unrelated HUD elements. LambdaLib is not on the compile
 * classpath, hence the string target.
 */
@Pseudo
@Mixin(targets = "cn.lambdalib.util.client.auxgui.AuxGuiHandler", remap = false)
public abstract class MixinAuxGuiHandler_ExperienceOnly {
    @Shadow
    private static List<?> auxGuiList;

    @Inject(method = "drawHudEvent", at = @At("HEAD"), cancellable = true)
    private void riftflux$experienceOnly(RenderGameOverlayEvent event, CallbackInfo ci) {
        if (event.type != RenderGameOverlayEvent.ElementType.EXPERIENCE || auxGuiList.isEmpty()) {
            ci.cancel();
        }
    }
}
