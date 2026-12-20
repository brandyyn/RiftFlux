package com.voidsrift.riftflux.mixin.late.witchery;

import com.voidsrift.riftflux.client.ScaledResolutionCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Eliminates Witchery PlayerRender.onRenderTick's per-frame ScaledResolution allocation by
 * reusing RiftFlux's ScaledResolutionCache when display/GUI settings are unchanged.
 */
@Pseudo
@Mixin(targets = "com.emoniph.witchery.client.PlayerRender", remap = false)
public abstract class MixinWitcheryPlayerRender_CacheScaledResolution {

    @Redirect(
            method = "onRenderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At(
                    value = "NEW",
                    target = "(Lnet/minecraft/client/Minecraft;II)Lnet/minecraft/client/gui/ScaledResolution;"
            ),
            require = 0
    )
    private ScaledResolution riftflux$cacheScaledResolution(Minecraft mc, int width, int height) {
        return ScaledResolutionCache.get(mc, width, height);
    }
}
