package com.voidsrift.riftflux.occultwhispers.client;

import cpw.mods.fml.common.FMLLog;
import java.awt.image.BufferedImage;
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

public final class DullGemOreSprite extends TextureAtlasSprite {
    private static final ResourceLocation BASE = new ResourceLocation("minecraft", "textures/blocks/netherrack.png");
    private static final ResourceLocation MARKS =
            new ResourceLocation("riftflux", "textures/blocks/occultwhispers/dull_gem_ore.png");

    private DullGemOreSprite(String name) {
        super(name);
    }

    public static IIcon register(IIconRegister icons, String name) {
        if (!(icons instanceof TextureMap)) return icons.registerIcon(name);
        TextureMap map = (TextureMap) icons;
        DullGemOreSprite sprite = new DullGemOreSprite(name);
        return map.setTextureEntry(name, sprite) ? sprite : map.getTextureExtry(name);
    }

    @Override
    public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
        return true;
    }

    @Override
    public boolean load(IResourceManager manager, ResourceLocation location) {
        try {
            IResource rockResource = manager.getResource(BASE);
            IResource marksResource = manager.getResource(MARKS);
            try (InputStream rockStream = rockResource.getInputStream(); InputStream marksStream = marksResource.getInputStream()) {
                BufferedImage rock = ImageIO.read(rockStream);
                BufferedImage marks = ImageIO.read(marksStream);
                if (rock == null || marks == null) throw new IOException("Missing PNG image data");
                AnimationMetadataSection animation = (AnimationMetadataSection) rockResource.getMetadata("animation");
                int width = rock.getWidth();
                int height = rock.getHeight();
                int frameHeight = animation == null ? height : width;
                BufferedImage ore = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < height; y++) {
                    int markY = (y % frameHeight) * marks.getHeight() / frameHeight;
                    for (int x = 0; x < width; x++) {
                        int mark = marks.getRGB(x * marks.getWidth() / width, markY);
                        // The original sprite has exactly two added gem colors over the vanilla stone.
                        ore.setRGB(x, y, mark == 0xFFC1C1C1 || mark == 0xFF919191 ? mark : rock.getRGB(x, y));
                    }
                }
                loadSprite(new BufferedImage[]{ore}, animation, false);
                return false;
            }
        } catch (IOException exception) {
            FMLLog.warning("[RiftFlux] Could not compose Dull Gem Ore texture: %s", exception.getMessage());
            return true;
        }
    }

    @Override
    public void generateMipmaps(int levels) {
        for (int frame = 0; frame < framesTextureData.size(); frame++) {
            int[][] mipmaps = (int[][]) framesTextureData.get(frame);
            if (mipmaps != null) framesTextureData.set(frame, Arrays.copyOf(mipmaps, levels + 1));
        }
        super.generateMipmaps(levels);
    }
}
