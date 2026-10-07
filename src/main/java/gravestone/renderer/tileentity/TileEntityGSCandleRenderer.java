package gravestone.renderer.tileentity;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import gravestone.core.Resources;
import gravestone.models.block.ModelCandle;
import gravestone.tileentity.TileEntityGSCandle;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class TileEntityGSCandleRenderer extends TileEntitySpecialRenderer {
   private ModelCandle candleModel = new ModelCandle();

   public void renderTileEntityCandleAt(TileEntityGSCandle tileEntity,
         float x, float y, float z, float par8) {
      int previousActiveTexture = GL11.glGetInteger(34016);
      int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
      int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
      GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
      int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
      GL11.glPushMatrix();
      try {
         this.bindTexture(Resources.CANDLE);
         if (tileEntity.getWorldObj() == null) {
            GL11.glTranslatef(x + 0.5F, y + 3.7F, z + 0.5F);
            GL11.glScalef(2.5F, -2.5F, -2.5F);
         } else {
            GL11.glTranslatef(x + 0.5F, y + 1.5F, z + 0.5F);
            GL11.glScalef(1.0F, -1.0F, -1.0F);
         }
         GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
         this.candleModel.renderAll();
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

   public void renderTileEntityAt(TileEntity tileEntity, double x, double y,
         double z, float par8) {
      this.renderTileEntityCandleAt((TileEntityGSCandle)tileEntity,
         (float)x, (float)y, (float)z, par8);
   }
}
