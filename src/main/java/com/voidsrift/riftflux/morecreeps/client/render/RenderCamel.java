package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelCamel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderCamel}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderCamel extends RenderCreepOwnable {
    public RenderCamel() {
        super(new ModelCamel(), 0.5F);
        setNameTagModelHeight(1.97F);
    }
}
