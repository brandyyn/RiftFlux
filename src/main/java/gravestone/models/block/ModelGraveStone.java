package gravestone.models.block;

import com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.core.Resources;
import gravestone.renderer.GSGlintAnimation;
import gravestone.renderer.tileentity.TileEntityGSGraveStoneRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

@SideOnly(Side.CLIENT)
public abstract class ModelGraveStone extends ModelBase {
   private static final float GLINT_INFLATE = 1.004F;
   public abstract void renderAll();

   /**
    * Writes the same geometry as renderAll into a cached mesh, mirroring its renderAll transforms exactly (see
    * GraveMeshEmitter). Only the grave shapes the grave renderer meshes implement it; memorial models render
    * immediately and never reach this.
    */
   public void emitAll(gravestone.renderer.GraveMeshEmitter emitter) {
      throw new UnsupportedOperationException(getClass().getName() + " has no mesh geometry");
   }

   protected void setRotation(ModelRenderer model, float x, float y, float z) {
      model.rotateAngleX = x;
      model.rotateAngleY = y;
      model.rotateAngleZ = z;
   }

   public void customRender(boolean enchanted) {
      if (enchanted) {
         this.renderEnchanted();
      } else {
         this.renderAll();
      }

   }

   public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
   }

   public void renderEnchanted() {
      this.renderAll();
      this.renderEnchantment();
   }

   public void renderEnchanted(int customGlint) {
      this.renderAll();
      EnchantHelper.GlintColor color = EnchantHelper.resolveGlintColor(customGlint);
      if (color.render) {
         this.renderEnchantment(color);
      }
   }

   protected void renderEnchantment() {
      this.renderEnchantment((EnchantHelper.GlintColor)null);
   }

   private void renderEnchantment(EnchantHelper.GlintColor color) {
      double elapsedSeconds = GSGlintAnimation.getElapsedSeconds();
      boolean lightingEnabled = GL11.glIsEnabled(GL11.GL_LIGHTING);
      boolean blendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
      boolean depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
      int depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
      int blendSource = GL11.glGetInteger(GL11.GL_BLEND_SRC);
      int blendDestination = GL11.glGetInteger(GL11.GL_BLEND_DST);
      int blendEquation = GL11.glGetInteger(GL14.GL_BLEND_EQUATION);
      TileEntityGSGraveStoneRenderer.instance.bindTextureByName(Resources.SWORD_AURA);
      GL11.glEnable(3042);
      GL11.glDepthMask(true);
      GL11.glBlendFunc(768, 1);
      // Drawn on a 0.4% larger copy of the model so the glint never shares depth with the base pass: coplanar
      // redraws z-fight once Angelica batches and CPU-transforms the parts.
      GL11.glPushMatrix();
      GL11.glScalef(GLINT_INFLATE, GLINT_INFLATE, GLINT_INFLATE);
      GL11.glMatrixMode(GL11.GL_TEXTURE);
      GL11.glPushMatrix();

      for(int var21 = 0; var21 < 3; ++var21) {
         GL11.glDisable(2896);
         float var22 = 0.76F;
         if (color == null) {
            GL11.glColor4f(0.5F * var22, 0.25F * var22, 0.8F * var22, 1.0F);
         } else {
            GL11.glColor4f(color.red, color.green, color.blue, 1.0F);
         }
         GL11.glBlendFunc(768, 1);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         float var23 = (float)(elapsedSeconds * (0.24D + (double)var21 * 0.36D));
         float var24 = 0.33333334F;
         GL11.glScalef(var24, var24, var24);
         GL11.glRotatef(30.0F - (float)var21 * 60.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, var23, 0.0F);
         GL11.glMatrixMode(5888);
         this.renderAll();
      }

      GL11.glMatrixMode(GL11.GL_TEXTURE);
      GL11.glPopMatrix();
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
      GL11.glPopMatrix();
      setEnabled(GL11.GL_LIGHTING, lightingEnabled);
      setEnabled(GL11.GL_BLEND, blendEnabled);
      GL11.glDepthMask(depthMask);
      GL11.glDepthFunc(depthFunc);
      GL11.glBlendFunc(blendSource, blendDestination);
      GL14.glBlendEquation(blendEquation);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static void setEnabled(int capability, boolean enabled) {
      if (enabled) {
         GL11.glEnable(capability);
      } else {
         GL11.glDisable(capability);
      }
   }
}
