package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelOldLady;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 Old Lady renderer; the texture (normal, lucky, dead) comes from the entity and the model scales by its size. */
@SideOnly(Side.CLIENT)
public class RenderOldLady extends RenderCreep {
    public RenderOldLady() {
        super(new ModelOldLady(), 0.5F);
    }
}
