package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelTowel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 Towel renderer: the flat towel model with its towel0-5 pattern and no shadow. */
@SideOnly(Side.CLIENT)
public class RenderTowel extends RenderCreep {
    public RenderTowel() {
        super(new ModelTowel(), 0.0F);
    }
}
