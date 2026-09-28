package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelArmyGuyArm;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** Severed Army Guy limb, scaled like the Army Guy it came from; floats on water as 1.2.5 did. */
@SideOnly(Side.CLIENT)
public class RenderArmyGuyArm extends RenderCreep {
    public RenderArmyGuyArm() {
        super(new ModelArmyGuyArm(), 0.5F);
    }

    @Override
    protected void preRenderCreep(EntityCreepBase creep, float partialTicks) {
        if (creep.isInWater()) {
            // 1.2.5 raised the limb by a 0.76 yOffset while in water; the matrix is Y-flipped here.
            GL11.glTranslatef(0.0F, -0.76F, 0.0F);
        }
    }
}
