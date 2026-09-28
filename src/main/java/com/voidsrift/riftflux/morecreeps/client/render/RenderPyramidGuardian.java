package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelPyramidGuardian;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderPyramidGuardian}: shadow 0.5, fixed 0.55 x 0.55 x 0.75 scale. */
@SideOnly(Side.CLIENT)
public class RenderPyramidGuardian extends RenderCreep {
    public RenderPyramidGuardian() {
        super(new ModelPyramidGuardian(), 0.5F);
        setNameTagModelHeight(2.03F);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        GL11.glScalef(0.55F, 0.55F, 0.75F);
    }

    @Override
    protected float getRenderScaleY(EntityCreepBase creep) {
        return 0.55F;
    }
}
