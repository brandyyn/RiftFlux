package com.voidsrift.riftflux.vortex.client.texture;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;

/** Recreates Authentic Adventure's moving Cosmite field over Starmetal item pixels. */
@SideOnly(Side.CLIENT)
public final class StarmetalTexture {
    private StarmetalTexture() {
    }

    public static IIcon register(IIconRegister register, String textureName) {
        if (register instanceof TextureMap) {
            TextureMap map = (TextureMap) register;
            TextureAtlasSprite sprite = new StarmetalSprite(textureName);
            if (map.setTextureEntry(textureName, sprite)) {
                return sprite;
            }
        }
        return register.registerIcon(textureName);
    }

    /** Registers animated Cosmite-field pixels as an additive item overlay. */
    public static IIcon registerOverlay(IIconRegister register, String textureName) {
        if (register instanceof TextureMap) {
            TextureMap map = (TextureMap) register;
            TextureAtlasSprite sprite = new StarmetalOverlaySprite(textureName);
            if (map.setTextureEntry(textureName, sprite)) {
                return sprite;
            }
        }
        return register.registerIcon(textureName);
    }

    /** True when icon already contains its own masked animated Starmetal field. */
    public static boolean isCompositeIcon(IIcon icon) {
        return icon instanceof StarmetalSprite;
    }

    private static final class StarmetalSprite extends TextureAtlasSprite {
        private static final ResourceLocation FIELD_TEXTURE =
                new ResourceLocation("riftflux", "textures/misc/cosmitefield.png");

        private final Random random = new Random();
        private int[] basePixels;
        private AnimationMetadataSection baseAnimationMetadata;
        private int baseFrameCounter;
        private int baseTickCounter;
        private int[] fieldPixels;
        private float[] yOffsets;
        private int[] depths;
        private int[] xOffsets;
        private int[][] dynamicMipmaps;
        private int fieldWidth;
        private int fieldHeight;

        private StarmetalSprite(String textureName) {
            super(textureName);
        }

        @Override
        public void loadSprite(
                BufferedImage[] images,
                AnimationMetadataSection animation,
            boolean anisotropicFiltering
        ) {
            super.loadSprite(images, animation, anisotropicFiltering);
            baseAnimationMetadata = animation;
            baseFrameCounter = 0;
            baseTickCounter = 0;
            int[][] firstFrame = (int[][]) framesTextureData.get(0);
            basePixels = firstFrame[0].clone();
            yOffsets = new float[width];
            depths = new int[width];
            xOffsets = new int[width];

            try {
                IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(FIELD_TEXTURE);
                BufferedImage field = ImageIO.read(resource.getInputStream());
                fieldWidth = field.getWidth();
                fieldHeight = field.getHeight();
                fieldPixels = field.getRGB(0, 0, fieldWidth, fieldHeight, null, 0, fieldWidth);
            } catch (IOException exception) {
                FMLLog.warning("Unable to load Starmetal field texture %s: %s", FIELD_TEXTURE, exception.getMessage());
                fieldPixels = null;
                return;
            }

            for (int x = 0; x < width; ++x) {
                randomizeColumn(x);
            }
        }

        @Override
        public boolean hasAnimationMetadata() {
            return fieldPixels != null;
        }

        @Override
        public void updateAnimation() {
            if (fieldPixels == null || basePixels == null) {
                return;
            }

            advanceBaseAnimation();
            int[] activeBasePixels = getActiveBasePixels();
            if (activeBasePixels == null) {
                return;
            }

            for (int x = 0; x < width; ++x) {
                int depth = depths[x];
                yOffsets[x] += 1.0F / (depth + 1.0F);
                if (yOffsets[x] > fieldHeight) {
                    yOffsets[x] = 0.0F;
                    randomizeColumn(x);
                }
            }

            ensureMipmapStorage();
            int[] output = dynamicMipmaps[0];
            int pixelCount = Math.min(output.length, activeBasePixels.length);
            for (int index = 0; index < pixelCount; ++index) {
                int base = activeBasePixels[index];
                int alpha = base >>> 24;
                if (alpha == 0) {
                    output[index] = 0;
                    continue;
                }

                int x = index % width;
                int y = index / width;
                int fieldX = xOffsets[x];
                int fieldY = Math.floorMod(y + (int) yOffsets[x], fieldHeight);
                int field = fieldPixels[fieldX + fieldY * fieldWidth];
                int divisor = depths[x] + 1;
                int red = Math.min(255, (base >> 16 & 255) + (field >> 16 & 255) / divisor);
                int green = Math.min(255, (base >> 8 & 255) + (field >> 8 & 255) / divisor);
                int blue = Math.min(255, (base & 255) + (field & 255) / divisor);
                output[index] = alpha << 24 | red << 16 | green << 8 | blue;
            }
            for (int index = pixelCount; index < output.length; ++index) {
                output[index] = 0;
            }

            rebuildMipmaps();
            TextureUtil.uploadTextureMipmap(
                    dynamicMipmaps,
                    width,
                    height,
                    originX,
                    originY,
                    false,
                    false
            );
        }

