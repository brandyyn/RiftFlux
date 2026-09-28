package com.voidsrift.riftflux.morecreeps.client.render;

import net.minecraft.client.model.ModelBiped;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderPrisoner}: shadow 0.5, fixed 0.75 x 1 x 0.9 scale, held item in the bipedRightArm. */
@SideOnly(Side.CLIENT)
public class RenderPrisoner extends RenderCreep {
    public RenderPrisoner() {
        super(new ModelBiped(), 0.5F);
        setNameTagModelHeight(2F);
        setHeldItemArm(((ModelBiped) mainModel).bipedRightArm);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        GL11.glScalef(0.75F, 1.0F, 0.9F);
    }

    @Override
    protected float getRenderScaleY(EntityCreepBase creep) {
        return 1.0F;
    }
}
