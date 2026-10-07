package com.voidsrift.riftflux.duckling;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.renderer.GeoEntityRenderer;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

public class RenderDuck extends GeoEntityRenderer<EntityDuck> {
    private int riftflux$currentBeddiumBrightness = -1;

    public RenderDuck() {
        super(new ModelDuck(), 0.25F);
    }

    @Override
    protected void scaleModelForRender(EntityDuck duck, float partialTicks, float widthScale, float heightScale) {
        float childScale = duck.isChild() ? 0.5F : 1.0F;
        super.scaleModelForRender(duck, partialTicks, widthScale * childScale, heightScale * childScale);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        DucklingRenderState.pushEntityRenderContext();
        DucklingRenderState.Lightmap previewLightmap = DucklingRenderState.applyPreviewLightmap();
        this.riftflux$currentBeddiumBrightness = DucklingGeoRendering.needsVertexBrightness() && entity != null
                ? DucklingRenderState.resolveEntityBrightness(entity, partialTicks)
                : -1;
        try {
            super.doRender(entity, x, y, z, yaw, partialTicks);
            if (entity instanceof EntityLiving) {
                GeoLeashRenderer.renderLeash((EntityLiving) entity, x, y, z, partialTicks);
            }
            this.renderCustomName(entity, x, y, z);
        } finally {
            if (previewLightmap != null) {
                DucklingRenderState.restoreLightmap(previewLightmap);
            }
            this.riftflux$currentBeddiumBrightness = -1;
            DucklingRenderState.popEntityRenderContext();
        }
    }

    @Override
    public void renderModelGeometry(ModelPose pose, Predicate<GeoBone> boneFilter, float red, float green,
            float blue, float alpha) {
        if (this.riftflux$currentBeddiumBrightness >= 0) {
            DucklingGeoRendering.renderGeometryWithBrightness(pose, boneFilter, red, green, blue, alpha,
                    this.riftflux$currentBeddiumBrightness);
        } else {
            super.renderModelGeometry(pose, boneFilter, red, green, blue, alpha);
        }
    }

    /** Custom names are drawn manually after the model, so the vanilla hover label is disabled. */
    @Override
    protected boolean func_110813_b(EntityLivingBase entity) {
        return false;
    }

    private void renderCustomName(Entity entity, double x, double y, double z) {
        if (DucklingRenderState.shouldRenderCustomName(entity)) {
            this.func_147906_a(entity, ((EntityLiving) entity).getCustomNameTag(), x, y, z, 64);
        }
    }
}
