package com.voidsrift.riftflux.vortex.client.render.entity;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import com.voidsrift.riftflux.vortex.item.ModItems;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class RenderDeathRune extends Render {
   private ItemStack rune;

   public RenderDeathRune() {
      this.rune = new ItemStack(ModItems.runeThanatos);
   }

   public void doRender(Entity entity, double x, double y, double z, float p_76986_8_, float p_76986_9_) {
      int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
      int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
      int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
      float previousBrightnessX = OpenGlHelper.lastBrightnessX;
      float previousBrightnessY = OpenGlHelper.lastBrightnessY;
      GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
            | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
      GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
      GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
      int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
      GL11.glPushMatrix();
      try {
         double xShake = 0.0D;
         double yShake = 0.0D;
         double zShake = 0.0D;
         if (!Minecraft.getMinecraft().isGamePaused()) {
            xShake = (Math.random() - 0.5D) / 12.0D;
            yShake = (Math.random() - 0.5D) / 12.0D;
            zShake = (Math.random() - 0.25D) / 12.0D;
         }

         GL11.glTranslated(x + xShake, y + yShake + 0.05D, z + zShake);
         GL11.glScalef(0.8F, 0.8F, 0.8F);
         GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         Tessellator tessellator = Tessellator.instance;
         this.bindTexture(TextureMap.locationItemsTexture);
         IIcon icon = this.rune.getItem().getIcon(this.rune, 0);
         tessellator.startDrawingQuads();
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
         tessellator.addVertexWithUV(-0.5D, -0.25D, 0.0D, (double)icon.getMinU(), (double)icon.getMaxV());
         tessellator.addVertexWithUV(0.5D, -0.25D, 0.0D, (double)icon.getMaxU(), (double)icon.getMaxV());
         tessellator.addVertexWithUV(0.5D, 0.75D, 0.0D, (double)icon.getMaxU(), (double)icon.getMinV());
         tessellator.addVertexWithUV(-0.5D, 0.75D, 0.0D, (double)icon.getMinU(), (double)icon.getMinV());
         tessellator.draw();
      } finally {
         GL11.glMatrixMode(GL11.GL_MODELVIEW);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
         OpenGlHelper.setLightmapTextureCoords(
               OpenGlHelper.lightmapTexUnit,
               previousBrightnessX,
               previousBrightnessY);
         GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
         GlTextureStateCompat.restore(previousDefaultTexture);
         GlTextureStateCompat.activate(previousActiveTexture);
         GlTextureStateCompat.restore(previousActiveTextureBinding);
         GlTextureStateCompat.activateClient(previousClientActiveTexture);
         GL11.glMatrixMode(previousMatrixMode);
      }
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return null;
   }
}
