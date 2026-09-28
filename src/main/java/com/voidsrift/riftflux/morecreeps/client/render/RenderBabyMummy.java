package com.voidsrift.riftflux.morecreeps.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelZombie;

/** 1.2.5 {@code CREEPSRenderBabyMummy}: zombie model scaled by the baby size, shadow 0.3, held item in the right arm. */
@SideOnly(Side.CLIENT)
public class RenderBabyMummy extends RenderCreep {
    public RenderBabyMummy() {
        super(new ModelZombie(), 0.3F);
        setNameTagModelHeight(2.0F);
        setHeldItemArm(((ModelZombie) mainModel).bipedRightArm);
    }
}
