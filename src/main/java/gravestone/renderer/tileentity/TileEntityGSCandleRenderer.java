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
         GL11.glPopMatrix();
      }
   }

   public void renderTileEntityAt(TileEntity tileEntity, double x, double y,
         double z, float par8) {
      this.renderTileEntityCandleAt((TileEntityGSCandle)tileEntity,
         (float)x, (float)y, (float)z, par8);
   }
}
