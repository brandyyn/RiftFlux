package com.voidsrift.riftflux.legendgear.client;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.legendgear.StarryBlockHelper;
import com.voidsrift.riftflux.legendgear.StarryBlockData;
import com.voidsrift.riftflux.util.RFBlockAccessWorldResolver;
import com.voidsrift.riftflux.sparklestone.SparkleBlockHelper;
import com.voidsrift.riftflux.sparklestone.BlockSparklestone;
import com.voidsrift.riftflux.sparklestone.SparklestoneContent;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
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
    private static final String[] SPARKLE_OVERLAY_NAMES = {
            "riftflux:Sparklestone_glow_a",
            "riftflux:Sparklestone_glow_b",
            "riftflux:Sparklestone_glow_c",
            "riftflux:Sparklestone_glow_d",
            "riftflux:Sparklestone_glow_a2",
            "riftflux:Sparklestone_glow_b2",
            "riftflux:Sparklestone_glow_c2",
            "riftflux:Sparklestone_glow_d2"
    };
    // Eight source variants x sixteen rune hues, generated once during atlas stitching.
    // Rendering only selects an existing sprite; it never creates per-block textures.
    private static final Reference2ObjectOpenHashMap<IIcon, IIcon[]> SPARKLE_TINTED_ICONS =
            new Reference2ObjectOpenHashMap<IIcon, IIcon[]>();
    private static final Int2IntOpenHashMap SPARKLE_TINT_INDICES = new Int2IntOpenHashMap();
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
    /**
     * Custom ISBRHs submit several partial cuboids for one block. Their
     * standard-block calls are wrapped so RenderBlocks does not submit a
     * second, stale-bounds overlay when the outer render returns.
     */
    private static final ThreadLocal<Boolean> SUPPRESS_AUTOMATIC_OVERLAY = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return false;
        }
    };
    private static ItemStack inventoryBlockStack;
    private static boolean renderingInventoryBlockOverlay;

    static {
        SPARKLE_TINT_INDICES.defaultReturnValue(-1);
    }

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
            blankIcon = event.map.registerIcon("legendgear:blank");

            SPARKLE_TINTED_ICONS.clear();
            SPARKLE_TINT_INDICES.clear();
            for (int rune = 0; rune < GlintRuneColors.BLANK_RUNE_METADATA; ++rune) {
                int tint = GlintRuneColors.getRgb(rune);
                if (tint >= 0) {
                    SPARKLE_TINT_INDICES.put(tint, rune);
                }
            }
            for (int variant = 0; variant < SPARKLE_OVERLAY_NAMES.length; ++variant) {
                String sourceName = SPARKLE_OVERLAY_NAMES[variant];
                IIcon sourceIcon = event.map.registerIcon(sourceName);
                IIcon[] tintedIcons = new IIcon[GlintRuneColors.BLANK_RUNE_METADATA];
                for (int rune = 0; rune < tintedIcons.length; ++rune) {
                    tintedIcons[rune] = SparklestoneTintedTexture.register(
                            event.map,
                            sourceName,
                            GlintRuneColors.getRgb(rune)
                    );
                }
                SPARKLE_TINTED_ICONS.put(sourceIcon, tintedIcons);
                if (variant == 0) {
                    sparkleOverlayIcon = sourceIcon;
                }
            }

        }
    }

    public static boolean hasAppliedSparkleOverlay(IBlockAccess blockAccess, int x, int y, int z) {
        World world = RFBlockAccessWorldResolver.resolve(blockAccess);
        if (world == null || world.provider == null) return false;
        return ClientStarryBlockState.containsSparkle(world.provider.dimensionId, x, y, z);
    }

    public static void setForcedWorldOverlayPass(boolean forced, int pass) {
        FORCED_WORLD_OVERLAY_PASS.set(forced);
        SPARKLE_RENDER_SCRATCH.get().worldRenderPass = pass;
    }

    /** Re-establishes block-local state when Angelica renders a deferred block. */
    public static void prepareWorldBlockOverlay(RenderBlocks renderer, Block block, int x, int y, int z) {
        int pass = SPARKLE_RENDER_SCRATCH.get().worldRenderPass;
        FORCED_WORLD_OVERLAY_PASS.set(pass == 1
                && hasAppliedSparkleOverlay(renderer.blockAccess, x, y, z)
                && !block.canRenderInPass(pass));
    }

    public static boolean beginForcedWorldOverlay(RenderBlocks renderer) {
        if (!FORCED_WORLD_OVERLAY_PASS.get() || blankIcon == null) return false;
        renderer.setOverrideBlockTexture(blankIcon);
        return true;
    }

    public static void endForcedWorldOverlay() {
        FORCED_WORLD_OVERLAY_PASS.set(false);
        SPARKLE_RENDER_SCRATCH.get().worldRenderPass = -1;
    }

    /**
     * Renders one partial cuboid from a custom fence renderer and applies the
     * same animated overlay used by ordinary RenderBlocks geometry.
     */
    public static boolean renderCustomStandardBlock(RenderBlocks renderer, Block block, int x, int y, int z) {
        boolean previous = SUPPRESS_AUTOMATIC_OVERLAY.get();
        SUPPRESS_AUTOMATIC_OVERLAY.set(true);
        boolean rendered;
        try {
            rendered = renderer.renderStandardBlock(block, x, y, z);
        } finally {
            SUPPRESS_AUTOMATIC_OVERLAY.set(previous);
        }
        // Keep the overlay tied to the bounds that the custom renderer just
        // submitted. renderCuboid() is a no-op when this block is undecorated.
        // ISBRHs can be called by Angelica without a reliable Forge global pass;
        // the caller already owns the active pass, so do not discard this piece
        // based on that global value.
        renderCuboid(renderer, block, x, y, z, true);
        return rendered;
    }

    /** Returns true while a custom ISBRH owns the current RenderBlocks call. */
    public static boolean isAutomaticOverlaySuppressed() {
        return SUPPRESS_AUTOMATIC_OVERLAY.get();
    }

    public static boolean renderCuboid(RenderBlocks renderer, Block block, int x, int y, int z) {
        return renderCuboid(renderer, block, x, y, z, false);
    }

    private static boolean renderCuboid(
            RenderBlocks renderer, Block block, int x, int y, int z, boolean customRenderPass
    ) {
        World world = renderer == null ? null : RFBlockAccessWorldResolver.resolve(renderer.blockAccess);
        if (!shouldRender(renderer, block, x, y, z, world, customRenderPass)) {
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
        IIcon previousOverride = renderer.overrideBlockTexture;
        if (previousOverride != null) {
            // RenderBlocks.renderFace* replaces its icon argument with the
            // override texture. Custom fence renderers keep that field set to
            // their post/rail texture, so clear it for the overlay faces or
            // the fence is submitted again instead of Sparklestone.
            renderer.clearOverrideBlockTexture();
        }
        try {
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
        } finally {
            if (previousOverride != null) {
                renderer.setOverrideBlockTexture(previousOverride);
            }
        }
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
        // The chunk builder submits these vertices to the translucent pass.
        // GL state changes here cannot control a batch drawn after this returns.
        IIcon previousOverride = renderer.overrideBlockTexture;
        if (previousOverride != null) {
            // See the equivalent guard in the regular overlay path: the
            // RenderBlocks face helpers otherwise replace every Sparklestone
            // sprite with the fence's active post/rail override.
            renderer.clearOverrideBlockTexture();
        }
        int oldEast = renderer.uvRotateEast, oldWest = renderer.uvRotateWest;
        int oldSouth = renderer.uvRotateSouth, oldNorth = renderer.uvRotateNorth;
        int oldTop = renderer.uvRotateTop, oldBottom = renderer.uvRotateBottom;
        try {
            int tint = getWorldTint(renderer, world, x, y, z);
            setSparkleOverlayColor(tessellator, tint);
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
            renderer.uvRotateEast = rotation; renderer.uvRotateWest = rotation;
            renderer.uvRotateSouth = rotation; renderer.uvRotateNorth = rotation;
            renderer.uvRotateTop = rotation; renderer.uvRotateBottom = rotation;
            for (int layer = 0; layer < layerCount; layer++) {
                int pattern = patterns[layer];
                double offset = OFFSET + layer * 0.00025D;
                if (shouldRenderFace(renderer, block, x, y - 1, z, 0)) {
                    tessellator.setBrightness(240);
                    renderer.renderFaceYNeg(block, x, y - offset, z,
                            getTintedSparkleOverlayIcon(source.getOverlayIcon(0, x, y, z, pattern), tint));
                }
                if (shouldRenderFace(renderer, block, x, y + 1, z, 1)) {
                    tessellator.setBrightness(240);
                    renderer.renderFaceYPos(block, x, y + offset, z,
                            getTintedSparkleOverlayIcon(source.getOverlayIcon(1, x, y, z, pattern), tint));
                }
                if (shouldRenderFace(renderer, block, x, y, z - 1, 2)) {
                    tessellator.setBrightness(240);
                    renderer.renderFaceZNeg(block, x, y, z - offset,
                            getTintedSparkleOverlayIcon(source.getOverlayIcon(2, x, y, z, pattern), tint));
                }
                if (shouldRenderFace(renderer, block, x, y, z + 1, 3)) {
                    tessellator.setBrightness(240);
                    renderer.renderFaceZPos(block, x, y, z + offset,
                            getTintedSparkleOverlayIcon(source.getOverlayIcon(3, x, y, z, pattern), tint));
                }
                if (shouldRenderFace(renderer, block, x - 1, y, z, 4)) {
                    tessellator.setBrightness(240);
                    renderer.renderFaceXNeg(block, x - offset, y, z,
                            getTintedSparkleOverlayIcon(source.getOverlayIcon(4, x, y, z, pattern), tint));
                }
                if (shouldRenderFace(renderer, block, x + 1, y, z, 5)) {
                    tessellator.setBrightness(240);
                    renderer.renderFaceXPos(block, x + offset, y, z,
                            getTintedSparkleOverlayIcon(source.getOverlayIcon(5, x, y, z, pattern), tint));
                }
            }
        } finally {
            renderer.uvRotateEast = oldEast; renderer.uvRotateWest = oldWest;
            renderer.uvRotateSouth = oldSouth; renderer.uvRotateNorth = oldNorth;
            renderer.uvRotateTop = oldTop; renderer.uvRotateBottom = oldBottom;
            tessellator.setBrightness(block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z));
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            if (previousOverride != null) {
                renderer.setOverrideBlockTexture(previousOverride);
            }
        }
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
        int worldRenderPass = -1;
    }

    public static boolean renderCrossed(RenderBlocks renderer, Block block, int x, int y, int z) {
        World world = renderer == null ? null : RFBlockAccessWorldResolver.resolve(renderer.blockAccess);
        if (!shouldRender(renderer, block, x, y, z, world, false)) {
            return false;
        }
        Tessellator tessellator = Tessellator.instance;
        int originalBrightness = block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z);
        IIcon icon = getWorldOverlayIcon(renderer, world, x, y, z);
        int tint = getWorldTint(renderer, world, x, y, z);
        boolean sparkle = icon == sparkleOverlayIcon;
        if (sparkle) {
            icon = getTintedSparkleOverlayIcon(icon, tint);
            tessellator.setBrightness(240);
            setSparkleOverlayColor(tessellator, tint);
        } else {
            tessellator.setBrightness(originalBrightness);
            setOverlayColor(tessellator, renderer, world, x, y, z);
        }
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
            boolean pixelTint = SparkleBlockHelper.isStack(stack) && hasPixelSparkleTint(tint);
            if (tint == StarryBlockData.NO_TINT || pixelTint) {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            } else {
                GL11.glColor4f(
                        (tint >> 16 & 255) / 255.0F,
                        (tint >> 8 & 255) / 255.0F,
                        (tint & 255) / 255.0F,
                        1.0F
                );
            }
            IIcon icon = getStackOverlayIcon(stack);
            if (SparkleBlockHelper.isStack(stack)) {
                icon = getTintedSparkleOverlayIcon(icon, tint);
            }
            renderer.renderIcon(x, y, icon, 16, 16);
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
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_POLYGON_BIT
                | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            // RenderItem uses a 0.5 cutoff for opaque base blocks. Sparklestone's
            // translucent sparkle edges need the same 0.1 cutoff as held items.
            // GL_COLOR_BUFFER_BIT restores the caller's alpha function afterward.
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(-1.0F, -1.0F);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            int tint = getStackTint(stack);
            boolean pixelTint = SparkleBlockHelper.isStack(stack) && hasPixelSparkleTint(tint);
            if (tint == StarryBlockData.NO_TINT || pixelTint) {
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
                GL11.glPushMatrix();
                try {
                    float scale = 1.002F + layer * 0.0005F;
                    GL11.glScalef(scale, scale, scale);
                    int pattern = layer & 7;
                    if (block.getRenderType() == 0) {
                        // renderBlockAsItem leaves standard cube vertices centered
                        // around the origin. Match that transform before drawing
                        // the face-specific overlay, so the inventory and held
                        // models use the same geometry.
                        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                        renderInventoryCubeOverlay(renderer, block, sparkleSource, tint, pattern);
                    } else {
                        IIcon icon = sparkleSource == null ? overlayIcon
                                : getTintedSparkleOverlayIcon(
                                        sparkleSource.getOverlayIcon(1, 0, 0, 0, pattern), tint);
                        renderer.setOverrideBlockTexture(icon);
                        renderer.renderBlockAsItem(block, metadata, 1.0F);
                    }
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

    /**
     * Draws a standard cube with the six face-specific Sparklestone sprites.
     * Re-rendering the block with one override icon makes every inventory face
     * use the top sprite, which does not match the held/world model.
     */
    private static void renderInventoryCubeOverlay(
            RenderBlocks renderer,
            Block block,
            BlockSparklestone sparkleSource,
            int tint,
            int pattern
    ) {
        IIcon previousOverride = renderer.overrideBlockTexture;
        if (previousOverride != null) {
            renderer.clearOverrideBlockTexture();
        }
        try {
            renderer.setRenderBoundsFromBlock(block);
            Tessellator tessellator = Tessellator.instance;
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            renderInventoryOverlayFaceYNeg(renderer, block, sparkleSource, tint, pattern);
            renderInventoryOverlayFaceYPos(renderer, block, sparkleSource, tint, pattern);
            renderInventoryOverlayFaceZNeg(renderer, block, sparkleSource, tint, pattern);
            renderInventoryOverlayFaceZPos(renderer, block, sparkleSource, tint, pattern);
            renderInventoryOverlayFaceXNeg(renderer, block, sparkleSource, tint, pattern);
            renderInventoryOverlayFaceXPos(renderer, block, sparkleSource, tint, pattern);
            tessellator.setBrightness(240);
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        } finally {
            if (previousOverride != null) {
                renderer.setOverrideBlockTexture(previousOverride);
            }
        }
    }

    private static void renderInventoryOverlayFaceYNeg(
            RenderBlocks renderer, Block block, BlockSparklestone source, int tint, int pattern) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, -1.0F, 0.0F);
        renderer.renderFaceYNeg(block, 0.0D, 0.0D, 0.0D, inventoryOverlayIcon(source, 0, tint, pattern));
        tessellator.draw();
    }

    private static void renderInventoryOverlayFaceYPos(
            RenderBlocks renderer, Block block, BlockSparklestone source, int tint, int pattern) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        renderer.renderFaceYPos(block, 0.0D, 0.0D, 0.0D, inventoryOverlayIcon(source, 1, tint, pattern));
        tessellator.draw();
    }

    private static void renderInventoryOverlayFaceZNeg(
            RenderBlocks renderer, Block block, BlockSparklestone source, int tint, int pattern) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, 0.0F, -1.0F);
        renderer.renderFaceZNeg(block, 0.0D, 0.0D, 0.0D, inventoryOverlayIcon(source, 2, tint, pattern));
        tessellator.draw();
    }

    private static void renderInventoryOverlayFaceZPos(
            RenderBlocks renderer, Block block, BlockSparklestone source, int tint, int pattern) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(240);
        tessellator.setNormal(0.0F, 0.0F, 1.0F);
        renderer.renderFaceZPos(block, 0.0D, 0.0D, 0.0D, inventoryOverlayIcon(source, 3, tint, pattern));
        tessellator.draw();
    }

    private static void renderInventoryOverlayFaceXNeg(
            RenderBlocks renderer, Block block, BlockSparklestone source, int tint, int pattern) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(240);
        tessellator.setNormal(-1.0F, 0.0F, 0.0F);
        renderer.renderFaceXNeg(block, 0.0D, 0.0D, 0.0D, inventoryOverlayIcon(source, 4, tint, pattern));
        tessellator.draw();
    }

    private static void renderInventoryOverlayFaceXPos(
            RenderBlocks renderer, Block block, BlockSparklestone source, int tint, int pattern) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(240);
        tessellator.setNormal(1.0F, 0.0F, 0.0F);
        renderer.renderFaceXPos(block, 0.0D, 0.0D, 0.0D, inventoryOverlayIcon(source, 5, tint, pattern));
        tessellator.draw();
    }

    private static IIcon inventoryOverlayIcon(BlockSparklestone source, int side, int tint, int pattern) {
        if (source == null) {
            return overlayIcon;
        }
        return getTintedSparkleOverlayIcon(source.getOverlayIcon(side, 0, 0, 0, pattern), tint);
    }

    private static boolean isThreeDimensionalBlockItem(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Block block = Block.getBlockFromItem(stack.getItem());
        return block != null && RenderBlocks.renderItemIn3d(block.getRenderType());
    }

    private static boolean shouldRender(
            RenderBlocks renderer, Block block, int x, int y, int z, World world, boolean customRenderPass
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
        int renderPass = SPARKLE_RENDER_SCRATCH.get().worldRenderPass;
        if (renderPass < 0) renderPass = ForgeHooksClient.getWorldRenderPass();
        // Both chunk builders visit infused blocks again in pass 1. Use their
        // explicit pass because Angelica workers cannot rely on Forge's global.
        if (appliedSparkle) return renderPass == 1;
        boolean passMatches = customRenderPass || renderPass < 0 || block.getRenderBlockPass() == renderPass;
        if (appliedStardust) return passMatches;
        return passMatches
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

    /** Returns true when the rune has a pre-tinted atlas sprite. */
    public static boolean hasPixelSparkleTint(int tint) {
        return tint >= 0 && SPARKLE_TINT_INDICES.get(tint) >= 0;
    }

    /** Applies the same pixel-preserving tint fallback used by the atlas sprites. */
    public static void setSparkleOverlayColor(Tessellator tessellator, int tint) {
        if (tint < 0 || hasPixelSparkleTint(tint)) {
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            return;
        }
        tessellator.setColorOpaque_F(
                ((tint >> 16 & 255) / 255.0F),
                ((tint >> 8 & 255) / 255.0F),
                ((tint & 255) / 255.0F)
        );
    }

    /** Selects a TerraMine-recoloured atlas sprite for a Sparklestone overlay. */
    public static IIcon getTintedSparkleOverlayIcon(IIcon source, int tint) {
        if (source == null || !hasPixelSparkleTint(tint)) {
            return source;
        }
        IIcon[] tintedIcons = SPARKLE_TINTED_ICONS.get(source);
        if (tintedIcons == null) {
            return source;
        }
        IIcon tinted = tintedIcons[SPARKLE_TINT_INDICES.get(tint)];
        return tinted == null ? source : tinted;
    }

    /** Reads a dedicated Sparklestone's persisted rune colour on the client. */
    public static int getWorldSparkleTint(IBlockAccess blockAccess, int x, int y, int z) {
        World world = RFBlockAccessWorldResolver.resolve(blockAccess);
        if (world == null || world.provider == null) {
            return ClientStarryBlockState.NO_TINT;
        }
        return ClientStarryBlockState.getSparkleTint(world.provider.dimensionId, x, y, z);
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

