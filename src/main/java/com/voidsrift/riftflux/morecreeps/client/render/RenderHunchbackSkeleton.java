package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelHunchbackSkeleton;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 1.2.5 {@code CREEPSRenderHunchbackSkeleton}: an ordinary biped (the texture has wide biped limbs) scaled by the
 * model size, held item in the right arm. The 1.12.2 port had used thin skeleton limbs inflated by a full pixel.
 */
@SideOnly(Side.CLIENT)
public class RenderHunchbackSkeleton extends RenderCreep {
    public RenderHunchbackSkeleton() {
        super(new ModelHunchbackSkeleton(0.0F, true), 0.5F);
        setNameTagModelHeight(2.0F);
        setHeldItemArm(((ModelHunchbackSkeleton) mainModel).bipedRightArm);
    }
}
