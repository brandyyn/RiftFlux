package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelNonSwimmer;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityNonSwimmer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 Non-Swimmer renderer: while swimming he is drawn 1.4 blocks low, so only his head and flailing arms show. */
@SideOnly(Side.CLIENT)
public class RenderNonSwimmer extends RenderCreep {
    public RenderNonSwimmer() {
        super(new ModelNonSwimmer(), 0.5F);
    }

    @Override
    protected void preRenderCreep(EntityCreepBase creep, float partialTicks) {
        if (((EntityNonSwimmer) creep).isSwimming()) {
            // 1.2.5 yOffset -1.4 while in water; the model matrix is Y-flipped here, so positive moves down.
            GL11.glTranslatef(0.0F, 1.4F, 0.0F);
        }
    }
}
