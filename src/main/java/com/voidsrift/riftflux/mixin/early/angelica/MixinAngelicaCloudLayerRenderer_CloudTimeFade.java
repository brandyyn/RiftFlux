package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import com.voidsrift.riftflux.client.sky.CloudTimeFadeHelper;
import net.minecraft.client.Minecraft;
import org.embeddedt.embeddium.impl.gl.shader.GlProgram;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Angelica 2.2.30 moved program binding and cloud draws into individual layer renderers. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.render.CloudLayerRenderer", remap = false)
public abstract class MixinAngelicaCloudLayerRenderer_CloudTimeFade {
    @Unique private GlProgram<?> riftflux$opacityProgram;
    @Unique private int riftflux$opacityLocation = -1;
    @Unique private PostProcessRenderer.CloudStarUniforms riftflux$starUniforms;

    @Redirect(method = "renderInner(F)Z", at = @At(value = "INVOKE",
            target = "Lorg/embeddedt/embeddium/impl/gl/shader/GlProgram;bind()V"), require = 1)
    private void riftflux$bindLayerOpacity(GlProgram<?> program, float partialTicks) {
        program.bind();
        if (riftflux$opacityProgram != program) {
            riftflux$opacityProgram = program;
            riftflux$opacityLocation = GL20.glGetUniformLocation(program.handle(), "u_Opacity");
            riftflux$starUniforms = new PostProcessRenderer.CloudStarUniforms(program.handle());
        }
        if (riftflux$opacityLocation >= 0) {
            Minecraft mc = Minecraft.getMinecraft();
            GL20.glUniform1f(riftflux$opacityLocation,
                    mc == null ? 1.0F : CloudTimeFadeHelper.getOpacity(mc.theWorld, partialTicks));
        }
        PostProcessRenderer.beginCloudStarBrightness(riftflux$starUniforms, partialTicks);
    }

}
