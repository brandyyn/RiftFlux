package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.PostProcessRenderer;
import com.voidsrift.riftflux.client.sky.FogStateCompat;
import com.voidsrift.riftflux.client.sky.FogDistanceGradientState;
import com.voidsrift.riftflux.client.sky.SunriseSkyTintHelper;
import com.voidsrift.riftflux.client.thaumcraft.ThaumcraftBiomeAtmosphere;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_BetaStyleFogDistance {
    private static final int GL_FOG_DISTANCE_MODE_NV = 34138;
    private static final int GL_EYE_RADIAL_NV = 34139;
    @Shadow
    private Minecraft mc;

    @Shadow
    private boolean cloudFog;

    @Shadow
    private float farPlaneDistance;
    @Shadow private float fogColorRed;
    @Shadow private float fogColorGreen;
    @Shadow private float fogColorBlue;

    @Inject(method = "renderWorld(FJ)V", at = @At("HEAD"))
    private void riftflux$beginMistWorldRender(
            float partialTicks,
            long finishTimeNano,
            CallbackInfo ci
    ) {
        com.voidsrift.riftflux.client.ActiveRenderInfoViewpointCache.beginFrame();
        com.voidsrift.riftflux.mist.MistRenderer.beginWorldRender();
    }

    @Inject(method = "renderWorld(FJ)V", at = @At("RETURN"))
    private void riftflux$endMistRenderFrame(
            float partialTicks,
            long finishTimeNano,
            CallbackInfo ci
    ) {
        com.voidsrift.riftflux.mist.MistRenderer.endRenderFrame();
        com.voidsrift.riftflux.client.ActiveRenderInfoViewpointCache.endFrame();
    }

    @Inject(method = "renderHand(FI)V", at = @At("HEAD"))
    private void riftflux$finishMistWorldRender(
            float partialTicks,
            int renderPass,
            CallbackInfo ci
    ) {
        // renderHand is the real world-to-hand boundary in 1.7.10. Clear both raw
        // and cached fog here so inventory/HUD rendering cannot inherit object fog.
        com.voidsrift.riftflux.mist.MistRenderer.finishWorldRender();
    }

    @Inject(method = "setupFog(IF)V", at = @At("RETURN"))
    private void riftflux$adjustBetaStyleFogDistance(int fogMode, float partialTicks, CallbackInfo ci) {
        WorldClient world = this.mc == null ? null : this.mc.theWorld;
        if (this.mc == null
                || !(this.mc.renderViewEntity instanceof EntityLivingBase)
                || fogMode == 999) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
        if (view.isPotionActive(Potion.blindness)) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        FogStateCompat.fogi(GL_FOG_DISTANCE_MODE_NV, GL_EYE_RADIAL_NV);

        // Mist event owns visual fog for its whole render pass. Apply it before vanilla's
        // viewpoint-fluid early return so shallow water at the player's feet cannot switch
        // the event off; eyes-in-water still receive Mist's intended visual atmosphere.
        if (com.voidsrift.riftflux.mist.MistRenderer.applyFog(world, view, partialTicks)) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        // Vanilla normally owns the cloud-fog branch. During a Mist event it must never
        // win over the event fog: otherwise the cloud pass keeps its blue cloud/water fog
        // and remains visible through the mist. The event check above already returned when
        // Mist is active, so this preserves vanilla cloud fog outside the event.
        if (this.cloudFog) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
        Material material = block == null ? Material.air : block.getMaterial();
        if (material == Material.water || material == Material.lava) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        if (ThaumcraftBiomeAtmosphere.hasCurseFog(view)) {
            riftflux$applyFogDistance(world, 0.0F, Math.min(this.farPlaneDistance, ModConfig.curseFogDistance));
            return;
        }

        float[] fogDistance = ThaumcraftBiomeAtmosphere.resolveFogDistance(
                world,
                view,
                this.farPlaneDistance,
                fogMode < 0
        );
        if (fogDistance == null) {
            if (SunriseSkyTintHelper.shouldUseDenseFogDistance(world, partialTicks)) {
                fogDistance = SunriseSkyTintHelper.resolveDenseFogDistance(
                        world,
                        view,
                        this.farPlaneDistance,
                        fogMode < 0,
                        partialTicks
                );
            } else {
                // Restore vanilla explicitly after a fog event. Optimized renderers can cache the
                // dense override and otherwise fail to restore vanilla when the event fades out.
                fogDistance = SunriseSkyTintHelper.resolveVanillaFogDistance(
                        world,
                        view,
                        this.farPlaneDistance,
                        fogMode < 0
                );
            }
        }
        if (fogDistance == null || fogDistance.length < 2) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        float mistEntryShrink = com.voidsrift.riftflux.mist.MistRenderer.entryLinearFogShrink(world, view, partialTicks);
        if (mistEntryShrink > 0.0F) {
            float start = fogDistance[0] * (1.0F - mistEntryShrink);
            float targetEnd = Math.min(fogDistance[1], 14.0F);
            float end = fogDistance[1] + (targetEnd - fogDistance[1]) * mistEntryShrink;
            riftflux$applyFogDistance(world, start, end);
            return;
        }

        riftflux$applyFogDistance(world, fogDistance[0], fogDistance[1]);
    }

    @org.spongepowered.asm.mixin.Unique
    private void riftflux$applyFogDistance(WorldClient world, float gradientStart, float gradientEnd) {
        FogStateCompat.fogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        FogStateCompat.fogf(GL11.GL_FOG_START, gradientStart);
        FogStateCompat.fogf(GL11.GL_FOG_END, gradientEnd);
        PostProcessRenderer.captureWorldFogRange(gradientStart, gradientEnd, this.fogColorRed, this.fogColorGreen, this.fogColorBlue);

        if (SunriseSkyTintHelper.shouldUseFogDistanceGradient(world)) {
            FogDistanceGradientState.setFogDistance(
                    world,
                    gradientStart,
                    gradientEnd
            );
        }
    }
}
