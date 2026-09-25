package com.voidsrift.riftflux.fence;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Locale;

public final class FenceRenderSupport {
    private static final String ETF_WOOD_FENCE = "ganymedes01.etfuturum.blocks.BlockWoodFence";
    private static final String ETF_MODERN_WOOD_FENCE = "ganymedes01.etfuturum.blocks.BlockModernWoodFence";
    private static final String ETF_BASE_LOG = "ganymedes01.etfuturum.blocks.BaseLog";
    private static final String ETF_NETHER_STEM = "ganymedes01.etfuturum.blocks.BlockNetherStem";
    private static final String ETF_BAMBOO_BLOCK = "ganymedes01.etfuturum.blocks.BlockBambooBlock";
    private static final String NETHERLICIOUS_CRIMSON_FENCE = "DelirusCrux.Netherlicious.Common.Blocks.WallsFence.CrimsonFence";
    private static final String NETHERLICIOUS_WARPED_FENCE = "DelirusCrux.Netherlicious.Common.Blocks.WallsFence.WarpedFence";
    private static final String NETHERLICIOUS_FOXFIRE_FENCE = "DelirusCrux.Netherlicious.Common.Blocks.WallsFence.FoxfireFence";
    private static final String NETHERLICIOUS_FUNGI_LOGS_1 = "DelirusCrux.Netherlicious.Common.Blocks.FungiLogs1";
    private static final String NETHERLICIOUS_FUNGI_LOGS_2 = "DelirusCrux.Netherlicious.Common.Blocks.FungiLogs2";
    private static final String FORESTRY_ARB_FENCE = "forestry.arboriculture.blocks.BlockArbFence";

    private static final Object CACHE_LOCK = new Object();
    private static volatile Reference2ObjectOpenHashMap<Block, FenceStyle> STYLE_CACHE =
            new Reference2ObjectOpenHashMap<Block, FenceStyle>();
    private static volatile Object2ObjectOpenHashMap<String, Block> BLOCK_CACHE =
            new Object2ObjectOpenHashMap<String, Block>();
    private static final ThreadLocal<FenceRenderTextures> TEXTURE_RESULT = new ThreadLocal<FenceRenderTextures>() {
        @Override
        protected FenceRenderTextures initialValue() {
            return new FenceRenderTextures();
        }
    };

    private FenceRenderSupport() {
    }

    public static boolean isSupportedFence(Block block) {
        return getStyle(block) != null;
    }

    public static FenceRenderTextures getWorldTextures(BlockFence fence, IBlockAccess blockAccess, int x, int y, int z) {
        FenceStyle style = getStyle(fence);
        if (style == null) {
            return null;
        }

        int metadata = blockAccess == null ? 0 : blockAccess.getBlockMetadata(x, y, z);
        IIcon railIcon = getWorldRailIcon(style, fence, blockAccess, x, y, z, metadata);
        IIcon postIcon = getWorldPostIcon(style, fence, blockAccess, x, y, z, metadata, railIcon);
        if (railIcon == null || postIcon == null) {
            return null;
        }

        return TEXTURE_RESULT.get().set(railIcon, postIcon);
    }

    public static FenceRenderTextures getItemTextures(BlockFence fence, int metadata) {
        FenceStyle style = getStyle(fence);
        if (style == null) {
            return null;
        }

        IIcon railIcon = getItemRailIcon(style, fence, metadata);
        IIcon postIcon = getItemPostIcon(style, fence, metadata, railIcon);
        if (railIcon == null || postIcon == null) {
            return null;
        }

        return TEXTURE_RESULT.get().set(railIcon, postIcon);
    }

    private static IIcon getItemRailIcon(FenceStyle style, BlockFence fence, int metadata) {
        if (style.earthworksWoodMetadata >= 0) {
            return getBlockIcon(Blocks.planks, 2, style.earthworksWoodMetadata, fence.getIcon(2, metadata));
        }
        if (style == FenceStyle.FORESTRY) {
            return getForestryPlankIcon(getForestryWoodType(metadata), fence.getIcon(2, metadata));
        }
        return fence.getIcon(2, metadata);
    }

    private static IIcon getWorldRailIcon(FenceStyle style, BlockFence fence, IBlockAccess blockAccess, int x, int y, int z, int metadata) {
        IIcon railIcon = blockAccess == null ? null : fence.getIcon(blockAccess, x, y, z, 2);
        if (railIcon == null) {
            railIcon = fence.getIcon(2, metadata);
        }
        if (style.earthworksWoodMetadata >= 0) {
            return getBlockIcon(Blocks.planks, 2, style.earthworksWoodMetadata, railIcon);
        }
        if (railIcon == null && style == FenceStyle.FORESTRY) {
            railIcon = getForestryPlankIcon(blockAccess, x, y, z, null);
        }
        return railIcon;
    }

