package com.voidsrift.riftflux.mixinhooks;

/**
 * Exposes O(1) access to per-bus FastListenerListInst entries on Forge's ListenerList.
 */
public interface FastListenerList {
    FastListenerListInst[] riftflux$getFastLists();
}
