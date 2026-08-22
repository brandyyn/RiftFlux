package com.voidsrift.riftflux.mixinhooks;

import net.minecraft.entity.EntityCreature;

/**
 * Runtime interface exposed by the EntityAITarget mixin. This must live outside
 * the mixin package because Mixin forbids normal code from directly loading
 * classes owned by a mixin package.
 */
public interface IEntityAITarget_AsyncAccess {
    EntityCreature riftflux$getTaskOwner();

    double riftflux$getTargetDistance();
}
