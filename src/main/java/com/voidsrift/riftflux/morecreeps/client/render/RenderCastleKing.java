package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelCastleKing;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderCastleKing}: shadow 0.6, fixed 2 x 1.5 x 2 scale, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderCastleKing extends RenderCreep {
    public RenderCastleKing() {
        super(new ModelCastleKing(), 0.6F);
        setNameTagModelHeight(2F);
        setHeldItemArm(((ModelCastleKing) mainModel).bipedRightArm);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        GL11.glScalef(2.0F, 1.5F, 2.0F);
    }

    @Override
    protected float getRenderScaleY(EntityCreepBase creep) {
        return 1.5F;
    }
}
