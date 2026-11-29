package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

/**
 * Body and two spoked wheels shared by every cart, on a 64x64 texture. Port of AstikorCarts' {@code CartModel}; the
 * 1.18 part definitions map one to one onto {@link ModelRenderer} boxes and children.
 */
public abstract class ModelCart extends ModelBase {
    static final float HALF_PI = (float) Math.PI / 2.0F;
    public final ModelRenderer body;
    public final ModelRenderer leftWheel;
    public final ModelRenderer rightWheel;

    protected ModelCart() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.leftWheel = part(46, 60);
        this.leftWheel.setRotationPoint(14.5F, -11.0F, 1.0F);
        this.leftWheel.addBox(-2.0F, -1.0F, -1.0F, 2, 2, 2);
        addSpokes(this.leftWheel, -2.0F, -1.5F);
        this.rightWheel = part(46, 60);
        this.rightWheel.setRotationPoint(-14.5F, -11.0F, 1.0F);
        this.rightWheel.addBox(0.0F, -1.0F, -1.0F, 2, 2, 2);
        addSpokes(this.rightWheel, 0.0F, 0.5F);
        this.body = new ModelRenderer(this);
        this.body.setRotationPoint(0.0F, -11.0F, 1.0F);
    }

    private void addSpokes(ModelRenderer wheel, float rimX, float spokeX) {
        for (int i = 0; i < 8; i++) {
            ModelRenderer rim = part(58, 54);
            rim.addBox(rimX, -4.5F, 9.86F, 2, 9, 1);
            rim.rotateAngleX = i * (float) Math.PI / 4.0F;
            wheel.addChild(rim);
            ModelRenderer spoke = part(54, 54);
            spoke.addBox(spokeX, 1.0F, -0.5F, 1, 9, 1);
            spoke.rotateAngleX = i * (float) Math.PI / 4.0F;
            wheel.addChild(spoke);
        }
    }

    protected final ModelRenderer part(int u, int v) {
        return new ModelRenderer(this, u, v);
    }

    protected static ModelRenderer rotate(ModelRenderer part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
        return part;
    }

    public void renderCart(float scale) {
        this.body.render(scale);
        this.leftWheel.render(scale);
        this.rightWheel.render(scale);
    }

    public void setupAnim(EntityDrawn cart, float delta, float pitch) {
        this.body.rotateAngleX = (float) Math.toRadians(pitch);
        this.rightWheel.rotateAngleX = (float) (cart.getWheelRotation(0) + cart.getWheelRotationIncrement(0) * delta);
        this.leftWheel.rotateAngleX = (float) (cart.getWheelRotation(1) + cart.getWheelRotationIncrement(1) * delta);
        float time = cart.getTimeSinceHit() - delta;
        float rot = 0.0F;
        if (time > 0.0F) {
            float damage = Math.max(cart.getDamageTaken() - delta, 0.0F);
            rot = (float) Math.toRadians(MathHelper.sin(time) * time * damage / 40.0F * -cart.getForwardDirection());
        }
        this.rightWheel.rotateAngleZ = rot;
        this.leftWheel.rotateAngleZ = rot;
    }
}
