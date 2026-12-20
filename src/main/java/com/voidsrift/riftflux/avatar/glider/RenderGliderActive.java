package com.voidsrift.riftflux.avatar.glider;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderGliderActive extends Render {
    private static final ResourceLocation[] TEXTURES = createTextures();
    private final ModelGlider2 model = new ModelGlider2();

    /**
     * RenderManager calls entity renderers with the modelview matrix and the default texture unit
     * active, and this renderer only changes the matrix and the unit-0 texture binding. Both are
     * captured by Angelica's model batching, so no GL queries or attribute push are needed, and
     * vanilla avoids the driver round-trips those queries cost every frame.
     */
    @Override
    public void doRender(Entity ent, double d0, double d1, double d2, float f, float partial) {
        EntityGlider entity = (EntityGlider) ent;
        Entity rider = entity.ridingEntity;
        if (rider == null) {
            // A dismounted glider is removed on its next update; there is nothing to attach it to.
            return;
        }
        GL11.glPushMatrix();
        GL11.glTranslated(
                rider.lastTickPosX + (rider.posX - rider.lastTickPosX) * partial - this.renderManager.renderPosX,
                rider.lastTickPosY + (rider.posY - rider.lastTickPosY) * partial - this.renderManager.renderPosY
                        + (1.85f - rider.height),
                rider.lastTickPosZ + (rider.posZ - rider.lastTickPosZ) * partial - this.renderManager.renderPosZ
        );
        GL11.glRotatef(180.0f, 0.0f, 0.0f, 1.0f);
        GL11.glRotatef(180.0f, 0.0f, 1.0f, 0.0f);
        float yaw = interpAngle((float) entity.prevRotationYAW, (float) entity.rotationYAW, partial);
        float roll = interpAngle((float) entity.prevRotationRoll, (float) entity.rotationRoll, partial);
        float pitch = interpAngle((float) entity.prevRotationPitch, (float) entity.rotationPitch, partial);
        if (rider.onGround) {
            if (rider instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) rider;
                yaw = interpAngle(player.prevRenderYawOffset, player.renderYawOffset, partial);
            }
            roll = 0.0f;
            pitch = -82.0f;
        }
        GL11.glRotatef(yaw, 0.0f, 1.0f, 0.0f);
        if (Math.abs(rider.motionX) >= 0.01 || Math.abs(rider.motionZ) >= 0.01) {
            GL11.glRotatef(roll, 0.0f, 0.0f, 1.0f);
        }
        GL11.glRotatef(pitch, 1.0f, 0.0f, 0.0f);
        GL11.glTranslatef(-0.03125f, -0.4f, 0.4f);
        GL11.glScalef(1.2f, 1.2f, 1.2f);
        this.bindTexture(textureFor(entity.getColor()));
        this.model.render(entity, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }

    private static float interpAngle(float prev, float current, float partial) {
        float delta = current - prev;
        while (delta < -180.0f) {
            delta += 360.0f;
        }
        while (delta >= 180.0f) {
            delta -= 360.0f;
        }
        return prev + partial * delta;
    }

    private static ResourceLocation textureFor(int color) {
        return TEXTURES[color >= 0 && color < TEXTURES.length ? color : 1];
    }

    private static ResourceLocation[] createTextures() {
        ResourceLocation[] textures = new ResourceLocation[16];
        for (int color = 0; color < textures.length; color++) {
            textures[color] = new ResourceLocation(EntityGlider.getOpenTexture(color));
        }
        return textures;
    }
}
