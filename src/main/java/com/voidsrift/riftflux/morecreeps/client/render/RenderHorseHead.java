package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelHorseHead;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderHorseHead}: shadow 0.5, fixed 1.6 scale. */
@SideOnly(Side.CLIENT)
public class RenderHorseHead extends RenderCreep {
    public RenderHorseHead() {
        super(new ModelHorseHead(), 0.5F);
        setNameTagModelHeight(1.31F);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        GL11.glScalef(1.6F, 1.6F, 1.6F);
    }

    @Override
    protected float getRenderScaleY(EntityCreepBase creep) {
        return 1.6F;
    }
}
