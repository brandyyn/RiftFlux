package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelHunchback;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderHunchback}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderHunchback extends RenderCreep {
    public RenderHunchback() {
        super(new ModelHunchback(), 0.5F);
        setNameTagModelHeight(1.8F);
        setHeldItemArm(((ModelHunchback) mainModel).bipedRightArm);
    }
}
