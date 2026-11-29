package com.voidsrift.riftflux.client.photomode;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.waterlogging.RiftFluxFluidloggedLookup;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.RenderBlockFluid;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public final class PhotoModeLiquidBoundaryRenderer {

    private static final double OFFSET = 0.0010000000474974513D;
    private static final ArrayList<BoundaryFace> NORTH_FACES = new ArrayList<BoundaryFace>();
    private static final ArrayList<BoundaryFace> SOUTH_FACES = new ArrayList<BoundaryFace>();
    private static final ArrayList<BoundaryFace> WEST_FACES = new ArrayList<BoundaryFace>();
    private static final ArrayList<BoundaryFace> EAST_FACES = new ArrayList<BoundaryFace>();

    private static World cachedWorld;
    private static long cachedGridVersion = Long.MIN_VALUE;
    private static int cachedLoadedChunkCount = -1;
    private static HashSet2D cachedColumns;

    private PhotoModeLiquidBoundaryRenderer() {
    }

    public static void render(RenderWorldLastEvent event) {
        IsometricPhotoModeController controller = IsometricPhotoModeController.instance();
        if (!controller.isActive()) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        World world = minecraft == null ? null : minecraft.theWorld;
        EntityLivingBase camera = minecraft == null ? null : minecraft.renderViewEntity;
        AngelicaPhotoModeRenderGrid.Bounds bounds = AngelicaPhotoModeRenderGrid.get();
        if (world == null
                || camera == null
                || bounds == null
                || world.provider == null
                || world.provider.isHellWorld
                || world.provider.dimensionId == -1) {
            clearCache();
            return;
        }

        // These faces are the photo-mode render-grid safety shell. They are only needed
        // when the camera is looking through air; drawing the shell while submerged puts
        // cached, translucent water walls on top of the normal underwater terrain pass.
        // That produces the large diagonal slabs and the dark/black foliage seen underwater.
        if (controller.isCameraInsideFluid()) {
            clearCache();
            return;
        }

        ensureCache(world, bounds);

        float partialTicks = event.partialTicks;
        double cameraX = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * partialTicks;
        double cameraY = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * partialTicks;
        double cameraZ = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * partialTicks;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(
                GL11.GL_ENABLE_BIT
                        | GL11.GL_COLOR_BUFFER_BIT
                        | GL11.GL_DEPTH_BUFFER_BIT
                        | GL11.GL_TEXTURE_BIT
                        | GL11.GL_CURRENT_BIT
                        | GL11.GL_POLYGON_BIT
        );
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        boolean lightmapEnabled = false;
        try {
            minecraft.entityRenderer.enableLightmap(event.partialTicks);
            lightmapEnabled = true;
            minecraft.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glCullFace(GL11.GL_BACK);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glTranslated(-cameraX, -cameraY, -cameraZ);

            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            renderFaces(tessellator, NORTH_FACES);
            renderFaces(tessellator, SOUTH_FACES);
            renderFaces(tessellator, WEST_FACES);
            renderFaces(tessellator, EAST_FACES);
            tessellator.draw();
        } finally {
            if (lightmapEnabled) {
                minecraft.entityRenderer.disableLightmap(event.partialTicks);
            }
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private static void ensureCache(World world, AngelicaPhotoModeRenderGrid.Bounds bounds) {
        int loadedChunkCount = world.getChunkProvider().getLoadedChunkCount();
        HashSet2D columns = AngelicaPhotoModeRenderGrid.columns();
        if (cachedWorld == world
                && cachedGridVersion == bounds.version
                && cachedLoadedChunkCount == loadedChunkCount
                && cachedColumns == columns) {
            return;
        }

        clearFaces();
        RenderBlocks renderBlocks = new RenderBlocks(world);
        buildSide(world, renderBlocks, bounds, 2, NORTH_FACES);
        buildSide(world, renderBlocks, bounds, 3, SOUTH_FACES);
        buildSide(world, renderBlocks, bounds, 4, WEST_FACES);
        buildSide(world, renderBlocks, bounds, 5, EAST_FACES);
        if (columns != null) {
            buildMissingColumnSides(world, renderBlocks, bounds, columns);
        }
        cachedWorld = world;
        cachedGridVersion = bounds.version;
        cachedLoadedChunkCount = loadedChunkCount;
        cachedColumns = columns;
    }

    /** Walls water off against missing columns inside the bounds, as on the outer edge. */
    private static void buildMissingColumnSides(
            World world,
            RenderBlocks renderBlocks,
            AngelicaPhotoModeRenderGrid.Bounds bounds,
            HashSet2D columns
    ) {
        columns.forEach((chunkX, chunkZ) -> {
            int originX = chunkX << 4;
            int originZ = chunkZ << 4;
            if (chunkZ > bounds.minChunkZ && !columns.contains(chunkX, chunkZ - 1)) {
                for (int x = originX; x < originX + 16; x++) {
                    buildColumn(world, renderBlocks, NORTH_FACES, x, originZ, 2);
                }
            }
            if (chunkZ < bounds.maxChunkZ && !columns.contains(chunkX, chunkZ + 1)) {
                for (int x = originX; x < originX + 16; x++) {
                    buildColumn(world, renderBlocks, SOUTH_FACES, x, originZ + 15, 3);
                }
            }
            if (chunkX > bounds.minChunkX && !columns.contains(chunkX - 1, chunkZ)) {
                for (int z = originZ; z < originZ + 16; z++) {
                    buildColumn(world, renderBlocks, WEST_FACES, originX, z, 4);
                }
            }
            if (chunkX < bounds.maxChunkX && !columns.contains(chunkX + 1, chunkZ)) {
                for (int z = originZ; z < originZ + 16; z++) {
                    buildColumn(world, renderBlocks, EAST_FACES, originX + 15, z, 5);
                }
            }
        });
    }

    private static void buildSide(
            World world,
            RenderBlocks renderBlocks,
            AngelicaPhotoModeRenderGrid.Bounds bounds,
            int side,
            List<BoundaryFace> faces
    ) {
        int minX = bounds.minChunkX << 4;
        int maxX = ((bounds.maxChunkX + 1) << 4) - 1;
        int minZ = bounds.minChunkZ << 4;
        int maxZ = ((bounds.maxChunkZ + 1) << 4) - 1;
        if (side == 4 || side == 5) {
            int x = side == 4 ? minX : maxX;
            for (int z = minZ; z <= maxZ; z++) {
                buildColumn(world, renderBlocks, faces, x, z, side);
            }
        } else {
            int z = side == 2 ? minZ : maxZ;
            for (int x = minX; x <= maxX; x++) {
                buildColumn(world, renderBlocks, faces, x, z, side);
            }
        }
    }

    private static void buildColumn(
            World world,
            RenderBlocks renderBlocks,
            List<BoundaryFace> faces,
            int x,
            int z,
            int side
    ) {
        if (!world.blockExists(x, 64, z)) {
            return;
        }
        Block liquidAbove = null;
        int surfaceBrightness = 0;
        for (int y = 255; y >= 0; y--) {
            // Supported lookup includes RiftFlux-waterlogged hosts such as sugarcane, whose
            // water is derived from neighbours rather than stored by Fluidlogged.
            Block block = RiftFluxFluidloggedLookup.getSupportedFluidOrBlock(world, x, y, z);
            if (block == null || block.getMaterial() == null || !block.getMaterial().isLiquid()) {
                liquidAbove = null;
                continue;
            }
            boolean logged = world.getBlock(x, y, z) != block;
            boolean sameFluidAbove = liquidAbove != null && RiftFluxFluidloggedLookup.isSameFluid(block, liquidAbove);
            if (!sameFluidAbove) {
                surfaceBrightness = block.getMixedBrightnessForBlock(world, x, y, z);
            }
            liquidAbove = block;
            BoundaryFace face = createFace(
                    world,
                    renderBlocks,
                    block,
                    x,
                    y,
                    z,
                    side,
                    surfaceBrightness,
                    logged,
                    sameFluidAbove
            );
            if (face != null) {
                faces.add(face);
            }
        }
    }

    private static BoundaryFace createFace(
            World world,
            RenderBlocks renderBlocks,
            Block block,
            int x,
            int y,
            int z,
            int side,
            int brightness,
            boolean logged,
            boolean sameFluidAbove
    ) {
        IIcon icon = block.getIcon(side, logged ? 0 : world.getBlockMetadata(x, y, z));
        if (icon == null) {
            return null;
        }

        double firstHeight;
        double secondHeight;
        if (logged) {
            // The host block, not a fluid, occupies this position, so neighbour-based fluid
            // heights do not apply. Treat it as source fluid: full under more fluid, otherwise
            // the vanilla source surface height.
            firstHeight = secondHeight = sameFluidAbove ? 1.0D : 8.0D / 9.0D;
        } else {
            int firstCorner = side == 2 ? 0 : side == 3 ? 2 : side == 4 ? 1 : 3;
            int secondCorner = side == 2 ? 3 : side == 3 ? 1 : side == 4 ? 0 : 2;
            firstHeight = getHeight(world, renderBlocks, block, x, y, z, firstCorner);
            secondHeight = getHeight(world, renderBlocks, block, x, y, z, secondCorner);
        }
        int color = block.colorMultiplier(world, x, y, z);
        float sideShade = side < 4 ? 0.8F : 0.6F;
        return new BoundaryFace(
                x,
                y,
                z,
                side,
                firstHeight,
                secondHeight,
                icon,
                (color >> 16 & 255) / 255.0F * sideShade,
                (color >> 8 & 255) / 255.0F * sideShade,
                (color & 255) / 255.0F * sideShade,
                brightness
        );
    }

    private static void renderFaces(Tessellator tessellator, List<BoundaryFace> faces) {
        for (BoundaryFace face : faces) {
            face.render(tessellator);
        }
    }

    private static double getHeight(
            World world, RenderBlocks renderBlocks, Block block, int x, int y, int z, int corner) {
        if (block instanceof BlockFluidBase) {
            BlockFluidBase fluid = (BlockFluidBase) block;
            RenderBlockFluid renderer = RenderBlockFluid.instance;
            float center = renderer.getFluidHeightForRender(world, x, y, z, fluid);
            if (center == 1.0F) {
                return center;
            }
            if (corner == 0) {
                return averageFluidHeight(
                        renderer.getFluidHeightForRender(world, x - 1, y, z - 1, fluid),
                        renderer.getFluidHeightForRender(world, x - 1, y, z, fluid),
                        renderer.getFluidHeightForRender(world, x, y, z - 1, fluid), center);
            }
            if (corner == 1) {
                return averageFluidHeight(
                        renderer.getFluidHeightForRender(world, x - 1, y, z, fluid),
                        renderer.getFluidHeightForRender(world, x - 1, y, z + 1, fluid),
                        renderer.getFluidHeightForRender(world, x, y, z + 1, fluid), center);
            }
            if (corner == 2) {
                return averageFluidHeight(
                        renderer.getFluidHeightForRender(world, x, y, z + 1, fluid),
                        renderer.getFluidHeightForRender(world, x + 1, y, z, fluid),
                        renderer.getFluidHeightForRender(world, x + 1, y, z + 1, fluid), center);
            }
            return averageFluidHeight(
                    renderer.getFluidHeightForRender(world, x, y, z - 1, fluid),
                    renderer.getFluidHeightForRender(world, x + 1, y, z - 1, fluid),
                    renderer.getFluidHeightForRender(world, x + 1, y, z, fluid), center);
        }
        if (block instanceof BlockLiquid) {
            if (corner == 0) return renderBlocks.getLiquidHeight(x, y, z, block.getMaterial());
            if (corner == 1) return renderBlocks.getLiquidHeight(x, y, z + 1, block.getMaterial());
            if (corner == 2) return renderBlocks.getLiquidHeight(x + 1, y, z + 1, block.getMaterial());
            return renderBlocks.getLiquidHeight(x + 1, y, z, block.getMaterial());
        }
        return 1.0D;
    }

    private static float averageFluidHeight(float first, float second, float third, float fourth) {
        float total = 0.0F;
        int count = 0;
        float end = 0.0F;
        if (first >= 0.875F) end = first;
        if (first >= 0.0F) { total += first; count++; }
        if (second >= 0.875F && end != 1.0F) end = second;
        if (second >= 0.0F) { total += second; count++; }
        if (third >= 0.875F && end != 1.0F) end = third;
        if (third >= 0.0F) { total += third; count++; }
        if (fourth >= 0.875F && end != 1.0F) end = fourth;
        if (fourth >= 0.0F) { total += fourth; count++; }
        return end == 0.0F ? total / count : end;
    }

    public static void clearCache() {
        if (cachedWorld == null && cachedGridVersion == Long.MIN_VALUE) {
            return;
        }
        clearFaces();
        // A large render grid can hold many faces; release that capacity once photo mode no
        // longer needs the shell instead of retaining it for the rest of the session.
        NORTH_FACES.trimToSize();
        SOUTH_FACES.trimToSize();
        WEST_FACES.trimToSize();
        EAST_FACES.trimToSize();
        cachedWorld = null;
        cachedGridVersion = Long.MIN_VALUE;
        cachedLoadedChunkCount = -1;
        cachedColumns = null;
    }

    private static void clearFaces() {
        NORTH_FACES.clear();
        SOUTH_FACES.clear();
        WEST_FACES.clear();
        EAST_FACES.clear();
    }

    private static final class BoundaryFace {
        private final int x;
        private final int y;
        private final int z;
        private final int side;
        private final double firstHeight;
        private final double secondHeight;
        private final IIcon icon;
        private final float red;
        private final float green;
        private final float blue;
        private final int brightness;

        private BoundaryFace(
                int x,
                int y,
                int z,
                int side,
                double firstHeight,
                double secondHeight,
                IIcon icon,
                float red,
                float green,
                float blue,
                int brightness
        ) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.side = side;
            this.icon = icon;
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.brightness = brightness;
            this.firstHeight = firstHeight;
            this.secondHeight = secondHeight;
        }

        private void render(Tessellator tessellator) {
            tessellator.setBrightness(this.brightness);
            tessellator.setColorOpaque_F(this.red, this.green, this.blue);
            double u0 = this.icon.getInterpolatedU(0.0D);
            double u8 = this.icon.getInterpolatedU(8.0D);
            double v8 = this.icon.getInterpolatedV(8.0D);
            if (this.side == 2) {
                this.addQuad(tessellator, this.x, this.z + OFFSET, this.x + 1, u0, u8, v8);
            } else if (this.side == 3) {
                this.addQuad(tessellator, this.x + 1, this.z + 1 - OFFSET, this.x, u0, u8, v8);
            } else if (this.side == 4) {
                this.addQuad(tessellator, this.z + 1, this.x + OFFSET, this.z, u0, u8, v8);
            } else {
                this.addQuad(tessellator, this.z, this.x + 1 - OFFSET, this.z + 1, u0, u8, v8);
            }
        }

        private void addQuad(
                Tessellator tessellator,
                double firstHorizontal,
                double fixed,
                double secondHorizontal,
                double u0,
                double u8,
                double bottomV
        ) {
            double firstTopV = this.icon.getInterpolatedV((1.0D - this.firstHeight) * 8.0D);
            double secondTopV = this.icon.getInterpolatedV((1.0D - this.secondHeight) * 8.0D);
            if (this.side == 2 || this.side == 3) {
                tessellator.addVertexWithUV(firstHorizontal, this.y + this.firstHeight, fixed, u0, firstTopV);
                tessellator.addVertexWithUV(secondHorizontal, this.y + this.secondHeight, fixed, u8, secondTopV);
                tessellator.addVertexWithUV(secondHorizontal, this.y, fixed, u8, bottomV);
                tessellator.addVertexWithUV(firstHorizontal, this.y, fixed, u0, bottomV);
            } else {
                tessellator.addVertexWithUV(fixed, this.y + this.firstHeight, firstHorizontal, u0, firstTopV);
                tessellator.addVertexWithUV(fixed, this.y + this.secondHeight, secondHorizontal, u8, secondTopV);
                tessellator.addVertexWithUV(fixed, this.y, secondHorizontal, u8, bottomV);
                tessellator.addVertexWithUV(fixed, this.y, firstHorizontal, u0, bottomV);
            }
        }
    }
}
