package com.voidsrift.riftflux.ferrets.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderFerret extends RenderLiving {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("ferretmod", "textures/ferret_model.png");

    public RenderFerret() {
        super(new ModelFerret(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
