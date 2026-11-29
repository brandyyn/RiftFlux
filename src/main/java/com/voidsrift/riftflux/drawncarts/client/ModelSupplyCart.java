package com.voidsrift.riftflux.drawncarts.client;

import net.minecraft.client.model.ModelRenderer;

/** Port of AstikorCarts' {@code SupplyCartModel}, including the flower basket shown when it carries flowers. */
public final class ModelSupplyCart extends ModelCart {
    public final ModelRenderer flowerBasket;

    public ModelSupplyCart() {
        ModelRenderer boardBottom = rotate(part(0, 0), -HALF_PI, -HALF_PI, 0.0F);
        boardBottom.addBox(-15.5F, -11.0F, -2.0F, 29, 22, 1);
        ModelRenderer axis = part(0, 23);
        axis.addBox(-12.5F, -1.0F, -1.0F, 25, 2, 2);
        ModelRenderer shaft = rotate(part(0, 31), 0.0F, HALF_PI, 0.0F);
        shaft.setRotationPoint(0.0F, -5.0F, -15.0F);
        shaft.addBox(0.0F, -2.5F, -8.0F, 20, 2, 1);
        shaft.addBox(0.0F, -2.5F, 7.0F, 20, 2, 1);
        ModelRenderer boardFront = part(0, 34);
        boardFront.addBox(-12.0F, -12.0F, -15.5F, 24, 10, 1);
        this.body.addChild(axis);
        this.body.addChild(shaft);
        this.body.addChild(boardBottom);
        this.body.addChild(boardFront);
        ModelRenderer rear0 = part(50, 31);
        rear0.addBox(10.0F, -12.0F, 13.5F, 2, 11, 1);
        ModelRenderer rear1 = part(50, 31);
        rear1.addBox(-12.0F, -12.0F, 13.5F, 2, 11, 1);
        this.body.addChild(rear0);
        this.body.addChild(rear1);
        for (int i = 0; i < 4; i++) {
            boolean left = (i & 1) == 0;
            ModelRenderer side = rotate(part(0, 27), 0.0F, left ? -HALF_PI : HALF_PI, 0.0F);
            side.addBox(left ? -13.5F : -14.5F, i < 2 ? -7.0F : -2.0F, 0.0F, 28, 3, 1);
            side.setRotationPoint(left ? -11.0F : 11.0F, -5.0F, -1.0F);
            this.body.addChild(side);
        }
        this.flowerBasket = new ModelRenderer(this);
        this.flowerBasket.setTextureOffset(-17, 45).addBox(-8.0F, -6.0F, -11.5F, 16, 1, 17);
        this.flowerBasket.setTextureOffset(16, 45).addBox(-10.0F, -7.0F, 5.5F, 20, 5, 2);
        ModelRenderer frontSide = rotate(part(16, 45), 0.0F, (float) Math.PI, 0.0F);
        frontSide.addBox(-10.0F, -7.0F, 11.5F, 20, 5, 2);
        this.flowerBasket.addChild(frontSide);
        ModelRenderer leftSide = rotate(part(16, 52), 0.0F, HALF_PI, 0.0F);
        leftSide.addBox(-5.5F, -7.0F, 8.0F, 17, 5, 2);
        this.flowerBasket.addChild(leftSide);
        ModelRenderer rightSide = rotate(part(16, 52), 0.0F, -HALF_PI, 0.0F);
        rightSide.addBox(-11.5F, -7.0F, 8.0F, 17, 5, 2);
        this.flowerBasket.addChild(rightSide);
    }
}
