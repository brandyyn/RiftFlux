package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelZebra;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderZebra}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderZebra extends RenderCreepOwnable {
    public RenderZebra() {
        super(new ModelZebra(), 0.5F);
        setNameTagModelHeight(1.44F);
    }
}