        private void advanceBaseAnimation() {
            int frameCount = getBaseFrameCount();
            if (frameCount <= 1) {
                return;
            }

            ++baseTickCounter;
            if (baseTickCounter >= getBaseFrameTime()) {
                baseFrameCounter = (baseFrameCounter + 1) % frameCount;
                baseTickCounter = 0;
            }
        }

        private int getBaseFrameCount() {
            if (baseAnimationMetadata != null && baseAnimationMetadata.getFrameCount() > 0) {
                return baseAnimationMetadata.getFrameCount();
            }
            return framesTextureData.size();
        }

        private int getBaseFrameTime() {
            if (baseAnimationMetadata == null) {
                return 1;
            }
            if (baseAnimationMetadata.getFrameCount() > 0) {
                return Math.max(1, baseAnimationMetadata.getFrameTimeSingle(baseFrameCounter));
            }
            return Math.max(1, baseAnimationMetadata.getFrameTime());
        }

        private int[] getActiveBasePixels() {
            int frameIndex = baseFrameCounter;
            if (baseAnimationMetadata != null && baseAnimationMetadata.getFrameCount() > 0) {
                frameIndex = baseAnimationMetadata.getFrameIndex(baseFrameCounter);
            }
            if (frameIndex >= 0 && frameIndex < framesTextureData.size()) {
                int[][] frame = (int[][]) framesTextureData.get(frameIndex);
                if (frame != null && frame.length > 0 && frame[0] != null) {
                    return frame[0];
                }
            }
            return basePixels;
        }

        private void randomizeColumn(int x) {
            depths[x] = random.nextInt(4);
            xOffsets[x] = random.nextInt(fieldWidth);
        }

        private void ensureMipmapStorage() {
            int levels = ((int[][]) framesTextureData.get(0)).length;
            if (dynamicMipmaps != null && dynamicMipmaps.length == levels) {
                return;
            }
            dynamicMipmaps = new int[levels][];
            for (int level = 0; level < levels; ++level) {
                int levelWidth = Math.max(1, width >> level);
                int levelHeight = Math.max(1, height >> level);
                dynamicMipmaps[level] = new int[levelWidth * levelHeight];
            }
        }

        private void rebuildMipmaps() {
            for (int level = 1; level < dynamicMipmaps.length; ++level) {
                int[] source = dynamicMipmaps[level - 1];
                int[] target = dynamicMipmaps[level];
                int sourceWidth = Math.max(1, width >> (level - 1));
                int targetWidth = Math.max(1, width >> level);
                int targetHeight = Math.max(1, height >> level);
                for (int y = 0; y < targetHeight; ++y) {
                    for (int x = 0; x < targetWidth; ++x) {
                        int topLeft = (x * 2) + (y * 2) * sourceWidth;
                        target[x + y * targetWidth] = average(
                                source[topLeft],
                                source[Math.min(topLeft + 1, source.length - 1)],
                                source[Math.min(topLeft + sourceWidth, source.length - 1)],
                                source[Math.min(topLeft + sourceWidth + 1, source.length - 1)]
                        );
                    }
                }
            }
        }

        private static int average(int first, int second, int third, int fourth) {
            int alpha = ((first >>> 24) + (second >>> 24) + (third >>> 24) + (fourth >>> 24)) >> 2;
            int red = ((first >> 16 & 255) + (second >> 16 & 255)
                    + (third >> 16 & 255) + (fourth >> 16 & 255)) >> 2;
            int green = ((first >> 8 & 255) + (second >> 8 & 255)
                    + (third >> 8 & 255) + (fourth >> 8 & 255)) >> 2;
            int blue = ((first & 255) + (second & 255) + (third & 255) + (fourth & 255)) >> 2;
            return alpha << 24 | red << 16 | green << 8 | blue;
        }
    }

    private static final class StarmetalOverlaySprite extends TextureAtlasSprite {
        private static final ResourceLocation FIELD_TEXTURE =
                new ResourceLocation("riftflux", "textures/misc/cosmitefield.png");

        private final Random random = new Random();
        private int[] fieldPixels;
        private float[] yOffsets;
        private int[] depths;
        private int[] xOffsets;
        private int[][] dynamicMipmaps;
        private int fieldWidth;
        private int fieldHeight;

