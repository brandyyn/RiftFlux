package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelDigBug;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderDigBug}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderDigBug extends RenderCreep {
    public RenderDigBug() {
        super(new ModelDigBug(), 0.5F);
        setNameTagModelHeight(1.13F);
    }
}
