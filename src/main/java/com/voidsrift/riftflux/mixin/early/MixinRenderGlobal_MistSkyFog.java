package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keeps the vanilla lower-sky color compatible with the final Mist wall pass. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_MistSkyFog {
    /** Vanilla paints the below-horizon sky solid black. Use the active Mist color there so
     * the event does not expose a black dome when the player is below the overworld horizon.
     * The actual Mist wall is drawn after clouds from RenderWorldLast. */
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
