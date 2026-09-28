package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelEvilCreature;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderEvilCreature}: shadow 0.5. */
@SideOnly(Side.CLIENT)
public class RenderEvilCreature extends RenderCreep {
    public RenderEvilCreature() {
        super(new ModelEvilCreature(), 0.5F);
        setNameTagModelHeight(2.03F);
    }
}
