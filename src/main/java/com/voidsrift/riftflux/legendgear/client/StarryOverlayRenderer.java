package com.voidsrift.riftflux.legendgear.client;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.legendgear.StarryBlockHelper;
import com.voidsrift.riftflux.legendgear.StarryBlockData;
import com.voidsrift.riftflux.util.RFBlockAccessWorldResolver;
import com.voidsrift.riftflux.sparklestone.SparkleBlockHelper;
import com.voidsrift.riftflux.sparklestone.BlockSparklestone;
import com.voidsrift.riftflux.sparklestone.SparklestoneContent;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import java.util.Random;

@SideOnly(Side.CLIENT)
public final class StarryOverlayRenderer {
    private static final double OFFSET = 0.001D;
    private static final ThreadLocal<SparkleRenderScratch> SPARKLE_RENDER_SCRATCH =
            new ThreadLocal<SparkleRenderScratch>() {
        @Override
        protected SparkleRenderScratch initialValue() {
            return new SparkleRenderScratch();
        }
    };

    private static boolean bootstrapped;
    private static volatile IIcon overlayIcon;
    private static volatile IIcon sparkleOverlayIcon;
    private static volatile IIcon blankIcon;
    private static final ThreadLocal<Boolean> FORCED_WORLD_OVERLAY_PASS = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return false;
        }
    };
    private static ItemStack inventoryBlockStack;
    private static boolean renderingInventoryBlockOverlay;

    private StarryOverlayRenderer() {
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(new StarryOverlayRenderer());
    }

    @SubscribeEvent
    public void registerOverlay(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() == 0) {
            // Reuse LegendGear's real animated sparkle texture so resource-pack colors
            // and frame animation match the original starry sand blocks exactly.
            overlayIcon = event.map.registerIcon("legendgear:starSandSparkle");
            sparkleOverlayIcon = event.map.registerIcon("riftflux:Sparklestone_glow_a");
            blankIcon = event.map.registerIcon("legendgear:blank");
        }
    }

    public static boolean hasAppliedSparkleOverlay(IBlockAccess blockAccess, int x, int y, int z) {
        World world = RFBlockAccessWorldResolver.resolve(blockAccess);
        if (world == null || world.provider == null) return false;
        return ClientStarryBlockState.containsSparkle(world.provider.dimensionId, x, y, z);
    }

    public static void setForcedWorldOverlayPass(boolean forced) {
        FORCED_WORLD_OVERLAY_PASS.set(forced);
    }

    public static boolean beginForcedWorldOverlay(RenderBlocks renderer) {
        if (!FORCED_WORLD_OVERLAY_PASS.get() || blankIcon == null) return false;
        renderer.setOverrideBlockTexture(blankIcon);
        return true;
    }

    public static void endForcedWorldOverlay() {
        FORCED_WORLD_OVERLAY_PASS.set(false);
    }

    public static boolean renderCuboid(RenderBlocks renderer, Block block, int x, int y, int z) {
        World world = renderer == null ? null : RFBlockAccessWorldResolver.resolve(renderer.blockAccess);
        if (!shouldRender(renderer, block, x, y, z, world)) {
            return false;
        }

        if (isWorldSparkle(world, x, y, z)) {
            return renderSparkleCuboid(renderer, block, x, y, z, world);
        }

        IIcon icon = getWorldOverlayIcon(renderer, world, x, y, z);
        if (icon == overlayIcon) {
            return renderStardustCuboid(renderer, block, x, y, z, world);
        }

        Tessellator tessellator = Tessellator.instance;
        setOverlayColor(tessellator, renderer, world, x, y, z);
        if (shouldRenderFace(renderer, block, x, y - 1, z, 0)) {
            setFaceBrightness(renderer, block, x, y - 1, z, true);
            renderer.renderFaceYNeg(block, x, y - OFFSET, z, icon);
        }
        if (shouldRenderFace(renderer, block, x, y + 1, z, 1)) {
            setFaceBrightness(renderer, block, x, y + 1, z, true);
            renderer.renderFaceYPos(block, x, y + OFFSET, z, icon);
        }
        if (shouldRenderFace(renderer, block, x, y, z - 1, 2)) {
            setFaceBrightness(renderer, block, x, y, z - 1, true);
            renderer.renderFaceZNeg(block, x, y, z - OFFSET, icon);
        }
        if (shouldRenderFace(renderer, block, x, y, z + 1, 3)) {
            setFaceBrightness(renderer, block, x, y, z + 1, true);
            renderer.renderFaceZPos(block, x, y, z + OFFSET, icon);
        }
        if (shouldRenderFace(renderer, block, x - 1, y, z, 4)) {
            setFaceBrightness(renderer, block, x - 1, y, z, true);
            renderer.renderFaceXNeg(block, x - OFFSET, y, z, icon);
        }
        if (shouldRenderFace(renderer, block, x + 1, y, z, 5)) {
            setFaceBrightness(renderer, block, x + 1, y, z, true);
            renderer.renderFaceXPos(block, x + OFFSET, y, z, icon);
        }
        tessellator.setBrightness(block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        return true;
    }

    private static boolean renderStardustCuboid(
            RenderBlocks renderer, Block block, int x, int y, int z, World world
    ) {
        IIcon previousOverride = renderer.overrideBlockTexture;
        renderer.setOverrideBlockTexture(overlayIcon);
        int tint = getWorldTint(renderer, world, x, y, z);
        float red = tint == ClientStarryBlockState.NO_TINT ? 1.0F
                : (tint >> 16 & 255) / 255.0F;
        float green = tint == ClientStarryBlockState.NO_TINT ? 1.0F
                : (tint >> 8 & 255) / 255.0F;
        float blue = tint == ClientStarryBlockState.NO_TINT ? 1.0F
                : (tint & 255) / 255.0F;
        renderer.renderStandardBlockWithColorMultiplier(block, x, y, z, red, green, blue);
        if (previousOverride == null) {
            renderer.clearOverrideBlockTexture();
        } else {
            renderer.setOverrideBlockTexture(previousOverride);
        }
        Tessellator.instance.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        return true;
    }

    private static boolean renderSparkleCuboid(
            RenderBlocks renderer, Block block, int x, int y, int z, World world
    ) {
        BlockSparklestone source = (BlockSparklestone) SparklestoneContent.sparklestone;
        Tessellator tessellator = Tessellator.instance;
        setOverlayColor(tessellator, renderer, world, x, y, z);
        SparkleRenderScratch scratch = SPARKLE_RENDER_SCRATCH.get();
        Random random = scratch.random;
        int visualSeed = ClientStarryBlockState.getSparkleVisualSeed(
                world.provider.dimensionId, x, y, z);
        if (visualSeed < 0) visualSeed = coordinateVisualSeed(x, y, z);
        random.setSeed(net.minecraft.world.ChunkCoordIntPair.chunkXZ2Int(x, z)
                ^ (long) y
                ^ (long) visualSeed * 0x9E3779B9L);
        int layerCount = ModConfig.sparklestoneMinGlowLayers;
        if (ModConfig.sparklestoneMaxGlowLayers > layerCount) {
            layerCount += random.nextInt(ModConfig.sparklestoneMaxGlowLayers - layerCount + 1);
        }
        int[] patterns = shuffledPatterns(random, scratch.patterns);
        int rotation = ModConfig.randomizeSparklestoneRotationOnPlacement ? visualSeed & 3 : 0;
        int oldEast = renderer.uvRotateEast, oldWest = renderer.uvRotateWest;
        int oldSouth = renderer.uvRotateSouth, oldNorth = renderer.uvRotateNorth;
        int oldTop = renderer.uvRotateTop, oldBottom = renderer.uvRotateBottom;
        renderer.uvRotateEast = rotation; renderer.uvRotateWest = rotation;
        renderer.uvRotateSouth = rotation; renderer.uvRotateNorth = rotation;
        renderer.uvRotateTop = rotation; renderer.uvRotateBottom = rotation;
        for (int layer = 0; layer < layerCount; layer++) {
            int pattern = patterns[layer];
            double offset = OFFSET + layer * 0.00025D;
            if (shouldRenderFace(renderer, block, x, y - 1, z, 0)) {
                tessellator.setBrightness(240);
                renderer.renderFaceYNeg(block, x, y - offset, z, source.getOverlayIcon(0, x, y, z, pattern));
            }
            if (shouldRenderFace(renderer, block, x, y + 1, z, 1)) {
                tessellator.setBrightness(240);
                renderer.renderFaceYPos(block, x, y + offset, z, source.getOverlayIcon(1, x, y, z, pattern));
            }
            if (shouldRenderFace(renderer, block, x, y, z - 1, 2)) {
                tessellator.setBrightness(240);
                renderer.renderFaceZNeg(block, x, y, z - offset, source.getOverlayIcon(2, x, y, z, pattern));
            }
            if (shouldRenderFace(renderer, block, x, y, z + 1, 3)) {
                tessellator.setBrightness(240);
                renderer.renderFaceZPos(block, x, y, z + offset, source.getOverlayIcon(3, x, y, z, pattern));
            }
            if (shouldRenderFace(renderer, block, x - 1, y, z, 4)) {
                tessellator.setBrightness(240);
                renderer.renderFaceXNeg(block, x - offset, y, z, source.getOverlayIcon(4, x, y, z, pattern));
            }
            if (shouldRenderFace(renderer, block, x + 1, y, z, 5)) {
                tessellator.setBrightness(240);
                renderer.renderFaceXPos(block, x + offset, y, z, source.getOverlayIcon(5, x, y, z, pattern));
            }
        }
        renderer.uvRotateEast = oldEast; renderer.uvRotateWest = oldWest;
        renderer.uvRotateSouth = oldSouth; renderer.uvRotateNorth = oldNorth;
        renderer.uvRotateTop = oldTop; renderer.uvRotateBottom = oldBottom;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        return true;
    }

    private static int coordinateVisualSeed(int x, int y, int z) {
        Random random = SPARKLE_RENDER_SCRATCH.get().random;
        random.setSeed(net.minecraft.world.ChunkCoordIntPair.chunkXZ2Int(x, z) ^ (long) y);
        return random.nextInt(16);
    }

    private static int[] shuffledPatterns(Random random, int[] patterns) {
        for (int i = 0; i < patterns.length; i++) patterns[i] = i;
        for (int i = patterns.length - 1; i > 0; i--) {
            int swapIndex = random.nextInt(i + 1);
            int swap = patterns[i]; patterns[i] = patterns[swapIndex]; patterns[swapIndex] = swap;
        }
        return patterns;
    }

    private static final class SparkleRenderScratch {
        final Random random = new Random();
        final int[] patterns = new int[8];
    }

    public static boolean renderCrossed(RenderBlocks renderer, Block block, int x, int y, int z) {
        World world = renderer == null ? null : RFBlockAccessWorldResolver.resolve(renderer.blockAccess);
        if (!shouldRender(renderer, block, x, y, z, world)) {
            return false;
        }
        Tessellator tessellator = Tessellator.instance;
        int originalBrightness = block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z);
        IIcon icon = getWorldOverlayIcon(renderer, world, x, y, z);
        tessellator.setBrightness(icon == sparkleOverlayIcon
                ? 240 : originalBrightness);
        setOverlayColor(tessellator, renderer, world, x, y, z);
        renderer.drawCrossedSquares(icon, x, y, z, 1.0F);
        tessellator.setBrightness(originalBrightness);
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        return true;
    }

    private static boolean shouldRenderFace(
            RenderBlocks renderer,
            Block block,
            int neighborX,
            int neighborY,
            int neighborZ,
            int side
    ) {
        if (!renderer.renderAllFaces
                && renderer.blockAccess.getBlock(neighborX, neighborY, neighborZ) == block) {
            return false;
        }
        return renderer.renderAllFaces
                || block.shouldSideBeRendered(renderer.blockAccess, neighborX, neighborY, neighborZ, side);
    }

    private static void setFaceBrightness(
            RenderBlocks renderer,
            Block block,
            int x,
            int y,
            int z,
            boolean fullBright
    ) {
        Tessellator.instance.setBrightness(fullBright ? 240
                : block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
    }

    public static void renderInventoryOverlay(
            RenderItem renderer,
            TextureManager textureManager,
            ItemStack stack,
            int x,
            int y
    ) {
        if (overlayIcon == null || !shouldRenderInventoryOverlay(stack)
                || isThreeDimensionalBlockItem(stack)) {
            return;
        }

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_CURRENT_BIT);
        try {
            textureManager.bindTexture(TextureMap.locationBlocksTexture);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            int tint = getStackTint(stack);
            if (tint == StarryBlockData.NO_TINT) {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            } else {
                GL11.glColor4f(
                        (tint >> 16 & 255) / 255.0F,
                        (tint >> 8 & 255) / 255.0F,
                        (tint & 255) / 255.0F,
                        1.0F
                );
            }
            renderer.renderIcon(x, y, getStackOverlayIcon(stack), 16, 16);
        } finally {
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    public static void beginInventoryBlock(ItemStack stack) {
        inventoryBlockStack = stack;
    }

    public static void endInventoryBlock() {
        inventoryBlockStack = null;
    }

    public static void renderInventoryBlockOverlay(
            RenderBlocks renderer,
            Block block,
            int metadata
    ) {
        ItemStack stack = inventoryBlockStack;
        if (renderingInventoryBlockOverlay || overlayIcon == null || stack == null
                || !isThreeDimensionalBlockItem(stack) || !shouldRenderInventoryOverlay(stack)) {
            return;
        }

        renderingInventoryBlockOverlay = true;
        IIcon previousOverride = renderer.overrideBlockTexture;
        boolean previousInventoryTint = renderer.useInventoryTint;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDepthMask(false);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            int tint = getStackTint(stack);
            if (tint == StarryBlockData.NO_TINT) {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            } else {
                GL11.glColor4f(
                        (tint >> 16 & 255) / 255.0F,
                        (tint >> 8 & 255) / 255.0F,
                        (tint & 255) / 255.0F,
                        1.0F
                );
            }

            renderer.useInventoryTint = false;
            int layers = SparkleBlockHelper.isStack(stack)
                    ? Math.max(1, ModConfig.sparklestoneMinGlowLayers) : 1;
            BlockSparklestone sparkleSource = SparkleBlockHelper.isStack(stack)
                    ? (BlockSparklestone) SparklestoneContent.sparklestone : null;
            for (int layer = 0; layer < layers; layer++) {
                IIcon icon = sparkleSource == null ? overlayIcon
                        : sparkleSource.getOverlayIcon(1, 0, 0, 0, layer & 7);
                renderer.setOverrideBlockTexture(icon);
                GL11.glPushMatrix();
                try {
                    float scale = 1.002F + layer * 0.0005F;
                    GL11.glScalef(scale, scale, scale);
                    renderer.renderBlockAsItem(block, metadata, 1.0F);
                } finally {
                    GL11.glPopMatrix();
                }
            }
        } finally {
            if (previousOverride == null) {
                renderer.clearOverrideBlockTexture();
            } else {
                renderer.setOverrideBlockTexture(previousOverride);
            }
            renderer.useInventoryTint = previousInventoryTint;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            renderingInventoryBlockOverlay = false;
        }
    }

    private static boolean isThreeDimensionalBlockItem(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Block block = Block.getBlockFromItem(stack.getItem());
        return block != null && RenderBlocks.renderItemIn3d(block.getRenderType());
    }

    private static boolean shouldRender(
            RenderBlocks renderer, Block block, int x, int y, int z, World world
    ) {
        if (overlayIcon == null || renderer == null || renderer.blockAccess == null || block == null) {
            return false;
        }
        if (world == null || world.provider == null) {
            return false;
        }
        int dimension = world.provider.dimensionId;
        boolean appliedStardust = ClientStarryBlockState.contains(dimension, x, y, z);
        boolean appliedSparkle = ClientStarryBlockState.containsSparkle(dimension, x, y, z);
        int renderPass = ForgeHooksClient.getWorldRenderPass();
        if (appliedSparkle) return renderPass < 0 || renderPass == 1;
        if (appliedStardust) return renderPass < 0 || block.getRenderBlockPass() == renderPass;
        return (renderPass < 0 || block.getRenderBlockPass() == renderPass)
                && StarryBlockHelper.isLegacyStarryBlock(block)
                && ClientStarryBlockState.getTint(dimension, x, y, z) != ClientStarryBlockState.NO_TINT;
    }

    private static void setOverlayColor(
            Tessellator tessellator,
            RenderBlocks renderer,
            World world,
            int x,
            int y,
            int z
    ) {
        setOverlayColor(tessellator, renderer, world, x, y, z, 1.0F);
    }

    private static void setOverlayColor(
            Tessellator tessellator,
            RenderBlocks renderer,
            World world,
            int x,
            int y,
            int z,
            float faceShade
    ) {
        int tint = getWorldTint(renderer, world, x, y, z);
        if (tint == ClientStarryBlockState.NO_TINT) {
            tessellator.setColorOpaque_F(faceShade, faceShade, faceShade);
            return;
        }
        tessellator.setColorOpaque_F(
                ((tint >> 16 & 255) / 255.0F) * faceShade,
                ((tint >> 8 & 255) / 255.0F) * faceShade,
                ((tint & 255) / 255.0F) * faceShade
        );
    }

    private static int getWorldTint(RenderBlocks renderer, World world, int x, int y, int z) {
        if (world == null || world.provider == null) {
            return ClientStarryBlockState.NO_TINT;
        }
        int dimension = world.provider.dimensionId;
        return ClientStarryBlockState.containsSparkle(dimension, x, y, z)
                || SparkleBlockHelper.isDedicated(renderer.blockAccess.getBlock(x, y, z))
                ? ClientStarryBlockState.getSparkleTint(dimension, x, y, z)
                : ClientStarryBlockState.getTint(dimension, x, y, z);
    }

    private static IIcon getWorldOverlayIcon(
            RenderBlocks renderer, World world, int x, int y, int z
    ) {
        return world != null && world.provider != null
                && (ClientStarryBlockState.containsSparkle(world.provider.dimensionId, x, y, z)
                || SparkleBlockHelper.isDedicated(renderer.blockAccess.getBlock(x, y, z)))
                ? sparkleOverlayIcon : overlayIcon;
    }

    private static boolean isWorldSparkle(World world, int x, int y, int z) {
        return world != null && world.provider != null
                && ClientStarryBlockState.containsSparkle(world.provider.dimensionId, x, y, z);
    }

    private static boolean shouldRenderInventoryOverlay(ItemStack stack) {
        return StarryBlockHelper.shouldRenderInventoryOverlay(stack) || SparkleBlockHelper.isStack(stack);
    }

    private static IIcon getStackOverlayIcon(ItemStack stack) {
        return SparkleBlockHelper.isStack(stack) || SparkleBlockHelper.isDedicated(Block.getBlockFromItem(stack.getItem()))
                ? sparkleOverlayIcon : overlayIcon;
    }

    private static int getStackTint(ItemStack stack) {
        return SparkleBlockHelper.isStack(stack) || SparkleBlockHelper.isDedicated(Block.getBlockFromItem(stack.getItem()))
                ? SparkleBlockHelper.getStackTint(stack) : StarryBlockHelper.getStackTint(stack);
    }

    public static int getActiveInventorySparkleTint() {
        return inventoryBlockStack == null ? StarryBlockData.NO_TINT
                : SparkleBlockHelper.getStackTint(inventoryBlockStack);
    }

}

