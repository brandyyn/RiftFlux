package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.legendgear.client.DeferredFallingStarRenderer;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.client.photomode.PhotoModeWeatherRenderer;
import com.voidsrift.riftflux.client.sky.FogDistanceGradientRenderer;
import com.voidsrift.riftflux.mist.MistRenderer;
import com.voidsrift.riftflux.ModConfig;
import gravestone.config.GraveStoneConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_CloudRendering {

    @Shadow
    private Minecraft mc;

    @Shadow
    protected abstract void renderCloudsCheck(RenderGlobal renderGlobal, float partialTicks);

    @Shadow
    protected abstract void renderRainSnow(float partialTicks);

    @Shadow
    protected abstract void setupFog(int mode, float partialTicks);

    @Shadow public abstract void enableLightmap(double partialTicks);

    @Shadow public abstract void disableLightmap(double partialTicks);

    @Unique
    private static final int RIFTFLUX_MIST_ATMOSPHERE_ATTRIB_BITS =
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                    | GL11.GL_POLYGON_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_TEXTURE_BIT
                    | GL11.GL_CURRENT_BIT | GL11.GL_FOG_BIT;

    @Unique
    private boolean riftflux$mistAtmosphereRendered;

    @Unique
    private boolean riftflux$terrainRenderingStarted;

    @Unique
    private boolean riftflux$deferredCloudRender;

    @Unique
    private boolean riftflux$deferredRainRender;

    @Unique private Operation<Void> riftflux$particleDraw, riftflux$litParticleDraw;
    @Unique private EffectRenderer riftflux$particleRenderer, riftflux$litParticleRenderer;
    @Unique private Entity riftflux$particleCamera, riftflux$litParticleCamera;
    @Unique private float riftflux$particlePartialTicks, riftflux$litParticlePartialTicks;
    @Unique private boolean riftflux$particlesWithoutFog;

    @Inject(method = "renderWorld(FJ)V", at = @At("HEAD"))
    private void riftflux$beginWorldRender(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        com.voidsrift.riftflux.client.WorldRenderPass.begin();
        DeferredFallingStarRenderer.beginFrame(!IsometricPhotoModeController.instance().isActive());
        this.riftflux$terrainRenderingStarted = false;
        this.riftflux$deferredCloudRender = false;
        this.riftflux$deferredRainRender = false;
        this.riftflux$clearParticleDraws();
        this.riftflux$mistAtmosphereRendered = false;
    }

    @Inject(method = "renderWorld(FJ)V", at = @At("RETURN"))
    private void riftflux$finishStarDrawOwnership(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        // Early world-render returns must not leave GUI/placed-star draws queued.
        DeferredFallingStarRenderer.beginFrame(false);
        com.voidsrift.riftflux.client.WorldRenderPass.end();
        this.riftflux$clearParticleDraws();
    }

    @Redirect(
            method = "renderWorld(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/EntityRenderer;renderRainSnow(F)V"
            ),
            require = 1
    )
    private void riftflux$deferRainUntilAfterMist(
            EntityRenderer entityRenderer,
            float partialTicks
    ) {
        // Photo mode replaces the camera-centred weather columns (vanilla, Angelica's
        // WeatherRenderer and provider renderers alike) with precipitation over its whole grid,
        // drawn at this same weather slot.
        if (IsometricPhotoModeController.instance().isActive()) {
            PhotoModeWeatherRenderer.render(partialTicks);
            return;
        }
        // Keep the vanilla/custom weather hook, but do not acquire a deferred
        // graphics scope for an empty vanilla weather pass.
        if (this.mc.theWorld.getRainStrength(partialTicks) <= 0.0F
                && this.mc.theWorld.provider.getWeatherRenderer() == null) {
            this.renderRainSnow(partialTicks);
            return;
        }
        // Clouds queued past weather would otherwise blend over the rain. Keep
        // precipitation after its actual cloud draw, including the ordinary
        // terrain-first and distance-gradient routes. Submerged weather retains
        // vanilla's ordering before translucent water.
        boolean cloudsAfterWeather = this.riftflux$deferredCloudRender
                && this.mc.renderViewEntity != null
                && !this.mc.renderViewEntity.isInsideOfMaterial(Material.water);
        if (!cloudsAfterWeather && !MistRenderer.shouldDeferRainUntilAfterMist()) {
            this.renderRainSnow(partialTicks);
            return;
        }

        this.riftflux$deferredRainRender = true;
    }

    @WrapOperation(
            method = "renderWorld(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/EffectRenderer;renderParticles(Lnet/minecraft/entity/Entity;F)V"
            ),
            require = 1
    )
    private void riftflux$deferParticlesUntilAfterMist(
            EffectRenderer effectRenderer,
            Entity camera,
            float partialTicks,
            Operation<Void> original
    ) {
        Entity renderCamera = camera;
        if (IsometricPhotoModeController.instance().isActive()
                && this.mc.renderViewEntity != null) {
            renderCamera = this.mc.renderViewEntity;
        }

        boolean throughMist = ModConfig.deferParticlesUntilAfterClouds && !IsometricPhotoModeController.instance().isActive()
                && !GraveStoneConfig.suppressCandleFlamesDuringMist
                && MistRenderer.isMistActive(this.mc.theWorld);
        if (throughMist || this.riftflux$particlesNeedCloudBoundary(renderCamera)) {
            this.riftflux$particleDraw = original;
            this.riftflux$particleRenderer = effectRenderer;
            this.riftflux$particleCamera = renderCamera;
            this.riftflux$particlePartialTicks = partialTicks;
            this.riftflux$particlesWithoutFog = throughMist;
            return;
        }
        original.call(effectRenderer, renderCamera, partialTicks);
    }

    @WrapOperation(method = "renderWorld(FJ)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/particle/EffectRenderer;renderLitParticles(Lnet/minecraft/entity/Entity;F)V"),
            require = 1)
    private void riftflux$deferLitParticlesUntilAfterClouds(EffectRenderer effectRenderer, Entity camera,
            float partialTicks, Operation<Void> original) {
        if (!this.riftflux$particlesNeedCloudBoundary(camera)) {
            original.call(effectRenderer, camera, partialTicks);
            return;
        }
        this.riftflux$litParticleDraw = original;
        this.riftflux$litParticleRenderer = effectRenderer;
        this.riftflux$litParticleCamera = camera;
        this.riftflux$litParticlePartialTicks = partialTicks;
    }

    @Unique
    private boolean riftflux$particlesNeedCloudBoundary(Entity camera) {
        // Submerged particles retain vanilla's placement before translucent water.
        // Above the clouds, their vanilla draw is late even without deferral.
        return ModConfig.deferParticlesUntilAfterClouds && !IsometricPhotoModeController.instance().isActive()
                && !this.riftflux$mistAtmosphereRendered && this.mc.gameSettings.shouldRenderClouds()
                && camera != null && !camera.isInsideOfMaterial(Material.water);
    }

    @Redirect(
            method = "renderWorld(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/EntityRenderer;renderCloudsCheck(Lnet/minecraft/client/renderer/RenderGlobal;F)V"
            ),
            require = 0
    )
    private void riftflux$deferCloudsUntilAfterTerrain(
            EntityRenderer entityRenderer,
            RenderGlobal renderGlobal,
            float partialTicks
    ) {
        if (IsometricPhotoModeController.instance().isActive()
                || this.riftflux$mistAtmosphereRendered) {
            return;
        }

        if (MistRenderer.shouldDeferCloudsUntilAfterMist()
                || FogDistanceGradientRenderer.mayRunForWorld(this.mc == null ? null : this.mc.theWorld)) {
            // Mist completes its atmosphere before water below. The separate depth
            // gradient path completes after RenderWorldLast, before drawing clouds.
            this.riftflux$deferredCloudRender = true;
            return;
        }

        if (!this.riftflux$terrainRenderingStarted) {
            // Fancy clouds have a depth-only first pass. Draw the world behind
            // them first, otherwise that depth discards blocks before the
            // translucent cloud color can blend with their rendered pixels.
            this.riftflux$deferredCloudRender = true;
            return;
        }

        this.riftflux$renderCloudsWithoutMistDepth(renderGlobal, partialTicks);
    }

    @Inject(
            method = "renderWorld(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderGlobal;sortAndRender(Lnet/minecraft/entity/EntityLivingBase;ID)I",
                    ordinal = 0
            ),
            require = 1
    )
    private void riftflux$markTerrainRenderingStarted(
            float partialTicks,
            long finishTimeNano,
            CallbackInfo ci
    ) {
        this.riftflux$terrainRenderingStarted = true;
    }

    @Inject(
            method = "renderWorld(FJ)V",
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=weather"),
                    to = @At(value = "CONSTANT", args = "stringValue=FRenderLast")),
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"),
            require = 1
    )
    private void riftflux$renderMistBeforeTranslucentTerrain(
            float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (!MistRenderer.shouldDeferCloudsUntilAfterMist()) {
            return;
        }
        // Water retains opaque seabed depth. Completing a solid sky mask after
        // water therefore cuts it along the seabed silhouette, regardless of fog.
        // Finish the atmosphere first, retaining the existing volume/cloud order.
        this.riftflux$mistAtmosphereRendered = true;
        this.riftflux$deferredCloudRender = false;
        int previousActiveTexture = com.voidsrift.riftflux.client.GlTextureStateCompat.activeTexture();
        int previousClientActiveTexture = com.voidsrift.riftflux.client.GlTextureStateCompat.clientActiveTexture();
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        boolean previousFog = GL11.glIsEnabled(GL11.GL_FOG);
        // MistRenderer.renderVolume manages and restores its own narrow GL state directly;
        // running it outside the outer glPushAttrib avoids nested CowStateStack cloning.
        MistRenderer.renderVolume(partialTicks);
        GL11.glPushAttrib(RIFTFLUX_MIST_ATMOSPHERE_ATTRIB_BITS);
        try {
            // This boundary inherits water's depthMask(false). Fancy clouds use
            // a depth-only prepass to reject their hidden and overlapping faces.
            // Restore their normal depth writes; the outer state restore returns
            // to depthMask(false) before translucent terrain is drawn.
            GL11.glDepthMask(true);
            if (!MistRenderer.shouldSuppressCloudsBelowRoof(partialTicks)) {
                this.renderCloudsCheck(this.mc.renderGlobal, partialTicks);
            }
            MistRenderer.renderSkyFogWall(partialTicks);
        } finally {
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX, previousBrightnessY);
            com.voidsrift.riftflux.client.GlTextureStateCompat.activate(previousActiveTexture);
            com.voidsrift.riftflux.client.GlTextureStateCompat.activateClient(previousClientActiveTexture);
            // Above the Mist ceiling, Mist does not override terrain fog parameters; restore
            // the caller's GL_FOG enable directly to avoid a redundant FogDensity bus dispatch.
            if (this.mc.theWorld != null && this.mc.renderViewEntity != null
                    && MistRenderer.density(this.mc.theWorld, this.mc.renderViewEntity, partialTicks) <= 0.0F) {
                if (previousFog) {
                    com.voidsrift.riftflux.client.sky.FogStateCompat.enableFog();
                } else {
                    com.voidsrift.riftflux.client.sky.FogStateCompat.disableFog();
                }
            } else {
                // setupFog synchronizes both the vanilla and optional renderer fog state.
                this.setupFog(0, partialTicks);
            }
        }
        DeferredFallingStarRenderer.finishClouds();
    }

    @Inject(
            method = "renderWorld(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/client/ForgeHooksClient;dispatchRenderLast(Lnet/minecraft/client/renderer/RenderGlobal;F)V",
                    remap = false
            ),
            require = 1
    )
    private void riftflux$renderDeferredCloudsAfterTerrain(
            float partialTicks,
            long finishTimeNano,
            CallbackInfo ci
    ) {
        PostProcessRenderer.correctCustomSkyFogBeforeClouds(partialTicks);
        if (!this.riftflux$deferredCloudRender
                || IsometricPhotoModeController.instance().isActive()) {
            this.riftflux$deferredCloudRender = false;
            return;
        }

        if (MistRenderer.shouldDeferCloudsUntilAfterMist()) {
            // The mist atmosphere boundary owns this call; do not draw it twice.
            return;
        }

        if (FogDistanceGradientRenderer.isReadyForWorld(this.mc == null ? null : this.mc.theWorld)) {
            // The fog state is now established for this frame. Leave clouds queued
            // until the depth-based gradient has fogged opaque world geometry.
            return;
        }

        this.riftflux$deferredCloudRender = false;
        this.riftflux$renderCloudsWithoutMistDepth(this.mc.renderGlobal, partialTicks);
    }

    @Inject(
            method = "renderWorld(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/client/ForgeHooksClient;dispatchRenderLast(Lnet/minecraft/client/renderer/RenderGlobal;F)V",
                    shift = At.Shift.AFTER,
                    remap = false
            ),
            require = 1
    )
    private void riftflux$renderMistCloudsAfterWorldLast(
            float partialTicks,
            long finishTimeNano,
            CallbackInfo ci
    ) {
        if (IsometricPhotoModeController.instance().isActive()) {
            this.riftflux$deferredCloudRender = false;
            return;
        }

        if (this.riftflux$deferredCloudRender
                && (MistRenderer.shouldDeferCloudsUntilAfterMist()
                || FogDistanceGradientRenderer.isReadyForWorld(this.mc == null ? null : this.mc.theWorld))) {
            this.riftflux$deferredCloudRender = false;
            // Keep custom/fancy cloud hooks and vanilla fog; only move translucent
            // clouds past the depth overlay because they have no reliable depth of
            // their own in the world depth buffer.
            this.renderCloudsCheck(this.mc.renderGlobal, partialTicks);
        }

        if (this.riftflux$mistAtmosphereRendered) {
            MistRenderer.renderTopTransition();
        }
        // Additive stars do not write depth. Draw them after the last cloud/atmosphere
        // pass, using its completed depth, before foreground rain and particles.
        DeferredFallingStarRenderer.finishClouds();
        this.riftflux$renderDeferredRainAfterMist(partialTicks);
        this.riftflux$renderDeferredParticlesAfterMist(partialTicks);
    }

    @Unique
    private void riftflux$renderDeferredParticlesAfterMist(float partialTicks) {
        if (this.riftflux$particleDraw == null && this.riftflux$litParticleDraw == null) {
            return;
        }
        int activeTexture = com.voidsrift.riftflux.client.GlTextureStateCompat.activeTexture();
        int clientTexture = com.voidsrift.riftflux.client.GlTextureStateCompat.clientActiveTexture();
        float brightnessX = OpenGlHelper.lastBrightnessX;
        float brightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(RIFTFLUX_MIST_ATMOSPHERE_ATTRIB_BITS);
        try {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDepthMask(false);
            this.enableLightmap(partialTicks);
            boolean fogSetupDone = false;
            if (this.riftflux$litParticleDraw != null) {
                this.setupFog(0, this.riftflux$litParticlePartialTicks);
                fogSetupDone = true;
                RenderHelper.enableStandardItemLighting();
                this.riftflux$litParticleDraw.call(this.riftflux$litParticleRenderer,
                        this.riftflux$litParticleCamera, this.riftflux$litParticlePartialTicks);
            }
            RenderHelper.disableStandardItemLighting();
            if (this.riftflux$particleDraw != null) {
                if (this.riftflux$particlesWithoutFog) {
                    GL11.glDisable(GL11.GL_FOG);
                } else if (!fogSetupDone
                        || Float.floatToRawIntBits(this.riftflux$particlePartialTicks)
                                != Float.floatToRawIntBits(this.riftflux$litParticlePartialTicks)) {
                    this.setupFog(0, this.riftflux$particlePartialTicks);
                } else {
                    GL11.glEnable(GL11.GL_FOG);
                }
                this.riftflux$particleDraw.call(this.riftflux$particleRenderer,
                        this.riftflux$particleCamera, this.riftflux$particlePartialTicks);
            }
        } finally {
            try {
                this.disableLightmap(partialTicks);
            } finally {
                this.riftflux$clearParticleDraws();
                GL11.glPopAttrib();
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, brightnessX, brightnessY);
                com.voidsrift.riftflux.client.GlTextureStateCompat.activate(activeTexture);
                com.voidsrift.riftflux.client.GlTextureStateCompat.activateClient(clientTexture);
            }
        }
    }

    @Unique
    private void riftflux$clearParticleDraws() {
        this.riftflux$particleDraw = this.riftflux$litParticleDraw = null;
        this.riftflux$particleRenderer = this.riftflux$litParticleRenderer = null;
        this.riftflux$particleCamera = this.riftflux$litParticleCamera = null;
        this.riftflux$particlesWithoutFog = false;
    }

    @Unique
    private void riftflux$renderDeferredRainAfterMist(float partialTicks) {
        if (!this.riftflux$deferredRainRender) {
            return;
        }
        this.riftflux$deferredRainRender = false;

        // Recreate weather's fog and depth state after the queued clouds. Mist
        // supplies radial fog only when active; ordinary weather uses setupFog.
        int previousActiveTexture = GL11.glGetInteger(34016);
        int previousClientActiveTexture = com.voidsrift.riftflux.client.GlTextureStateCompat.clientActiveTexture();
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        boolean mistFogApplied = false;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            mistFogApplied = MistRenderer.applyFog(this.mc.theWorld,
                    (net.minecraft.entity.EntityLivingBase) this.mc.renderViewEntity,
                    partialTicks);
            if (!mistFogApplied) {
                this.setupFog(0, partialTicks);
                GL11.glEnable(GL11.GL_FOG);
            }
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_CULL_FACE);
            this.renderRainSnow(partialTicks);
        } finally {
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY);
            OpenGlHelper.setActiveTexture(previousActiveTexture);
            OpenGlHelper.setClientActiveTexture(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
            // This is the world-to-hand boundary. Keep vanilla's fog-disabled
            // contract, but only after the rain renderer's other state is restored.
            if (mistFogApplied) {
                MistRenderer.finishDeferredWeatherRender();
            }
        }
    }

    @Unique
    private void riftflux$renderCloudsWithoutMistDepth(
            RenderGlobal renderGlobal,
            float partialTicks
    ) {
        boolean previousDepthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        if (MistRenderer.shouldDisableCloudDepthWrites()) {
            GL11.glDepthMask(false);
        }
        try {
            this.renderCloudsCheck(renderGlobal, partialTicks);
        } finally {
            GL11.glDepthMask(previousDepthMask);
        }
    }

}
