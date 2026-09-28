package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelSneakySal;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderSneakySal}: shadow 0.9, scaled by the model size and a tenth taller, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderSneakySal extends RenderCreep {
    public RenderSneakySal() {
        super(new ModelSneakySal(), 0.9F);
        setNameTagModelHeight(1.49F);
        setHeldItemArm(((ModelSneakySal) mainModel).bipedRightArm);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        float s = creep.getModelSize();
        GL11.glScalef(s, s + 0.1F, s);
    }

    @Override
    protected float getRenderScaleY(EntityCreepBase creep) {
        float s = creep.getModelSize();
        return s + 0.1F;
    }
}
