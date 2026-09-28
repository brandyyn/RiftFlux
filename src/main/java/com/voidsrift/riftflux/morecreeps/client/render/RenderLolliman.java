package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelLolliman;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderLolliman}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderLolliman extends RenderCreep {
    public RenderLolliman() {
        super(new ModelLolliman(), 0.5F);
        setNameTagModelHeight(2.61F);
        setHeldItemArm(((ModelLolliman) mainModel).bipedRightArm);
    }
}
