package com.voidsrift.riftflux.entity;

/**
 * Added to {@code EntityLivingBase} by {@code MixinEntityLivingBase_DismountingState}: true while vanilla
 * {@code dismountEntity} moves the entity clear of its mount. The entity still counts as riding then, so position
 * hooks that follow the mount (for example keeping a mount when a player teleports) must ignore that move.
 */
public interface IDismountingState {
    boolean riftflux$isDismounting();
}
