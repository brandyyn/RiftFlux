package com.voidsrift.riftflux.morecreeps.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelZombie;

/** 1.2.5 used the vanilla biped renderer with the zombie model (held item in the right arm). */
@SideOnly(Side.CLIENT)
public class RenderMummy extends RenderCreep {
    public RenderMummy() {
        super(new ModelZombie(), 0.5F);
        setNameTagModelHeight(2.0F);
        setHeldItemArm(((ModelZombie) mainModel).bipedRightArm);
    }
}
