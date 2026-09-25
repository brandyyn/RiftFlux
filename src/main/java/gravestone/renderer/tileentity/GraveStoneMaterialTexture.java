package gravestone.renderer.tileentity;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/**
 * Isolates a block sprite from the shared block atlas before it is used on a
 * grave model. The source sprite is tiled into each model's UV sheet so its
 * texel density stays consistent without relying on texture-matrix support.
 */
@SideOnly(Side.CLIENT)
final class GraveStoneMaterialTexture {
   private static final IdentityHashMap<IIcon, Int2ObjectOpenHashMap<ResourceLocation>> TEXTURES =
           new IdentityHashMap<IIcon, Int2ObjectOpenHashMap<ResourceLocation>>();
   private static final Map<ResourceLocation, Boolean> RESOURCE_AVAILABILITY =
           new IdentityHashMap<ResourceLocation, Boolean>();

   private GraveStoneMaterialTexture() {
   }

   static ResourceLocation getTexture(IIcon icon, int textureWidth, int textureHeight) {
      if (icon == null || textureWidth <= 0 || textureHeight <= 0) {
         return null;
      }

      // One source icon can be used by several model families, each with a
      // different UV sheet size. Keep the cache primitive-keyed and include
      // both target dimensions so one model never reuses another's layout.
      int sizeKey = textureWidth * 65536 + textureHeight;
      Int2ObjectOpenHashMap<ResourceLocation> texturesBySize = TEXTURES.get(icon);
      if (texturesBySize == null) {
         texturesBySize = new Int2ObjectOpenHashMap<ResourceLocation>();
         TEXTURES.put(icon, texturesBySize);
      }
      ResourceLocation cached = texturesBySize.get(sizeKey);
      if (cached != null) {
         return cached;
      }

      final int width;
      final int height;
      try {
         width = icon.getIconWidth();
         height = icon.getIconHeight();
      } catch (RuntimeException ignored) {
         return null;
      }
      int[] pixels = getSpritePixels(icon, width, height);
      if (pixels == null) {
         // Atlas sprites can be queried before their first frame is uploaded.
         // Do not permanently poison the icon cache; the next render can retry
         // once the texture map has finished loading.
         return null;
      }

      // Gravestone models use UV sheets larger than ordinary block sprites.
      // Tile the source sprite into that exact sheet instead of scaling the
      // source image or relying on GL_TEXTURE matrix support. This preserves
      // the source pixel size and works with shader-backed renderers too.
      int[] tiledPixels = tilePixels(pixels, width, height, textureWidth, textureHeight);
      DynamicTexture texture = new DynamicTexture(textureWidth, textureHeight);
      System.arraycopy(tiledPixels, 0, texture.getTextureData(), 0, tiledPixels.length);
      // DynamicTexture uploads its initial (zeroed) buffer in the constructor;
      // upload the copied material pixels before the texture is first bound.
      texture.updateDynamicTexture();

      TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
      ResourceLocation location = textureManager.getDynamicTextureLocation("gravestone_material", texture);
      int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
      int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
      int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      try {
         textureManager.bindTexture(location);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
      } finally {
         GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
         GlTextureStateCompat.restore(previousDefaultTexture);
         GlTextureStateCompat.activate(previousActiveTexture);
         GlTextureStateCompat.restore(previousTexture);
      }
      texturesBySize.put(sizeKey, location);
      return location;
   }

   private static int[] tilePixels(int[] source, int sourceWidth, int sourceHeight,
                                   int targetWidth, int targetHeight) {
      int[] tiled = new int[targetWidth * targetHeight];
      for (int y = 0; y < targetHeight; ++y) {
         int sourceY = y % sourceHeight;
         int targetOffset = y * targetWidth;
         int sourceOffset = sourceY * sourceWidth;
         for (int x = 0; x < targetWidth; ++x) {
            tiled[targetOffset + x] = source[sourceOffset + x % sourceWidth];
         }
      }
      return tiled;
   }

   private static int[] getSpritePixels(IIcon icon, int width, int height) {
      if (width <= 0 || height <= 0) {
         return null;
      }

      if (icon instanceof TextureAtlasSprite) {
         try {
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
         } catch (RuntimeException ignored) {
            // A few legacy atlas implementations expose an incomplete frame
            // while loading.  Let the resource path below try, or retry later.
         }
      }

      ResourceLocation iconLocation;
      try {
         iconLocation = getIconResource(icon.getIconName());
      } catch (RuntimeException ignored) {
         return null;
      }
      if (iconLocation == null) {
         return null;
      }

      try {
         IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(iconLocation);
         try (InputStream stream = resource.getInputStream()) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null || image.getWidth() < width || image.getHeight() < height) {
               return null;
            }
            int[] pixels = new int[width * height];
            image.getRGB(0, 0, width, height, pixels, 0, width);
            return pixels;
         }
      } catch (IOException e) {
         return null;
      }
   }

   static boolean isTextureAvailable(ResourceLocation location) {
      if (location == null) {
         return false;
      }
      Boolean cached = RESOURCE_AVAILABILITY.get(location);
      if (Boolean.TRUE.equals(cached)) {
         return true;
      }
      try {
         IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(location);
         InputStream stream = resource.getInputStream();
         stream.close();
         RESOURCE_AVAILABILITY.put(location, Boolean.TRUE);
         return true;
      } catch (IOException e) {
         // Keep missing entries uncached so a resource pack can finish loading
         // and be checked again on the next render.
         return false;
      } catch (RuntimeException e) {
         // Resource packs are third-party input too; malformed locations are
         // treated as unavailable and the renderer keeps its valid fallback.
         return false;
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

}
