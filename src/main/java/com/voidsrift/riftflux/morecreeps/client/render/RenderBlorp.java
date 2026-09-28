package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelBlorp;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderBlorp}: shadow 0.5, held item in the arm1R. */
@SideOnly(Side.CLIENT)
public class RenderBlorp extends RenderCreep {
    public RenderBlorp() {
        super(new ModelBlorp(), 0.5F);
        setNameTagModelHeight(2.63F);
        setHeldItemArm(((ModelBlorp) mainModel).arm1R);
    }
}
