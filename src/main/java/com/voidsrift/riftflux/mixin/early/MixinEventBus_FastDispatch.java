package com.voidsrift.riftflux.mixin.early;

import com.google.common.base.Throwables;
import com.voidsrift.riftflux.mixinhooks.CompiledEventDispatcher;
import com.voidsrift.riftflux.mixinhooks.FastListenerList;
import com.voidsrift.riftflux.mixinhooks.FastListenerListInst;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.IEventExceptionHandler;
import cpw.mods.fml.common.eventhandler.IEventListener;
import cpw.mods.fml.common.eventhandler.ListenerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Dispatches Forge EventBus events through flattened direct handler arrays after HEAD hooks
 * (such as Mycelium's LuaBridge hook) have run, without allocating CallbackInfoReturnable or
 * boxing Boolean on every EventBus.post call. Preserves priority phases, cancellation rules,
 * custom IEventListener implementations, and exception handler reporting.
 */
@Mixin(value = EventBus.class, remap = false)
public abstract class MixinEventBus_FastDispatch {
    @Unique
    private static final IEventListener[] RIFTFLUX_EMPTY_LISTENERS = new IEventListener[0];

    @Shadow
    private IEventExceptionHandler exceptionHandler;

    @Redirect(
            method = "post(Lcpw/mods/fml/common/eventhandler/Event;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/common/eventhandler/ListenerList;getListeners(I)[Lcpw/mods/fml/common/eventhandler/IEventListener;"
            ),
            require = 1
    )
    private IEventListener[] riftflux$fastPost(ListenerList list, int id, Event event) {
        FastListenerListInst[] fastLists = ((FastListenerList) list).riftflux$getFastLists();
        if (fastLists == null || id < 0 || id >= fastLists.length) {
            return list.getListeners(id);
        }
        FastListenerListInst inst = fastLists[id];
        if (inst == null) {
            return list.getListeners(id);
        }
        IEventListener[] listeners = inst.riftflux$getFastListeners();
        if (listeners == null) {
            return list.getListeners(id);
        }
        if (listeners.length == 0) {
            return RIFTFLUX_EMPTY_LISTENERS;
        }
        CompiledEventDispatcher compiled = inst.riftflux$getOrCompileDispatcher();
        if (compiled != null) {
            if (!event.isCancelable()) {
                compiled.dispatch(event, (EventBus) (Object) this, listeners, this.exceptionHandler);
            } else {
                compiled.dispatchCancelable(event, (EventBus) (Object) this, listeners, this.exceptionHandler);
            }
            return RIFTFLUX_EMPTY_LISTENERS;
        }
        IEventListener[] direct = inst.riftflux$getDirectHandlers();
        byte[] kinds = inst.riftflux$getDirectKinds();
        if (direct == null || kinds == null || direct.length != listeners.length) {
            return listeners;
        }
        int len = direct.length;
        int index = 0;
        boolean cancelable = event.isCancelable();
        try {
            if (!cancelable) {
                for (; index < len; index++) {
                    if (kinds[index] == FastListenerListInst.KIND_PRIORITY) {
                        FastEventBusState.setPhaseFast(event, (EventPriority) direct[index]);
                    } else {
                        direct[index].invoke(event);
                    }
                }
                return RIFTFLUX_EMPTY_LISTENERS;
            }
            for (; index < len; index++) {
                byte kind = kinds[index];
                if (kind == FastListenerListInst.KIND_PRIORITY) {
                    FastEventBusState.setPhaseFast(event, (EventPriority) direct[index]);
                } else if (kind == FastListenerListInst.KIND_ASM_NORMAL) {
                    if (!event.isCanceled()) {
                        direct[index].invoke(event);
                    }
                } else {
                    direct[index].invoke(event);
                }
            }
            return RIFTFLUX_EMPTY_LISTENERS;
        } catch (Throwable throwable) {
            this.exceptionHandler.handleException((EventBus) (Object) this, event, listeners, index, throwable);
            Throwables.propagate(throwable);
            return RIFTFLUX_EMPTY_LISTENERS;
        }
    }
}
