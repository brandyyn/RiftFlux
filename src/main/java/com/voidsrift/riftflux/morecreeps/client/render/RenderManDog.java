package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelManDog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderManDog}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderManDog extends RenderCreepOwnable {
    public RenderManDog() {
        super(new ModelManDog(), 0.5F);
        setNameTagModelHeight(2.19F);
        setHeldItemArm(((ModelManDog) mainModel).bipedRightArm);
        setMouth(((ModelManDog) mainModel).bipedHead, 0.0F, -4.0F, -11.0F, 0.6F);
    }
}
