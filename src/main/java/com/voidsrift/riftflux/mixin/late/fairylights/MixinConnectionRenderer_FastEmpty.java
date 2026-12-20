package com.voidsrift.riftflux.mixin.late.fairylights;

import com.voidsrift.riftflux.optimization.FairyLightsFastenerIndex;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips ConnectionRenderer's per-frame Frustrum allocation, texture bind, GL lightmap/fog
 * toggles, and full loadedTileEntityList scan when no Fairy Lights fasteners are loaded.
 */
@Pseudo
@Mixin(targets = "com.pau101.fairylights.client.renderer.ConnectionRenderer", remap = false)
public abstract class MixinConnectionRenderer_FastEmpty {
    @Inject(method = "render(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipWhenNoFastenersLoaded(RenderWorldLastEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !FairyLightsFastenerIndex.hasClientFasteners(mc.theWorld)) {
            ci.cancel();
        }
    }
}
