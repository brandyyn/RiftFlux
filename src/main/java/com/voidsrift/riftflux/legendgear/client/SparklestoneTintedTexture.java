package com.voidsrift.riftflux.legendgear.client;

import com.voidsrift.riftflux.terramine.TerraMineChestColor;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

/** Registers atlas sprites whose pixels use the TerraMine chest rune recolour. */
@SideOnly(Side.CLIENT)
public final class SparklestoneTintedTexture {
    private SparklestoneTintedTexture() {
    }

    public static IIcon register(IIconRegister register, String sourceName, int runeTint) {
        if (!(register instanceof TextureMap) || runeTint < 0) {
            return register.registerIcon(sourceName);
        }

        TextureMap map = (TextureMap) register;
        ResourceLocation source = sourceLocation(sourceName);
        String tintedName = sourceName + "_rune_" + Integer.toHexString(runeTint);
        TextureAtlasSprite existing = map.getTextureExtry(tintedName);
        if (existing != null) {
            return existing;
        }

        TintedSprite sprite = new TintedSprite(tintedName, source, runeTint);
        if (map.setTextureEntry(tintedName, sprite)) {
            return sprite;
        }
        TextureAtlasSprite registered = map.getTextureExtry(tintedName);
        return registered == null ? register.registerIcon(sourceName) : registered;
    }

    private static ResourceLocation sourceLocation(String sourceName) {
        ResourceLocation icon = new ResourceLocation(sourceName);
        String path = icon.getResourcePath();
        String suffix = path.endsWith(".png") ? "" : ".png";
        if (path.startsWith("textures/")) {
            return new ResourceLocation(icon.getResourceDomain(), path + suffix);
        }
        if (path.startsWith("blocks/")) {
            return new ResourceLocation(icon.getResourceDomain(), "textures/" + path + suffix);
        }
        return new ResourceLocation(icon.getResourceDomain(), "textures/blocks/" + path + suffix);
    }

    private static final class TintedSprite extends TextureAtlasSprite {
        private final ResourceLocation source;
        private final int runeTint;

        private TintedSprite(String name, ResourceLocation source, int runeTint) {
            super(name);
            this.source = source;
            this.runeTint = runeTint;
        }

        @Override
        public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
            return true;
        }

        @Override
        public void generateMipmaps(int mipmapLevels) {
            if (com.voidsrift.riftflux.ModConfig.disableMipmapping) {
                return;
            }
            // The custom loader supplies level zero. Vanilla's mipmap generator
            // expects a slot for every requested level, even when its pixels
            // have not been generated yet. Use the atlas's actual level count
            // here rather than a possibly different video-settings value.
            for (int frame = 0; frame < framesTextureData.size(); ++frame) {
                int[][] levels = (int[][]) framesTextureData.get(frame);
                if (levels != null) {
                    framesTextureData.set(frame, Arrays.copyOf(levels, mipmapLevels + 1));
                }
            }
            super.generateMipmaps(mipmapLevels);
        }

        @Override
        public boolean load(IResourceManager manager, ResourceLocation location) {
            InputStream stream = null;
            try {
                IResource resource = manager.getResource(source);
                stream = resource.getInputStream();
                BufferedImage original = ImageIO.read(stream);
                if (original == null) {
                    FMLLog.warning("Unable to tint Sparklestone texture %s: image data is empty", source);
                    return true;
                }

                int width = original.getWidth();
                int height = original.getHeight();
                BufferedImage tinted = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                // Fresh TYPE_INT_ARGB has contiguous, non-premultiplied int storage.
                // Decode directly into it instead of retaining a second full pixel array.
                int[] pixels = ((DataBufferInt) tinted.getRaster().getDataBuffer()).getData();
                original.getRGB(0, 0, width, height, pixels, 0, width);
                for (int index = 0; index < pixels.length; ++index) {
                    pixels[index] = TerraMineChestColor.tintSparklePixel(pixels[index], runeTint);
                }

                AnimationMetadataSection animation =
                        (AnimationMetadataSection) resource.getMetadata("animation");
                loadSprite(new BufferedImage[] {tinted}, animation, false);
                return false;
            } catch (IOException exception) {
                FMLLog.warning(
                        "Unable to tint Sparklestone texture %s: %s",
                        source,
                        exception.getMessage()
                );
                return true;
            } finally {
                if (stream != null) {
                    try {
                        stream.close();
                    } catch (IOException exception) {
                        FMLLog.warning(
                                "Unable to close Sparklestone texture %s: %s",
                                source,
                                exception.getMessage()
                        );
                    }
                }
            }
        }
    }
}
