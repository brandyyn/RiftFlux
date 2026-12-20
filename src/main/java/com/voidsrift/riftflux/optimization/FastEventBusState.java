package com.voidsrift.riftflux.optimization;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.IEventListener;
import cpw.mods.fml.common.eventhandler.ListenerList;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraftforge.common.MinecraftForge;

/**
 * Shared generation counter, no-op listener, and listener-list helpers for fast Forge EventBus
 * dispatch. Any listener registration, unregistration, or bus disposal increments the generation
 * so cached listener state rebuilds lazily without recursive parent walks on every post.
 */
public final class FastEventBusState {
    public static final AtomicInteger GENERATION = new AtomicInteger(0);

    public static final int FORGE_BUS_ID = resolveForgeBusId();

    private static final MethodHandle EVENT_PHASE_SETTER = resolveEventPhaseSetter();

    public static final IEventListener NOOP_LISTENER = new IEventListener() {
        @Override
        public void invoke(Event event) {
        }
    };

    private FastEventBusState() {
    }

    private static int resolveForgeBusId() {
        try {
            Field f = EventBus.class.getDeclaredField("busID");
            f.setAccessible(true);
            return f.getInt(MinecraftForge.EVENT_BUS);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static MethodHandle resolveEventPhaseSetter() {
        try {
            Field f = Event.class.getDeclaredField("phase");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectSetter(f)
                    .asType(MethodType.methodType(void.class, Event.class, EventPriority.class));
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Writes Event.phase directly when EventBus dispatches priorities in guaranteed ascending
     * non-null order, avoiding Forge's Event.setPhase varargs Object[2] allocation in Guava
     * Preconditions.checkArgument.
     */
    public static void setPhaseFast(Event event, EventPriority priority) {
        if (EVENT_PHASE_SETTER != null) {
            try {
                EVENT_PHASE_SETTER.invokeExact(event, priority);
                return;
            } catch (Throwable ignored) {
            }
        }
        event.setPhase(priority);
    }

    public static boolean hasNoRealForgeListeners(ListenerList list) {
        int busId = FORGE_BUS_ID;
        if (busId < 0 || list == null) {
            return false;
        }
        IEventListener[] listeners = list.getListeners(busId);
        if (listeners == null) {
            return true;
        }
        for (int i = 0; i < listeners.length; i++) {
            IEventListener listener = listeners[i];
            if (listener != null && !(listener instanceof EventPriority)) {
                return false;
            }
        }
        return true;
    }

    public static ListenerList resolveListenerList(String eventClassName) {
        try {
            Class<?> cls = Class.forName(eventClassName, true, FastEventBusState.class.getClassLoader());
            Field f = cls.getDeclaredField("LISTENER_LIST");
            f.setAccessible(true);
            Object value = f.get(null);
            return value instanceof ListenerList ? (ListenerList) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
