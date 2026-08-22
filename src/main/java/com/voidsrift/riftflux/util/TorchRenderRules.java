package com.voidsrift.riftflux.util;

import com.voidsrift.riftflux.ModConfig;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public final class TorchRenderRules {
    private static volatile CacheState cache = new CacheState(null, null, null, null);

    private TorchRenderRules() {
    }

    public static boolean isTorchRenderType(Block block) {
        return block != null && block.getRenderType() == Blocks.redstone_torch.getRenderType();
    }

    public static boolean isModernTorchRenderingEligible(Block block, int meta) {
        return isTorchRenderType(block) && currentCache().rulesFor(block).modernAllowed;
    }

    public static boolean shouldUseBillboardTorchRendering(Block block, int meta) {
        boolean modern = ModConfig.modernTorchRendering && isModernTorchRenderingEligible(block, meta);
        return shouldUseBillboardTorchRendering(block, meta, modern);
    }

    public static boolean shouldUseBillboardTorchRendering(Block block, int meta, boolean useModernTorchModel) {
        if (!isTorchRenderType(block)) {
            return false;
        }
        byte decision = currentCache().rulesFor(block).billboardDecision;
        return decision > 0 || decision == 0 && !useModernTorchModel;
    }

    public static boolean torchFilterAllows(Block block, String[] whitelist, String[] blacklist) {
        BlockNames names = BlockNames.create(block);
        return names != null
                && (matches(names, normalize(whitelist)) || !matches(names, normalize(blacklist)));
    }

    public static boolean matchesTorchFilter(Block block, String[] entries) {
        BlockNames names = BlockNames.create(block);
        return names != null && matches(names, normalize(entries));
    }

    private static CacheState currentCache() {
        String[] modernWhitelist = ModConfig.modernTorchRenderingWhitelist;
        String[] modernBlacklist = ModConfig.modernTorchRenderingBlacklist;
        String[] billboardWhitelist = ModConfig.billboardTorchRenderingWhitelist;
        String[] billboardBlacklist = ModConfig.billboardTorchRenderingBlacklist;
        CacheState state = cache;
        if (state.matches(modernWhitelist, modernBlacklist, billboardWhitelist, billboardBlacklist)) {
            return state;
        }
        synchronized (TorchRenderRules.class) {
            state = cache;
            if (!state.matches(modernWhitelist, modernBlacklist, billboardWhitelist, billboardBlacklist)) {
                state = new CacheState(modernWhitelist, modernBlacklist, billboardWhitelist, billboardBlacklist);
                cache = state;
            }
            return state;
        }
    }

    private static String[] normalize(String[] entries) {
        if (entries == null || entries.length == 0) {
            return new String[0];
        }
        int count = 0;
        String[] normalized = new String[entries.length];
        for (String entry : entries) {
            if (entry == null) {
                continue;
            }
            String value = entry.trim().toLowerCase(Locale.ROOT);
            if (!value.isEmpty()) {
                normalized[count++] = value;
            }
        }
        if (count == normalized.length) {
            return normalized;
        }
        String[] compact = new String[count];
        System.arraycopy(normalized, 0, compact, 0, count);
        return compact;
    }

    private static boolean matches(BlockNames names, String[] entries) {
        for (String entry : entries) {
            int length = entry.length();
            if (length >= 2 && entry.charAt(length - 2) == ':' && entry.charAt(length - 1) == '*') {
                if (names.modId.length() == length - 2 && entry.regionMatches(0, names.modId, 0, length - 2)) {
                    return true;
                }
                continue;
            }
            if (entry.indexOf(':') >= 0) {
                if (entry.equals(names.registryName)) {
                    return true;
                }
                continue;
            }
            if (entry.equals(names.modId)
                    || entry.equals(names.blockPath)
                    || entry.equals(names.unlocalizedName)
                    || endsWithSegment(names.unlocalizedName, entry)
                    || entry.equals(names.className)
                    || entry.equals(names.simpleClassName)) {
                return true;
            }
        }
        return false;
    }

    private static boolean endsWithSegment(String value, String suffix) {
        int offset = value.length() - suffix.length();
        return offset > 0 && value.charAt(offset - 1) == '.' && value.regionMatches(offset, suffix, 0, suffix.length());
    }

    private static String lower(Object value) {
        return value == null ? "" : String.valueOf(value).toLowerCase(Locale.ROOT);
    }

    private static final class CacheState {
        final String[] modernWhitelistSource;
        final String[] modernBlacklistSource;
        final String[] billboardWhitelistSource;
        final String[] billboardBlacklistSource;
        final String[] modernWhitelist;
        final String[] modernBlacklist;
        final String[] billboardWhitelist;
        final String[] billboardBlacklist;
        final ConcurrentMap<Block, BlockRules> rules = new ConcurrentHashMap<Block, BlockRules>();

        CacheState(String[] modernWhitelist, String[] modernBlacklist,
                   String[] billboardWhitelist, String[] billboardBlacklist) {
            this.modernWhitelistSource = modernWhitelist;
            this.modernBlacklistSource = modernBlacklist;
            this.billboardWhitelistSource = billboardWhitelist;
            this.billboardBlacklistSource = billboardBlacklist;
            this.modernWhitelist = normalize(modernWhitelist);
            this.modernBlacklist = normalize(modernBlacklist);
            this.billboardWhitelist = normalize(billboardWhitelist);
            this.billboardBlacklist = normalize(billboardBlacklist);
        }

        boolean matches(String[] modernWhitelist, String[] modernBlacklist,
                        String[] billboardWhitelist, String[] billboardBlacklist) {
            return this.modernWhitelistSource == modernWhitelist
                    && this.modernBlacklistSource == modernBlacklist
                    && this.billboardWhitelistSource == billboardWhitelist
                    && this.billboardBlacklistSource == billboardBlacklist;
        }

        BlockRules rulesFor(Block block) {
            BlockRules existing = this.rules.get(block);
            if (existing != null) {
                return existing;
            }
            BlockNames names = BlockNames.create(block);
            boolean modernAllowed = TorchRenderRules.matches(names, this.modernWhitelist)
                    || !TorchRenderRules.matches(names, this.modernBlacklist);
            byte billboardDecision = TorchRenderRules.matches(names, this.billboardWhitelist)
                    ? (byte)1
                    : TorchRenderRules.matches(names, this.billboardBlacklist) ? (byte)-1 : 0;
            BlockRules created = new BlockRules(modernAllowed, billboardDecision);
            BlockRules raced = this.rules.putIfAbsent(block, created);
            return raced == null ? created : raced;
        }
    }

    private static final class BlockRules {
        final boolean modernAllowed;
        final byte billboardDecision;

        BlockRules(boolean modernAllowed, byte billboardDecision) {
            this.modernAllowed = modernAllowed;
            this.billboardDecision = billboardDecision;
        }
    }

    private static final class BlockNames {
        final String registryName;
        final String modId;
        final String blockPath;
        final String unlocalizedName;
        final String className;
        final String simpleClassName;

        private BlockNames(String registryName, String modId, String blockPath,
                           String unlocalizedName, String className, String simpleClassName) {
            this.registryName = registryName;
            this.modId = modId;
            this.blockPath = blockPath;
            this.unlocalizedName = unlocalizedName;
            this.className = className;
            this.simpleClassName = simpleClassName;
        }

        static BlockNames create(Block block) {
            if (block == null) {
                return null;
            }
            String registryName = lower(Block.blockRegistry.getNameForObject(block));
            int separator = registryName.indexOf(':');
            String modId = separator < 0 ? "" : registryName.substring(0, separator);
            String blockPath = separator < 0 ? registryName : registryName.substring(separator + 1);
            return new BlockNames(
                    registryName,
                    modId,
                    blockPath,
                    lower(block.getUnlocalizedName()),
                    lower(block.getClass().getName()),
                    lower(block.getClass().getSimpleName())
            );
        }
    }
}
