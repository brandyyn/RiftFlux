package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the vanilla lower-sky color compatible with the final Mist wall pass. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_MistSkyFog {
    @Unique
    private boolean riftflux$translucentMistShader;

    @Inject(method = "renderSky(F)V", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipSkyDeepInsideMist(float partialTicks, CallbackInfo ci) {
        if (MistRenderer.shouldSkipSkyPass(partialTicks)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderAllRenderLists(ID)V", at = @At("HEAD"))
    private void riftflux$beginTranslucentMist(int renderPass, double partialTicks, CallbackInfo ci) {
        this.riftflux$translucentMistShader = renderPass == 1
                && MistRenderer.beginTranslucentFog((float) partialTicks);
    }

    @Inject(method = "renderAllRenderLists(ID)V", at = @At("RETURN"))
    private void riftflux$endTranslucentMist(int renderPass, double partialTicks, CallbackInfo ci) {
        if (this.riftflux$translucentMistShader) {
            MistRenderer.endTranslucentFog();
            this.riftflux$translucentMistShader = false;
        }
    }

    /** Vanilla paints the below-horizon sky solid black. Use the active Mist color there so
     * the event does not expose a black dome when the player is below the overworld horizon.
     * The actual Mist wall is drawn after clouds, before translucent terrain. */
    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 2,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$colorMistLowerSky(float red, float green, float blue, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        float[] mist = mc == null ? null : MistRenderer.color(
                mc.theWorld, mc.renderViewEntity, partialTicks, red, green, blue);
        if (mist == null) {
            org.lwjgl.opengl.GL11.glColor3f(red, green, blue);
        } else {
            org.lwjgl.opengl.GL11.glColor3f(mist[0], mist[1], mist[2]);
        }
    }
}
