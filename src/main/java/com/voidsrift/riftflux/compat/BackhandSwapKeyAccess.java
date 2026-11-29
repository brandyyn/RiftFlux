package com.voidsrift.riftflux.compat;

import com.gtnewhorizon.gtnhlib.keybind.SyncedKeybind;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

/** Loaded only inside the Backhand photo-mode suppression window. The optional static-final key never changes. */
public final class BackhandSwapKeyAccess {
    private static final MethodHandle GETTER = resolve();
    private static final SyncedKeybind KEY = read();
    private BackhandSwapKeyAccess() {}
    private static MethodHandle resolve() {
        try {
            Class<?> proxy = Class.forName("xonin.backhand.CommonProxy", false, BackhandSwapKeyAccess.class.getClassLoader());
            return MethodHandles.publicLookup().findStaticGetter(proxy, "SWAP_KEY", SyncedKeybind.class);
        } catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException absent) { return null; }
    }
    private static SyncedKeybind read() {
        if (GETTER == null) return null;
        try { return (SyncedKeybind) GETTER.invokeExact(); }
        catch (Throwable failure) { throw new IllegalStateException("Backhand swap-key read failed", failure); }
    }
    public static SyncedKeybind get() { return KEY; }
}
