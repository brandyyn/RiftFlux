package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelTombstone;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityTombstone;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/** Tombstone with its two-line inscription, shown within 4 blocks of the viewer. */
@SideOnly(Side.CLIENT)
public class RenderTombstone extends RenderCreepOwnable {
    public RenderTombstone() {
        super(new ModelTombstone(), 0.5F);
    }


    /** 1.2.5 drew the tombstone unscaled; its model size belongs to the pet it holds. */
    @Override
    protected boolean shouldDoScaling(EntityCreepBase creep) {
        return false;
    }

    @Override
    protected boolean func_110813_b(EntityLivingBase entity) {
        return false;
    }

    @Override
    protected void renderCreep(EntityCreepBase creep, double x, double y, double z, float yaw, float partialTicks) {
        super.renderCreep(creep, x, y, z, yaw, partialTicks);

        EntityTombstone entity = (EntityTombstone) creep;
        if (renderManager.livingPlayer == null || entity.getDistanceSqToEntity(renderManager.livingPlayer) > 16.0D) {
            return;
        }

        float scale = 0.01666667F * 1.6F;

        String line1 = I18n.format("entity.morecreeps.tombstone.title.1", entity.getCommandSenderName());
        String line2 = I18n.format("entity.morecreeps.tombstone.title.2", entity.getLevel(), entity.getDeadCreatureTypeName());

        FontRenderer fontRenderer = getFontRendererFromRenderManager();

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y + entity.height + 0.75F, (float) z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(-scale, -scale, scale);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        int width = Math.max(fontRenderer.getStringWidth(line1), fontRenderer.getStringWidth(line2));
        int halfWidth = width / 2;

        Tessellator tessellator = Tessellator.instance;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.25F);
        tessellator.addVertex(-halfWidth - 1, -1.0D, 0.0D);
        tessellator.addVertex(-halfWidth - 1, 18.0D, 0.0D);
        tessellator.addVertex(halfWidth + 1, 18.0D, 0.0D);
        tessellator.addVertex(halfWidth + 1, -1.0D, 0.0D);
        tessellator.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        fontRenderer.drawString(line1, -fontRenderer.getStringWidth(line1) / 2, 0, 0xffffff);
        fontRenderer.drawString(line2, -fontRenderer.getStringWidth(line2) / 2, 10, 0xffffff);

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
