package com.voidsrift.riftflux.aquaticabyss.client;

import com.voidsrift.riftflux.aquaticabyss.entity.EntitySerpent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderSerpent extends RenderAquaticCreature {
    private static final ResourceLocation TEXTURE = new ResourceLocation("aquaticabyss", "textures/entity/serpent.png");
    /** Opacity of a ghost serpent. */
    private static final float GHOST_ALPHA = 0.5F;

    public RenderSerpent() {
        super(new ModelSerpent());
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    /**
     * A ghost serpent is drawn translucent and tinted its ghost colour. The state set here is restored explicitly to
     * what RendererLivingEntity expects (blend off, depth writes on, white), without querying GL state.
     */
    @Override
    protected void renderModel(EntityLivingBase living, float limbSwing, float limbSwingAmount, float age, float yawHead,
                               float pitch, float scale) {
        if (!(living instanceof EntitySerpent) || !((EntitySerpent) living).isGhost()) {
            super.renderModel(living, limbSwing, limbSwingAmount, age, yawHead, pitch, scale);
            return;
        }
        int color = ((EntitySerpent) living).getGhostColor();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glColor4f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, GHOST_ALPHA);
        try {
            super.renderModel(living, limbSwing, limbSwingAmount, age, yawHead, pitch, scale);
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDepthMask(true);
            GL11.glDisable(GL11.GL_BLEND);
        }
    }
}
