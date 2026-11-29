package gravestone.models.block.graves;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.models.block.ModelGraveStone;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

/**
 * Ferret statue using the normal Gravestone pet-stone material.
 *
 * The live ferret model is 64x64, but Gravestone's pet statue textures are
 * 64x32. This is deliberately a separate model so every ModelRenderer uses
 * the grave texture dimensions and UV layout. The UVs below are all inside
 * opaque regions of the normal dog-grave material; using the live ferret UVs
 * here sampled transparent atlas space and made whole parts disappear.
 */
@SideOnly(Side.CLIENT)
public class ModelFerretStatueGraveStone extends ModelGraveStone {
   private static final float MODEL_SCALE = 0.7F;
   private static final float MODEL_DROP = 0.64285713F;
   // The original ferret hierarchy spans z=-15..12. Move its midpoint to
   // the grave renderer's rotation origin before block-facing rotation.
   private static final float MODEL_CENTER_Z = 1.5F;

   private final ModelRenderer ferretMain;
   private final ModelRenderer leftBackLeg;
   private final ModelRenderer rightBackLeg;
   private final ModelRenderer chest;
   private final ModelRenderer rightFrontLeg;
   private final ModelRenderer leftFrontLeg;
   private final ModelRenderer head;
   private final ModelRenderer tail;
   private final ModelRenderer tailOffset;

   public ModelFerretStatueGraveStone() {
      this.textureWidth = 64;
      this.textureHeight = 32;

      ferretMain = new ModelRenderer(this);
      ferretMain.setRotationPoint(0.0F, 18.5F, 8.0F);
      ferretMain.cubeList.add(new ModelBox(ferretMain, 21, 0,
            -3.0F, -2.5F, -8.0F, 6, 5, 8, 0.0F));

      leftBackLeg = new ModelRenderer(this);
      leftBackLeg.setRotationPoint(2.0F, 2.5F, -1.0F);
      ferretMain.addChild(leftBackLeg);
      leftBackLeg.cubeList.add(new ModelBox(leftBackLeg, 4, 0,
            -1.0F, 0.0F, -1.0F, 2, 3, 2, 0.0F));

      rightBackLeg = new ModelRenderer(this);
      rightBackLeg.setRotationPoint(-2.0F, 2.5F, -1.0F);
      ferretMain.addChild(rightBackLeg);
      rightBackLeg.cubeList.add(new ModelBox(rightBackLeg, 4, 0,
            -1.0F, 0.0F, -1.0F, 2, 3, 2, 0.0F));

      chest = new ModelRenderer(this);
      chest.setRotationPoint(0.0F, 0.0F, -8.0F);
      ferretMain.addChild(chest);
      chest.cubeList.add(new ModelBox(chest, 21, 0,
            -3.0F, -2.5F, -8.0F, 6, 5, 8, 0.0F));

      rightFrontLeg = new ModelRenderer(this);
      rightFrontLeg.setRotationPoint(-2.0F, 2.5F, -7.0F);
      chest.addChild(rightFrontLeg);
      rightFrontLeg.cubeList.add(new ModelBox(rightFrontLeg, 4, 0,
            -1.0F, 0.0F, -1.0F, 2, 3, 2, 0.0F));

      leftFrontLeg = new ModelRenderer(this);
      leftFrontLeg.setRotationPoint(2.0F, 2.5F, -7.0F);
      chest.addChild(leftFrontLeg);
      leftFrontLeg.cubeList.add(new ModelBox(leftFrontLeg, 4, 0,
            -1.0F, 0.0F, -1.0F, 2, 3, 2, 0.0F));

      head = new ModelRenderer(this);
      head.setRotationPoint(0.0F, 0.0F, -8.0F);
      chest.addChild(head);
      head.cubeList.add(new ModelBox(head, 23, 2,
            -3.0F, -2.5F, -5.0F, 6, 5, 5, 0.0F));
      head.cubeList.add(new ModelBox(head, 4, 0,
            -2.0F, -0.5F, -7.0F, 4, 3, 2, 0.0F));

      tail = new ModelRenderer(this);
      tail.setRotationPoint(0.0F, -0.6F, -0.6F);
      ferretMain.addChild(tail);

      tailOffset = new ModelRenderer(this);
      tailOffset.setRotationPoint(0.0F, 0.0F, 0.0F);
      tail.addChild(tailOffset);
      tailOffset.rotateAngleX = -0.3054F;
      // A 3x3x12 box cannot fit all six UV faces in the 64x32 dog-grave
      // atlas. Split it without changing the silhouette so both segments
      // remain fully textured instead of losing the tail to transparent UVs.
      tailOffset.cubeList.add(new ModelBox(tailOffset, 22, 1,
            -1.5F, -2.0F, 0.0F, 3, 3, 6, 0.0F));
      tailOffset.cubeList.add(new ModelBox(tailOffset, 22, 1,
            -1.5F, -2.0F, 6.0F, 3, 3, 6, 0.0F));
   }

   @Override
   public void renderAll() {
      GL11.glPushMatrix();
      GL11.glScalef(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
      GL11.glTranslatef(0.0F, MODEL_DROP, MODEL_CENTER_Z);
      ferretMain.render(0.0625F);
      GL11.glPopMatrix();
   }

   @Override
   public void emitAll(gravestone.renderer.GraveMeshEmitter e) {
      e.push();
      e.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
      e.translate(0.0F, MODEL_DROP, MODEL_CENTER_Z);
      e.part(ferretMain, 0.0625F);
      e.pop();
   }
}
