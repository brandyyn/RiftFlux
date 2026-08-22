package gravestone.renderer.tileentity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Isolates a block sprite from the shared block atlas before it is used on a
 * grave model.  The model UVs can repeat freely without sampling neighboring
 * atlas entries, and the texture matrix keeps the model's original texel
 * density.
 */
@SideOnly(Side.CLIENT)
final class GraveStoneMaterialTexture {
   private static final Map<IIcon, ResourceLocation> TEXTURES = new IdentityHashMap<IIcon, ResourceLocation>();
   private static final Map<IIcon, Boolean> UNAVAILABLE = new IdentityHashMap<IIcon, Boolean>();

   private GraveStoneMaterialTexture() {
   }

   static ResourceLocation getTexture(IIcon icon) {
      if (icon == null) {
         return null;
      }

      ResourceLocation cached = TEXTURES.get(icon);
      if (cached != null) {
         return cached;
      }
      if (UNAVAILABLE.containsKey(icon)) {
         return null;
      }

      int width = icon.getIconWidth();
      int height = icon.getIconHeight();
      int[] pixels = getSpritePixels(icon, width, height);
      if (pixels == null) {
         UNAVAILABLE.put(icon, Boolean.TRUE);
         return null;
      }

      DynamicTexture texture = new DynamicTexture(width, height);
      System.arraycopy(pixels, 0, texture.getTextureData(), 0, width * height);

      TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
      ResourceLocation location = textureManager.getDynamicTextureLocation("gravestone_material", texture);
      textureManager.bindTexture(location);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
      TEXTURES.put(icon, location);
      return location;
   }

   private static int[] getSpritePixels(IIcon icon, int width, int height) {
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

      ResourceLocation iconLocation = getIconResource(icon.getIconName());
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

   static void begin(int textureWidth, int textureHeight) {
      GL11.glMatrixMode(GL11.GL_TEXTURE);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      // One material texture tile represents a 16-pixel block texture region,
      // matching the native Gravestone model texel density.
      GL11.glScalef(textureWidth / 16.0F, textureHeight / 16.0F, 1.0F);
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
   }

   static void end() {
      GL11.glMatrixMode(GL11.GL_TEXTURE);
      GL11.glPopMatrix();
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
   }
}
