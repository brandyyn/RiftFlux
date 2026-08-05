package net.nmccoy.legendgear.legacy.render;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.nmccoy.legendgear.legacy.CommonProxy;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RenderMedallion extends Render {
    private static final ResourceLocation TEXTURE = new ResourceLocation(CommonProxy.ITEMS_PNG);
    private final int icon;

    public RenderMedallion(int iconIndex) {
        this.icon = iconIndex;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.bindTexture(TEXTURE);
        Tessellator tessellator = Tessellator.instance;
        this.renderSheetIcon(tessellator, this.icon);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private void renderSheetIcon(Tessellator tessellator, int iconIndex) {
        float minU = (iconIndex % 16 * 16) / 256.0F;
        float maxU = (iconIndex % 16 * 16 + 16) / 256.0F;
        float minV = (iconIndex / 16 * 16) / 256.0F;
        float maxV = (iconIndex / 16 * 16 + 16) / 256.0F;
        float width = 1.0F;
        float halfWidth = 0.5F;
        float quarterHeight = 0.25F;
        GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        tessellator.addVertexWithUV(0.0F - halfWidth, 0.0F - quarterHeight, 0.0D, minU, maxV);
        tessellator.addVertexWithUV(width - halfWidth, 0.0F - quarterHeight, 0.0D, maxU, maxV);
        tessellator.addVertexWithUV(width - halfWidth, width - quarterHeight, 0.0D, maxU, minV);
        tessellator.addVertexWithUV(0.0F - halfWidth, width - quarterHeight, 0.0D, minU, minV);
        tessellator.draw();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
