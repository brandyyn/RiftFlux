package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelGrowbotGregg;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderGrowbotGregg}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderGrowbotGregg extends RenderCreep {
    public RenderGrowbotGregg() {
        super(new ModelGrowbotGregg(), 0.5F);
        setNameTagModelHeight(1.8F);
        setHeldItemArm(((ModelGrowbotGregg) mainModel).bipedRightArm);
    }
}
