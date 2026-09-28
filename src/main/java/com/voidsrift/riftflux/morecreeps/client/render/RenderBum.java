package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelBum;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderBum}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderBum extends RenderCreep {
    public RenderBum() {
        super(new ModelBum(), 0.5F);
        setNameTagModelHeight(2F);
        setHeldItemArm(((ModelBum) mainModel).bipedRightArm);
    }
}
