package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelHotdog;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderHotdog}: shadow 0.5, scaled by the dog size, stretched a quarter longer. */
@SideOnly(Side.CLIENT)
public class RenderHotdog extends RenderCreepOwnable {
    public RenderHotdog() {
        super(new ModelHotdog(), 0.5F);
        setNameTagModelHeight(0.64F);
        setMouth(((ModelHotdog) mainModel).headDog, 0.0F, 1.5F, -8.0F, 0.4F);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        float s = creep.getModelSize();
        GL11.glScalef(s, s, s + 0.25F);
    }

    @Override
    protected float getRenderScaleY(EntityCreepBase creep) {
        float s = creep.getModelSize();
        return s;
    }
}