        private StarmetalOverlaySprite(String textureName) {
            super(textureName);
        }

        @Override
        public void loadSprite(
                BufferedImage[] images,
                AnimationMetadataSection animation,
                boolean anisotropicFiltering
        ) {
            super.loadSprite(images, animation, anisotropicFiltering);
            yOffsets = new float[width];
            depths = new int[width];
            xOffsets = new int[width];
            try {
                IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(FIELD_TEXTURE);
                BufferedImage field = ImageIO.read(resource.getInputStream());
                fieldWidth = field.getWidth();
                fieldHeight = field.getHeight();
                fieldPixels = field.getRGB(0, 0, fieldWidth, fieldHeight, null, 0, fieldWidth);
            } catch (IOException exception) {
                FMLLog.warning("Unable to load Star Sparkle field texture %s: %s", FIELD_TEXTURE, exception.getMessage());
                fieldPixels = null;
                return;
            }
            for (int x = 0; x < width; ++x) {
                randomizeColumn(x);
            }
        }

        @Override
        public boolean hasAnimationMetadata() {
            return fieldPixels != null;
        }

        @Override
        public void updateAnimation() {
            if (fieldPixels == null || width <= 0 || height <= 0) {
                return;
            }
            for (int x = 0; x < width; ++x) {
                yOffsets[x] += 1.0F / (depths[x] + 1.0F);
                if (yOffsets[x] > fieldHeight) {
                    yOffsets[x] = 0.0F;
                    randomizeColumn(x);
                }
            }

            ensureMipmapStorage();
            int[] output = dynamicMipmaps[0];
            for (int index = 0; index < output.length; ++index) {
                int x = index % width;
                int y = index / width;
                int fieldX = xOffsets[x];
                int fieldY = Math.floorMod(y + (int) yOffsets[x], fieldHeight);
                int field = fieldPixels[fieldX + fieldY * fieldWidth];
                int divisor = depths[x] + 1;
                int red = (field >> 16 & 255) / divisor;
                int green = (field >> 8 & 255) / divisor;
                int blue = (field & 255) / divisor;
                output[index] = 128 << 24 | red << 16 | green << 8 | blue;
            }
            rebuildMipmaps();
            TextureUtil.uploadTextureMipmap(
                    dynamicMipmaps,
                    width,
                    height,
                    originX,
                    originY,
                    false,
                    false
            );
        }

        private void randomizeColumn(int x) {
            depths[x] = random.nextInt(4);
            xOffsets[x] = random.nextInt(fieldWidth);
        }

        private void ensureMipmapStorage() {
            int levels = ((int[][]) framesTextureData.get(0)).length;
            if (dynamicMipmaps != null && dynamicMipmaps.length == levels) {
                return;
            }
            dynamicMipmaps = new int[levels][];
            for (int level = 0; level < levels; ++level) {
                int levelWidth = Math.max(1, width >> level);
                int levelHeight = Math.max(1, height >> level);
                dynamicMipmaps[level] = new int[levelWidth * levelHeight];
            }
        }

        private void rebuildMipmaps() {
            for (int level = 1; level < dynamicMipmaps.length; ++level) {
                int[] source = dynamicMipmaps[level - 1];
                int[] target = dynamicMipmaps[level];
                int sourceWidth = Math.max(1, width >> (level - 1));
                int targetWidth = Math.max(1, width >> level);
                int targetHeight = Math.max(1, height >> level);
                for (int y = 0; y < targetHeight; ++y) {
                    for (int x = 0; x < targetWidth; ++x) {
                        int topLeft = (x * 2) + (y * 2) * sourceWidth;
                        target[x + y * targetWidth] = average(
                                source[topLeft],
                                source[Math.min(topLeft + 1, source.length - 1)],
                                source[Math.min(topLeft + sourceWidth, source.length - 1)],
                                source[Math.min(topLeft + sourceWidth + 1, source.length - 1)]
                        );
                    }
                }
            }
        }

        private static int average(int first, int second, int third, int fourth) {
            int alpha = ((first >>> 24) + (second >>> 24) + (third >>> 24) + (fourth >>> 24)) >> 2;
            int red = ((first >> 16 & 255) + (second >> 16 & 255)
                    + (third >> 16 & 255) + (fourth >> 16 & 255)) >> 2;
            int green = ((first >> 8 & 255) + (second >> 8 & 255)
                    + (third >> 8 & 255) + (fourth >> 8 & 255)) >> 2;
            int blue = ((first & 255) + (second & 255) + (third & 255) + (fourth & 255)) >> 2;
            return alpha << 24 | red << 16 | green << 8 | blue;
        }
    }
}
