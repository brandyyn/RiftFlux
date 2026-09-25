package tk.nukeduck.hearts.renderer;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/**
 * Recolours only red heart pixels while retaining source shading, outlines,
 * highlights, alpha, and the original geometry.
 */
@SideOnly(Side.CLIENT)
public final class HeartTintRenderer {
    // IIcon identity is significant: two icon objects can expose the same name while
    // belonging to different atlases. Reference2ObjectOpenHashMap keeps that behavior
    // without the synchronized/boxed overhead of a general-purpose cache.
    private static final Reference2ObjectOpenHashMap<IIcon, Int2ObjectOpenHashMap<TintedIcon>> TINTED_ICONS =
            new Reference2ObjectOpenHashMap<IIcon, Int2ObjectOpenHashMap<TintedIcon>>();
    private static final Reference2ObjectOpenHashMap<IIcon, Int2ObjectOpenHashMap<TintedIcon>> TINTED_HEART_ONLY_ICONS =
            new Reference2ObjectOpenHashMap<IIcon, Int2ObjectOpenHashMap<TintedIcon>>();
    private static final Object2ObjectOpenHashMap<ResourceLocation, Int2ObjectOpenHashMap<TintedTexture>> TINTED_TEXTURES =
            new Object2ObjectOpenHashMap<ResourceLocation, Int2ObjectOpenHashMap<TintedTexture>>();
    private static final Object2ObjectOpenHashMap<ResourceLocation, Int2ObjectOpenHashMap<TintedTexture>> TINTED_SHAPE_TEXTURES =
            new Object2ObjectOpenHashMap<ResourceLocation, Int2ObjectOpenHashMap<TintedTexture>>();
    private static final Object2ObjectOpenHashMap<ResourceLocation,
            Object2ObjectOpenHashMap<ResourceLocation, MaskedTextureCache>> TINTED_MASKED_TEXTURES =
            new Object2ObjectOpenHashMap<ResourceLocation,
                    Object2ObjectOpenHashMap<ResourceLocation, MaskedTextureCache>>();
    // These textures live both in Java heap (the cache and pixel buffers retained by
    // DynamicTexture) and in the client GPU texture manager.  Colours can come from
    // player/config data, so an unbounded cache turns unusual inputs into a permanent
    // resource leak.  Keep a comfortably sized working set and evict it as a unit;
    // the next render recreates only the variants that are actually visible.
    private static final int MAX_CACHED_TEXTURE_VARIANTS = 512;
    private static final int MAX_CACHED_TEXTURE_PIXELS = 8 * 1024 * 1024;
    private static int cachedTextureVariants;
    private static int cachedTexturePixels;
    private static int nextTextureId;

    private HeartTintRenderer() {
    }

    public static void renderIcon(TextureManager textureManager, ResourceLocation texture, IIcon icon,
            int color, float depth) {
        TintedIcon tinted = getTintedIcon(textureManager, icon, color, false);
        if (tinted == null) {
            RenderState state = beginTextured(textureManager, texture);
            try {
                drawIconGeometry(icon, depth);
            } finally {
                end(state);
            }
            return;
        }

        RenderState state = beginTextured(textureManager, tinted.texture);
        try {
            drawIconGeometry(tinted.icon, depth);
        } finally {
            end(state);
        }
    }

    public static void renderFlatIcon(TextureManager textureManager, ResourceLocation texture, IIcon icon,
            float minX, float minY, float maxX, float maxY) {
        if (icon == null) {
            return;
        }

        RenderState state = beginTextured(textureManager, texture);
        try {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            drawIconQuad(icon, minX, minY, maxX, maxY, 0.0F);
        } finally {
            end(state);
        }
    }

    public static void renderTintedFlatIcon(TextureManager textureManager, ResourceLocation texture, IIcon icon,
            int color, float minX, float minY, float maxX, float maxY) {
        renderTintedFlatIcon(textureManager, texture, icon, color, minX, minY, maxX, maxY, false);
    }

