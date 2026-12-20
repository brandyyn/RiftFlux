package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.client.sky.FogStateCompat;
import com.voidsrift.riftflux.client.sky.SunriseSkyTintHelper;
import com.voidsrift.riftflux.client.thaumcraft.ThaumcraftBiomeAtmosphere;
import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.nio.FloatBuffer;

@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_SunriseTint {

    private static final FloatBuffer RIFTFLUX_FOG_BUFFER = BufferUtils.createFloatBuffer(4);

    @Shadow
    private WorldClient theWorld;

    // The sky and terrain already share the provider tint. A second directional
    // fan would tint only the sky, exposing the silhouette of fully fogged terrain.
    @ModifyExpressionValue(method = "renderSky(F)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/WorldProvider;calcSunriseSunsetColors(FF)[F"), require = 0)
    private float[] riftflux$avoidDoubleSunrise(float[] colors) {
        return colors != null && colors.length >= 4 && colors[3] > 0.0F
                && SunriseSkyTintHelper.ownsSunriseHorizon(theWorld) ? null : colors;
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 0,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$tintSkyColorPrimary(float red, float green, float blue, float partialTicks) {
        float[] atmosphere = this.riftflux$resolveThaumcraftAtmosphereColor(partialTicks);
        if (atmosphere != null) {
            this.riftflux$setUpperSkyTint(atmosphere, partialTicks);
            return;
        }
        float[] tint = SunriseSkyTintHelper.blendSkyTint(this.theWorld, Minecraft.getMinecraft(), partialTicks, red, green, blue);
        this.riftflux$setUpperSkyTint(tint, partialTicks);
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 1,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$tintSkyColorSecondary(float red, float green, float blue, float partialTicks) {
        float[] atmosphere = this.riftflux$resolveThaumcraftAtmosphereColor(partialTicks);
        if (atmosphere != null) {
            this.riftflux$setUpperSkyTint(atmosphere, partialTicks);
            return;
        }
        float[] tint = SunriseSkyTintHelper.blendSkyTint(this.theWorld, Minecraft.getMinecraft(), partialTicks, red, green, blue);
        this.riftflux$setUpperSkyTint(tint, partialTicks);
    }

    private void riftflux$setUpperSkyTint(float[] tint, float partialTicks) {
        float[] mist = this.riftflux$resolveMistSkyColor(partialTicks, tint[0], tint[1], tint[2]);
        float[] color = mist == null ? tint : mist;
        GL11.glColor3f(color[0], color[1], color[2]);
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 3,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$tintSkyColorLowerColored(float red, float green, float blue, float partialTicks) {
        float[] mist = this.riftflux$resolveMistSkyColor(partialTicks, red, green, blue);
        if (mist != null) {
            GL11.glColor3f(mist[0], mist[1], mist[2]);
            return;
        }
        float[] atmosphere = this.riftflux$resolveThaumcraftAtmosphereColor(partialTicks);
        if (atmosphere != null) {
            GL11.glColor3f(atmosphere[0], atmosphere[1], atmosphere[2]);
            return;
        }
        float[] tint = SunriseSkyTintHelper.resolveSkyTintedColor(this.theWorld, Minecraft.getMinecraft(), partialTicks);
        if (tint == null || tint.length < 3) {
            tint = SunriseSkyTintHelper.blendSkyTint(this.theWorld, Minecraft.getMinecraft(), partialTicks, red, green, blue);
        }
        GL11.glColor3f(tint[0], tint[1], tint[2]);
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 4,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$tintSkyColorLowerVanilla(float red, float green, float blue, float partialTicks) {
        float[] mist = this.riftflux$resolveMistSkyColor(partialTicks, red, green, blue);
        if (mist != null) {
            GL11.glColor3f(mist[0], mist[1], mist[2]);
            return;
        }
        float[] atmosphere = this.riftflux$resolveThaumcraftAtmosphereColor(partialTicks);
        if (atmosphere != null) {
            GL11.glColor3f(atmosphere[0], atmosphere[1], atmosphere[2]);
            return;
        }
        float[] tint = SunriseSkyTintHelper.resolveSkyTintedColor(this.theWorld, Minecraft.getMinecraft(), partialTicks);
        if (tint == null || tint.length < 3) {
            tint = SunriseSkyTintHelper.blendSkyTint(this.theWorld, Minecraft.getMinecraft(), partialTicks, red, green, blue);
        }
        GL11.glColor3f(tint[0], tint[1], tint[2]);
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V",
                    ordinal = 0,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$applyTopSkyFogColor(int list, float partialTicks) {
        float[] skyTint = this.riftflux$resolveSkyPassTint(partialTicks);
        float[] fogTint = this.riftflux$resolveActiveFogColor(partialTicks);
        if (skyTint != null && fogTint != null) {
            Minecraft mc = Minecraft.getMinecraft();
            boolean mistActive = com.voidsrift.riftflux.client.sky.CelestialFogEventClientState.isMistActive(this.theWorld);
            if (mistActive) {
                GL11.glPushAttrib(GL11.GL_FOG_BIT);
                try {
                    // Ordinary sky matching uses the sky tint as its fog destination.
                    // During mist that would fog blue sky toward the same blue sky,
                    // leaving an unfogged strip between the roof and lower horizon.
                    if (!MistRenderer.applyFog(this.theWorld, mc.renderViewEntity, partialTicks)) {
                        riftflux$setFogColor(skyTint);
                    }
                    GL11.glCallList(list);
                } finally {
                    GL11.glPopAttrib();
                }
                return;
            }
            riftflux$setFogColor(skyTint);
            try {
                GL11.glCallList(list);
            } finally {
                riftflux$setFogColor(fogTint);
            }
            return;
        }
        GL11.glCallList(list);
    }

    @Redirect(
            method = "renderSky(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V",
                    ordinal = 3,
                    remap = false
            ),
            require = 0
    )
    private void riftflux$forceLowerSkyCallColor(int list, float partialTicks) {
        if (MistRenderer.shouldSuppressVanillaHorizon()) {
            return;
        }
        float[] tint = this.riftflux$resolveSkyPassTint(partialTicks);
        float[] fogTint = this.riftflux$resolveActiveFogColor(partialTicks);
        boolean changedFog = tint != null && fogTint != null;
        if (tint != null && tint.length >= 3) {
            GL11.glColor3f(tint[0], tint[1], tint[2]);
        }
        if (changedFog) {
            riftflux$setFogColor(tint);
        }
        try {
            GL11.glCallList(list);
        } finally {
            if (changedFog) {
                riftflux$setFogColor(fogTint);
            }
            // renderSky leaves the lower-sky color active; entity/item renders need white.
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private float[] riftflux$resolveActiveFogColor(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (this.theWorld == null || mc == null) {
            return null;
        }
        float[] atmosphere = this.riftflux$resolveThaumcraftAtmosphereColor(partialTicks);
        if (atmosphere != null) {
            return atmosphere;
        }
        if (SunriseSkyTintHelper.shouldUseBetaStyleBiomeFog(this.theWorld)) {
            return SunriseSkyTintHelper.resolveEffectiveBetaStyleFogColor(this.theWorld, mc, partialTicks, null);
        }
        if (SunriseSkyTintHelper.shouldMatchFogToSky(this.theWorld)) {
            return SunriseSkyTintHelper.resolveEffectiveSkyMatchingFogColor(this.theWorld, mc, partialTicks, null);
        }
        if (SunriseSkyTintHelper.shouldUseBlackNightFog(this.theWorld, partialTicks)) {
            float[] fogTint = SunriseSkyTintHelper.resolveBlackNightFogColor(this.theWorld, mc, partialTicks);
            if (fogTint == null || fogTint.length < 3) {
                return fogTint;
            }
            return SunriseSkyTintHelper.applyNightFogFloor(this.theWorld, partialTicks, fogTint);
        }
        return null;
    }

    private float[] riftflux$resolveMistSkyColor(float partialTicks,
            float red, float green, float blue) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.renderViewEntity == null) {
            return null;
        }
        return MistRenderer.color(mc.theWorld, mc.renderViewEntity, partialTicks,
                red, green, blue);
    }

    private float[] riftflux$resolveSkyPassTint(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (this.theWorld == null || mc == null) {
            return null;
        }
        float[] tint;
        float[] atmosphere = this.riftflux$resolveThaumcraftAtmosphereColor(partialTicks);
        if (atmosphere != null) {
            tint = atmosphere;
        } else if (SunriseSkyTintHelper.shouldUseBetaStyleBiomeFog(this.theWorld)) {
            tint = SunriseSkyTintHelper.resolveBetaStyleClearColor(this.theWorld, mc, partialTicks);
        } else {
            tint = SunriseSkyTintHelper.resolveSkyTintedColor(this.theWorld, mc, partialTicks);
        }
        if (tint == null || tint.length < 3 || mc.renderViewEntity == null) {
            return tint;
        }
        float[] mist = MistRenderer.color(this.theWorld, mc.renderViewEntity, partialTicks,
                tint[0], tint[1], tint[2]);
        return mist == null ? tint : mist;
    }

    private float[] riftflux$resolveThaumcraftAtmosphereColor(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (this.theWorld == null
                || mc == null
                || mc.renderViewEntity == null
                || !ThaumcraftBiomeAtmosphere.isActive(this.theWorld, mc.renderViewEntity)) {
            return null;
        }
        Vec3 sky = this.theWorld.getSkyColor(mc.renderViewEntity, partialTicks);
        if (sky == null) {
            return null;
        }
        return new float[] { (float) sky.xCoord, (float) sky.yCoord, (float) sky.zCoord };
    }

    private static void riftflux$setFogColor(float[] rgb) {
        if (rgb == null || rgb.length < 3) {
            return;
        }
        RIFTFLUX_FOG_BUFFER.clear();
        RIFTFLUX_FOG_BUFFER.put(rgb[0]).put(rgb[1]).put(rgb[2]).put(1.0F);
        RIFTFLUX_FOG_BUFFER.flip();
        FogStateCompat.fog(GL11.GL_FOG_COLOR, RIFTFLUX_FOG_BUFFER);
    }

}
