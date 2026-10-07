package com.voidsrift.riftflux.vortex.client;

import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

/** Original item glint texture and additive compositing, without reverse-subtraction. */
public final class TranslucentItemGlint {
    private static final ResourceLocation SOURCE = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final float[][] RUNE_COLORS = createColors();

    private TranslucentItemGlint() { }

    private static float[][] createColors() {
        float[][] colors = new float[16][3];
        for (int rune = 0; rune < colors.length; rune++) {
            if (!GlintRuneColors.isSubtractiveGlint(rune)) {
                // Preserve the old additive colours exactly.
                colors[rune][0] = GlintRuneColors.getGlintRed(rune);
                colors[rune][1] = GlintRuneColors.getGlintGreen(rune);
                colors[rune][2] = GlintRuneColors.getGlintBlue(rune);
            } else {
                // Complementary colours only worked by subtracting light.
                int rgb = GlintRuneColors.getRgb(rune);
                for (int channel = 0; channel < 3; channel++) {
                    colors[rune][channel] = ((rgb >>> (16 - channel * 8)) & 255) / 255.0F;
                }
            }
        }
        return colors;
    }

    public static float colorComponent(int rune, int channel) {
        if (rune >= 0 && rune < RUNE_COLORS.length) return RUNE_COLORS[rune][channel];
        int total = ((rune >>> 16) & 255) + ((rune >>> 8) & 255) + (rune & 255);
        int component = (rune >>> (16 - channel * 8)) & 255;
        if (total > 396) component = (int) (component * (396.0F / total));
        return component / 255.0F;
    }

    /** Caller owns the colour, enable and depth attribute scope. */
    public static void begin(int rune) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(SOURCE);
        GL14.glBlendEquation(GL14.GL_FUNC_ADD);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDepthMask(false);
        GL11.glColorMask(true, true, true, false);
        GL11.glColor4f(colorComponent(rune, 0), colorComponent(rune, 1), colorComponent(rune, 2), 1.0F);
    }

    public static void end() {
        // The original texture stays bound throughout both moving layers.
    }
}
