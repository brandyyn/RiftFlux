package com.voidsrift.riftflux.mixin.early.leaves;

import com.voidsrift.riftflux.leaves.LeafContact;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Leaf contact state per entity. Registered only when the leaf module is enabled. */
@Mixin(Entity.class)
public abstract class MixinEntity_LeafContact implements LeafContact {
    // Start one tick in the past so a freshly spawned entity (ticksExisted 0) is treated as not yet slowed this tick.
    @Unique private int riftflux$leafTick = -1;
    @Unique private int riftflux$rustleTick = Integer.MIN_VALUE / 2;
    @Unique private boolean riftflux$fallingThroughLeaves;

    @Override
    public int riftflux$getLeafTick() {
        return riftflux$leafTick;
    }

    @Override
    public void riftflux$setLeafTick(int tick) {
        riftflux$leafTick = tick;
    }

    @Override
    public int riftflux$getRustleTick() {
        return riftflux$rustleTick;
    }

    @Override
    public void riftflux$setRustleTick(int tick) {
        riftflux$rustleTick = tick;
    }

    @Override
    public boolean riftflux$isFallingThroughLeaves() {
        return riftflux$fallingThroughLeaves;
    }

    @Override
    public void riftflux$setFallingThroughLeaves(boolean value) {
        riftflux$fallingThroughLeaves = value;
    }
}
