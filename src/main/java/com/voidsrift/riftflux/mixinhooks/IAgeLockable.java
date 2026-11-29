package com.voidsrift.riftflux.mixinhooks;

/** Implemented on EntityAgeable when MagicPowderLocksBabyAge is enabled. */
public interface IAgeLockable {
    boolean riftflux$isAgeLocked();

    void riftflux$setAgeLocked(boolean locked);
}
