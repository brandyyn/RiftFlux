package com.voidsrift.riftflux.mixinhooks;

import cpw.mods.fml.common.eventhandler.IEventListener;

/**
 * Exposes cached dispatch metadata on Forge's ASMEventHandler without reflection or annotation proxy calls.
 */
public interface FastASMEventHandler {
    IEventListener riftflux$getDirectHandler();

    boolean riftflux$receiveCanceled();
}
