package invmod.client.render;

import com.voidsrift.riftflux.terramine.ModelDemonEye;
import com.voidsrift.riftflux.terramine.RenderDemonEye;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderVoidEye extends RenderDemonEye {
	private static final ResourceLocation BASE_TEXTURE =
			new ResourceLocation("riftflux:textures/entities/demon_eye.png");
	private ResourceLocation voidTexture;
	private boolean textureLoadAttempted;

    public RenderVoidEye() {
        super(new ModelDemonEye(), 0.5F);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		if (!this.textureLoadAttempted) {
			this.textureLoadAttempted = true;
			this.voidTexture = createVoidTexture();
		}
		return this.voidTexture != null ? this.voidTexture : BASE_TEXTURE;
	}

	private static ResourceLocation createVoidTexture() {
		InputStream stream = null;
		try {
			Minecraft minecraft = Minecraft.getMinecraft();
			stream = minecraft.getResourceManager().getResource(BASE_TEXTURE).getInputStream();
			BufferedImage image = ImageIO.read(stream);
			if (image == null) {
				return null;
			}

			for (int y = 0; y < image.getHeight(); ++y) {
				for (int x = 0; x < image.getWidth(); ++x) {
					int argb = image.getRGB(x, y);
					int alpha = argb >>> 24;
					int red = argb >>> 16 & 255;
					int green = argb >>> 8 & 255;
					int blue = argb & 255;
					float[] hsb = Color.RGBtoHSB(red, green, blue, null);
					if (alpha > 0 && hsb[1] > 0.18F && red > green * 1.12F && red > blue * 1.12F) {
						int purple = Color.HSBtoRGB(0.76F, Math.max(0.68F, hsb[1]), hsb[2]);
						image.setRGB(x, y, alpha << 24 | purple & 0x00FFFFFF);
					}
				}
			}

			DynamicTexture texture = new DynamicTexture(image);
			return minecraft.getTextureManager().getDynamicTextureLocation("riftflux_void_eye", texture);
		} catch (Exception ignored) {
			return null;
		} finally {
			if (stream != null) {
				try {
					stream.close();
				} catch (Exception ignored) {
				}
			}
		}
	}
}
