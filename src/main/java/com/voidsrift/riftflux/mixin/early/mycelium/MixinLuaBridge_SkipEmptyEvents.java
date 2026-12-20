package com.voidsrift.riftflux.mixin.early.mycelium;

import java.util.ArrayList;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips class-name resolution and HashMap lookups on every Forge EventBus.post when no
 * Mycelium Lua event listeners are registered.
 */
@Pseudo
@Mixin(targets = "cn.tesseract.mycelium.lua.LuaBridge", remap = false)
public abstract class MixinLuaBridge_SkipEmptyEvents {
    @Shadow
    public static Map<String, ArrayList<?>> eventList;

    @Inject(method = "callLuaEvent(Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$skipEmptyObjectEvent(Object event, CallbackInfo ci) {
        if (eventList == null || eventList.isEmpty()) {
            ci.cancel();
        }
    }

    @Inject(method = "callLuaEvent(Ljava/lang/String;Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$skipEmptyNamedEvent(String name, Object event, CallbackInfo ci) {
        if (eventList == null || eventList.isEmpty()) {
            ci.cancel();
        }
    }
}
