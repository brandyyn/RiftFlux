package com.voidsrift.riftflux.vortex.client.model.item;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class ModelRucksack extends ModelBiped {
   private static final float WIDTH_SCALE = 1.01F;

   private float red = 1.0F;
   private float green = 1.0F;
   private float blue = 1.0F;
   public ModelRenderer rucksackBase;
   public ModelRenderer rucksackFlap;
   public ModelRenderer rucksackPouch;
   public ModelRenderer rucksackLock;
   public ModelRenderer rucksackFlapFront1;
   public ModelRenderer rucksackFlapFront2;
   public ModelRenderer rucksackFlapLeft1;
   public ModelRenderer rucksackFlapLeft2;
   public ModelRenderer rucksackFlapRight1;
   public ModelRenderer rucksackFlapRight2;

   public ModelRucksack() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.rucksackLock = new ModelRenderer(this, 0, 26);
      this.rucksackLock.setRotationPoint(0.0F, -0.3F, 5.0F);
      this.rucksackLock.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
      this.rucksackFlapLeft2 = new ModelRenderer(this, 26, 12);
      this.rucksackFlapLeft2.setRotationPoint(3.7F, -2.0F, 1.5F);
      this.rucksackFlapLeft2.addBox(-0.5F, -1.0F, -1.5F, 1, 2, 3, 0.0F);
      this.rucksackFlap = new ModelRenderer(this, 0, 12);
      this.rucksackFlap.setRotationPoint(0.0F, 4.5F, 2.0F);
      this.rucksackFlap.addBox(-4.0F, -2.99F, 0.0F, 8, 3, 5, 0.0F);
      this.rucksackPouch = new ModelRenderer(this, 0, 20);
      this.rucksackPouch.setRotationPoint(0.0F, 8.5F, 6.6F);
      this.rucksackPouch.addBox(-3.0F, -2.0F, -0.5F, 6, 4, 2, 0.0F);
      this.rucksackFlapRight1 = new ModelRenderer(this, 26, 17);
      this.rucksackFlapRight1.setRotationPoint(-3.7F, -1.5F, 3.7F);
      this.rucksackFlapRight1.addBox(-0.5F, -1.5F, -1.5F, 1, 3, 3, 0.0F);
      this.rucksackFlapRight2 = new ModelRenderer(this, 26, 23);
      this.rucksackFlapRight2.setRotationPoint(-3.7F, -2.0F, 1.5F);
      this.rucksackFlapRight2.addBox(-0.5F, -1.0F, -1.5F, 1, 2, 3, 0.0F);
      this.rucksackFlapFront2 = new ModelRenderer(this, 26, 4);
      this.rucksackFlapFront2.setRotationPoint(0.0F, 1.0F, 4.7005F);
      this.rucksackFlapFront2.addBox(-3.0F, -1.5F, -0.5F, 6, 1, 1, 0.0F);
      this.rucksackFlapFront1 = new ModelRenderer(this, 26, 0);
      this.rucksackFlapFront1.setRotationPoint(0.0F, -1.5F, 4.7F);
      this.rucksackFlapFront1.addBox(-3.5F, -1.5F, -0.5F, 7, 3, 1, 0.0F);
      this.rucksackFlapLeft1 = new ModelRenderer(this, 26, 6);
      this.rucksackFlapLeft1.setRotationPoint(3.71F, -1.5F, 3.7F);
      this.rucksackFlapLeft1.addBox(-0.5F, -1.5F, -1.5F, 1, 3, 3, 0.0F);
      this.rucksackBase = new ModelRenderer(this, 0, 0);
      this.rucksackBase.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.rucksackBase.addBox(-4.0F, 4.5F, 2.0F, 8, 7, 5, 0.0F);
      this.rucksackFlap.addChild(this.rucksackLock);
      this.rucksackFlap.addChild(this.rucksackFlapLeft2);
      this.rucksackBase.addChild(this.rucksackFlap);
      this.rucksackBase.addChild(this.rucksackPouch);
      this.rucksackFlap.addChild(this.rucksackFlapRight1);
      this.rucksackFlap.addChild(this.rucksackFlapRight2);
      this.rucksackFlap.addChild(this.rucksackFlapFront2);
      this.rucksackFlap.addChild(this.rucksackFlapFront1);
      this.rucksackFlap.addChild(this.rucksackFlapLeft1);
      this.bipedHeadwear.cubeList.clear();
      this.bipedHead.cubeList.clear();
      this.bipedBody.cubeList.clear();
      this.bipedRightArm.cubeList.clear();
      this.bipedLeftArm.cubeList.clear();
      this.bipedRightLeg.cubeList.clear();
      this.bipedLeftLeg.cubeList.clear();
      this.bipedBody.addChild(this.rucksackBase);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }

   public void setColor(int color) {
      this.red = (float)(color >> 16 & 255) / 255.0F;
      this.green = (float)(color >> 8 & 255) / 255.0F;
      this.blue = (float)(color & 255) / 255.0F;
   }

   @Override
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                      float netHeadYaw, float headPitch, float scale) {
      GL11.glColor4f(this.red, this.green, this.blue, 1.0F);
      GL11.glPushMatrix();
      GL11.glScalef(WIDTH_SCALE, 1.0F, 1.0F);
      super.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
