package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import java.util.IdentityHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Resolves which rods use RiftFlux fishing and stores their server-owned stats.
 *
 * Automatic support is intentionally limited to ItemFishingRod.  A different
 * item can opt in with RodRules when it still exposes a normal EntityFishHook.
 * Rods with private hooks, virtual media, or private loot APIs need a real
 * adapter; a config row cannot safely guess those APIs.
 */
public final class FishingRodCompatibility {
    private static final int DEFAULT_JELLYBEANS_PER_CAST = 1;
    private static final int MAX_JELLYBEANS_PER_CAST = 64;
    private static final int MAX_CAST_CHARGE_TICKS = 1000;
    private static final int MAX_SEARCH_RADIUS = Integer.MAX_VALUE;
    private static final int MAX_SHADOW_COUNT = 64;
    private static final int MAX_HOOK_COUNT = 16;

    private static final IdentityHashMap<Item, RodProfile> EXPLICIT_PROFILES =
            new IdentityHashMap<Item, RodProfile>();
    private static final IdentityHashMap<Item, RodProfile> SERVER_PROFILES =
            new IdentityHashMap<Item, RodProfile>();
    private static RodProfile wildcardProfile;
    private static boolean blacklistAll;
    private static boolean serverJellybeanRequirementKnown;
    private static boolean serverRequiresJellybeans;

    private FishingRodCompatibility() {
    }

    public static void configure(String[] rules, String[] blacklist) {
        EXPLICIT_PROFILES.clear();
        SERVER_PROFILES.clear();
        blacklistAll = false;

        // A wildcard row is an explicit opt-in for all ItemFishingRod
        // implementations.  Do not synthesize one when it is absent: an
        // omitted '*' row must leave vanilla and other mod rods on their
        // native fishing paths.
        RodProfile global = RodProfile.defaults(null);
        wildcardProfile = null;
        if (rules != null) {
            for (String rawRule : rules) {
                String rule = trim(rawRule);
                if (rule.length() == 0 || rule.startsWith("#")) {
                    continue;
                }
                String[] fields = rule.split("\\|", -1);
                if (fields.length < 2) {
                    FMLLog.warning("[RiftFlux] Ignoring fishing RodRules row with too few fields: %s", rule);
                    continue;
                }
                String itemName = trim(fields[0]);
                Item item = "*".equals(itemName) ? null : resolveItem(itemName);
                if (!"*".equals(itemName) && item == null) {
                    FMLLog.warning("[RiftFlux] Ignoring fishing RodRules row for unknown item: %s", itemName);
                    continue;
                }
                RodProfile profile = parseProfile(fields, item, global, rule);
                if (profile == null) {
                    continue;
                }
                if (item == null) {
                    wildcardProfile = profile;
                } else {
                    EXPLICIT_PROFILES.put(item, profile);
                }
            }
        }

        if (blacklist != null) {
            for (String rawItem : blacklist) {
                String itemName = trim(rawItem);
                if (itemName.length() == 0 || itemName.startsWith("#")) {
                    continue;
                }
                if ("*".equals(itemName)) {
                    blacklistAll = true;
                    continue;
                }
                Item item = resolveItem(itemName);
                if (item == null) {
                    FMLLog.warning("[RiftFlux] Ignoring unknown fishing BlacklistedRods item: %s", itemName);
                } else {
                    EXPLICIT_PROFILES.put(item, null);
                }
            }
        }
    }

    public static boolean isSupported(ItemStack stack) {
        return getProfile(stack) != null;
    }

    public static boolean isPotentialRod(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof ItemFishingRod
                || EXPLICIT_PROFILES.containsKey(item);
    }

    /** Registers configured non-ItemFishingRod adapters with Backhand. */
    public static void registerBackhandPriorityItems() {
        for (Item item : EXPLICIT_PROFILES.keySet()) {
            if (item == null || EXPLICIT_PROFILES.get(item) == null) {
                continue;
            }
            BackhandCompat.addOffhandPriorityItems(item.getClass().asSubclass(Item.class));
        }
    }

