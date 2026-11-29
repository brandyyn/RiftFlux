package com.voidsrift.riftflux.vortex.client;

import com.voidsrift.riftflux.ModConfig;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Colour inputs only; vanilla/Angelica/Beddium own the glint rendering state. */
public final class TranslucentItemGlint {
    private static final ResourceLocation SOURCE = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final ResourceLocation NEUTRAL = new ResourceLocation("riftflux:generated/neutral_item_glint");
    private static boolean registered;
    private static boolean heldRuneActive;
    private static int heldRune;
    // Use the native GUI's 0.8 peak rather than the dimmer world multiplier.
    // Cap the shared scale, not individual channels, to avoid hue clipping.
    private static final float COLOR_SCALE = Math.min(1.0F, 0.8F * (float) Math.sqrt(ModConfig.glintRuneIntensity));
    // Authored glintrune_0..15.png glyph colours, excluding the shared stone
    // frame and highlights. Vanilla ItemDye colours do not match these assets.
    // Keep this client-only: other integrations retain their existing palette.
    private static final int[] RUNE_GLYPH_RGB = {
            0xE7E7E7, 0xFFB14A, 0xFD54FF, 0x73A9FF,
            0xFFFF25, 0x50FF3E, 0xFF8FB4, 0x565656,
            0x979797, 0x2FAEF3, 0xB636FF, 0x2A3BE5,
            0x68371C, 0x44641B, 0xFF3B33, 0x211E1E
    };
    private static final float[][] RUNE_COLORS = createColors();

    private TranslucentItemGlint() { }

    public static void setHeldRune(boolean active, int rune) {
        heldRuneActive = active;
        heldRune = rune;
        // Initialise before the base item binds its atlas. A queued glint must
        // not upload a texture while the base item's live binding is in use.
        if (active) neutralTexture();
    }

    public static ResourceLocation textureFor(ResourceLocation original) {
        return SOURCE.equals(original) ? neutralTexture() : original;
    }

    public static ResourceLocation neutralTexture() {
        if (!registered) {
            Minecraft.getMinecraft().getTextureManager().loadTexture(NEUTRAL, new NeutralTexture());
            registered = true;
        }
        return NEUTRAL;
    }

    public static boolean hasHeldRune() { return heldRuneActive; }

    public static int heldColorAbgr() {
        int red = Math.round(colorComponent(heldRune, 0) * 255.0F);
        int green = Math.round(colorComponent(heldRune, 1) * 255.0F);
        int blue = Math.round(colorComponent(heldRune, 2) * 255.0F);
        return 0xFF000000 | blue << 16 | green << 8 | red;
    }

    private static float[][] createColors() {
        float[][] colors = new float[16][3];
        for (int rune = 0; rune < colors.length; rune++) {
            int rgb = RUNE_GLYPH_RGB[rune];
            for (int channel = 0; channel < 3; channel++) {
                colors[rune][channel] = normalizedComponent(rgb, channel);
            }
        }
        return colors;
    }

    public static float colorComponent(int rune, int channel) {
        if (rune >= 0 && rune < RUNE_COLORS.length) return RUNE_COLORS[rune][channel];
        return normalizedComponent(rune, channel);
    }

    private static float normalizedComponent(int rgb, int channel) {
        int component = (rgb >>> (16 - channel * 8)) & 255;
        // Compensate vanilla's SRC_COLOR squaring, but do not normalise or
        // replace the literal rune colour with complementary/silver colours.
        return COLOR_SCALE * (float) Math.sqrt(component / 255.0F);
    }

    /** For integrations exposing only a draw hook rather than colour arguments. */
    public static void begin(int rune) {
        GL11.glColor4f(colorComponent(rune, 0), colorComponent(rune, 1), colorComponent(rune, 2), 1.0F);
    }

    public static void end() {
        // Colour is restored by the integration's existing render scope.
    }

    public static int neutralPixel(int pixel) {
        int peak = Math.max((pixel >>> 16) & 255, Math.max((pixel >>> 8) & 255, pixel & 255));
        return (pixel & 0xFF000000) | peak << 16 | peak << 8 | peak;
    }

    /** One shared resource-pack-derived pattern, converted only on reload. */
    private static final class NeutralTexture extends SimpleTexture {
        private NeutralTexture() { super(NEUTRAL); }

        @Override
        public void loadTexture(IResourceManager resources) throws IOException {
            BufferedImage source;
            try (InputStream stream = resources.getResource(SOURCE).getInputStream()) {
                source = ImageIO.read(stream);
            }
            if (source == null) throw new IOException("Empty enchantment glint image: " + SOURCE);
            int width = source.getWidth();
            int height = source.getHeight();
            BufferedImage neutral = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            // The destination owns this contiguous ARGB array; no extra full-image copy.
            int[] pixels = ((DataBufferInt) neutral.getRaster().getDataBuffer()).getData();
            source.getRGB(0, 0, width, height, pixels, 0, width);
            for (int i = 0; i < pixels.length; i++) pixels[i] = neutralPixel(pixels[i]);
            TextureUtil.uploadTextureImageAllocate(getGlTextureId(), neutral, false, false);
        }
    }
}
