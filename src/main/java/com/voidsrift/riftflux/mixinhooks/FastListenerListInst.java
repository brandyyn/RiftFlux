package com.voidsrift.riftflux.mixinhooks;

import cpw.mods.fml.common.eventhandler.IEventListener;

/**
 * Exposes flattened dispatch arrays on Forge's ListenerList$ListenerListInst.
 */
public interface FastListenerListInst {
    byte KIND_ASM_NORMAL = 0;
    byte KIND_ASM_RECEIVE_CANCELED = 1;
    byte KIND_PRIORITY = 2;
    byte KIND_GENERIC = 3;

    IEventListener[] riftflux$getFastListeners();

    IEventListener[] riftflux$getDirectHandlers();

    byte[] riftflux$getDirectKinds();

    CompiledEventDispatcher riftflux$getOrCompileDispatcher();
}