    public static RodProfile getProfile(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return null;
        }
        Item item = stack.getItem();
        // Logical server and client can share a JVM in an integrated world.
        // Never let the client packet override the server's authoritative
        // profile/loot settings in that case.
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT
                && SERVER_PROFILES.containsKey(item)) {
            return SERVER_PROFILES.get(item);
        }
        if (blacklistAll) {
            return null;
        }
        if (EXPLICIT_PROFILES.containsKey(item)) {
            RodProfile explicit = EXPLICIT_PROFILES.get(item);
            return explicit == null ? null : explicit.forItem(item);
        }
        if (item instanceof ItemFishingRod) {
            // No wildcard row means ordinary rods stay native.  Defaults are
            // only the values used to parse an explicitly configured row;
            // they are not an implicit support profile.
            return wildcardProfile == null ? null : wildcardProfile.forItem(item);
        }
        return null;
    }

    public static boolean isVanillaRod(ItemStack stack) {
        return stack != null && stack.getItem() == net.minecraft.init.Items.fishing_rod;
    }

    /**
     * RiftFlux-owned rods use the shared cast implementation. Other configured
     * ItemFishingRod implementations must perform their native cast first so
     * their own hook, bait, and durability behavior remains intact.
     */
    public static boolean usesRiftFluxCast(ItemStack stack) {
        return isVanillaRod(stack)
                || stack != null && stack.getItem() instanceof ItemJellybeanLace;
    }

    public static boolean hasJellybeans(EntityPlayer player, int required) {
        if (!isJellybeanRequirementEnabled()
                || required <= 0
                || player == null
                || player.capabilities.isCreativeMode) {
            return true;
        }
        return countJellybeans(player) >= required;
    }

    public static boolean consumeJellybeans(EntityPlayer player, int required) {
        if (!isJellybeanRequirementEnabled()
                || required <= 0
                || player == null
                || player.capabilities.isCreativeMode) {
            return true;
        }
        if (!hasJellybeans(player, required)) {
            return false;
        }
        int remaining = required;
        for (int slot = 0; slot < player.inventory.mainInventory.length && remaining > 0; slot++) {
            ItemStack stack = player.inventory.mainInventory[slot];
            if (stack == null || stack.getItem() != FishingContent.jellybeanPile) {
                continue;
            }
            int taken = Math.min(remaining, stack.stackSize);
            stack.stackSize -= taken;
            remaining -= taken;
            if (stack.stackSize <= 0) {
                player.inventory.mainInventory[slot] = null;
            }
        }
        player.inventory.markDirty();
        return remaining == 0;
    }

    /** Returns the server-authoritative bait setting when the client has received it. */
    public static boolean isJellybeanRequirementEnabled() {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT
                && serverJellybeanRequirementKnown) {
            return serverRequiresJellybeans;
        }
        return ModConfig.fishingRequireJellybeans;
    }

    public static int getItemId(Item item) {
        return item == null ? -1 : Item.getIdFromItem(item);
    }

    /** Applies the server's effective profile to the client tooltip/input path. */
    public static void applyServerProfile(
            int itemId,
            boolean supported,
            boolean requireJellybeans,
            int jellybeanCost,
            float minimumRange,
            float maximumRange,
            int chargeTicks,
            int searchRadius,
            int shadowCount,
            String lootPoolId,
            int maximumHooks,
            float multiHookChargeThreshold,
            int multiHookJellybeanCost,
            float secondaryHookRangeReductionPercent,
            String hookTexture
    ) {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
            serverJellybeanRequirementKnown = true;
            serverRequiresJellybeans = requireJellybeans;
        }
        Item item = Item.getItemById(itemId);
        if (item == null) {
            return;
        }
        if (!supported) {
            SERVER_PROFILES.put(item, null);
            return;
        }
        SERVER_PROFILES.put(
                item,
                new RodProfile(
                        item,
                        jellybeanCost,
                        minimumRange,
                        maximumRange,
                        chargeTicks,
                        searchRadius,
                        shadowCount,
                        RodProfile.LootMode.MIXED,
                        lootPoolId,
                        maximumHooks,
                        multiHookChargeThreshold,
                        multiHookJellybeanCost,
                        secondaryHookRangeReductionPercent,
                        hookTexture
                )
        );
    }

    public static void clearServerProfiles() {
        SERVER_PROFILES.clear();
        serverJellybeanRequirementKnown = false;
        serverRequiresJellybeans = ModConfig.fishingRequireJellybeans;
    }

    private static int countJellybeans(EntityPlayer player) {
        int count = 0;
        if (FishingContent.jellybeanPile == null) {
            return 0;
        }
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() == FishingContent.jellybeanPile) {
                count += stack.stackSize;
                if (count >= MAX_JELLYBEANS_PER_CAST) {
                    return count;
                }
            }
        }
        return count;
    }

    private static Item resolveItem(String name) {
        Object resolved = Item.itemRegistry.getObject(name);
        return resolved instanceof Item ? (Item) resolved : null;
    }

    private static RodProfile parseProfile(String[] fields, Item item, RodProfile defaults, String source) {
        try {
            int jellybeans = parseJellybeans(fields[1], defaults.jellybeanCost);
            float minimumRange = parseFloat(fields, 2, defaults.minimumRange);
            float maximumRange = parseFloat(fields, 3, defaults.maximumRange);
            int chargeTicks = parseInt(fields, 4, defaults.chargeTicks);
            int searchRadius = parseInt(fields, 5, defaults.searchRadius);
            int shadowCount = parseInt(fields, 6, defaults.shadowCount);
            RodProfile.LootMode lootMode = fields.length > 7 && !isDefaultToken(fields[7])
                    ? RodProfile.LootMode.parse(fields[7])
                    : defaults.lootMode;
            String lootPoolId = fields.length > 8 && !isDefaultToken(fields[8])
                    ? fields[8]
                    : defaults.lootPoolId;
            int maximumHooks = parseInt(fields, 9, defaults.maximumHooks);
            float multiHookChargeThreshold = parseFloat(fields, 10, defaults.multiHookChargeThreshold);
            int multiHookJellybeanCost = fields.length > 11
                    ? parseJellybeans(fields[11], defaults.multiHookJellybeanCost)
                    : defaults.multiHookJellybeanCost;
            float secondaryHookRangeReductionPercent = parseFloat(
                    fields,
                    12,
                    defaults.secondaryHookRangeReductionPercent
            );
            String hookTexture = fields.length > 13 && !isDefaultToken(fields[13])
                    ? trim(fields[13])
                    : defaults.hookTexture;
            if (maximumRange < minimumRange) {
                maximumRange = minimumRange;
            }
            return new RodProfile(
                    item,
                    clamp(jellybeans, 0, MAX_JELLYBEANS_PER_CAST),
                    clamp(minimumRange, 1.0F, 128.0F),
                    clamp(maximumRange, 1.0F, 128.0F),
                    clamp(chargeTicks, 1, MAX_CAST_CHARGE_TICKS),
                    clamp(searchRadius, 1, MAX_SEARCH_RADIUS),
                    clamp(shadowCount, 1, MAX_SHADOW_COUNT),
                    lootMode,
                    lootPoolId,
                    clamp(maximumHooks, 1, MAX_HOOK_COUNT),
                    clamp(multiHookChargeThreshold, 0.0F, 1.0F),
                    clamp(multiHookJellybeanCost, 0, MAX_JELLYBEANS_PER_CAST),
                    clamp(secondaryHookRangeReductionPercent, 0.0F, 100.0F),
                    hookTexture
            );
        } catch (RuntimeException exception) {
            FMLLog.warning("[RiftFlux] Ignoring invalid fishing RodRules row '%s': %s", source, exception.getMessage());
            return null;
        }
    }

    private static int parseJellybeans(String value, int defaultValue) {
        String token = trim(value).toLowerCase();
        if (token.length() == 0 || "global".equals(token) || "default".equals(token)) {
            return defaultValue;
        }
        if (token.startsWith("multiplier:") || token.startsWith("multiplier=")) {
            token = token.substring(11);
            return (int) Math.ceil(DEFAULT_JELLYBEANS_PER_CAST * Float.parseFloat(token));
        }
        if (token.startsWith("x")) {
            return (int) Math.ceil(DEFAULT_JELLYBEANS_PER_CAST * Float.parseFloat(token.substring(1)));
        }
        if (token.endsWith("x")) {
            return (int) Math.ceil(DEFAULT_JELLYBEANS_PER_CAST * Float.parseFloat(token.substring(0, token.length() - 1)));
        }
        return Integer.parseInt(token);
    }

    private static boolean isDefaultToken(String value) {
        String token = trim(value).toLowerCase();
        return token.length() == 0 || "global".equals(token) || "default".equals(token);
    }

    private static float parseFloat(String[] fields, int index, float defaultValue) {
        if (fields == null || index < 0 || index >= fields.length) {
            return defaultValue;
        }
        String token = trim(fields[index]).toLowerCase();
        return token.length() == 0 || "global".equals(token) || "default".equals(token)
                ? defaultValue : Float.parseFloat(token);
    }

    private static int parseInt(String[] fields, int index, int defaultValue) {
        if (fields == null || index < 0 || index >= fields.length) {
            return defaultValue;
        }
        String token = trim(fields[index]).toLowerCase();
        return token.length() == 0 || "global".equals(token) || "default".equals(token)
                ? defaultValue : Integer.parseInt(token);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    public static final class RodProfile {
        private final Item item;
        private final int jellybeanCost;
        private final float minimumRange;
        private final float maximumRange;
        private final int chargeTicks;
        private final int searchRadius;
        private final int shadowCount;
        private final LootMode lootMode;
        private final String lootPoolId;
        private final int maximumHooks;
        private final float multiHookChargeThreshold;
        private final int multiHookJellybeanCost;
        private final float secondaryHookRangeReductionPercent;
        private final String hookTexture;
        private final ResourceLocation hookTextureLocation;

        private RodProfile(
                Item item,
                int jellybeanCost,
                float minimumRange,
                float maximumRange,
                int chargeTicks,
                int searchRadius,
                int shadowCount,
                LootMode lootMode,
                String lootPoolId,
                int maximumHooks,
                float multiHookChargeThreshold,
                int multiHookJellybeanCost,
                float secondaryHookRangeReductionPercent,
                String hookTexture
        ) {
            this.item = item;
            this.jellybeanCost = jellybeanCost;
            this.minimumRange = minimumRange;
            this.maximumRange = maximumRange;
            this.chargeTicks = chargeTicks;
            this.searchRadius = searchRadius;
            this.shadowCount = shadowCount;
            this.lootMode = lootMode == null ? LootMode.MIXED : lootMode;
            String normalizedPoolId = FishingLootPools.normalizePoolId(lootPoolId);
            this.lootPoolId = normalizedPoolId.isEmpty()
                    ? FishingLootPools.STANDARD_POOL_ID
                    : normalizedPoolId;
            this.maximumHooks = Math.max(1, Math.min(MAX_HOOK_COUNT, maximumHooks));
            this.multiHookChargeThreshold = clamp(multiHookChargeThreshold, 0.0F, 1.0F);
            this.multiHookJellybeanCost = clamp(
                    multiHookJellybeanCost,
                    0,
                    MAX_JELLYBEANS_PER_CAST
            );
            this.secondaryHookRangeReductionPercent = clamp(
                    secondaryHookRangeReductionPercent,
                    0.0F,
                    100.0F
            );
            this.hookTexture = trim(hookTexture);
            this.hookTextureLocation = this.hookTexture.isEmpty()
                    ? null
                    : new ResourceLocation(this.hookTexture);
        }

        private static RodProfile defaults(Item item) {
            return new RodProfile(
                    item,
                    DEFAULT_JELLYBEANS_PER_CAST,
                    ModConfig.fishingCastMinimumRange,
                    ModConfig.fishingCastMaximumRange,
                    ModConfig.fishingCastChargeTicks,
                    ModConfig.fishingSearchRadius,
                    ModConfig.fishingSpotCount,
                    LootMode.MIXED,
                    FishingLootPools.STANDARD_POOL_ID,
                    1,
                    1.0F,
                    DEFAULT_JELLYBEANS_PER_CAST,
                    0.0F,
                    ""
            );
        }

        private RodProfile forItem(Item resolvedItem) {
            return this.item == resolvedItem ? this : new RodProfile(
                    resolvedItem,
                    this.jellybeanCost,
                    this.minimumRange,
                    this.maximumRange,
                    this.chargeTicks,
                    this.searchRadius,
                    this.shadowCount,
                    this.lootMode,
                    this.lootPoolId,
                    this.maximumHooks,
                    this.multiHookChargeThreshold,
                    this.multiHookJellybeanCost,
                    this.secondaryHookRangeReductionPercent,
                    this.hookTexture
            );
        }

        public boolean sameSettings(RodProfile other) {
            return other != null
                    && this.item == other.item
                    && this.jellybeanCost == other.jellybeanCost
                    && Float.compare(this.minimumRange, other.minimumRange) == 0
                    && Float.compare(this.maximumRange, other.maximumRange) == 0
                    && this.chargeTicks == other.chargeTicks
                    && this.searchRadius == other.searchRadius
                    && this.shadowCount == other.shadowCount
                    && this.lootMode == other.lootMode
                    && this.lootPoolId.equals(other.lootPoolId)
                    && this.maximumHooks == other.maximumHooks
                    && Float.compare(this.multiHookChargeThreshold, other.multiHookChargeThreshold) == 0
                    && this.multiHookJellybeanCost == other.multiHookJellybeanCost
                    && Float.compare(
                    this.secondaryHookRangeReductionPercent,
                    other.secondaryHookRangeReductionPercent
            ) == 0
                    && this.hookTexture.equals(other.hookTexture);
        }

        public int getJellybeanCost() {
            return jellybeanCost;
        }

        public float getMinimumRange() {
            return minimumRange;
        }

        public float getMaximumRange() {
            return maximumRange;
        }

        public int getChargeTicks() {
            return chargeTicks;
        }

        public int getSearchRadius() {
            return searchRadius;
        }

        public int getShadowCount() {
            return shadowCount;
        }

        public LootMode getLootMode() {
            return lootMode;
        }

        public String getLootPoolId() {
            return lootPoolId;
        }

        public int getMaximumHooks() {
            return maximumHooks;
        }

        public float getMultiHookChargeThreshold() {
            return multiHookChargeThreshold;
        }

        public int getMultiHookJellybeanCost() {
            return multiHookJellybeanCost;
        }

        public float getSecondaryHookRangeReductionPercent() {
            return secondaryHookRangeReductionPercent;
        }

        public String getHookTexture() {
            return hookTexture;
        }

        public ResourceLocation getHookTextureLocation() {
            return hookTextureLocation;
        }

        public int getHookCountForCharge(float charge) {
            return maximumHooks > 1 && sanitizeCharge(charge) >= multiHookChargeThreshold
                    ? maximumHooks
                    : 1;
        }

        public int getJellybeanCostForCharge(float charge) {
            return getHookCountForCharge(charge) > 1
                    ? multiHookJellybeanCost
                    : jellybeanCost;
        }

        private static float sanitizeCharge(float charge) {
            if (Float.isNaN(charge) || Float.isInfinite(charge)) {
                return 0.0F;
            }
            return Math.max(0.0F, Math.min(1.0F, charge));
        }

        public enum LootMode {
            MIXED,
            CATALOG,
            FORGE;

            private static LootMode parse(String value) {
                String token = trim(value).toLowerCase();
                if ("catalog".equals(token) || "fish".equals(token)) {
                    return CATALOG;
                }
                if ("forge".equals(token) || "vanilla".equals(token)) {
                    return FORGE;
                }
                return MIXED;
            }
        }
    }
}
