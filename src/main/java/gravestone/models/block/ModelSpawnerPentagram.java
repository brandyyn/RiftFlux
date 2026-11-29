package gravestone.models.block;

import gravestone.renderer.tileentity.TileEntityGSSpawnerRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ModelSpawnerPentagram extends ModelBase {
   private ModelRenderer pentagram;
   // All five candles have identical geometry and no per-position animation.
   // Share their ModelRenderer display lists; placement stays in the matrices.
   private final ModelSkullCandle candle;
   private ResourceLocation candleTexture;

   public ModelSpawnerPentagram(ResourceLocation candleTexture) {
      this.candleTexture = candleTexture;
      this.textureWidth = 32;
      this.textureHeight = 32;
      this.pentagram = new ModelRenderer(this, -32, -32);
      this.pentagram.addBox(0.0F, 0.0F, 0.0F, 32, 0, 32);
      this.pentagram.setRotationPoint(-16.0F, 24.0F, -16.0F);
      this.candle = new ModelSkullCandle();
   }

   private void setRotation(ModelRenderer model, float x, float y, float z) {
      model.rotateAngleX = x;
      model.rotateAngleY = y;
      model.rotateAngleZ = z;
   }

   public void renderAll() {
      this.pentagram.render(0.0625F);
      TileEntityGSSpawnerRenderer.instance.bindTextureByName(this.candleTexture);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0D, 0.0D, 1.0D);
      GL11.glRotated(180.0D, 0.0D, 1.0D, 0.0D);
      this.candle.renderAll();
      GL11.glPopMatrix();
      TileEntityGSSpawnerRenderer.instance.bindTextureByName(this.candleTexture);
      GL11.glPushMatrix();
      GL11.glTranslated(0.95D, 0.0D, 0.3D);
      GL11.glRotated(252.0D, 0.0D, 1.0D, 0.0D);
      this.candle.renderAll();
      GL11.glPopMatrix();
      TileEntityGSSpawnerRenderer.instance.bindTextureByName(this.candleTexture);
      GL11.glPushMatrix();
      GL11.glTranslated(-0.95D, 0.0D, 0.3D);
      GL11.glRotated(108.0D, 0.0D, 1.0D, 0.0D);
      this.candle.renderAll();
      GL11.glPopMatrix();
      TileEntityGSSpawnerRenderer.instance.bindTextureByName(this.candleTexture);
      GL11.glPushMatrix();
      GL11.glTranslated(-0.59D, 0.0D, -0.8D);
      GL11.glRotated(36.0D, 0.0D, 1.0D, 0.0D);
      this.candle.renderAll();
      GL11.glPopMatrix();
      TileEntityGSSpawnerRenderer.instance.bindTextureByName(this.candleTexture);
      GL11.glPushMatrix();
      GL11.glTranslated(0.61D, 0.0D, -0.8D);
      GL11.glRotated(-36.0D, 0.0D, 1.0D, 0.0D);
      this.candle.renderAll();
      GL11.glPopMatrix();
   }
}
