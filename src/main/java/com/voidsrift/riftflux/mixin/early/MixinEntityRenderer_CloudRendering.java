package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_CloudRendering {

    @Shadow
    private Minecraft mc;

    @Shadow
    protected abstract void renderCloudsCheck(RenderGlobal renderGlobal, float partialTicks);

    @Shadow
    protected abstract void renderRainSnow(float partialTicks);

    @Unique
    private boolean riftflux$terrainRenderingStarted;

    @Unique
    private boolean riftflux$deferredCloudRender;

    @Unique
    private boolean riftflux$deferredRainRender;

    @Inject(method = "renderWorld(FJ)V", at = @At("HEAD"))
    private void riftflux$beginWorldRender(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        this.riftflux$terrainRenderingStarted = false;
        this.riftflux$deferredCloudRender = false;
        this.riftflux$deferredRainRender = false;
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
                    target = "Lnet/minecraft/client/renderer/EntityRenderer;renderCloudsCheck(Lnet/minecraft/client/renderer/RenderGlobal;F)V"
            ),
            require = 0
    )
    private void riftflux$deferCloudsUntilAfterTerrain(
            EntityRenderer entityRenderer,
            RenderGlobal renderGlobal,
            float partialTicks
    ) {
        if (IsometricPhotoModeController.instance().isActive()) {
            return;
        }

        if (!this.riftflux$terrainRenderingStarted) {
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
        if (!IsometricPhotoModeController.instance().isActive()) {
            // Rain is the only deferred pass that belongs after RenderWorldLast. The
            // mist wall is emitted by that event and must remain the final sky/cloud mask.
            this.riftflux$renderDeferredRainAfterMist(partialTicks);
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
        MistRenderer.applyFog(this.mc.theWorld, (net.minecraft.entity.EntityLivingBase) this.mc.renderViewEntity,
                partialTicks);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_CULL_FACE);
        this.renderRainSnow(partialTicks);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_CULL_FACE);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_FOG);
        MistRenderer.finishDeferredWeatherRender();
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
