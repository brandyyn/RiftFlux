package com.voidsrift.riftflux.compat.chromaticraft;

import Reika.ChromatiCraft.Magic.MonumentCompletionRitual;
import Reika.ChromatiCraft.ModInterface.VoidRitual.VoidMonsterDestructionRitual;
import Reika.DragonAPI.ModList;

/** Shared, non-mixin state check for the optional ChromatiCraft world shader path. */
public final class ChromatiCraftWorldShaderState {

    private ChromatiCraftWorldShaderState() {
    }

    public static boolean hasActiveTerrainShader() {
        // Match WorldRenderIntercept.apply's original activation boundary. In particular,
        // do not collapse an active ritual merely because its current effect intensity is
        // zero; the intercept owns that state and must keep receiving the display-list batch.
        return ModList.VOIDMONSTER.isLoaded()
                || MonumentCompletionRitual.areRitualsRunning()
                || VoidMonsterDestructionRitual.ritualsActive();
    }
}
