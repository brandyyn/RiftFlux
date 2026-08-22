package com.voidsrift.riftflux.util;

import com.gtnewhorizon.gtnhlib.client.renderer.TessellatorManager;
import net.minecraft.client.renderer.Tessellator;

public final class RFTessellatorCompat {
    private RFTessellatorCompat() {
    }

    public static Tessellator current() {
        return TessellatorManager.get();
    }
}
