package gravestone.renderer.tileentity;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.block.enums.EnumSkullCandle;
import gravestone.core.Resources;
import gravestone.models.block.ModelSkullCandle;
import gravestone.tileentity.TileEntityGSSkullCandle;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class TileEntityGSSkullCandleRenderer extends TileEntitySpecialRenderer {
   private ModelSkullCandle skullCandleModel = new ModelSkullCandle();

   public void renderTileEntitySkullAt(TileEntityGSSkullCandle tileEntity,
         float x, float y, float z, float par8) {
      float rotation = 0.0F;
      byte meta;
      if (tileEntity.getWorldObj() != null) {
         rotation = (float)(tileEntity.getRotation() * 360) / 8.0F;
         meta = (byte)tileEntity.getBlockMetadata();
      } else {
         meta = (byte)tileEntity.blockMetadata;
      }

      GL11.glPushMatrix();
      try {
         this.bindSkullCandleTexture(EnumSkullCandle.getByID(meta));
         if (tileEntity.getWorldObj() == null) {
            GL11.glTranslatef(x + 0.5F, y + 2.2F, z + 0.5F);
            GL11.glScalef(1.5F, -1.5F, -1.5F);
         } else {
            GL11.glTranslatef(x + 0.5F, y + 1.5F, z + 0.5F);
            GL11.glScalef(1.0F, -1.0F, -1.0F);
         }
         GL11.glRotatef(rotation, 0.0F, 1.0F, 0.0F);
         this.skullCandleModel.renderAll();
      } finally {
         GL11.glPopMatrix();
      }
   }

   public void renderTileEntityAt(TileEntity tileEntity, double x, double y,
         double z, float par8) {
      this.renderTileEntitySkullAt((TileEntityGSSkullCandle)tileEntity,
         (float)x, (float)y, (float)z, par8);
   }

   private void bindSkullCandleTexture(EnumSkullCandle skullType) {
      switch (skullType) {
         case SKELETON_SKULL:
            this.bindTexture(Resources.SKELETON_SKULL_CANDLE);
            break;
         case WITHER_SKULL:
            this.bindTexture(Resources.WITHER_SKULL_CANDLE);
            break;
         case ZOMBIE_SKULL:
            this.bindTexture(Resources.ZOMBIE_SKULL_CANDLE);
      }
   }
}
