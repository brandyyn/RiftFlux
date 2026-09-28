package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.entity.EntityCaveman;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import org.lwjgl.opengl.GL11;
import com.voidsrift.riftflux.morecreeps.client.model.ModelCaveman;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderCaveman}: shadow 0.5, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderCaveman extends RenderCreep {
    public RenderCaveman() {
        super(new ModelCaveman(), 0.5F);
        setNameTagModelHeight(1.38F);
        setHeldItemArm(((ModelCaveman) mainModel).bipedRightArm);
    }

    /** 1.2.5 {@code fattenup}: the model is widened by the caveman's fat on X only. */
    @Override
    protected void doScaling(EntityCreepBase creep) {
        float size = creep.getModelSize();
        GL11.glScalef(size + ((EntityCaveman) creep).getFat(), size, size);
    }
}
