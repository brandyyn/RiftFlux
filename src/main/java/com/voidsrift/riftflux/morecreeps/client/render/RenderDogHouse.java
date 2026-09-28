package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelDogHouse;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderDogHouse}: shadow 0.5, scaled by the model size (2.5, the 1.2.5 fixed scale). */
@SideOnly(Side.CLIENT)
public class RenderDogHouse extends RenderCreep {
    public RenderDogHouse() {
        super(new ModelDogHouse(), 0.5F);
        setNameTagModelHeight(0.77F);
    }
}
