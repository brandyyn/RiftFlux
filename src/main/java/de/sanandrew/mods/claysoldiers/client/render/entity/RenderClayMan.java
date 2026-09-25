/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.Event
 *  org.lwjgl.opengl.GL11
 */
package de.sanandrew.mods.claysoldiers.client.render.entity;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import de.sanandrew.mods.claysoldiers.client.event.SoldierRenderEvent;
import de.sanandrew.mods.claysoldiers.client.model.ModelClayMan;
import de.sanandrew.mods.claysoldiers.client.util.ClientProxy;
import de.sanandrew.mods.claysoldiers.entity.EntityClayMan;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(value=Side.CLIENT)
public class RenderClayMan
extends RenderBiped {
    public RenderClayMan() {
        super(new ModelClayMan(), 0.1f);
    }

    @Override
    public void bindTexture(ResourceLocation resource) {
        super.bindTexture(resource);
    }

    @Override
    public void doRender(EntityLiving entityLiving, double x, double y, double z, float yaw, float partTicks) {
        if (ClientProxy.s_clayCamEntity == entityLiving && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0) {
            return;
        }
        this.doRenderClayMan((EntityClayMan)entityLiving, x, y, z, yaw, partTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving entityLiving) {
        return ((EntityClayMan)entityLiving).getTexture();
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entityLivingBase, float partTicks) {
        super.renderEquippedItems(entityLivingBase, partTicks);
        ClaySoldiersMod.EVENT_BUS.post((Event)new SoldierRenderEvent((EntityClayMan)entityLivingBase, SoldierRenderEvent.EnumRenderStage.EQUIPPED, this, 0.0, 0.0, 0.0, 0.0f, partTicks));
    }

    @Override
    protected void renderModel(EntityLivingBase entityLivingBase, float limbSwing, float limbSwingAmount, float rotFloat, float rotYaw, float rotPitch, float partTicks) {
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            super.renderModel(entityLivingBase, limbSwing, limbSwingAmount, rotFloat, rotYaw, rotPitch, partTicks);
            ClaySoldiersMod.EVENT_BUS.post((Event)new SoldierRenderEvent.RenderModelEvent((EntityClayMan)entityLivingBase, this, limbSwing, limbSwingAmount, rotFloat, rotYaw, rotPitch, partTicks));
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
        }
    }

    @Override
    protected void renderLivingAt(EntityLivingBase entityLivingBase, double x, double y, double z) {
        super.renderLivingAt(entityLivingBase, x, y, z);
        GL11.glScalef((float)0.2f, (float)0.2f, (float)0.2f);
        ClaySoldiersMod.EVENT_BUS.post((Event)new SoldierRenderEvent.RenderLivingEvent((EntityClayMan)entityLivingBase, this, x, y, z));
    }

    public ItemRenderer getItemRenderer() {
        return this.renderManager.itemRenderer;
    }

    private void doRenderClayMan(EntityClayMan clayMan, double x, double y, double z, float yaw, float partTicks) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            ClaySoldiersMod.EVENT_BUS.post((Event)new SoldierRenderEvent(clayMan, SoldierRenderEvent.EnumRenderStage.PRE, this, x, y, z, yaw, partTicks));
            super.doRender(clayMan, x, y, z, yaw, partTicks);
            ClaySoldiersMod.EVENT_BUS.post((Event)new SoldierRenderEvent(clayMan, SoldierRenderEvent.EnumRenderStage.POST, this, x, y, z, yaw, partTicks));
        } finally {
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY
            );
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }
}