    private static IIcon getWorldPostIcon(FenceStyle style, BlockFence fence, IBlockAccess blockAccess, int x, int y, int z, int metadata, IIcon fallback) {
        if (style.earthworksWoodMetadata >= 0) {
            return getWorldFenceIcon(fence, blockAccess, x, y, z, metadata, fallback);
        }
        switch (style) {
            case VANILLA_OAK:
                return getBlockIcon(Blocks.log, 2, 0, fallback);
            case ETF_SPRUCE:
                return getBlockIcon(Blocks.log, 2, 1, fallback);
            case ETF_BIRCH:
                return getBlockIcon(Blocks.log, 2, 2, fallback);
            case ETF_JUNGLE:
                return getBlockIcon(Blocks.log, 2, 3, fallback);
            case ETF_ACACIA:
                return getBlockIcon(Blocks.log2, 2, 0, fallback);
            case ETF_DARK_OAK:
                return getBlockIcon(Blocks.log2, 2, 1, fallback);
            case ETF_MODERN:
                return getEtFuturumModernPostIcon(metadata, fallback);
            case NETHERLICIOUS_CRIMSON:
                return getBlockIcon(findFirstBlockByClassName(NETHERLICIOUS_FUNGI_LOGS_1), 2, 0, fallback);
            case NETHERLICIOUS_WARPED:
                return getBlockIcon(findFirstBlockByClassName(NETHERLICIOUS_FUNGI_LOGS_1), 2, 2, fallback);
            case NETHERLICIOUS_FOXFIRE:
                return getBlockIcon(findFirstBlockByClassName(NETHERLICIOUS_FUNGI_LOGS_2), 2, 0, fallback);
            case FORESTRY:
                return getForestryBarkIcon(blockAccess, x, y, z, fallback);
            default:
                return fallback;
        }
    }

    private static IIcon getItemPostIcon(FenceStyle style, BlockFence fence, int metadata, IIcon fallback) {
        if (style.earthworksWoodMetadata >= 0) {
            IIcon icon = fence.getIcon(2, metadata);
            return icon == null ? fallback : icon;
        }
        switch (style) {
            case VANILLA_OAK:
                return getBlockIcon(Blocks.log, 2, 0, fallback);
            case ETF_SPRUCE:
                return getBlockIcon(Blocks.log, 2, 1, fallback);
            case ETF_BIRCH:
                return getBlockIcon(Blocks.log, 2, 2, fallback);
            case ETF_JUNGLE:
                return getBlockIcon(Blocks.log, 2, 3, fallback);
            case ETF_ACACIA:
                return getBlockIcon(Blocks.log2, 2, 0, fallback);
            case ETF_DARK_OAK:
                return getBlockIcon(Blocks.log2, 2, 1, fallback);
            case ETF_MODERN:
                return getEtFuturumModernPostIcon(metadata, fallback);
            case NETHERLICIOUS_CRIMSON:
                return getBlockIcon(findFirstBlockByClassName(NETHERLICIOUS_FUNGI_LOGS_1), 2, 0, fallback);
            case NETHERLICIOUS_WARPED:
                return getBlockIcon(findFirstBlockByClassName(NETHERLICIOUS_FUNGI_LOGS_1), 2, 2, fallback);
            case NETHERLICIOUS_FOXFIRE:
                return getBlockIcon(findFirstBlockByClassName(NETHERLICIOUS_FUNGI_LOGS_2), 2, 0, fallback);
            case FORESTRY:
                return getForestryBarkIcon(getForestryWoodType(metadata), fallback);
            default:
                return fallback;
        }
    }

    private static IIcon getEtFuturumModernPostIcon(int metadata, IIcon fallback) {
        switch (metadata) {
            case 0:
                return getBlockIcon(findBlockByClassAndName(ETF_NETHER_STEM, "crimson_stem"), 2, 0, fallback);
            case 1:
                return getBlockIcon(findBlockByClassAndName(ETF_NETHER_STEM, "warped_stem"), 2, 0, fallback);
            case 2:
                return getBlockIcon(findBlockByClassAndName(ETF_BASE_LOG, "mangrove_log"), 2, 0, fallback);
            case 3:
                return getBlockIcon(findBlockByClassAndName(ETF_BASE_LOG, "cherry_log"), 2, 0, fallback);
            case 4:
                return getBlockIcon(findBlockByClassAndName(ETF_BAMBOO_BLOCK, "bamboo_block"), 2, 0, fallback);
            default:
                return fallback;
        }
    }

