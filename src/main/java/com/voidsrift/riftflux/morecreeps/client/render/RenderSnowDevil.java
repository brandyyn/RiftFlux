package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelSnowDevil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderSnowDevil}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderSnowDevil extends RenderCreepOwnable {
    public RenderSnowDevil() {
        super(new ModelSnowDevil(), 0.5F);
        setNameTagModelHeight(1.31F);
    }
}
