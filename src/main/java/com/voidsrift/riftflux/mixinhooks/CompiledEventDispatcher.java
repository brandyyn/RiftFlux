package com.voidsrift.riftflux.mixinhooks;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.IEventExceptionHandler;
import cpw.mods.fml.common.eventhandler.IEventListener;

/**
 * Generated monomorphic straight-line dispatcher for one Forge {@code ListenerListInst}.
 */
public interface CompiledEventDispatcher {
    void dispatch(Event event, EventBus bus, IEventListener[] listeners, IEventExceptionHandler handler);

    void dispatchCancelable(Event event, EventBus bus, IEventListener[] listeners, IEventExceptionHandler handler);
}
