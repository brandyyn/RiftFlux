package com.voidsrift.riftflux.respawnhistory;

import java.util.ArrayList;
import java.util.UUID;

/** Players remembering one non-forced position, and the earliest time any of them set it there. */
public final class IndexedPoint {
    public final ArrayList<UUID> owners = new ArrayList<UUID>(1);
    public long since = Long.MAX_VALUE;

    IndexedPoint() {
    }
}
