package com.voidsrift.riftflux.duckling;

import java.util.Optional;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.core.util.Color;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

public class RenderQuackling extends GeoEntityRenderer<EntityQuackling> {
    private static final boolean RIFTFLUX_HAS_BEDDIUM =
            hasClass("com.ventooth.beddium.modules.TerrainRendering.CeleritasWorldRenderer");

    private final ModelQuackling quacklingModel;
    private final ItemStack fishingRod = new ItemStack(Items.fishing_rod);
    private int riftflux$currentBeddiumBrightness = -1;

    public RenderQuackling() {
        this(new ModelQuackling());
    }

    private RenderQuackling(ModelQuackling model) {
        super(model);
        this.quacklingModel = model;
        this.shadowSize = 0.35F;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityQuackling quackling) {
        return this.quacklingModel.getTextureLocation(quackling);
    }

    @Override
    public Color getRenderColor(EntityQuackling quackling, float partialTicks) {
        if (quackling != null && (quackling.hurtTime > 0 || quackling.deathTime > 0)) {
            return Color.ofRGBA(255, 150, 150, 255);
        }
        return Color.WHITE;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        DucklingRenderState.pushEntityRenderContext();
        DucklingRenderState.Snapshot snapshot = DucklingRenderState.capture();
        DucklingRenderState.pushRenderAttribs();
        DucklingRenderState.pushRenderClientAttribs();
        DucklingRenderState.pushRenderMatrices();
        DucklingRenderState.prepareForEntityRender(entity, partialTicks);
        this.riftflux$currentBeddiumBrightness = RIFTFLUX_HAS_BEDDIUM && entity != null
                ? DucklingRenderState.resolveEntityBrightness(entity, partialTicks)
                : -1;
        try {
            super.doRender(entity, x, y, z, yaw, partialTicks);
            if (entity instanceof EntityLiving) {
                GeoLeashRenderer.renderLeash((EntityLiving) entity, x, y, z, partialTicks);
            }
            this.renderCustomName(entity, x, y, z);
        } finally {
            DucklingRenderState.popRenderMatrices();
            DucklingRenderState.popRenderClientAttribs();
            DucklingRenderState.popRenderAttribs();
            DucklingRenderState.restoreAfterRender(snapshot);
            this.riftflux$currentBeddiumBrightness = -1;
            DucklingRenderState.popEntityRenderContext();
        }
    }

    @Override
    public void renderCube(Tessellator tessellator, GeoCube cube, float red, float green, float blue, float alpha) {
        if (this.riftflux$currentBeddiumBrightness >= 0) {
            tessellator.setBrightness(this.riftflux$currentBeddiumBrightness);
        }
        super.renderCube(tessellator, cube, red, green, blue, alpha);
    }

    @Override
    protected void renderLeash(EntityLiving entity, double x, double y, double z, float entityYaw, float partialTicks) {
        // Rendered manually after GeoEntityRenderer finishes so it uses vanilla world-space transforms.
    }

    private void renderCustomName(Entity entity, double x, double y, double z) {
        if (DucklingRenderState.shouldRenderCustomName(entity)) {
            this.func_147906_a(entity, ((EntityLiving) entity).getCustomNameTag(), x, y, z, 64);
        }
    }

    @Override
    public void renderEarly(GeoModel model, EntityQuackling quackling, float partialTicks, float red, float green, float blue, float alpha) {
        super.renderEarly(model, quackling, partialTicks, red, green, blue, alpha);
        if (quackling.isChild()) {
            GL11.glScalef(0.5F, 0.5F, 0.5F);
        }
    }

    @Override
    public void renderAfter(GeoModel model, EntityQuackling quackling, float partialTicks, float red, float green, float blue, float alpha) {
        super.renderAfter(model, quackling, partialTicks, red, green, blue, alpha);
        if (!quackling.isFishing() || DucklingRenderState.isTooltipPreviewRender()) {
            return;
        }
        Optional<GeoBone> rodBone = model.getBone("rod");
        if (rodBone.isPresent()) {
            this.renderFishingRod(quackling, rodBone.get(), this.fishingRod, partialTicks);
        }
    }

    private void renderFishingRod(EntityQuackling quackling, GeoBone rodBone, ItemStack rod, float partialTicks) {
        DucklingRenderState.Snapshot snapshot = DucklingRenderState.capture();
        DucklingRenderState.pushRenderAttribs();
        DucklingRenderState.pushRenderClientAttribs();
        DucklingRenderState.pushRenderMatrices();
        DucklingRenderState.prepareForRender();
        try {
            applyBoneTransforms(rodBone);

            GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.45F, -0.3375F);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            int brightness = DucklingRenderState.resolveEntityBrightness(quackling, partialTicks);
            DucklingRenderState.prepareTexturedLightmap((float)(brightness & 65535), (float)(brightness >> 16));
            DucklingRenderState.prepareForRender();
            RenderHelper.enableStandardItemLighting();
            RenderManager.instance.itemRenderer.renderItem(quackling, rod, 0, IItemRenderer.ItemRenderType.EQUIPPED);
            RenderHelper.disableStandardItemLighting();
        } finally {
            DucklingRenderState.popRenderMatrices();
            DucklingRenderState.popRenderClientAttribs();
            DucklingRenderState.popRenderAttribs();
            DucklingRenderState.restoreAfterRender(snapshot);
        }
    }

    private static void applyBoneTransforms(GeoBone bone) {
        if (bone.parent != null) {
            applyBoneTransforms(bone.parent);
        }
        float unit = 16.0F;
        GL11.glTranslatef(-bone.getPositionX() / unit, bone.getPositionY() / unit, bone.getPositionZ() / unit);
        GL11.glTranslatef(bone.getPivotX() / unit, bone.getPivotY() / unit, bone.getPivotZ() / unit);
        GL11.glRotatef((float) Math.toDegrees(bone.getRotationZ()), 0.0F, 0.0F, 1.0F);
        GL11.glRotatef((float) Math.toDegrees(bone.getRotationY()), 0.0F, 1.0F, 0.0F);
        GL11.glRotatef((float) Math.toDegrees(bone.getRotationX()), 1.0F, 0.0F, 0.0F);
        GL11.glScalef(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
        GL11.glTranslatef(-bone.getPivotX() / unit, -bone.getPivotY() / unit, -bone.getPivotZ() / unit);
    }

    @Override
    public GeoBone[] getPathFromRoot(GeoBone bone) {
        int count = 0;
        for (GeoBone current = bone; current != null; current = current.parent) {
            count++;
        }
        GeoBone[] path = new GeoBone[count];
        for (GeoBone current = bone; current != null; current = current.parent) {
            path[--count] = current;
        }
        return path;
    }

    private static boolean hasClass(String className) {
        try {
            ClassLoader loader = RenderQuackling.class.getClassLoader();
            return loader.getResource(className.replace('.', '/') + ".class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