    public static void renderTintedFlatIcon(TextureManager textureManager, ResourceLocation texture, IIcon icon,
            int color, float minX, float minY, float maxX, float maxY, boolean tintHeartOnly) {
        TintedIcon tinted = getTintedIcon(textureManager, icon, color, tintHeartOnly);
        if (tinted == null) {
            renderFlatIcon(textureManager, texture, icon, minX, minY, maxX, maxY);
            return;
        }

        RenderState state = beginTextured(textureManager, tinted.texture);
        try {
            drawIconQuad(tinted.icon, minX, minY, maxX, maxY, 0.0F);
        } finally {
            end(state);
        }
    }

    public static void renderHudIcon(TextureManager textureManager, ResourceLocation texture,
            int x, int y, int u, int v, int width, int height, float z, int color) {
        renderHudIcon(textureManager, texture, x, y, u, v, width, height, z, color, false);
    }

    public static void renderTintedHudShape(TextureManager textureManager, ResourceLocation texture,
            int x, int y, int u, int v, int width, int height, float z, int color) {
        renderHudIcon(textureManager, texture, x, y, u, v, width, height, z, color, true);
    }

    public static void renderTintedHudShapeMasked(TextureManager textureManager, ResourceLocation texture,
            int u, int v, ResourceLocation maskTexture, int maskU, int maskV,
            int x, int y, int width, int height, float z, int color) {
        TintedTexture tinted = getMaskedTintedTexture(
                textureManager,
                texture,
                u,
                v,
                maskTexture,
                maskU,
                maskV,
                width,
                height,
                color
        );
        if (tinted == null) {
            renderTintedHudShape(textureManager, texture, x, y, u, v, width, height, z, color);
            return;
        }

        RenderState state = beginTextured(textureManager, tinted.texture);
        try {
            // DynamicTexture defaults can interpolate transparent edge texels. Keep this
            // 9x9 pixel-art mask nearest-sampled so one border pixel cannot disappear.
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            drawQuad(x, y, x + width, y + height, z, 0.0F, 0.0F, 1.0F, 1.0F);
        } finally {
            end(state);
        }
    }

    private static void renderHudIcon(TextureManager textureManager, ResourceLocation texture,
            int x, int y, int u, int v, int width, int height, float z, int color, boolean tintShape) {
        TintedTexture tinted = getTintedTexture(textureManager, texture, color, tintShape);
        if (tinted == null) {
            RenderState state = beginTextured(textureManager, texture);
            try {
                drawQuad(
                        x, y, x + width, y + height, z,
                        u / 256.0F, v / 256.0F,
                        (u + width) / 256.0F, (v + height) / 256.0F
                );
            } finally {
                end(state);
            }
            return;
        }

        RenderState state = beginTextured(textureManager, tinted.texture);
        try {
            drawQuad(
                    x, y, x + width, y + height, z,
                    u / (float)tinted.width, v / (float)tinted.height,
                    (u + width) / (float)tinted.width, (v + height) / (float)tinted.height
            );
        } finally {
            end(state);
        }
    }

    public static void renderItemIn2D(TextureManager textureManager, ResourceLocation texture, IIcon icon,
            int color, float depth) {
        renderItemIn2D(textureManager, texture, icon, color, depth, false);
    }

    public static void renderTintedItemIn2D(TextureManager textureManager, ResourceLocation texture, IIcon icon,
            int color, float depth, boolean tintHeartOnly) {
        renderItemIn2D(textureManager, texture, icon, color, depth, tintHeartOnly);
    }

    public static void renderModel(TextureManager textureManager, ResourceLocation texture,
            ModelHeart model, int color, float alpha) {
        if (model == null) {
            return;
        }

        TintedTexture tinted = getTintedTexture(textureManager, texture, color, false);
        if (tinted == null) {
            RenderState state = beginTextured(textureManager, texture);
            try {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
                model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
            } finally {
                end(state);
            }
            return;
        }

        RenderState state = beginTextured(textureManager, tinted.texture);
        try {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        } finally {
            end(state);
        }
    }

