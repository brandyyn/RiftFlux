package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelFloobShip;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderFloobShip}: shadow 0.9, fixed 4 x 3 x 4 scale. */
@SideOnly(Side.CLIENT)
public class RenderFloobShip extends RenderCreep {
    public RenderFloobShip() {
        super(new ModelFloobShip(), 0.9F);
        setNameTagModelHeight(1.31F);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        GL11.glScalef(4.0F, 3.0F, 4.0F);
    }

    @Override
    protected float getRenderScaleY(EntityCreepBase creep) {
        return 3.0F;
    }
}
