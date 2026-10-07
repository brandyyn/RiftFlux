package com.voidsrift.riftflux.duckling;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import java.util.function.Predicate;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderQuackling extends GeoEntityRenderer<EntityQuackling> {
    private final ItemStack fishingRod = new ItemStack(Items.fishing_rod);
    private int riftflux$currentBeddiumBrightness = -1;

    public RenderQuackling() {
        super(new ModelQuackling(), 0.35F);
        this.addRenderLayer(new FishingRodLayer(this));
    }

    @Override
    protected void scaleModelForRender(EntityQuackling quackling, float partialTicks, float widthScale,
            float heightScale) {
        float childScale = quackling.isChild() ? 0.5F : 1.0F;
        super.scaleModelForRender(quackling, partialTicks, widthScale * childScale, heightScale * childScale);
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

    private static final class FishingRodLayer extends GeoRenderLayer<EntityQuackling> {
        private FishingRodLayer(RenderQuackling renderer) {
            super(renderer);
        }

        @Override
        public void render(RenderPassInfo<EntityQuackling> info) {
            EntityQuackling quackling = info.animatable();
            if (!quackling.isFishing() || DucklingRenderState.isTooltipPreviewRender()) {
                return;
            }
            ((RenderQuackling) this.renderer).renderFishingRod(info);
        }
    }

    private void renderFishingRod(RenderPassInfo<EntityQuackling> info) {
        EntityQuackling quackling = info.animatable();
        int brightness = DucklingRenderState.resolveEntityBrightness(quackling, info.partialTick());
        DucklingRenderState.Lightmap previousLightmap = DucklingRenderState.captureLightmap();
        try {
            DucklingGeoRendering.runAtBoneGeometry(info, "rod", () -> {
                GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.45F, -0.3375F);
                GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                DucklingRenderState.applyLightmap(brightness);
                RenderManager.instance.itemRenderer.renderItem(quackling, this.fishingRod, 0,
                        IItemRenderer.ItemRenderType.EQUIPPED);
            });
        } finally {
            DucklingRenderState.restoreLightmap(previousLightmap);
        }
    }
}