    private static void renderItemIn2D(TextureManager textureManager, ResourceLocation texture, IIcon icon,
            int color, float depth, boolean tintHeartOnly) {
        TintedIcon tinted = getTintedIcon(textureManager, icon, color, tintHeartOnly);
        if (tinted == null) {
            RenderState state = beginTextured(textureManager, texture);
            try {
                drawItemIn2D(icon, depth);
            } finally {
                end(state);
            }
            return;
        }

        RenderState state = beginTextured(textureManager, tinted.texture);
        try {
            drawItemIn2D(tinted.icon, depth);
        } finally {
            end(state);
        }
    }

    private static TintedIcon getTintedIcon(TextureManager textureManager, IIcon icon, int color,
            boolean tintHeartOnly) {
        if (icon == null) {
            return null;
        }

        Reference2ObjectOpenHashMap<IIcon, Int2ObjectOpenHashMap<TintedIcon>> iconCache =
                tintHeartOnly ? TINTED_HEART_ONLY_ICONS : TINTED_ICONS;
        Int2ObjectOpenHashMap<TintedIcon> byColor = iconCache.get(icon);
        if (byColor == null) {
            byColor = new Int2ObjectOpenHashMap<TintedIcon>();
            iconCache.put(icon, byColor);
        }
        TintedIcon cached = byColor.get(color);
        if (cached != null) {
            return cached;
        }

        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        int[] pixels = getIconPixels(icon, width, height);
        if (pixels == null) {
            return null;
        }
        recolourRedPixels(pixels, width, height, color, tintHeartOnly);
        if (ensureTextureCapacity(textureManager, pixels.length)) {
            iconCache = tintHeartOnly ? TINTED_HEART_ONLY_ICONS : TINTED_ICONS;
            byColor = iconCache.get(icon);
            if (byColor == null) {
                byColor = new Int2ObjectOpenHashMap<TintedIcon>();
                iconCache.put(icon, byColor);
            }
        }

        DynamicTexture dynamicTexture = new DynamicTexture(width, height);
        System.arraycopy(pixels, 0, dynamicTexture.getTextureData(), 0, pixels.length);
        dynamicTexture.updateDynamicTexture();
        ResourceLocation location = textureManager.getDynamicTextureLocation(
                "hearts_tinted_icon_" + nextTextureId++, dynamicTexture
        );
        cached = new TintedIcon(new GeneratedIcon(icon.getIconName(), width, height), location);
        byColor.put(color, cached);
        recordTextureAllocation(pixels.length);
        return cached;
    }

    private static TintedTexture getTintedTexture(TextureManager textureManager,
            ResourceLocation source, int color, boolean tintShape) {
        Object2ObjectOpenHashMap<ResourceLocation, Int2ObjectOpenHashMap<TintedTexture>> textureCache =
                tintShape ? TINTED_SHAPE_TEXTURES : TINTED_TEXTURES;
        Int2ObjectOpenHashMap<TintedTexture> byColor = textureCache.get(source);
        if (byColor == null) {
            byColor = new Int2ObjectOpenHashMap<TintedTexture>();
            textureCache.put(source, byColor);
        }
        TintedTexture cached = byColor.get(color);
        if (cached != null) {
            return cached;
        }

        BufferedImage image = readImage(source);
        if (image == null) {
            return null;
        }
        int width = image.getWidth();
        int height = image.getHeight();
        int[] pixels = new int[width * height];
        image.getRGB(0, 0, width, height, pixels, 0, width);
        if (tintShape) {
            recolourVisiblePixels(pixels, color);
        } else {
            recolourRedPixels(pixels, width, height, color, false);
        }
        if (ensureTextureCapacity(textureManager, pixels.length)) {
            textureCache = tintShape ? TINTED_SHAPE_TEXTURES : TINTED_TEXTURES;
            byColor = textureCache.get(source);
            if (byColor == null) {
                byColor = new Int2ObjectOpenHashMap<TintedTexture>();
                textureCache.put(source, byColor);
            }
        }

        DynamicTexture dynamicTexture = new DynamicTexture(width, height);
        System.arraycopy(pixels, 0, dynamicTexture.getTextureData(), 0, pixels.length);
        dynamicTexture.updateDynamicTexture();
        ResourceLocation location = textureManager.getDynamicTextureLocation(
                "hearts_tinted_texture_" + nextTextureId++, dynamicTexture
        );
        cached = new TintedTexture(location, width, height);
        byColor.put(color, cached);
        recordTextureAllocation(pixels.length);
        return cached;
    }

