package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.invasion.wyrm.LaserBoltRenderer;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormLaser;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class RenderWormLaser
extends Render {
    private static final float BEAM_SIZE = 0.8f;
    private static final float FIRE_OUT_TICKS = 6.0f;
    private final LaserBoltRenderer laserRenderer = new LaserBoltRenderer();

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
        Vec3 socketOff = owner.getEyeSocketOffset(laser.isPositiveZEye(), yaw, pitch, roll);
        double ox = owner.lastTickPosX + (owner.posX - owner.lastTickPosX) * (double)partialTick + socketOff.xCoord;
        double oy = owner.lastTickPosY + (owner.posY - owner.lastTickPosY) * (double)partialTick + socketOff.yCoord;
        double oz = owner.lastTickPosZ + (owner.posZ - owner.lastTickPosZ) * (double)partialTick + socketOff.zCoord;
        Vec3 origin = Vec3.createVectorHelper(ox, oy, oz);
        Vec3 fullTarget = Vec3.createVectorHelper(laser.getBeamEndX(), laser.getBeamEndY(), laser.getBeamEndZ());
        float ageTicks = (float)laser.ticksExisted + partialTick;
        float rawProgress = Math.min(1.0f, ageTicks / 6.0f);
        float progress = (float)Math.sqrt(rawProgress);
        if (progress < 0.01f) {
            return;
        }
        Vec3 target = Vec3.createVectorHelper(origin.xCoord + (fullTarget.xCoord - origin.xCoord) * (double)progress, origin.yCoord + (fullTarget.yCoord - origin.yCoord) * (double)progress, origin.zCoord + (fullTarget.zCoord - origin.zCoord) * (double)progress);
        double lx = laser.lastTickPosX + (laser.posX - laser.lastTickPosX) * (double)partialTick;
        double ly = laser.lastTickPosY + (laser.posY - laser.lastTickPosY) * (double)partialTick;
        double lz = laser.lastTickPosZ + (laser.posZ - laser.lastTickPosZ) * (double)partialTick;
        GL11.glPushMatrix();
        GL11.glTranslated((double)x, (double)y, (double)z);
        GL11.glTranslated((double)(-lx), (double)(-ly), (double)(-lz));
        this.laserRenderer.render(origin, target, 0.8f);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }
}

