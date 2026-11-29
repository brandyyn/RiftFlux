package com.voidsrift.riftflux.optimization;

/** Implemented on EntityLivingBase by {@code MixinEntityLivingBase_Resting}. */
public interface RestingAccess {
    /** True while the entity is resting and nothing has changed since it settled. */
    boolean riftflux$restingStill();
}
