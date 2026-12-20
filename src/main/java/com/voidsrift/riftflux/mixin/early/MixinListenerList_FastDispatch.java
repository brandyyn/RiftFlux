package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.FastListenerList;
import com.voidsrift.riftflux.mixinhooks.FastListenerListInst;
import cpw.mods.fml.common.eventhandler.ListenerList;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mirrors Forge's package-private ListenerList$ListenerListInst[] array into a publicly typed
 * FastListenerListInst[] mirror during startup resizeLists() calls so EventBus.post reads it in O(1).
 */
@Mixin(value = ListenerList.class, remap = false)
public abstract class MixinListenerList_FastDispatch implements FastListenerList {
    @Unique
    private static final MethodHandle RIFTFLUX$LISTS_GETTER = riftflux$resolveListsGetter();

    @Unique
    private FastListenerListInst[] riftflux$fastLists;

    @Unique
    private static MethodHandle riftflux$resolveListsGetter() {
        try {
            Field field = ListenerList.class.getDeclaredField("lists");
            field.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(field)
                    .asType(MethodType.methodType(Object[].class, ListenerList.class));
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(method = "resizeLists(I)V", at = @At("RETURN"), require = 1)
    private void riftflux$syncFastLists(int max, CallbackInfo ci) {
        if (RIFTFLUX$LISTS_GETTER == null) {
            return;
        }
        try {
            Object[] raw = (Object[]) RIFTFLUX$LISTS_GETTER.invokeExact((ListenerList) (Object) this);
            if (raw == null) {
                this.riftflux$fastLists = null;
                return;
            }
            FastListenerListInst[] mirror = new FastListenerListInst[raw.length];
            for (int i = 0; i < raw.length; i++) {
                if (!(raw[i] instanceof FastListenerListInst)) {
                    this.riftflux$fastLists = null;
                    return;
                }
                mirror[i] = (FastListenerListInst) raw[i];
            }
            this.riftflux$fastLists = mirror;
        } catch (Throwable ignored) {
            this.riftflux$fastLists = null;
        }
    }

    @Override
    public FastListenerListInst[] riftflux$getFastLists() {
        return this.riftflux$fastLists;
    }
}
