package com.voidsrift.riftflux.mixinhooks;

/**
 * Direct boolean flag on {@code ModelRenderer} for SkinPort arm parts so
 * {@code ModelRenderer.render} never touches a {@code WeakHashMap} on hot entity draws.
 */
public interface SkinPortArmPartFlag {
    boolean riftflux$isSkinPortArmPart();

    void riftflux$setSkinPortArmPart(boolean value);
}
