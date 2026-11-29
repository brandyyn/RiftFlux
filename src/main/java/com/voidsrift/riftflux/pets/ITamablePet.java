package com.voidsrift.riftflux.pets;

/**
 * A RiftFlux pet that is not a vanilla EntityTameable or horse but has its own tame state (for example the serpent).
 * Pet systems such as knockdown read the tame state through this instead of special-casing each mob.
 */
public interface ITamablePet {
    boolean riftflux$isPetTamed();
}
