package com.voidsrift.riftflux.leaves;

/** Per-entity leaf contact state, added to Entity by MixinEntity_LeafContact only when the leaf module is enabled. */
public interface LeafContact {
    /** ticksExisted of the last tick the leaf slowdown was applied, so overlapping leaf blocks slow only once per tick. */
    int riftflux$getLeafTick();

    void riftflux$setLeafTick(int tick);

    /** ticksExisted of the last rustle sound. */
    int riftflux$getRustleTick();

    void riftflux$setRustleTick(int tick);

    /** Set on leaf contact, cleared on landing: the current fall went through leaves. */
    boolean riftflux$isFallingThroughLeaves();

    void riftflux$setFallingThroughLeaves(boolean value);
}
