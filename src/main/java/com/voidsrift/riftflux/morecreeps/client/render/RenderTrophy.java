package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelTrophy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderTrophy}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderTrophy extends RenderCreep {
    public RenderTrophy() {
        super(new ModelTrophy(), 0.5F);
    }
}
