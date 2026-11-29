package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.client.PostProcessRenderer;
import com.voidsrift.riftflux.client.sky.CloudTimeFadeHelper;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.IRenderHandler;
import org.embeddedt.embeddium.impl.gl.shader.GlProgram;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.render.CloudRenderer", remap = false)
public abstract class MixinAngelicaCloudRenderer_CloudTimeFade {

    @Unique
    private GlProgram<?> riftflux$cloudOpacityProgram;

    @Unique
    private int riftflux$cloudOpacityUniformLocation = -1;

    @Unique
    private PostProcessRenderer.CloudStarUniforms riftflux$starUniforms;

    @Inject(method = "render(IF)Z", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipHiddenClouds(
            int cloudTicks,
            float partialTicks,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (IsometricPhotoModeController.instance().isActive()) {
            cir.setReturnValue(false);
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null
                && CloudTimeFadeHelper.getOpacity(mc.theWorld, partialTicks) <= 0.0001F) {
            cir.setReturnValue(false);
        }
    }

    @Redirect(
            method = "render(IF)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/embeddedt/embeddium/impl/gl/shader/GlProgram;bind()V"
            ),
            require = 0
    )
    private void riftflux$bindCloudOpacity(
            GlProgram<?> program,
            int cloudTicks,
            float partialTicks
    ) {
        program.bind();
        Minecraft mc = Minecraft.getMinecraft();
        float opacity = mc == null ? 1.0F : CloudTimeFadeHelper.getOpacity(mc.theWorld, partialTicks);
        if (this.riftflux$cloudOpacityProgram != program) {
            this.riftflux$cloudOpacityProgram = program;
            this.riftflux$cloudOpacityUniformLocation =
                    GL20.glGetUniformLocation(program.handle(), "u_Opacity");
            this.riftflux$starUniforms = new PostProcessRenderer.CloudStarUniforms(program.handle());
        }
        if (this.riftflux$cloudOpacityUniformLocation >= 0) {
            GL20.glUniform1f(this.riftflux$cloudOpacityUniformLocation, opacity);
        }
        PostProcessRenderer.beginCloudStarBrightness(this.riftflux$starUniforms, partialTicks);
    }

    @Inject(method = "render(IF)Z", at = @At("RETURN"))
    private void riftflux$restoreStarBackgroundTextures(int cloudTicks, float partialTicks,
            CallbackInfoReturnable<Boolean> cir) {
        PostProcessRenderer.finishCloudStarBrightness();
    }

    // New Angelica callers can use this overload directly, bypassing render(IF)Z.
    @Inject(method = "render(IFLnet/minecraftforge/client/IRenderHandler;)Z", at = @At("HEAD"),
            cancellable = true, require = 0)
    private void riftflux$skipHiddenCloudLayers(int cloudTicks, float partialTicks,
            IRenderHandler renderer, CallbackInfoReturnable<Boolean> cir) {
        riftflux$skipHiddenClouds(cloudTicks, partialTicks, cir);
    }

    // Keep the original background bound across layers; capture their combined depth once.
    @Inject(method = "render(IFLnet/minecraftforge/client/IRenderHandler;)Z", at = @At("RETURN"), require = 0)
    private void riftflux$finishCloudLayers(int cloudTicks, float partialTicks,
            IRenderHandler renderer, CallbackInfoReturnable<Boolean> cir) {
        PostProcessRenderer.finishCloudStarBrightness();
    }

}
