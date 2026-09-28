package com.voidsrift.riftflux.morecreeps.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;

/** 1.2.5 {@code CREEPSRenderInvisibleMan}: biped scaled by the model size, held item in the right arm. */
@SideOnly(Side.CLIENT)
public class RenderInvisibleMan extends RenderCreep {
    public RenderInvisibleMan() {
        super(new ModelBiped(), 0.5F);
        setNameTagModelHeight(2.0F);
        setHeldItemArm(((ModelBiped) mainModel).bipedRightArm);
    }
}
