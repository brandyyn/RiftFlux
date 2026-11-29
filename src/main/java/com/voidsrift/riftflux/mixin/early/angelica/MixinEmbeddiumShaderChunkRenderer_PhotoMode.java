package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import org.embeddedt.embeddium.impl.gl.shader.GlProgram;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkFogMode;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkShaderComponent;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkShaderInterface;
import org.embeddedt.embeddium.impl.render.chunk.terrain.TerrainRenderPass;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.chunk.ShaderChunkRenderer", remap = false)
public abstract class MixinEmbeddiumShaderChunkRenderer_PhotoMode {

    @Shadow
    protected GlProgram<ChunkShaderInterface> activeProgram;

    @Unique
    private GlProgram<ChunkShaderInterface> riftflux$cutawayProgram;

    @Unique
    private int riftflux$cutawayRadiusUniform = Integer.MIN_VALUE;

    @Unique
    private float riftflux$uploadedCutawayRadius;

    @Inject(method = "getShaderComponents", at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$forceNoFogShaderComponent(CallbackInfoReturnable<List<ChunkShaderComponent.Factory<?>>> cir) {
        IsometricPhotoModeController controller = IsometricPhotoModeController.instance();
        if (!controller.isActive() || controller.isCameraInsideFluid()) {
            return;
        }

        List<ChunkShaderComponent.Factory<?>> components = new ArrayList<ChunkShaderComponent.Factory<?>>(1);
        components.add(ChunkFogMode.NONE);
        cir.setReturnValue(components);
    }

    @Inject(method = "begin", at = @At("TAIL"), require = 0)
    private void riftflux$setPhotoModeCutawayRadius(TerrainRenderPass pass, CallbackInfo ci) {
        if (this.activeProgram == null) {
            return;
        }

        IsometricPhotoModeController controller = IsometricPhotoModeController.instance();
        float radius = controller.isActive() ? controller.getTerrainCutawayRadius() : 0.0F;
        if (this.riftflux$cutawayProgram != this.activeProgram) {
            // A newly linked program starts with the uniform at 0 (no cutaway). Resolve the
            // location lazily so normal rendering performs no GL work for photo mode.
            this.riftflux$cutawayProgram = this.activeProgram;
            this.riftflux$cutawayRadiusUniform = Integer.MIN_VALUE;
            this.riftflux$uploadedCutawayRadius = 0.0F;
        }
        if (radius == this.riftflux$uploadedCutawayRadius) {
            return;
        }
        if (this.riftflux$cutawayRadiusUniform == Integer.MIN_VALUE) {
            this.riftflux$cutawayRadiusUniform =
                    GL20.glGetUniformLocation(this.activeProgram.handle(), "u_RiftFluxCutawayRadius");
        }
        if (this.riftflux$cutawayRadiusUniform >= 0) {
            GL20.glUniform1f(this.riftflux$cutawayRadiusUniform, radius);
        }
        this.riftflux$uploadedCutawayRadius = radius;
    }
}
