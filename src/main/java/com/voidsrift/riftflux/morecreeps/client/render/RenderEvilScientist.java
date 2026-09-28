package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelEvilScientist;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderEvilScientist}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderEvilScientist extends RenderCreep {
    public RenderEvilScientist() {
        super(new ModelEvilScientist(), 0.5F);
        setNameTagModelHeight(2.05F);
        setHeldItemArm(((ModelEvilScientist) mainModel).bipedRightArm);
    }
}
