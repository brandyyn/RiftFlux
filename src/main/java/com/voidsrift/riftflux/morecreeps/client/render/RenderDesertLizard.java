package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelDesertLizard;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderDesertLizard}: shadow 0.9. */
@SideOnly(Side.CLIENT)
public class RenderDesertLizard extends RenderCreep {
    public RenderDesertLizard() {
        super(new ModelDesertLizard(), 0.9F);
        setNameTagModelHeight(1.13F);
    }
}
