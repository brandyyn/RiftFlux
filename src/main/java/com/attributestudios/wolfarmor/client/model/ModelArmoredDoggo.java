package com.attributestudios.wolfarmor.client.model;

import com.voidsrift.riftflux.mixin.accessor.wolfarmor.ModelWolfAccessor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
abstract class ModelArmoredDoggo extends ModelWolf {
    private ModelRenderer maneRoot;
    private ModelRenderer tailRoot;
    private ModelRenderer realHead;
    private ModelRenderer realTail;

    protected ModelArmoredDoggo() {
        this.textureWidth = 64;
        this.textureHeight = 32;
    }

    protected final ModelRenderer part(float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this, 0, 0);
        part.setRotationPoint(x, y, z);
        return part;
    }

    protected final ModelRenderer child(ModelRenderer parent, float x, float y, float z,
                                        float rotateX, float rotateY, float rotateZ) {
        ModelRenderer child = part(x, y, z);
        rotate(child, rotateX, rotateY, rotateZ);
        parent.addChild(child);
        return child;
    }

    protected final void box(ModelRenderer part, int textureX, int textureY, boolean mirror,
                             float x, float y, float z, int width, int height, int depth,
                             float deformation) {
        part.mirror = mirror;
        part.setTextureOffset(textureX, textureY);
        part.addBox(x, y, z, width, height, depth, deformation);
    }

    protected final void rotate(ModelRenderer part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
    }

    protected final void installManeAndTail(ModelRenderer mane, ModelRenderer tail) {
        this.wolfHeadMain = adaptRoot(this.wolfHeadMain);
        this.wolfBody = adaptRoot(this.wolfBody);
        this.wolfLeg1 = adaptRoot(this.wolfLeg1);
        this.wolfLeg2 = adaptRoot(this.wolfLeg2);
        this.wolfLeg3 = adaptRoot(this.wolfLeg3);
        this.wolfLeg4 = adaptRoot(this.wolfLeg4);
        this.maneRoot = adaptRoot(mane);
        this.tailRoot = adaptRoot(tail);
        this.realHead = insertRoll(this.wolfHeadMain);
        this.realTail = insertRoll(this.tailRoot);
        ModelWolfAccessor accessor = (ModelWolfAccessor) this;
        accessor.riftflux$setWolfMane(this.maneRoot);
        accessor.riftflux$setWolfTail(this.tailRoot);
    }

    private ModelRenderer insertRoll(ModelRenderer root) {
        ModelRenderer geometry = (ModelRenderer) root.childModels.get(0);
        ModelRenderer roll = part(0.0F, 0.0F, 0.0F);
        root.childModels.clear();
        root.addChild(roll);
        roll.addChild(geometry);
        return roll;
    }

    private ModelRenderer adaptRoot(ModelRenderer geometry) {
        ModelRenderer root = part(geometry.rotationPointX, geometry.rotationPointY, geometry.rotationPointZ);
        // Modern wolf cubes are one pixel farther along local X than 1.7 wolf cubes.
        // Move the geometry, not the animated pivot, so turns and sitting still fit the host wolf.
        geometry.setRotationPoint(-1.0F, 0.0F, 0.0F);
        root.addChild(geometry);
        return root;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing,
                                    float limbSwingAmount, float partialTicks) {
        super.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        // Preserve ModelWolf's Y/X/Z head and tail rotation order inside a recursive hierarchy.
        this.realHead.rotateAngleZ = this.wolfHeadMain.rotateAngleZ;
        this.wolfHeadMain.rotateAngleZ = 0.0F;
        this.realTail.rotateAngleZ = this.tailRoot.rotateAngleZ;
        this.tailRoot.rotateAngleZ = 0.0F;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float tailRotation,
                       float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, tailRotation, netHeadYaw, headPitch, scale, entity);
        // ModelWolf.renderWithRotation omits children. Feathers, horns and tail need recursive rendering.
        if (this.isChild) {
            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(0.0F, 5.0F * scale, 2.0F * scale);
                this.wolfHeadMain.render(scale);
            } finally {
                GL11.glPopMatrix();
            }
            GL11.glPushMatrix();
            try {
                GL11.glScalef(0.5F, 0.5F, 0.5F);
                GL11.glTranslatef(0.0F, 24.0F * scale, 0.0F);
                renderBody(scale);
            } finally {
                GL11.glPopMatrix();
            }
        } else {
            this.wolfHeadMain.render(scale);
            renderBody(scale);
        }
    }

    private void renderBody(float scale) {
        this.wolfBody.render(scale);
        this.wolfLeg1.render(scale);
        this.wolfLeg2.render(scale);
        this.wolfLeg3.render(scale);
        this.wolfLeg4.render(scale);
        this.tailRoot.render(scale);
        this.maneRoot.render(scale);
    }
}
