package com.voidsrift.riftflux.mixin.early.geostrata;

import Reika.GeoStrata.GeoEvents;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.Method;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EventBus.class, remap = false)
public abstract class MixinEventBus_DisableArcticSpiresTick {
    @Inject(
            method = "register(Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/reflect/Method;Lcpw/mods/fml/common/ModContainer;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$skipGeoStrataArcticPlayerTick(
            Class<?> eventType,
            Object target,
            Method method,
            ModContainer owner,
            CallbackInfo ci
    ) {
        if (eventType == TickEvent.PlayerTickEvent.class
                && target != null
                && target.getClass() == GeoEvents.class) {
            ci.cancel();
        }
    }
}
