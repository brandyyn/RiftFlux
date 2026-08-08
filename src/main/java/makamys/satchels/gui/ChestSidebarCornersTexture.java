package makamys.satchels.gui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

/** Applies the Satchels corner masks to pixels from the active resource pack's chest GUI. */
@SideOnly(Side.CLIENT)
final class ChestSidebarCornersTexture extends AbstractTexture {
    private static final int BASE_MASK_WIDTH = 14;
    private static final int BASE_MASK_HEIGHT = 21;

    private final ResourceLocation chestSource;
    private final ResourceLocation maskSource;

    ChestSidebarCornersTexture(ResourceLocation chestSource, ResourceLocation maskSource) {
        this.chestSource = chestSource;
        this.maskSource = maskSource;
    }

    @Override
    public void loadTexture(IResourceManager resourceManager) throws IOException {
        deleteGlTexture();
        BufferedImage chest = readImage(resourceManager, chestSource);
        BufferedImage mask = readImage(resourceManager, maskSource);
        if (mask.getWidth() % BASE_MASK_WIDTH != 0 || mask.getHeight() % BASE_MASK_HEIGHT != 0) {
            throw new IOException("Satchels corner mask must retain a 14:21 pixel scale: " + maskSource);
        }

        int maskScaleX = mask.getWidth() / BASE_MASK_WIDTH;
        int maskScaleY = mask.getHeight() / BASE_MASK_HEIGHT;
        float chestScaleX = chest.getWidth() / 256.0F;
        float chestScaleY = chest.getHeight() / 256.0F;
        BufferedImage result = new BufferedImage(mask.getWidth(), mask.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < mask.getHeight(); y++) {
            int logicalY = y / maskScaleY;
            int tileRow = logicalY / 7;

            for (int x = 0; x < mask.getWidth(); x++) {
                int maskArgb = mask.getRGB(x, y);
                int maskAlpha = maskArgb >>> 24;
                if (maskAlpha == 0) continue;

                int maskRed = maskArgb >> 16 & 255;
                int maskGreen = maskArgb >> 8 & 255;
                int maskBlue = maskArgb & 255;
                int maskLuminance = (maskRed * 2126 + maskGreen * 7152 + maskBlue * 722 + 5000) / 10000;
                int sourceBaseY = getChestPaletteY(maskLuminance, tileRow == 0);
                int sourceY = clamp((int)((sourceBaseY + 0.5F) * chestScaleY), chest.getHeight() - 1);

                int logicalX = x / maskScaleX;
                boolean right = logicalX >= 7;
                int localLogicalX = logicalX % 7;
                float localPixelX = localLogicalX + (x % maskScaleX + 0.5F) / maskScaleX;
                int chestBaseX = right ? 151 : 18;
                int sourceX = clamp((int)((chestBaseX + localPixelX) * chestScaleX), chest.getWidth() - 1);
                int chestArgb = chest.getRGB(sourceX, sourceY);
                int alpha = maskAlpha * (chestArgb >>> 24) / 255;
                result.setRGB(x, y, alpha << 24 | chestArgb & 0xFFFFFF);
            }
        }

        TextureUtil.uploadTextureImageAllocate(getGlTextureId(), result, false, false);
    }

    private static int getChestPaletteY(int maskLuminance, boolean bottom) {
        if (maskLuminance < 75) return bottom ? 221 : 0;
        if (maskLuminance < 189) return 219;
        if (maskLuminance < 242) return bottom ? 215 : 3;
        return 1;
    }

    private static BufferedImage readImage(IResourceManager resourceManager, ResourceLocation location)
            throws IOException {
        IResource resource = resourceManager.getResource(location);
        InputStream stream = resource.getInputStream();
        try {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) throw new IOException("Unable to decode GUI texture " + location);
            return image;
        } finally {
            stream.close();
        }
    }

    private static int clamp(int value, int maximum) {
        return Math.max(0, Math.min(maximum, value));
    }
}
