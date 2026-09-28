package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelHippo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderHippo}: shadow 0.7. */
@SideOnly(Side.CLIENT)
public class RenderHippo extends RenderCreep {
    public RenderHippo() {
        super(new ModelHippo(), 0.7F);
        setNameTagModelHeight(1F);
    }
}
