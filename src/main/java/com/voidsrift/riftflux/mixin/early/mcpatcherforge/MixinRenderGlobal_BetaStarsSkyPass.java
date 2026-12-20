package com.voidsrift.riftflux.mixin.early.mcpatcherforge;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.sky.BetaStarsRenderHelper;
import com.voidsrift.riftflux.client.sky.StarColorEventHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_BetaStarsSkyPass {
    @Shadow
    private int starGLCallList;

    private float riftflux$currentSkyPartialTicks;

    @Inject(method = "renderSky(F)V", at = @At("HEAD"))
    private void riftflux$beginBetaStarsSkyPass(float partialTicks, CallbackInfo ci) {
        riftflux$currentSkyPartialTicks = partialTicks;
        BetaStarsRenderHelper.beginSkyRenderPass(Minecraft.getMinecraft(), partialTicks);
    }

    @Redirect(
            method = "renderSky(F)V",
            // Ordinal 1 is the star list; the top/lower sky lists (0, 2, 3) belong to the sunrise tint.
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 1, remap = false)
    )
    private void riftflux$renderDynamicBetaStars(int listId) {
        if (listId != starGLCallList) {
            GL11.glCallList(listId);
            return;
        }
        if (!ModConfig.betaStarsEnabled) {
            riftflux$applyVanillaStarColor();
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TRANSFORM_BIT);
            try {
                BetaStarsRenderHelper.applyStarHorizonClip();
                GL11.glCallList(listId);
            } finally {
                GL11.glPopAttrib();
            }
            return;
        }
        if (BetaStarsRenderHelper.hasRenderedThisSkyPass()) {
            return;
        }
        riftflux$renderBetaStarsInCurrentSkyMatrix(riftflux$currentSkyPartialTicks);
    }

    private void riftflux$applyVanillaStarColor() {
        if (!ModConfig.celestialStarColorEvents) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }
        float brightness = mc.theWorld.getStarBrightness(riftflux$currentSkyPartialTicks)
                * (1.0F - mc.theWorld.getRainStrength(riftflux$currentSkyPartialTicks));
        int color = StarColorEventHelper.resolveCurrentColor(mc);
        float red = brightness * (float) (color >> 16 & 255) / 255.0F;
        float green = brightness * (float) (color >> 8 & 255) / 255.0F;
        float blue = brightness * (float) (color & 255) / 255.0F;
        GL11.glColor4f(red, green, blue, brightness);
    }

    private void riftflux$renderBetaStarsInCurrentSkyMatrix(float partialTicks) {
        if (BetaStarsRenderHelper.hasRenderedThisSkyPass()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }

        int starCount = BetaStarsRenderHelper.resolvePreferredStarCount();
        float starBrightness = BetaStarsRenderHelper.computeStarBrightness(mc, partialTicks);
        if (starCount <= 0 || starBrightness <= 0.0F) {
            return;
        }

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TRANSFORM_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (!ModConfig.betaStarsSpinWithSunMoon) {
                BetaStarsRenderHelper.undoSunMoonRotation(partialTicks);
            } else if (BetaStarsRenderHelper.isSkyClockFrozen(mc)) {
                BetaStarsRenderHelper.undoSunMoonRotation(partialTicks);
                BetaStarsRenderHelper.applySunMoonRotation(0.0F);
            }
            BetaStarsRenderHelper.applyStarHorizonClip();
            BetaStarsRenderHelper.renderBetaStars(starCount, starBrightness, partialTicks);
            BetaStarsRenderHelper.markRenderedThisSkyPass();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    @Inject(method = "renderSky(F)V", at = @At("RETURN"))
    private void riftflux$renderBetaStarsAtSkyEnd(float partialTicks, CallbackInfo ci) {
        if (!ModConfig.betaStarsEnabled) {
            return;
        }
        if (BetaStarsRenderHelper.hasRenderedThisSkyPass()) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }
        if (!BetaStarsRenderHelper.shouldRenderBetaStars(mc, partialTicks)) {
            return;
        }

        int starCount = BetaStarsRenderHelper.resolvePreferredStarCount();
        if (starCount <= 0) {
            return;
        }

        float starBrightness = BetaStarsRenderHelper.computeStarBrightness(mc, partialTicks);
        if (starBrightness <= 0.0F) {
            return;
        }

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TRANSFORM_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (ModConfig.betaStarsSpinWithSunMoon) {
                BetaStarsRenderHelper.applySunMoonRotation(
                        BetaStarsRenderHelper.isSkyClockFrozen(mc) ? 0.0F : partialTicks);
            }
            BetaStarsRenderHelper.applyStarHorizonClip();
            BetaStarsRenderHelper.renderBetaStars(starCount, starBrightness, partialTicks);
            BetaStarsRenderHelper.markRenderedThisSkyPass();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
