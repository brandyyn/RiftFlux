package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelKid;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderKid}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderKid extends RenderCreep {
    public RenderKid() {
        super(new ModelKid(), 0.5F);
        setNameTagModelHeight(2F);
    }
}
