package com.voidsrift.riftflux.drawncarts.client;

import net.minecraft.util.ResourceLocation;

/** Port of AstikorCarts' {@code AnimalCartRenderer} (without its banner). */
public final class RenderAnimalCart extends RenderDrawn {
    public static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/entity/drawncarts/animal_cart.png");

    public RenderAnimalCart() {
        super(new ModelAnimalCart(), TEXTURE);
    }
}