    private static TintedTexture getMaskedTintedTexture(TextureManager textureManager,
            ResourceLocation source, int sourceX, int sourceY,
            ResourceLocation mask, int maskX, int maskY,
            int width, int height, int color) {
        Object2ObjectOpenHashMap<ResourceLocation, MaskedTextureCache> byMask = TINTED_MASKED_TEXTURES.get(source);
        if (byMask == null) {
            byMask = new Object2ObjectOpenHashMap<ResourceLocation, MaskedTextureCache>();
            TINTED_MASKED_TEXTURES.put(source, byMask);
        }
        MaskedTextureCache cache = byMask.get(mask);
        if (cache == null) {
            cache = new MaskedTextureCache();
            byMask.put(mask, cache);
        }

        Int2ObjectOpenHashMap<TintedTexture> byRegion = cache.byColor.get(color);
        if (byRegion == null) {
            byRegion = new Int2ObjectOpenHashMap<TintedTexture>();
            cache.byColor.put(color, byRegion);
        }
        int regionKey = packRegion(sourceX, sourceY, maskX, maskY);
        TintedTexture cached = byRegion.get(regionKey);
        if (cached != null) {
            return cached;
        }

        BufferedImage sourceImage = readImage(source);
        BufferedImage maskImage = readImage(mask);
        if (sourceImage == null || maskImage == null
                || sourceX < 0 || sourceY < 0 || maskX < 0 || maskY < 0
                || sourceX + width > sourceImage.getWidth()
                || sourceY + height > sourceImage.getHeight()
                || maskX + width > maskImage.getWidth()
                || maskY + height > maskImage.getHeight()) {
            return null;
        }

        if (ensureTextureCapacity(textureManager, width * height)) {
            byMask = TINTED_MASKED_TEXTURES.get(source);
            if (byMask == null) {
                byMask = new Object2ObjectOpenHashMap<ResourceLocation, MaskedTextureCache>();
                TINTED_MASKED_TEXTURES.put(source, byMask);
            }
            cache = byMask.get(mask);
            if (cache == null) {
                cache = new MaskedTextureCache();
                byMask.put(mask, cache);
            }
            byRegion = cache.byColor.get(color);
            if (byRegion == null) {
                byRegion = new Int2ObjectOpenHashMap<TintedTexture>();
                cache.byColor.put(color, byRegion);
            }
        }
        int[] pixels = new int[width * height];
        int targetRed = color >> 16 & 255;
        int targetGreen = color >> 8 & 255;
        int targetBlue = color & 255;
        for (int localY = 0; localY < height; ++localY) {
            for (int localX = 0; localX < width; ++localX) {
                int sourcePixel = sourceImage.getRGB(sourceX + localX, sourceY + localY);
                int maskAlpha = getExpandedMaskAlpha(
                        maskImage,
                        maskX,
                        maskY,
                        localX,
                        localY,
                        width,
                        height
                );
                int alpha = (sourcePixel >>> 24) * maskAlpha / 255;
                pixels[localY * width + localX] = alpha << 24
                        | targetRed << 16
                        | targetGreen << 8
                        | targetBlue;
            }
        }

        BufferedImage maskedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        maskedImage.setRGB(0, 0, width, height, pixels, 0, width);
        DynamicTexture dynamicTexture = new DynamicTexture(maskedImage);
        dynamicTexture.updateDynamicTexture();
        ResourceLocation location = textureManager.getDynamicTextureLocation(
                "hearts_masked_tinted_texture_" + nextTextureId++, dynamicTexture
        );
        cached = new TintedTexture(location, width, height);
        byRegion.put(regionKey, cached);
        recordTextureAllocation(pixels.length);
        return cached;
    }

