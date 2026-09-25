package com.voidsrift.riftflux.terramine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Lazily creates bounded recoloured model textures for Glint Rune chest hues. */
@SideOnly(Side.CLIENT)
public final class TerraMineChestTextureCache {
    private static final int MAX_CACHED_VARIANTS = 128;
    private static final Object2ObjectOpenHashMap<ResourceLocation,
            Int2ObjectOpenHashMap<ResourceLocation>> TINTED_TEXTURES =
            new Object2ObjectOpenHashMap<ResourceLocation,
                    Int2ObjectOpenHashMap<ResourceLocation>>();
    private static int cachedVariants;
    private static int nextTextureId;
    private static TextureManager cacheManager;

    private TerraMineChestTextureCache() {
    }

    public static ResourceLocation getTexture(TextureManager textureManager,
            ResourceLocation source, ItemStack stack) {
        return getTexture(textureManager, source, TerraMineChestColor.getStackTint(stack));
    }

    public static ResourceLocation getTexture(TextureManager textureManager,
            ResourceLocation source, int runeTint) {
        if (textureManager == null || source == null || runeTint < 0) {
            return source;
        }
        if (cacheManager != null && cacheManager != textureManager) {
            clear(cacheManager);
        }
        cacheManager = textureManager;

        Int2ObjectOpenHashMap<ResourceLocation> byTint = TINTED_TEXTURES.get(source);
        if (byTint == null) {
            byTint = new Int2ObjectOpenHashMap<ResourceLocation>();
            TINTED_TEXTURES.put(source, byTint);
        }
        ResourceLocation cached = byTint.get(runeTint);
        if (cached != null) {
            return cached;
        }
        if (cachedVariants >= MAX_CACHED_VARIANTS) {
            clear(textureManager);
            byTint = new Int2ObjectOpenHashMap<ResourceLocation>();
            TINTED_TEXTURES.put(source, byTint);
        }

        BufferedImage image = readImage(source);
        if (image == null) {
            return source;
        }
        int width = image.getWidth();
        int height = image.getHeight();
        int[] pixels = new int[width * height];
        image.getRGB(0, 0, width, height, pixels, 0, width);
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = TerraMineChestColor.tintPixel(pixels[i], runeTint);
        }

        DynamicTexture dynamicTexture = new DynamicTexture(width, height);
        System.arraycopy(pixels, 0, dynamicTexture.getTextureData(), 0, pixels.length);
        dynamicTexture.updateDynamicTexture();
        ResourceLocation location = textureManager.getDynamicTextureLocation(
                "terramine_chest_tinted_" + nextTextureId++, dynamicTexture);
        byTint.put(runeTint, location);
        cachedVariants++;
        return location;
    }

    private static BufferedImage readImage(ResourceLocation source) {
        InputStream stream = null;
        try {
            IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(source);
            stream = resource.getInputStream();
            return ImageIO.read(stream);
        } catch (IOException ignored) {
            return null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException ignored) {
                    // Resource cleanup failure cannot affect chest rendering.
                }
            }
        }
    }

    private static void clear(TextureManager textureManager) {
        for (Int2ObjectOpenHashMap<ResourceLocation> byTint : TINTED_TEXTURES.values()) {
            for (ResourceLocation texture : byTint.values()) {
                if (texture != null && textureManager != null) {
                    textureManager.deleteTexture(texture);
                }
            }
        }
        TINTED_TEXTURES.clear();
        cachedVariants = 0;
    }
}
