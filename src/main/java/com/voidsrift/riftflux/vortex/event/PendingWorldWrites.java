package com.voidsrift.riftflux.vortex.event;

/** Advisory scheduling hint only. Forge always performs the real flush. */
public interface PendingWorldWrites {
    boolean riftflux$hasPendingWrites();
}
