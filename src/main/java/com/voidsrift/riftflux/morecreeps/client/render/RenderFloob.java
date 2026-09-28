package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelFloob;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderFloob}: shadow 0.9, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderFloob extends RenderCreep {
    public RenderFloob() {
        super(new ModelFloob(), 0.9F);
        setNameTagModelHeight(2.25F);
        setHeldItemArm(((ModelFloob) mainModel).bipedRightArm);
    }
}