    private static boolean ensureTextureCapacity(TextureManager textureManager, int pixels) {
        if (cachedTextureVariants >= MAX_CACHED_TEXTURE_VARIANTS
                || cachedTexturePixels > MAX_CACHED_TEXTURE_PIXELS - Math.max(0, pixels)) {
            clearTextureCache(textureManager);
            return true;
        }
        return false;
    }

    private static void recordTextureAllocation(int pixels) {
        cachedTextureVariants++;
        cachedTexturePixels += Math.max(0, pixels);
    }

    private static void clearTextureCache(TextureManager textureManager) {
        for (Int2ObjectOpenHashMap<TintedIcon> byColor : TINTED_ICONS.values()) {
            for (TintedIcon tinted : byColor.values()) {
                if (tinted != null) {
                    textureManager.deleteTexture(tinted.texture);
                }
            }
        }
        for (Int2ObjectOpenHashMap<TintedIcon> byColor : TINTED_HEART_ONLY_ICONS.values()) {
            for (TintedIcon tinted : byColor.values()) {
                if (tinted != null) {
                    textureManager.deleteTexture(tinted.texture);
                }
            }
        }
        for (Int2ObjectOpenHashMap<TintedTexture> byColor : TINTED_TEXTURES.values()) {
            for (TintedTexture tinted : byColor.values()) {
                if (tinted != null) {
                    textureManager.deleteTexture(tinted.texture);
                }
            }
        }
        for (Int2ObjectOpenHashMap<TintedTexture> byColor : TINTED_SHAPE_TEXTURES.values()) {
            for (TintedTexture tinted : byColor.values()) {
                if (tinted != null) {
                    textureManager.deleteTexture(tinted.texture);
                }
            }
        }
        for (Object2ObjectOpenHashMap<ResourceLocation, MaskedTextureCache> byMask
                : TINTED_MASKED_TEXTURES.values()) {
            for (MaskedTextureCache cache : byMask.values()) {
                if (cache == null) {
                    continue;
                }
                for (Int2ObjectOpenHashMap<TintedTexture> byRegion : cache.byColor.values()) {
                    for (TintedTexture tinted : byRegion.values()) {
                        if (tinted != null) {
                            textureManager.deleteTexture(tinted.texture);
                        }
                    }
                }
            }
        }
        TINTED_ICONS.clear();
        TINTED_HEART_ONLY_ICONS.clear();
        TINTED_TEXTURES.clear();
        TINTED_SHAPE_TEXTURES.clear();
        TINTED_MASKED_TEXTURES.clear();
        cachedTextureVariants = 0;
        cachedTexturePixels = 0;
    }

    private static int getExpandedMaskAlpha(BufferedImage mask,
            int maskX, int maskY, int localX, int localY, int width, int height) {
        int alpha = 0;
        for (int offsetY = -1; offsetY <= 1; ++offsetY) {
            for (int offsetX = -1; offsetX <= 1; ++offsetX) {
                int sampleLocalX = localX + offsetX;
                int sampleLocalY = localY + offsetY;
                if (sampleLocalX < 0 || sampleLocalY < 0
                        || sampleLocalX >= width || sampleLocalY >= height) {
                    continue;
                }
                alpha = Math.max(alpha,
                        mask.getRGB(maskX + sampleLocalX, maskY + sampleLocalY) >>> 24);
            }
        }
        return alpha;
    }

    private static int packRegion(int sourceX, int sourceY, int maskX, int maskY) {
        return (sourceX & 255) << 24
                | (sourceY & 255) << 16
                | (maskX & 255) << 8
                | (maskY & 255);
    }

    private static int[] getIconPixels(IIcon icon, int width, int height) {
        if (width <= 0 || height <= 0) {
            return null;
        }
        if (icon instanceof TextureAtlasSprite) {
            TextureAtlasSprite sprite = (TextureAtlasSprite)icon;
            if (sprite.getFrameCount() > 0) {
                int[][] frameData = sprite.getFrameTextureData(0);
                if (frameData != null && frameData.length > 0 && frameData[0] != null
                        && frameData[0].length >= width * height) {
                    int[] pixels = new int[width * height];
                    System.arraycopy(frameData[0], 0, pixels, 0, pixels.length);
                    return pixels;
                }
            }
        }

        ResourceLocation resourceLocation = getIconResource(icon.getIconName());
        if (resourceLocation == null) {
            return null;
        }
        BufferedImage image = readImage(resourceLocation);
        if (image == null || image.getWidth() < width || image.getHeight() < height) {
            return null;
        }
        int[] pixels = new int[width * height];
        image.getRGB(0, 0, width, height, pixels, 0, width);
        return pixels;
    }

