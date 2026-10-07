package com.voidsrift.riftflux.duckling;

import com.geckolib.model.GeoModel;
import net.minecraft.util.ResourceLocation;

public class ModelSootSprite extends GeoModel<EntitySootSprite> {
    private static final ResourceLocation MODEL = new ResourceLocation(DucklingContent.MODID, "geo/soot_sprite.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(DucklingContent.MODID, "textures/entity/soot_sprite.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(DucklingContent.MODID, "animations/soot_sprite.animation.json");

    @Override
    public ResourceLocation getAnimationResource(EntitySootSprite sprite) {
        return ANIMATION;
    }

    @Override
    public ResourceLocation getModelResource(EntitySootSprite sprite) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(EntitySootSprite sprite) {
        return TEXTURE;
    }
}
