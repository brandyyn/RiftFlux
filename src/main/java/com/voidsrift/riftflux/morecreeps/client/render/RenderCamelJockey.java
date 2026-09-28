package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelCamelJockey;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderCamelJockey}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderCamelJockey extends RenderCreep {
    public RenderCamelJockey() {
        super(new ModelCamelJockey(), 0.5F);
        setNameTagModelHeight(2.03F);
    }
}
