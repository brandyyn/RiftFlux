package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelRatMan;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderRatMan}: shadow 0.6, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderRatMan extends RenderCreep {
    public RenderRatMan() {
        super(new ModelRatMan(), 0.6F);
        setNameTagModelHeight(2.12F);
        setHeldItemArm(((ModelRatMan) mainModel).bipedRightArm);
    }
}
