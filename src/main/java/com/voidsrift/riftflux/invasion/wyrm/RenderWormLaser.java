package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.invasion.wyrm.LaserBoltRenderer;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormLaser;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(value=Side.CLIENT)
public class RenderWormLaser
extends Render {
    private static final float BEAM_SIZE = 0.8f;
    private static final float FIRE_OUT_TICKS = 6.0f;
    private final LaserBoltRenderer laserRenderer = new LaserBoltRenderer();
    private final double[] socketOffset = new double[3];

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTick) {
        if (!(entity instanceof EntityWormLaser)) {
            return;
        }
        EntityWormLaser laser = (EntityWormLaser)entity;
        EntityWormSegment owner = laser.getOwnerSegment();
        if (owner == null) {
            return;
        }
        float yaw = owner.prevRotationYaw + (owner.rotationYaw - owner.prevRotationYaw) * partialTick;
        float pitch = owner.prevRotationPitch + (owner.rotationPitch - owner.prevRotationPitch) * partialTick;
        float roll = owner.prevRoll + (owner.roll - owner.prevRoll) * partialTick;
        owner.getEyeSocketOffset(laser.isPositiveZEye(), yaw, pitch, roll, this.socketOffset);
        double ox = owner.lastTickPosX + (owner.posX - owner.lastTickPosX) * (double)partialTick + this.socketOffset[0];
        double oy = owner.lastTickPosY + (owner.posY - owner.lastTickPosY) * (double)partialTick + this.socketOffset[1];
        double oz = owner.lastTickPosZ + (owner.posZ - owner.lastTickPosZ) * (double)partialTick + this.socketOffset[2];
        float ageTicks = (float)laser.ticksExisted + partialTick;
        float rawProgress = Math.min(1.0f, ageTicks / FIRE_OUT_TICKS);
        float progress = (float)Math.sqrt(rawProgress);
        if (progress < 0.01f) {
            return;
        }
        double targetX = ox + (laser.getBeamEndX() - ox) * (double)progress;
        double targetY = oy + (laser.getBeamEndY() - oy) * (double)progress;
        double targetZ = oz + (laser.getBeamEndZ() - oz) * (double)progress;
        double lx = laser.lastTickPosX + (laser.posX - laser.lastTickPosX) * (double)partialTick;
        double ly = laser.lastTickPosY + (laser.posY - laser.lastTickPosY) * (double)partialTick;
        double lz = laser.lastTickPosZ + (laser.posZ - laser.lastTickPosZ) * (double)partialTick;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated((double)x, (double)y, (double)z);
            GL11.glTranslated((double)(-lx), (double)(-ly), (double)(-lz));
            this.laserRenderer.render(ox, oy, oz, targetX, targetY, targetZ, BEAM_SIZE);
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }
}
