package net.nmccoy.legendgear.legacy.render;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.nmccoy.legendgear.legacy.blocks.TileEntityPedestal;

public class TileEntityPedestalRender extends TileEntitySpecialRenderer {
    private static final String WDMLA_ROOT = "com.gtnewhorizons.wdmla.";
    private static final String WAILA_ROOT = "mcp.mobius.waila.";
    private static final ResourceLocation ENCHANTED_ITEM_GLINT =
            new ResourceLocation("textures/misc/enchanted_item_glint.png");

	public TileEntityPedestalRender() {
		// TODO Auto-generated constructor stub
	}

	@Override
	public void renderTileEntityAt(TileEntity var1, double var2, double var4,
			double var6, float var8) {
		if (isTooltipPreviewRender()) {
			return;
		}
		TileEntityPedestal tep = (TileEntityPedestal)var1;
		if(tep.contents != null)
		{
			int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
			int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
			int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
			int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
			GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
			GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
			int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
			GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPushMatrix();
			try {
		        GL11.glTranslatef((float)var2+0.5f, (float)var4+0.9f, (float)var6+0.5f);
	       
	        float yaw = 0;
	        if((tep.getBlockMetadata() & 2) == 0) yaw = 90;
	        
	        GL11.glRotatef(yaw, 0, 1, 0);
	        
	        
	        GL11.glRotatef(135f, 0, 0, 1);
	        
	        
	        GL11.glTranslatef(-0.5f, -0.5f, 0.03125F);
	        
			IIcon icon = tep.contents.getItem().getIcon(tep.contents, 0);
			if (icon == null) {
				icon = tep.contents.getIconIndex();
			}
			if (icon == null) {
				return;
			}

			ResourceLocation atlas = tep.contents.getItemSpriteNumber() == 0
					? TextureMap.locationBlocksTexture
					: TextureMap.locationItemsTexture;
			Minecraft.getMinecraft().getTextureManager().bindTexture(atlas);
	        
	        
	        ItemRenderer.renderItemIn2D(Tessellator.instance, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), 0.0625F);
	        
	        if (tep.contents.hasEffect())
            {
                GL11.glDepthFunc(GL11.GL_EQUAL);
                GL11.glDisable(GL11.GL_LIGHTING);
                Minecraft.getMinecraft().getTextureManager().bindTexture(ENCHANTED_ITEM_GLINT);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE);
                float var14 = 0.76F;
                GL11.glColor4f(0.5F * var14, 0.25F * var14, 0.8F * var14, 1.0F);
                GL11.glMatrixMode(GL11.GL_TEXTURE);
                GL11.glPushMatrix();
                float var15 = 0.125F;
                GL11.glScalef(var15, var15, var15);
                long now = Minecraft.getSystemTime();
                float var16 = (float)(now % 3000L) / 3000.0F * 8.0F;
                GL11.glTranslatef(var16, 0.0F, 0.0F);
                GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                try {
                    ItemRenderer.renderItemIn2D(Tessellator.instance, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                } finally {
                    GL11.glPopMatrix();
                }
                GL11.glPushMatrix();
                GL11.glScalef(var15, var15, var15);
                var16 = (float)(now % 4873L) / 4873.0F * 8.0F;
                GL11.glTranslatef(-var16, 0.0F, 0.0F);
                GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                try {
                    ItemRenderer.renderItemIn2D(Tessellator.instance, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                } finally {
                    GL11.glPopMatrix();
                }
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glEnable(GL11.GL_LIGHTING);
                GL11.glDepthFunc(GL11.GL_LEQUAL);
            }
	        
			} finally {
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

	private static boolean isTooltipPreviewRender() {
        // HUD/GUI previews only draw outside the world pass; skip the per-draw stack capture inside it.
        if (com.voidsrift.riftflux.client.WorldRenderPass.isActive()) return false;
		StackTraceElement[] stack = Thread.currentThread().getStackTrace();
		for (int i = 0; i < stack.length; i++) {
			String className = stack[i].getClassName();
			if (className == null) {
				continue;
			}
			if (className.startsWith(WDMLA_ROOT) || className.startsWith(WAILA_ROOT)) {
				return true;
			}
		}
		return false;
	}

}


