package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelGooGoat;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityGooGoat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Goo Goat renderer: the body is drawn additively and render pass 0 draws a second, alpha-blended copy of the model
 * on top (the 1.2.5 goo look). A planted bomb shows its burning fuse above the goat, as 1.2.5 did.
 */
@SideOnly(Side.CLIENT)
public class RenderGooGoat extends RenderCreep {
    private static final ResourceLocation BOMB_ICONS = new ResourceLocation("morecreeps", "textures/items/partsicons.png");

    public RenderGooGoat() {
        super(new ModelGooGoat(), 0.5F);
        setRenderPassModel(new ModelGooGoat());
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        float modelSize = creep.getModelSize();
        GL11.glScalef(modelSize, modelSize, modelSize + 0.5F);
    }

    @Override
    protected void renderCreep(EntityCreepBase creep, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glEnable(GL11.GL_NORMALIZE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        super.renderCreep(creep, x, y, z, yaw, partialTicks);

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_NORMALIZE);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0 || entity.isInvisible()) {
            return -1;
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_NORMALIZE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        return 1;
    }

    @Override
    protected void passSpecialRender(EntityLivingBase entity, double x, double y, double z) {
        super.passSpecialRender(entity, x, y, z);

        EntityGooGoat goat = (EntityGooGoat) entity;
        if (!goat.isBombSet() || renderManager.livingPlayer == null
                || goat.getDistanceSqToEntity(renderManager.livingPlayer) > 32.0D * 32.0D) {
            return;
        }

        float scale = 0.0156F;
        int left = -16;
        int top = (-48 - (int) ((goat.getModelSize() - 0.7F) * 42.0F)) * 2;
        int column = Math.min(7, goat.getBombTime() / 10);
        // 1.2.5 flickered the fuse spark randomly every frame; it now alternates with the goat's age.
        int row = (goat.ticksExisted >> 1) & 1;

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(-scale, -scale, scale);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        bindTexture(BOMB_ICONS);

        float u0 = column * 32 / 256.0F;
        float u1 = (column * 32 + 32) / 256.0F;
        float v0 = row * 32 / 256.0F;
        float v1 = (row * 32 + 32) / 256.0F;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(left, top + 32, 0.0D, u0, v1);
        tessellator.addVertexWithUV(left + 32, top + 32, 0.0D, u1, v1);
        tessellator.addVertexWithUV(left + 32, top, 0.0D, u1, v0);
        tessellator.addVertexWithUV(left, top, 0.0D, u0, v0);
        tessellator.draw();

        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
