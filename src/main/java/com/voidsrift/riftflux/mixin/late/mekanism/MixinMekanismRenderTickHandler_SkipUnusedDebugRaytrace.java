package com.voidsrift.riftflux.mixin.late.mekanism;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Skips Mekanism's unconditional 40-block world raytrace on every RenderTickEvent.END when
 * MekanismAPI.debug is disabled (or the debug HUD overlay is hidden). The raytrace result is
 * exclusively consumed inside that debug overlay branch.
 */
@Pseudo
@Mixin(targets = "mekanism.client.render.RenderTickHandler", remap = false)
public abstract class MixinMekanismRenderTickHandler_SkipUnusedDebugRaytrace {
    @Unique
    private static final MethodHandle RIFTFLUX_MEKANISM_DEBUG_GETTER = riftflux$resolveDebugGetter();

    @Shadow
    public Minecraft mc;

    @Unique
    private static MethodHandle riftflux$resolveDebugGetter() {
        try {
            Class<?> api = Class.forName("mekanism.api.MekanismAPI");
            return MethodHandles.publicLookup().findStaticGetter(api, "debug", boolean.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @WrapOperation(
            method = "tickEnd(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayer;rayTrace(DF)Lnet/minecraft/util/MovingObjectPosition;",
                    remap = true
            ),
            require = 1
    )
    private MovingObjectPosition riftflux$skipDebugRaytraceWhenOff(
            EntityPlayer player,
            double distance,
            float partialTicks,
            Operation<MovingObjectPosition> original
    ) {
        if (RIFTFLUX_MEKANISM_DEBUG_GETTER != null) {
            try {
                boolean debug = (boolean) RIFTFLUX_MEKANISM_DEBUG_GETTER.invokeExact();
                if (!debug || this.mc == null || this.mc.currentScreen != null || this.mc.gameSettings.showDebugInfo) {
                    return null;
                }
            } catch (Throwable ignored) {
                // Fall through to original if the optional field handle fails.
            }
        }
        return original.call(player, distance, partialTicks);
    }
}
