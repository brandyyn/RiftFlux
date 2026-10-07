package com.voidsrift.riftflux.duckling;

import com.geckolib.model.GeoModel;
import net.minecraft.util.ResourceLocation;

public class ModelDuck extends GeoModel<EntityDuck> {
    private static final ResourceLocation MODEL = new ResourceLocation(DucklingContent.MODID, "geo/duck.geo.json");
    private static final ResourceLocation ANIMATION = new ResourceLocation(DucklingContent.MODID, "animations/duck.animation.json");

    @Override
    public ResourceLocation getAnimationResource(EntityDuck duck) {
        return ANIMATION;
    }

    @Override
    public ResourceLocation getModelResource(EntityDuck duck) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(EntityDuck duck) {
        return duck.getTextureVariant().getTexture();
    }
}
