package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.client.sky.FogDistanceGradientRenderer;
import com.voidsrift.riftflux.mist.MistRenderer;
import gravestone.config.GraveStoneConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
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

    @Unique
    private boolean riftflux$mistAtmosphereRendered;

    @Unique
    private boolean riftflux$terrainRenderingStarted;

    @Unique
    private boolean riftflux$deferredCloudRender;

    @Unique
    private boolean riftflux$deferredRainRender;

    @Unique
    private boolean riftflux$deferredParticleRender;

    @Inject(method = "renderWorld(FJ)V", at = @At("HEAD"))
    private void riftflux$beginWorldRender(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        this.riftflux$terrainRenderingStarted = false;
        this.riftflux$deferredCloudRender = false;
        this.riftflux$deferredRainRender = false;
        this.riftflux$deferredParticleRender = false;
        this.riftflux$mistAtmosphereRendered = false;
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
        if (!MistRenderer.shouldDeferRainUntilAfterMist()) {
            this.renderRainSnow(partialTicks);
            return;
        }

        this.riftflux$deferredRainRender = true;
    }

    @Redirect(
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
            float partialTicks
    ) {
        Entity renderCamera = camera;
        if (IsometricPhotoModeController.instance().isActive()
                && this.mc.renderViewEntity != null) {
            renderCamera = this.mc.renderViewEntity;
        }

        // Keep vanilla EntityFlameFX (and all other normal particle renderers)
        // intact. Only move their existing render pass after the mist/cloud pass;
        // no replacement flame billboard or custom particle geometry is needed.
        if (!IsometricPhotoModeController.instance().isActive()
                && !GraveStoneConfig.suppressCandleFlamesDuringMist
                && MistRenderer.isMistActive(this.mc.theWorld)) {
            this.riftflux$deferredParticleRender = true;
            return;
        }
        effectRenderer.renderParticles(renderCamera, partialTicks);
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
        int previousActiveTexture = GL11.glGetInteger(34016);
        int previousClientActiveTexture = com.voidsrift.riftflux.client.GlTextureStateCompat.clientActiveTexture();
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushClientAttrib(-1);
        try {
            MistRenderer.renderVolume(partialTicks);
            // This boundary inherits water's depthMask(false). Fancy clouds use
            // a depth-only prepass to reject their hidden and overlapping faces.
            // Restore their normal depth writes; the outer state restore returns
            // to depthMask(false) before translucent terrain is drawn.
            GL11.glDepthMask(true);
            this.renderCloudsCheck(this.mc.renderGlobal, partialTicks);
            MistRenderer.renderSkyFogWall(partialTicks);
        } finally {
            GL11.glPopClientAttrib();
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX, previousBrightnessY);
            com.voidsrift.riftflux.client.GlTextureStateCompat.activate(previousActiveTexture);
            com.voidsrift.riftflux.client.GlTextureStateCompat.activateClient(previousClientActiveTexture);
            MistRenderer.synchronizeAtmosphereRenderState();
            // setupFog synchronizes both the vanilla and optional renderer fog state.
            this.setupFog(0, partialTicks);
        }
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
        this.riftflux$renderDeferredRainAfterMist(partialTicks);
        this.riftflux$renderDeferredParticlesAfterMist(partialTicks);
    }

    @Unique
    private void riftflux$renderDeferredParticlesAfterMist(float partialTicks) {
        if (!this.riftflux$deferredParticleRender) {
            return;
        }
        this.riftflux$deferredParticleRender = false;
        EntityLivingBase camera = this.mc.renderViewEntity;
        if (camera == null) {
            return;
        }

        // MistRenderer ends its volume pass with fixed-function fog disabled.
        // Keep that state for this second vanilla particle pass so flame sprites
        // remain visible through the mist, then restore every GL bit for hand/HUD.
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glDisable(GL11.GL_FOG);
            this.mc.effectRenderer.renderParticles((Entity)camera, partialTicks);
        } finally {
            GL11.glPopAttrib();
        }
    }

    @Unique
    private void riftflux$renderDeferredRainAfterMist(float partialTicks) {
        if (!this.riftflux$deferredRainRender) {
            return;
        }
        this.riftflux$deferredRainRender = false;

        // Recreate the vanilla weather state at its original call site. setupFog is
        // deliberately called here so the deferred quads use Mist's radial fog, then
        // restore the post-world state expected by the hand/HUD pass.
        int previousActiveTexture = GL11.glGetInteger(34016);
        int previousClientActiveTexture = com.voidsrift.riftflux.client.GlTextureStateCompat.clientActiveTexture();
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            MistRenderer.applyFog(this.mc.theWorld,
                    (net.minecraft.entity.EntityLivingBase) this.mc.renderViewEntity,
                    partialTicks);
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
            MistRenderer.finishDeferredWeatherRender();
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
