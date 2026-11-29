package com.voidsrift.riftflux.minecart.client;

import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.ResourceLocation;

/** Renderers for the summoned carts: the vanilla cart model with their own textures. */
public final class RenderSummonedCart {
    private RenderSummonedCart() {
    }

    /** The Wooden Minecart, with the WoodenRails cart texture. */
    public static class Wooden extends RenderMinecart {
        private static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/entity/minecart/wooden_minecart.png");

        @Override
        protected ResourceLocation getEntityTexture(EntityMinecart cart) {
            return TEXTURE;
        }
    }

    public static class Mechanical extends RenderMinecart {
        private static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/entity/minecart/mechanical_minecart.png");

        @Override
        protected ResourceLocation getEntityTexture(EntityMinecart cart) {
            return TEXTURE;
        }
    }
}
