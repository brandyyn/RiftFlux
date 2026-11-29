package com.voidsrift.riftflux.drawncarts.client;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

/**
 * A cart texture painted from the current block textures (planks, logs, stone), so carts follow the resource pack.
 * A resource pack can still supply the texture itself at the same location; that file wins. Rebuilt on every resource
 * reload by the texture manager. Port of AstikorCarts' {@code AssembledTexture}/{@code Material}/{@code Fill}.
 */
public final class AssembledTexture extends AbstractTexture {
    public static final int[][] R0 = {{1, 0}, {0, 1}};
    public static final int[][] R90 = {{0, -1}, {1, 0}};
    public static final int[][] R270 = {{0, 1}, {-1, 0}};

    private final ResourceLocation location;
    private final int width;
    private final int height;
    private final ObjectArrayList<Material> materials = new ObjectArrayList<Material>();

    public AssembledTexture(ResourceLocation location, int width, int height) {
        this.location = location;
        this.width = width;
        this.height = height;
    }

    public AssembledTexture add(Material material) {
        this.materials.add(material);
        return this;
    }

    @Override
    public void loadTexture(IResourceManager resources) throws IOException {
        deleteGlTexture();
        BufferedImage image;
        InputStream override = null;
        try {
            override = resources.getResource(this.location).getInputStream();
        } catch (FileNotFoundException absent) {
            // No resource-pack file at this location (the normal case): paint it from block textures below.
        }
        if (override != null) {
            try {
                image = ImageIO.read(override);
            } finally {
                override.close();
            }
        } else {
            image = assemble(resources);
        }
        TextureUtil.uploadTextureImageAllocate(getGlTextureId(), image, false, false);
    }

    private BufferedImage assemble(IResourceManager resources) throws IOException {
        int count = this.materials.size();
        BufferedImage[] sprites = new BufferedImage[count];
        int[] resolutions = new int[count];
        int resolution = 1;
        for (int i = 0; i < count; i++) {
            Material material = this.materials.get(i);
            InputStream in = resources.getResource(material.sprite).getInputStream();
            try {
                sprites[i] = ImageIO.read(in);
            } finally {
                in.close();
            }
            resolutions[i] = Math.max(1, sprites[i].getWidth() / material.size);
            resolution = Math.max(resolution, resolutions[i]);
        }
        BufferedImage image = new BufferedImage(this.width * resolution, this.height * resolution, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < count; i++) {
            for (Fill fill : this.materials.get(i).fills) {
                fill.draw(image, sprites[i], resolutions[i], resolution);
            }
        }
        return image;
    }

    public static final class Material {
        final ResourceLocation sprite;
        final int size;
        final ObjectArrayList<Fill> fills = new ObjectArrayList<Fill>();

        /** {@code blockTexture}: a 1.7.10 block texture name such as {@code planks_oak}. */
        public Material(String blockTexture, int size) {
            this.sprite = new ResourceLocation("minecraft", "textures/blocks/" + blockTexture + ".png");
            this.size = size;
        }

        public Material fill(int x, int y, int width, int height) {
            return fill(x, y, width, height, R0, 0, 0);
        }

        public Material fill(int x, int y, int width, int height, int[][] rot) {
            return fill(x, y, width, height, rot, 0, 0);
        }

        public Material fill(int x, int y, int width, int height, int[][] rot, int u, int v) {
            this.fills.add(new Fill(x, y, width, height, rot, u, v));
            return this;
        }
    }

    static final class Fill {
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final int[][] rot;
        private final int u;
        private final int v;

        Fill(int x, int y, int width, int height, int[][] rot, int u, int v) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.rot = rot;
            this.u = u;
            this.v = v;
        }

        void draw(BufferedImage image, BufferedImage sprite, int resolution, int outResolution) {
            int r = outResolution / resolution;
            int spriteWidth = sprite.getWidth();
            // Animated textures stack frames vertically; the first frame is square.
            int spriteHeight = Math.min(sprite.getHeight(), spriteWidth);
            int x1 = (this.x + this.width) * resolution;
            int y1 = (this.y + this.height) * resolution;
            int u0 = this.u * resolution;
            int v0 = this.v * resolution;
            for (int py = this.y * resolution; py < y1; py++) {
                for (int dy = 0; dy < r; dy++) {
                    for (int px = this.x * resolution; px < x1; px++) {
                        for (int dx = 0; dx < r; dx++) {
                            int su = px * this.rot[0][0] + py * this.rot[0][1] + Math.min(this.rot[0][0], this.rot[0][1]) + u0;
                            int sv = px * this.rot[1][0] + py * this.rot[1][1] + Math.min(this.rot[1][0], this.rot[1][1]) + v0;
                            int argb = sprite.getRGB(Math.floorMod(su, spriteWidth), Math.floorMod(sv, spriteHeight));
                            image.setRGB(r * px + dx, r * py + dy, argb);
                        }
                    }
                }
            }
        }
    }
}
