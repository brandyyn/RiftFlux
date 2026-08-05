package net.nmccoy.legendgear.legacy.render;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.nmccoy.legendgear.legacy.CommonProxy;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RenderBomb extends Render {
    private static final ResourceLocation TEXTURE = new ResourceLocation(CommonProxy.ITEMS_PNG);
    private static final double CARRY_FORWARD_OFFSET = 0.15D;
    private static final double CARRY_VERTICAL_OFFSET = 0.55D;

    public RenderBomb() {
        this.shadowSize = 0.125F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityBomb bomb = (EntityBomb) entity;
        if (bomb.ridingEntity instanceof EntityPlayer) {
            double[] carriedPosition = getCarriedRenderPosition((EntityPlayer) bomb.ridingEntity, partialTicks);
            x = carriedPosition[0];
            y = carriedPosition[1];
            z = carriedPosition[2];
        } else if (bomb.shouldRenderAtCurrentPosition()) {
            x = bomb.posX - this.renderManager.renderPosX;
            y = bomb.posY - this.renderManager.renderPosY;
            z = bomb.posZ - this.renderManager.renderPosZ;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y + 0.1F, (float) z);
        if (bomb.ridingEntity != null && !(bomb.ridingEntity instanceof EntityPlayer)) {
            GL11.glTranslatef(0.0F, -0.6F, 0.0F);
        }
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        if (bomb.fuse > EntityBomb.SHORT_FUSE_TIME) {
            GL11.glScalef(0.5F, 0.5F, 0.5F);
        } else {
            float scale = 0.25F - 0.25F * bomb.fuse / EntityBomb.SHORT_FUSE_TIME;
            GL11.glScalef(0.5F + scale, 0.5F + scale, 0.5F + scale);
        }

        this.bindTexture(TEXTURE);
        Tessellator tessellator = Tessellator.instance;
        int pulsePhase = ((int) bomb.pulse) % 2;
        this.renderSheetIcon(tessellator, 41 + pulsePhase);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private double[] getCarriedRenderPosition(EntityPlayer player, float partialTicks) {
        double playerX = player.prevPosX + (player.posX - player.prevPosX) * (double) partialTicks;
        double playerY = player.prevPosY + (player.posY - player.prevPosY) * (double) partialTicks;
        double playerZ = player.prevPosZ + (player.posZ - player.prevPosZ) * (double) partialTicks;
        float playerYaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * partialTicks;
        float yawRadians = playerYaw / 180.0F * (float) Math.PI;
        double carriedX = playerX - (double) MathHelper.sin(yawRadians) * CARRY_FORWARD_OFFSET;
        double carriedY = playerY + (double) player.getEyeHeight() + CARRY_VERTICAL_OFFSET;
        double carriedZ = playerZ + (double) MathHelper.cos(yawRadians) * CARRY_FORWARD_OFFSET;
        return new double[]{
                carriedX - this.renderManager.renderPosX,
                carriedY - this.renderManager.renderPosY,
                carriedZ - this.renderManager.renderPosZ
        };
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
