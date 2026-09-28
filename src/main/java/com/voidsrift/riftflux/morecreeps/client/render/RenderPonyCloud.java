package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelPonyCloud;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/**
 * Draws the cloud twice: an additive pass (1.12.2 {@code doRender}) and a normal alpha-blended pass with the
 * same texture (1.12.2 {@code LayerPonyCloud}, here render pass 0).
 */
@SideOnly(Side.CLIENT)
public class RenderPonyCloud extends RenderCreep {
    public RenderPonyCloud() {
        super(new ModelPonyCloud(), 0.0F);
        setRenderPassModel(new ModelPonyCloud());
    }

    @Override
    protected void renderCreep(EntityCreepBase creep, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glEnable(GL11.GL_NORMALIZE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        super.renderCreep(creep, x, y, z, yaw, partialTicks);

        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_NORMALIZE);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0 || entity.isInvisible()) {
            return -1;
        }

        // The entity texture is still bound from the main model; the renderer disables blending after the pass.
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_NORMALIZE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        return 1;
    }
}
