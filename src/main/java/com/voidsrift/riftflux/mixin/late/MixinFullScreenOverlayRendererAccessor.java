package com.voidsrift.riftflux.mixin.late;

import Reika.ChromatiCraft.Auxiliary.Render.FullScreenOverlayRenderer;
import Reika.ChromatiCraft.Registry.CrystalElement;
import java.util.EnumMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = FullScreenOverlayRenderer.class, remap = false)
public interface MixinFullScreenOverlayRendererAccessor {

    @Accessor("instance")
    static FullScreenOverlayRenderer riftflux$getInstance() {
        throw new AssertionError();
    }

    @Accessor("factors")
    EnumMap<CrystalElement, Float> riftflux$getFactors();
}
