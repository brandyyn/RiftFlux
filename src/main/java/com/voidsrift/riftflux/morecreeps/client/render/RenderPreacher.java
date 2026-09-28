package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelPreacher;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderPreacher}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderPreacher extends RenderCreep {
    public RenderPreacher() {
        super(new ModelPreacher(), 0.5F);
        setNameTagModelHeight(2.03F);
        setHeldItemArm(((ModelPreacher) mainModel).bipedRightArm);
    }
}
