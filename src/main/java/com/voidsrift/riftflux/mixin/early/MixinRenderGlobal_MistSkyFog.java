package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds Misty World's far-side fog wall during sky rendering, before terrain render. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_MistSkyFog {
    // RenderGlobal's third glColor3f call is the lower-sky color. Misty World draws its wall
    // immediately before that call, after the sun/moon/star matrix has been popped.
    @Inject(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 2,
                    shift = At.Shift.BEFORE,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$renderMistSkyFog(float partialTicks, CallbackInfo ci) {
        MistRenderer.renderSkyFogWall(partialTicks);
    }

    /** Vanilla paints the below-horizon sky solid black. Use the active Mist color there so
     * the event does not expose a black dome when the player is below the overworld horizon. */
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
