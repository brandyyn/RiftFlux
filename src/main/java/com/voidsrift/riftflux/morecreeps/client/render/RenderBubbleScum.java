package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelBubbleScum;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderBubbleScum}: shadow 1, held item in the bipedRightArm. 1.2.5 passed a shadow size of 1.0. */
@SideOnly(Side.CLIENT)
public class RenderBubbleScum extends RenderCreep {
    public RenderBubbleScum() {
        super(new ModelBubbleScum(), 1.0F);
        setNameTagModelHeight(1.25F);
        setHeldItemArm(((ModelBubbleScum) mainModel).bipedRightArm);
    }
}
