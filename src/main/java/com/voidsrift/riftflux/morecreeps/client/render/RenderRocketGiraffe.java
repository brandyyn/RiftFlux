package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelRocketGiraffe;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderRocketGiraffe}: shadow 0.5. The model rises well above the hitbox (horns at about 4.45 blocks), so the name tag follows the model top. */
@SideOnly(Side.CLIENT)
public class RenderRocketGiraffe extends RenderCreepOwnable {
    public RenderRocketGiraffe() {
        super(new ModelRocketGiraffe(), 0.5F);
        setNameTagModelHeight(4.45F);
    }
}