    private static BufferedImage readImage(ResourceLocation location) {
        InputStream stream = null;
        try {
            IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(location);
            stream = resource.getInputStream();
            return ImageIO.read(stream);
        } catch (IOException ignored) {
            return null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException ignored) {
                    // Resource cleanup failure cannot affect rendering.
                }
            }
        }
    }

    private static ResourceLocation getIconResource(String iconName) {
        if (iconName == null || iconName.length() == 0) {
            return null;
        }

        ResourceLocation iconLocation = new ResourceLocation(iconName);
        String path = iconLocation.getResourcePath();
        if (path.endsWith(".png")) {
            return iconLocation;
        }
        if (path.startsWith("textures/")) {
            path += ".png";
        } else if (path.startsWith("blocks/") || path.startsWith("items/")) {
            path = "textures/" + path + ".png";
        } else {
            path = "textures/blocks/" + path + ".png";
        }
        return new ResourceLocation(iconLocation.getResourceDomain(), path);
    }

    private static void recolourRedPixels(int[] pixels, int color) {
        recolourRedPixels(pixels, pixels.length, pixels.length, color, false);
    }

    private static void recolourRedPixels(int[] pixels, int width, int height, int color, boolean tintHeartOnly) {
        int targetRed = color >> 16 & 255;
        int targetGreen = color >> 8 & 255;
        int targetBlue = color & 255;
        for (int i = 0; i < pixels.length; ++i) {
            if (tintHeartOnly && i / width * 16 < 5 * height) {
                continue;
            }
            int argb = pixels[i];
            int red = argb >> 16 & 255;
            int green = argb >> 8 & 255;
            int blue = argb & 255;
            if (!isHeartRed(red, green, blue)) {
                continue;
            }
            int brightness = Math.max(red, Math.max(green, blue));
            int recolouredRed = targetRed * brightness / 255;
            int recolouredGreen = targetGreen * brightness / 255;
            int recolouredBlue = targetBlue * brightness / 255;
            pixels[i] = argb & 0xFF000000
                    | recolouredRed << 16
                    | recolouredGreen << 8
                    | recolouredBlue;
        }
    }

    private static void recolourVisiblePixels(int[] pixels, int color) {
        int targetRed = color >> 16 & 255;
        int targetGreen = color >> 8 & 255;
        int targetBlue = color & 255;
        for (int i = 0; i < pixels.length; ++i) {
            int argb = pixels[i];
            if ((argb >>> 24) == 0) {
                continue;
            }
            // Border/background tiers are deliberate flat colours. Preserve
            // source alpha and replace visible RGB exactly with configured tier.
            pixels[i] = argb & 0xFF000000
                    | targetRed << 16
                    | targetGreen << 8
                    | targetBlue;
        }
    }

    private static boolean isHeartRed(int red, int green, int blue) {
        return red > 12 && red > green + 6 && red > blue + 6;
    }

    private static RenderState beginTextured(TextureManager textureManager, ResourceLocation texture) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);

        GlTextureStateCompat.activate(GL13.GL_TEXTURE0);
        GlTextureStateCompat.activateClient(GL13.GL_TEXTURE0);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        textureManager.bindTexture(texture);
        return new RenderState(previousActiveTexture, previousClientActiveTexture,
                previousActiveTextureBinding, previousDefaultTexture);
    }

    private static void end(RenderState state) {
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
        GlTextureStateCompat.activate(GL13.GL_TEXTURE0);
        GlTextureStateCompat.restore(state.previousDefaultTexture);
        GlTextureStateCompat.activate(state.previousActiveTexture);
        GlTextureStateCompat.restore(state.previousActiveTextureBinding);
        GlTextureStateCompat.activateClient(state.previousClientActiveTexture);
    }

    private static void drawItemIn2D(IIcon icon, float depth) {
        ItemRenderer.renderItemIn2D(
                Tessellator.instance,
                icon.getMaxU(),
                icon.getMinV(),
                icon.getMinU(),
                icon.getMaxV(),
                icon.getIconWidth(),
                icon.getIconHeight(),
                depth
        );
    }

    private static void drawIconGeometry(IIcon icon, float depth) {
        drawIconQuad(icon, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        if (depth > 0.0F) {
            drawIconQuad(icon, 0.0F, 0.0F, 1.0F, 1.0F, -depth);
        }
    }

    private static void drawIconQuad(IIcon icon, float minX, float minY, float maxX, float maxY, float z) {
        drawQuad(
                minX, minY, maxX, maxY, z,
                icon.getMinU(), icon.getMinV(), icon.getMaxU(), icon.getMaxV()
        );
    }

    private static void drawQuad(float minX, float minY, float maxX, float maxY, float z,
            float minU, float minV, float maxU, float maxV) {
        GlTextureStateCompat.activateClient(GL13.GL_TEXTURE0);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glNormal3f(0.0F, 0.0F, 1.0F);
        // Gui.drawTexturedModalRect maps the source texture's top edge to minV.
        // Keep the generated tint texture in that same orientation as the pack texture.
        addVertex(minX, minY, z, minU, minV);
        addVertex(maxX, minY, z, maxU, minV);
        addVertex(maxX, maxY, z, maxU, maxV);
        addVertex(minX, maxY, z, minU, maxV);
        GL11.glEnd();
    }

    private static void addVertex(float x, float y, float z, float u, float v) {
        GL11.glTexCoord2f(u, v);
        GL11.glVertex3f(x, y, z);
    }

    private static final class TintedIcon {
        private final GeneratedIcon icon;
        private final ResourceLocation texture;

        private TintedIcon(GeneratedIcon icon, ResourceLocation texture) {
            this.icon = icon;
            this.texture = texture;
        }
    }

    private static final class TintedTexture {
        private final ResourceLocation texture;
        private final int width;
        private final int height;

        private TintedTexture(ResourceLocation texture, int width, int height) {
            this.texture = texture;
            this.width = width;
            this.height = height;
        }
    }

    private static final class MaskedTextureCache {
        private final Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<TintedTexture>> byColor =
                new Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<TintedTexture>>();
    }

    private static final class GeneratedIcon implements IIcon {
        private final String name;
        private final int width;
        private final int height;

        private GeneratedIcon(String name, int width, int height) {
            this.name = name;
            this.width = width;
            this.height = height;
        }

        @Override
        public int getIconWidth() {
            return this.width;
        }

        @Override
        public int getIconHeight() {
            return this.height;
        }

        @Override
        public float getMinU() {
            return 0.0F;
        }

        @Override
        public float getMaxU() {
            return 1.0F;
        }

        @Override
        public float getInterpolatedU(double pixels) {
            return (float)pixels / 16.0F;
        }

        @Override
        public float getMinV() {
            return 0.0F;
        }

        @Override
        public float getMaxV() {
            return 1.0F;
        }

        @Override
        public float getInterpolatedV(double pixels) {
            return (float)pixels / 16.0F;
        }

        @Override
        public String getIconName() {
            return this.name;
        }
    }

    private static final class RenderState {
        private final int previousActiveTexture;
        private final int previousClientActiveTexture;
        private final int previousActiveTextureBinding;
        private final int previousDefaultTexture;

        private RenderState(int previousActiveTexture, int previousClientActiveTexture,
                int previousActiveTextureBinding, int previousDefaultTexture) {
            this.previousActiveTexture = previousActiveTexture;
            this.previousClientActiveTexture = previousClientActiveTexture;
            this.previousActiveTextureBinding = previousActiveTextureBinding;
            this.previousDefaultTexture = previousDefaultTexture;
        }
    }
}
