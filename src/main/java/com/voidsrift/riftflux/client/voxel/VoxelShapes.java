package com.voidsrift.riftflux.client.voxel;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockRailBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import org.apache.logging.log4j.LogManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;

/**
 * Builds a {@link VoxelShape} for every rail and ladder texture after the block atlas is stitched, reading each
 * texture's first frame from the active resource packs. Sprites that are not plain image files (or fail to read)
 * get no shape and keep their flat vanilla look.
 */
public final class VoxelShapes {
    /** Shapes from larger textures are built on a grid no finer than this, to keep side walls cheap. */
    private static final int MAX_GRID = 32;
    /** Pixels at or below this alpha are see-through, matching the block alpha test. */
    private static final int ALPHA_CUTOFF = 25;

    private static volatile Map<IIcon, VoxelShape> shapes = Collections.emptyMap();

    private VoxelShapes() {
    }

    /** Shape for a sprite, or null to render it flat. */
    public static VoxelShape get(IIcon icon) {
        return shapes.get(icon);
    }

    public static void register() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new VoxelShapes.StitchListener());
    }

    public static final class StitchListener {
        @SubscribeEvent
        public void onStitched(TextureStitchEvent.Post event) {
            if (event.map.getTextureType() != 0) {
                return;
            }
            Reference2ObjectOpenHashMap<IIcon, VoxelShape> built = new Reference2ObjectOpenHashMap<IIcon, VoxelShape>();
            boolean rails = MinecartConfig.rails3D();
            boolean ladders = com.voidsrift.riftflux.ModConfig.render3DLadders;
            boolean vines = com.voidsrift.riftflux.ModConfig.render3DVines;
            for (Object entry : Block.blockRegistry) {
                Block block = (Block) entry;
                boolean rail = rails && block instanceof BlockRailBase && block.getRenderType() == 9;
                // Render type 20 is vanilla renderBlockVine, used by vanilla and modded vines.
                boolean wall = (ladders && block instanceof BlockLadder) || (vines && block.getRenderType() == 20);
                if (!rail && !wall) {
                    continue;
                }
                for (int meta = 0; meta < 16; meta++) {
                    IIcon icon;
                    try {
                        icon = block.getIcon(0, meta);
                    } catch (RuntimeException e) {
                        // Some modded blocks only accept the metadata values they place.
                        continue;
                    }
                    if (icon instanceof TextureAtlasSprite && !built.containsKey(icon)) {
                        VoxelShape shape = load((TextureAtlasSprite) icon);
                        if (shape != null) {
                            built.put(icon, shape);
                        }
                    }
                    if (wall) {
                        break;
                    }
                }
            }
            if (MinecartConfig.railRoller()) {
                // The Rail Roller's wheel is built from these two rail sprites.
                addShape(built, Blocks.rail.getIcon(0, 0));
                addShape(built, Blocks.golden_rail.getIcon(0, 8));
            }
            shapes = built;
        }
    }

    private static void addShape(Reference2ObjectOpenHashMap<IIcon, VoxelShape> built, IIcon icon) {
        if (icon instanceof TextureAtlasSprite && !built.containsKey(icon)) {
            VoxelShape shape = load((TextureAtlasSprite) icon);
            if (shape != null) {
                built.put(icon, shape);
            }
        }
    }

    private static VoxelShape load(TextureAtlasSprite sprite) {
        ResourceLocation name = new ResourceLocation(sprite.getIconName());
        ResourceLocation file = new ResourceLocation(name.getResourceDomain(), "textures/blocks/" + name.getResourcePath() + ".png");
        BufferedImage image;
        InputStream stream = null;
        try {
            stream = Minecraft.getMinecraft().getResourceManager().getResource(file).getInputStream();
            image = ImageIO.read(stream);
        } catch (IOException e) {
            return null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException ignored) {
                    // Nothing left to read.
                }
            }
        }
        if (image == null) {
            return null;
        }
        int width = image.getWidth();
        // Animated textures stack square frames vertically; use the first.
        int height = Math.min(image.getHeight(), width);
        int step = Math.max(1, (Math.max(width, height) + MAX_GRID - 1) / MAX_GRID);
        int gridWidth = (width + step - 1) / step;
        int gridHeight = (height + step - 1) / step;
        boolean[] opaque = new boolean[gridWidth * gridHeight];
        for (int gy = 0; gy < gridHeight; gy++) {
            for (int gx = 0; gx < gridWidth; gx++) {
                opaque[gy * gridWidth + gx] = cellOpaque(image, gx * step, gy * step, step, width, height);
            }
        }
        try {
            return VoxelShape.fromMask(opaque, gridWidth, gridHeight);
        } catch (RuntimeException e) {
            LogManager.getLogger("RiftFlux").warn("Could not build a 3D shape for {}", sprite.getIconName(), e);
            return null;
        }
    }

    /** A grid cell is solid when at least half its pixels are. */
    private static boolean cellOpaque(BufferedImage image, int x0, int y0, int step, int width, int height) {
        int solid = 0;
        int total = 0;
        for (int y = y0; y < Math.min(y0 + step, height); y++) {
            for (int x = x0; x < Math.min(x0 + step, width); x++) {
                total++;
                if ((image.getRGB(x, y) >>> 24) > ALPHA_CUTOFF) {
                    solid++;
                }
            }
        }
        return solid * 2 >= total;
    }
}
