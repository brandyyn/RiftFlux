package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.FastASMEventHandler;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.eventhandler.ASMEventHandler;
import cpw.mods.fml.common.eventhandler.IEventListener;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.lang.reflect.Method;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caches SubscribeEvent.receiveCanceled() as a boolean field so canceled events never invoke
 * Java's annotation dynamic proxy, and exposes the underlying generated handler for flat dispatch.
 */
@Mixin(value = ASMEventHandler.class, remap = false)
public abstract class MixinASMEventHandler_FastDispatch implements FastASMEventHandler {
    @Shadow
    private IEventListener handler;

    @Shadow
    private SubscribeEvent subInfo;

    @Shadow
    private static boolean GETCONTEXT;

    @Unique
    private boolean riftflux$receiveCanceled;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$cacheReceiveCanceled(Object target, Method method, ModContainer owner, CallbackInfo ci) {
        this.riftflux$receiveCanceled = this.subInfo != null && this.subInfo.receiveCanceled();
    }

    @Redirect(
            method = "invoke(Lcpw/mods/fml/common/eventhandler/Event;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/common/eventhandler/SubscribeEvent;receiveCanceled()Z"
            ),
            require = 1
    )
    private boolean riftflux$useCachedReceiveCanceled(SubscribeEvent annotation) {
        return this.riftflux$receiveCanceled;
    }

    @Override
    public IEventListener riftflux$getDirectHandler() {
        return GETCONTEXT ? null : this.handler;
    }

    @Override
    public boolean riftflux$receiveCanceled() {
        return this.riftflux$receiveCanceled;
    }
}
