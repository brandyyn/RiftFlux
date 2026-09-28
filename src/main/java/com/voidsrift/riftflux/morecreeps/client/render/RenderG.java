package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelG;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderG}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderG extends RenderCreep {
    public RenderG() {
        super(new ModelG(), 0.5F);
        setNameTagModelHeight(2.06F);
        setHeldItemArm(((ModelG) mainModel).bipedRightArm);
    }
}