    private static FenceStyle getStyle(Block block) {
        if (block == null || !(block instanceof BlockFence)) {
            return null;
        }

        Reference2ObjectOpenHashMap<Block, FenceStyle> currentCache = STYLE_CACHE;
        FenceStyle cached = currentCache.get(block);
        if (cached != null) {
            return cached == FenceStyle.UNSUPPORTED ? null : cached;
        }

        FenceStyle resolved = resolveStyle(block);
        FenceStyle stored = resolved == null ? FenceStyle.UNSUPPORTED : resolved;
        synchronized (CACHE_LOCK) {
            currentCache = STYLE_CACHE;
            cached = currentCache.get(block);
            if (cached != null) {
                return cached == FenceStyle.UNSUPPORTED ? null : cached;
            }
            Reference2ObjectOpenHashMap<Block, FenceStyle> updatedCache =
                    new Reference2ObjectOpenHashMap<Block, FenceStyle>(currentCache);
            updatedCache.put(block, stored);
            STYLE_CACHE = updatedCache;
        }
        FenceStyle result = stored;
        return result == FenceStyle.UNSUPPORTED ? null : result;
    }

    private static FenceStyle resolveStyle(Block block) {
        if (block == Blocks.fence) {
            return FenceStyle.VANILLA_OAK;
        }

        String className = block.getClass().getName();
        if (ETF_MODERN_WOOD_FENCE.equals(className)) {
            return FenceStyle.ETF_MODERN;
        }
        if (ETF_WOOD_FENCE.equals(className)) {
            String name = normalizeName(block.getUnlocalizedName());
            if ("spruce_fence".equals(name)) {
                return FenceStyle.ETF_SPRUCE;
            }
            if ("birch_fence".equals(name)) {
                return FenceStyle.ETF_BIRCH;
            }
            if ("jungle_fence".equals(name)) {
                return FenceStyle.ETF_JUNGLE;
            }
            if ("acacia_fence".equals(name)) {
                return FenceStyle.ETF_ACACIA;
            }
            if ("dark_oak_fence".equals(name)) {
                return FenceStyle.ETF_DARK_OAK;
            }
            return null;
        }
        if (NETHERLICIOUS_CRIMSON_FENCE.equals(className)) {
            return FenceStyle.NETHERLICIOUS_CRIMSON;
        }
        if (NETHERLICIOUS_WARPED_FENCE.equals(className)) {
            return FenceStyle.NETHERLICIOUS_WARPED;
        }
        if (NETHERLICIOUS_FOXFIRE_FENCE.equals(className)) {
            return FenceStyle.NETHERLICIOUS_FOXFIRE;
        }
        if (FORESTRY_ARB_FENCE.equals(className)) {
            return FenceStyle.FORESTRY;
        }

        String name = normalizeName(block.getUnlocalizedName());
        if ("fence_planks_vert_oak".equals(name)) {
            return FenceStyle.EARTHWORKS_OAK;
        }
        if ("fence_planks_vert_spruce".equals(name)) {
            return FenceStyle.EARTHWORKS_SPRUCE;
        }
        if ("fence_planks_vert_birch".equals(name)) {
            return FenceStyle.EARTHWORKS_BIRCH;
        }
        if ("fence_planks_vert_jungle".equals(name)) {
            return FenceStyle.EARTHWORKS_JUNGLE;
        }
        if ("fence_planks_vert_acacia".equals(name)) {
            return FenceStyle.EARTHWORKS_ACACIA;
        }
        if ("fence_planks_vert_dark_oak".equals(name)) {
            return FenceStyle.EARTHWORKS_DARK_OAK;
        }

        return null;
    }

    private static Block findFirstBlockByClassName(String className) {
        String cacheKey = className + "#*";
        Object2ObjectOpenHashMap<String, Block> currentCache = BLOCK_CACHE;
        Block cached = currentCache.get(cacheKey);
        if (cached != null) {
            return cached == Blocks.air ? null : cached;
        }

        Block resolved = null;
        for (Object obj : Block.blockRegistry) {
            if (!(obj instanceof Block)) {
                continue;
            }
            Block block = (Block) obj;
            if (className.equals(block.getClass().getName())) {
                resolved = block;
                break;
            }
        }

        return publishBlockResult(cacheKey, resolved);
    }

    private static Block findBlockByClassAndName(String className, String normalizedName) {
        String cacheKey = className + "#" + normalizedName;
        Object2ObjectOpenHashMap<String, Block> currentCache = BLOCK_CACHE;
        Block cached = currentCache.get(cacheKey);
        if (cached != null) {
            return cached == Blocks.air ? null : cached;
        }

        Block resolved = null;
        for (Object obj : Block.blockRegistry) {
            if (!(obj instanceof Block)) {
                continue;
            }
            Block block = (Block) obj;
            if (!className.equals(block.getClass().getName())) {
                continue;
            }
            if (!normalizedName.equals(normalizeName(block.getUnlocalizedName()))) {
                continue;
            }
            resolved = block;
            break;
        }

        return publishBlockResult(cacheKey, resolved);
    }

