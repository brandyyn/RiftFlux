package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelGuineaPig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderGuineaPig}: shadow 0.3. 1.2.5 drew the unscaled model (the 0.5-inflated copy was an unused render-pass model). */
@SideOnly(Side.CLIENT)
public class RenderGuineaPig extends RenderCreepOwnable {
    public RenderGuineaPig() {
        super(new ModelGuineaPig(), 0.3F);
        setNameTagModelHeight(0.38F);
    }
}
