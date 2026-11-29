package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import com.voidsrift.riftflux.drawncarts.entity.EntityPlow;
import net.minecraft.client.model.ModelRenderer;

/** Port of AstikorCarts' {@code PlowModel}: three blade shafts that swing down while plowing. */
public final class ModelPlow extends ModelCart {
    public final ModelRenderer parts;
    public final ModelRenderer[] shaftUpper = new ModelRenderer[3];
    public final ModelRenderer[] shaftLower = new ModelRenderer[3];

    public ModelPlow() {
        ModelRenderer axis = part(0, 0);
        axis.addBox(-12.5F, -1.0F, -1.0F, 25, 2, 2);
        ModelRenderer triangle0 = part(0, 4);
        triangle0.addBox(-7.5F, -9.0F, 0.0F, 15, 2, 2);
        ModelRenderer triangle1 = rotate(part(0, 11), 0.0F, 0.0F, -0.175F);
        triangle1.addBox(-5.0F, -9.0F, 0.5F, 2, 14, 2);
        ModelRenderer triangle2 = rotate(part(0, 11), 0.0F, 0.0F, 0.175F);
        triangle2.mirror = true;
        triangle2.addBox(3.0F, -9.0F, 0.5F, 2, 14, 2);
        ModelRenderer shaft = rotate(part(0, 8), 0.0F, 0.0F, -0.07F);
        shaft.addBox(0.0F, 0.0F, -8.0F, 20, 2, 1);
        shaft.addBox(0.0F, 0.0F, 7.0F, 20, 2, 1);
        ModelRenderer shaftConnector = rotate(part(0, 27), 0.0F, 0.0F, -0.26F);
        shaftConnector.addBox(-16.0F, 0.0F, -8.0F, 16, 2, 1);
        shaftConnector.addBox(-16.0F, 0.0F, 7.0F, 16, 2, 1);
        ModelRenderer shafts = rotate(new ModelRenderer(this), 0.0F, HALF_PI, 0.0F);
        shafts.setRotationPoint(0.0F, 0.0F, -14.0F);
        shafts.addChild(shaft);
        shafts.addChild(shaftConnector);
        for (int i = 0; i < 3; i++) {
            ModelRenderer upper = rotate(part(56, 0), 0.0F, -0.523599F + 0.5235988F * i, 0.0F);
            upper.addBox(-1.0F, -2.0F, -2.0F, 2, 30, 2);
            upper.setRotationPoint(-3.0F + 3 * i, -7.0F, 0.0F);
            ModelRenderer lower = rotate(part(42, 4), 0.7853982F, 0.0F, 0.0F);
            lower.addBox(-1.0F, -0.7F, -0.7F, 2, 10, 2);
            lower.setRotationPoint(0.0F, 28.0F, -1.0F);
            upper.addChild(lower);
            this.shaftUpper[i] = upper;
            this.shaftLower[i] = lower;
        }
        ModelRenderer handle = rotate(part(50, 4), HALF_PI, 0.0F, 0.0F);
        handle.addBox(-0.5F, 0.0F, -0.5F, 1, 18, 1);
        handle.setRotationPoint(0.0F, 33.0F, 5.0F);
        this.shaftUpper[1].addChild(handle);
        ModelRenderer grip = rotate(part(50, 23), 0.7853982F, 0.0F, 0.0F);
        grip.addBox(-0.5F, 0.0F, -1.0F, 1, 5, 1);
        grip.setRotationPoint(0.0F, 32.8F, 21.0F);
        this.shaftUpper[1].addChild(grip);
        this.parts = new ModelRenderer(this);
        this.parts.setRotationPoint(0.0F, -5.0F, -1.0F);
        this.parts.addChild(shafts);
        this.parts.addChild(triangle0);
        this.parts.addChild(triangle1);
        this.parts.addChild(triangle2);
        for (ModelRenderer upper : this.shaftUpper) {
            this.parts.addChild(upper);
        }
        this.body.addChild(axis);
        this.body.addChild(this.parts);
    }

    @Override
    public void setupAnim(EntityDrawn cart, float delta, float pitch) {
        super.setupAnim(cart, delta, pitch);
        float angle = ((EntityPlow) cart).isPlowing() ? (float) (Math.PI / 4.0D - Math.toRadians(pitch)) : 1.2566371F;
        for (ModelRenderer upper : this.shaftUpper) {
            upper.rotateAngleX = angle;
        }
    }
}
