package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelEvilPig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderEvilPig}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderEvilPig extends RenderCreep {
    public RenderEvilPig() {
        super(new ModelEvilPig(), 0.5F);
        setNameTagModelHeight(1.38F);
    }
}
