package com.voidsrift.riftflux.chromaticraft;

import Reika.ChromatiCraft.Auxiliary.Render.FullScreenOverlayRenderer;
import Reika.ChromatiCraft.Registry.ChromaShaders;
import com.voidsrift.riftflux.mixin.late.MixinFullScreenOverlayRendererAccessor;

public final class ChromaPylonOverlayReset {

    private ChromaPylonOverlayReset() {
    }

    public static void reset() {
        FullScreenOverlayRenderer renderer = MixinFullScreenOverlayRendererAccessor.riftflux$getInstance();
        if (renderer != null) {
            ((MixinFullScreenOverlayRendererAccessor) renderer).riftflux$getFactors().clear();
        }
        ChromaShaders.PYLON.setIntensity(0.0F);
        ChromaShaders.PYLONAURA.setIntensity(0.0F);
    }
}
