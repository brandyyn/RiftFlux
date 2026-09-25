package com.voidsrift.riftflux.battlegear;

import net.minecraft.entity.Entity;

/** Per-player attack history used to reproduce Backhand's combo i-frame rule. */
public interface BattlegearDualWieldState {
    boolean riftflux$beforeDualWieldAttack(Entity target, boolean offhand);

    void riftflux$afterDualWieldAttack(Entity target, boolean offhand, boolean result);

    /** Network boundary: accept at most one requested offhand hit per server tick. */
    boolean riftflux$acceptOffhandAttack();
}
