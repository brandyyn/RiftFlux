package com.voidsrift.riftflux.drawncarts.client;

import net.minecraft.client.model.ModelRenderer;

/** Port of AstikorCarts' {@code AnimalCartModel}. */
public final class ModelAnimalCart extends ModelCart {
    public ModelAnimalCart() {
        ModelRenderer axis = part(0, 21);
        axis.addBox(-12.5F, -1.0F, -1.0F, 25, 2, 2);
        ModelRenderer cartBase = rotate(part(0, 0), -HALF_PI, -HALF_PI, 0.0F);
        cartBase.addBox(-15.5F, -10.0F, -2.0F, 29, 20, 1);
        ModelRenderer shaft = rotate(part(0, 25), 0.0F, HALF_PI, 0.0F);
        shaft.setRotationPoint(0.0F, -5.0F, -15.0F);
        shaft.addBox(0.0F, -0.5F, -8.0F, 20, 2, 1);
        shaft.addBox(0.0F, -0.5F, 7.0F, 20, 2, 1);
        ModelRenderer boardLeft = rotate(part(0, 28), -HALF_PI, 0.0F, HALF_PI);
        boardLeft.addBox(-10.0F, -14.5F, 9.0F, 8, 31, 2);
        ModelRenderer boardRight = rotate(part(0, 28), -HALF_PI, 0.0F, HALF_PI);
        boardRight.addBox(-10.0F, -14.5F, -11.0F, 8, 31, 2);
        ModelRenderer boardBack = part(20, 28);
        boardBack.addBox(-9.0F, -10.0F, 12.5F, 18, 8, 2);
        ModelRenderer boardFront = part(20, 28);
        boardFront.addBox(-9.0F, -10.0F, -16.5F, 18, 8, 2);
        this.body.addChild(axis);
        this.body.addChild(cartBase);
        this.body.addChild(shaft);
        this.body.addChild(boardLeft);
        this.body.addChild(boardRight);
        this.body.addChild(boardBack);
        this.body.addChild(boardFront);
    }
}
