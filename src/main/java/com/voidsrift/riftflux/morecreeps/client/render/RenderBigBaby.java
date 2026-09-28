package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelBigBaby;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderBigBaby}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderBigBaby extends RenderCreep {
    public RenderBigBaby() {
        super(new ModelBigBaby(), 0.5F);
        setNameTagModelHeight(0.75F);
    }
}
