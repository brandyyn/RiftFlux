package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelRockMonster;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderRockMonster}: shadow 0.9, held item in the bipedRightArm. 1.2.5 scaled the model by the creature's model size (3 by default) with a 0.9 shadow. */
@SideOnly(Side.CLIENT)
public class RenderRockMonster extends RenderCreep {
    public RenderRockMonster() {
        super(new ModelRockMonster(), 0.9F);
        setNameTagModelHeight(2F);
        setHeldItemArm(((ModelRockMonster) mainModel).bipedRightArm);
    }
}
