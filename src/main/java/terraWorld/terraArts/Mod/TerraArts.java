package terraWorld.terraArts.Mod;

import com.voidsrift.riftflux.riftflux;

/** Compatibility facade retained for TerraArts API and block callers. */
public final class TerraArts {
    public static riftflux instance;

    private TerraArts() {
    }

    public static void bootstrap(riftflux mod) {
        instance = mod;
    }
}
