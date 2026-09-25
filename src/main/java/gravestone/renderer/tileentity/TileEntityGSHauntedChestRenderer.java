package gravestone.renderer.tileentity;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import gravestone.core.Resources;
import gravestone.tileentity.TileEntityGSHauntedChest;
import java.util.Calendar;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class TileEntityGSHauntedChestRenderer extends TileEntitySpecialRenderer {
   private ModelChest chestModel = new ModelChest();
   private boolean isChristmas;

   public TileEntityGSHauntedChestRenderer() {
      Calendar calendar = Calendar.getInstance();
      if (calendar.get(2) + 1 == 12 && calendar.get(5) >= 24 && calendar.get(5) <= 26) {
         this.isChristmas = true;
      }

   }

   public void renderTileEntityChestAt(TileEntityGSHauntedChest te, double par2, double par4, double par6, float par8) {
      int metadata = 0;
      if (te.hasWorldObj()) {
         metadata = te.getBlockMetadata();
      }

      ModelChest modelchest = this.chestModel;
      int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
      int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
      int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
      GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
      int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
      GL11.glPushMatrix();
      try {
         if (this.isChristmas) {
            this.bindTexture(Resources.CHRISTMAS_CHEST);
         } else {
            this.bindTexture(Resources.DEFAULT_CHEST);
         }
         GL11.glEnable(32826);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glTranslatef((float)par2, (float)par4 + 1.0F, (float)par6 + 1.0F);
         GL11.glScalef(1.0F, -1.0F, -1.0F);
         GL11.glTranslatef(0.5F, 0.5F, 0.5F);
         float direction = 0.0F;
         switch(metadata) {
         case 2:
            direction = 180.0F;
            break;
         case 3:
            direction = 0.0F;
            break;
         case 4:
            direction = 90.0F;
            break;
         case 5:
            direction = -90.0F;
         }

         GL11.glRotatef(direction, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
         float f1 = te.prevLidAngle + (te.lidAngle - te.prevLidAngle) * par8;
         f1 = 1.0F - f1;
         f1 = 1.0F - f1 * f1 * f1;
         modelchest.chestLid.rotateAngleX = -(f1 * (float)Math.PI / 2.0F);
         modelchest.renderAll();
      } finally {
         GL11.glMatrixMode(GL11.GL_MODELVIEW);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
         GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
         GlTextureStateCompat.restore(previousTexture);
         GlTextureStateCompat.activate(previousActiveTexture);
         GlTextureStateCompat.activateClient(previousClientActiveTexture);
         GL11.glMatrixMode(previousMatrixMode);
      }
   }

   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float par8) {
      this.renderTileEntityChestAt((TileEntityGSHauntedChest)te, x, y, z, par8);
   }
}