    private static Block publishBlockResult(String cacheKey, Block resolved) {
        Block stored = resolved == null ? Blocks.air : resolved;
        synchronized (CACHE_LOCK) {
            Object2ObjectOpenHashMap<String, Block> currentCache = BLOCK_CACHE;
            Block cached = currentCache.get(cacheKey);
            if (cached != null) {
                return cached == Blocks.air ? null : cached;
            }
            Object2ObjectOpenHashMap<String, Block> updatedCache =
                    new Object2ObjectOpenHashMap<String, Block>(currentCache);
            updatedCache.put(cacheKey, stored);
            BLOCK_CACHE = updatedCache;
        }
        return resolved;
    }

    private static IIcon getBlockIcon(Block block, int side, int metadata, IIcon fallback) {
        if (block == null) {
            return fallback;
        }
        IIcon icon = block.getIcon(side, metadata);
        return icon != null ? icon : fallback;
    }

    private static IIcon getWorldFenceIcon(BlockFence fence, IBlockAccess blockAccess,
                                           int x, int y, int z, int metadata, IIcon fallback) {
        IIcon icon = blockAccess == null ? null : fence.getIcon(blockAccess, x, y, z, 2);
        if (icon == null) {
            icon = fence.getIcon(2, metadata);
        }
        return icon == null ? fallback : icon;
    }

    private static String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        String lower = name.toLowerCase(Locale.ROOT);
        int dot = lower.lastIndexOf('.');
        if (dot >= 0 && dot < lower.length() - 1) {
            lower = lower.substring(dot + 1);
        }
        int colon = lower.lastIndexOf(':');
        if (colon >= 0 && colon < lower.length() - 1) {
            lower = lower.substring(colon + 1);
        }
        return lower;
    }

    private static IIcon getForestryBarkIcon(IBlockAccess blockAccess, int x, int y, int z, IIcon fallback) {
        return getForestryBarkIcon(getForestryWoodType(blockAccess, x, y, z), fallback);
    }

    private static IIcon getForestryPlankIcon(IBlockAccess blockAccess, int x, int y, int z, IIcon fallback) {
        return getForestryPlankIcon(getForestryWoodType(blockAccess, x, y, z), fallback);
    }

    private static IIcon getForestryBarkIcon(Object woodType, IIcon fallback) {
        if (woodType == null) {
            return fallback;
        }
        IIcon icon = ForestryFenceCompat.getBarkIcon(woodType);
        return icon == null ? fallback : icon;
    }

    private static IIcon getForestryPlankIcon(Object woodType, IIcon fallback) {
        if (woodType == null) {
            return fallback;
        }
        IIcon icon = ForestryFenceCompat.getPlankIcon(woodType);
        return icon == null ? fallback : icon;
    }

    private static Object getForestryWoodType(IBlockAccess blockAccess, int x, int y, int z) {
        return ForestryFenceCompat.getWoodType(blockAccess, x, y, z);
    }

    private static Object getForestryWoodType(int metadata) {
        return ForestryFenceCompat.getWoodType(metadata);
    }

    private enum FenceStyle {
        VANILLA_OAK,
        ETF_SPRUCE,
        ETF_BIRCH,
        ETF_JUNGLE,
        ETF_ACACIA,
        ETF_DARK_OAK,
        ETF_MODERN,
        NETHERLICIOUS_CRIMSON,
        NETHERLICIOUS_WARPED,
        NETHERLICIOUS_FOXFIRE,
        FORESTRY,
        EARTHWORKS_OAK(0),
        EARTHWORKS_SPRUCE(1),
        EARTHWORKS_BIRCH(2),
        EARTHWORKS_JUNGLE(3),
        EARTHWORKS_ACACIA(4),
        EARTHWORKS_DARK_OAK(5),
        UNSUPPORTED;

        private final int earthworksWoodMetadata;

        FenceStyle() {
            this(-1);
        }

        FenceStyle(int earthworksWoodMetadata) {
            this.earthworksWoodMetadata = earthworksWoodMetadata;
        }
    }

    public static final class FenceRenderTextures {
        public IIcon railIcon;
        public IIcon postIcon;

        private FenceRenderTextures() {
        }

        private FenceRenderTextures set(IIcon railIcon, IIcon postIcon) {
            this.railIcon = railIcon;
            this.postIcon = postIcon;
            return this;
        }
    }
}
