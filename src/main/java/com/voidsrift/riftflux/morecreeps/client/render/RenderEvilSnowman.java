package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelEvilSnowman;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderEvilSnowman}: scaled by the snow size, with a shadow of 0.4 x the snow size. */
@SideOnly(Side.CLIENT)
public class RenderEvilSnowman extends RenderCreep {
    public RenderEvilSnowman() {
        super(new ModelEvilSnowman(), 0.5F);
        setNameTagModelHeight(2.0F);
    }

    @Override
    protected float getShadowSize(EntityCreepBase creep) {
        return creep.getModelSize() * 0.4F;
    }
}
