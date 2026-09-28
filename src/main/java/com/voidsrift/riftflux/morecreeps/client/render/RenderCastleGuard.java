package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelCastleGuard;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderCastleGuard}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderCastleGuard extends RenderCreep {
    public RenderCastleGuard() {
        super(new ModelCastleGuard(), 0.5F);
        setNameTagModelHeight(2.06F);
        setHeldItemArm(((ModelCastleGuard) mainModel).bipedRightArm);
    }
}
