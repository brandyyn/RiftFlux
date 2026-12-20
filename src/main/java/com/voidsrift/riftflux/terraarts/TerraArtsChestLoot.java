package com.voidsrift.riftflux.terraarts;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.loot.RiftFluxLootPools;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import terraWorld.terraArts.API.TAApi;
import terraWorld.terraArts.Common.Registry.ItemRegistry;

/**
 * Configurable loot sources for the repaired TerraArts/TerraMine chests.
 *
 * <p>Forge's {@link ChestGenHooks} tables are deliberately kept intact. A
 * selected Forge table is copied into a small per-generation array and any
 * configured entries for that same pool are appended to it. A custom-only
 * pool can be selected with the {@code custom:} prefix and uses the configured
 * custom-roll count. This keeps the old dungeon loot behaviour as the default
 * while allowing servers to replace it without mutating global Forge tables.</p>
 */
public final class TerraArtsChestLoot {
    private static final int TIER_COUNT = 5;
    private static final String DEFAULT_FORGE_POOL = "dungeonChest";
    private static final String[] TIER_NAMES = {
            "iron", "gold", "diamond", "gemstone", "darkness"
    };
    /* Forge 1.7.10's common chest-hook names. Explicit forge:<name> selectors
       also accept mod-defined ChestGenHooks names that are not in this list. */
    private static final String[] FORGE_POOL_NAMES = {
            "dungeonChest",
            "mineshaftCorridor",
            "pyramidDesertChest",
            "pyramidJungleChest",
            "strongholdCorridor",
            "strongholdCrossing",
            "strongholdLibrary",
            "villageBlacksmith",
            "bonusChest",
            "netherFortress"
    };

    private static volatile ConfiguredLoot configured;
    private static String[] resolvedPoolSelections;
    private static String[] resolvedPoolEntries;
    private static String[] resolvedTierItems;
    private static int resolvedCustomRolls = Integer.MIN_VALUE;
    private static boolean resolvedGuaranteeTierItem;

    private TerraArtsChestLoot() {
    }

    /** Populates the non-artifact portion of a generated chest. */
    public static void populate(Random random, IInventory inventory, int rarity) {
        if (random == null || inventory == null) {
            return;
        }
        ConfiguredLoot table = getConfigured();
        int tier = clampTier(rarity);
        PoolChoice choice = choose(table.poolChoices[tier], random);
        if (choice == null) {
            return;
        }

        WeightedRandomChestContent[] contents;
        int rolls;
        if (choice.forgePool) {
            ChestGenHooks forgePool = ChestGenHooks.getInfo(choice.id);
            WeightedRandomChestContent[] forgeEntries = forgePool == null
                    ? null : forgePool.getItems(random);
            WeightedRandomChestContent[] customEntries = table.customEntries.get(normalizePoolId(choice.id));
            contents = append(forgeEntries, customEntries);
            rolls = forgePool == null ? table.customRolls : forgePool.getCount(random);
        } else {
            contents = table.customEntries.get(normalizePoolId(choice.id));
            rolls = table.customRolls;
        }

        if (contents != null && contents.length > 0 && rolls > 0) {
            WeightedRandomChestContent.generateChestContents(random, contents, inventory, rolls);
        }
    }

    /** Returns one configured/default TerraArts artifact for the lock tier. */
    public static ItemStack chooseTerraArtsItem(Random random, int rarity) {
        if (random == null) {
            return null;
        }
        ConfiguredLoot table = getConfigured();
        ItemStack[] choices = table.tierItems[clampTier(rarity)];
        if (choices == null || choices.length == 0) {
            return null;
        }
        return choices[random.nextInt(choices.length)].copy();
    }

    /** Whether the configured tier artifact should occupy the guaranteed slot. */
    public static boolean guaranteesTierItem() {
        return getConfigured().guaranteeTierItem;
    }

    private static ConfiguredLoot getConfigured() {
        String[] selections = ModConfig.terraArtsChestLootPoolSelections;
        String[] entries = ModConfig.terraArtsChestLootPoolEntries;
        String[] tierItems = ModConfig.terraArtsChestTerraArtsItemsByTier;
        int customRolls = Math.max(0, ModConfig.terraArtsChestCustomLootRolls);
        boolean guarantee = ModConfig.terraArtsChestGuaranteeTerraArtsItem;
        ConfiguredLoot current = configured;
        if (current != null
                && resolvedPoolSelections == selections
                && resolvedPoolEntries == entries
                && resolvedTierItems == tierItems
                && resolvedCustomRolls == customRolls
                && resolvedGuaranteeTierItem == guarantee) {
            return current;
        }

        synchronized (TerraArtsChestLoot.class) {
            current = configured;
            if (current != null
                    && resolvedPoolSelections == selections
                    && resolvedPoolEntries == entries
                    && resolvedTierItems == tierItems
                    && resolvedCustomRolls == customRolls
                    && resolvedGuaranteeTierItem == guarantee) {
                return current;
            }
            ConfiguredLoot rebuilt = parse(selections, entries, tierItems, customRolls, guarantee);
            resolvedPoolSelections = selections;
            resolvedPoolEntries = entries;
            resolvedTierItems = tierItems;
            resolvedCustomRolls = customRolls;
            resolvedGuaranteeTierItem = guarantee;
            configured = rebuilt;
            return rebuilt;
        }
    }

    private static ConfiguredLoot parse(
            String[] selectionDefinitions,
            String[] entryDefinitions,
            String[] tierItemDefinitions,
            int customRolls,
            boolean guaranteeTierItem) {
        PoolChoice[][] poolChoices = new PoolChoice[TIER_COUNT][];
        if (selectionDefinitions != null) {
            for (String definition : selectionDefinitions) {
                parsePoolSelection(definition, poolChoices);
            }
        }
        for (int tier = 0; tier < TIER_COUNT; tier++) {
            if (poolChoices[tier] == null) {
                poolChoices[tier] = new PoolChoice[]{new PoolChoice(DEFAULT_FORGE_POOL, true, 1)};
            }
        }

        Map<String, List<WeightedRandomChestContent>> parsedEntries =
                new Object2ObjectOpenHashMap<String, List<WeightedRandomChestContent>>();
        if (entryDefinitions != null) {
            for (String definition : entryDefinitions) {
                parsePoolEntry(definition, parsedEntries);
            }
        }
        appendUniversalCustomEntries(poolChoices, parsedEntries);
        Map<String, WeightedRandomChestContent[]> customEntries =
                new Object2ObjectOpenHashMap<String, WeightedRandomChestContent[]>();
        for (Map.Entry<String, List<WeightedRandomChestContent>> entry : parsedEntries.entrySet()) {
            List<WeightedRandomChestContent> values = entry.getValue();
            customEntries.put(
                    entry.getKey(),
                    values.toArray(new WeightedRandomChestContent[values.size()]));
        }

        ItemStack[][] tierItems = parseTierItems(tierItemDefinitions);
        return new ConfiguredLoot(poolChoices, tierItems, customEntries, customRolls, guaranteeTierItem);
    }

    private static void appendUniversalCustomEntries(
            PoolChoice[][] poolChoices,
            Map<String, List<WeightedRandomChestContent>> target) {
        Set<String> appendedPools = new ObjectOpenHashSet<String>();
        for (PoolChoice[] choices : poolChoices) {
            if (choices == null) {
                continue;
            }
            for (PoolChoice choice : choices) {
                if (choice == null || choice.forgePool) {
                    continue;
                }
                String pool = normalizePoolId(choice.id);
                if (!appendedPools.add(pool)) {
                    continue;
                }
                WeightedRandomChestContent[] entries =
                        RiftFluxLootPools.getCustomEntriesForPool(pool);
                if (entries.length == 0) {
                    continue;
                }
                List<WeightedRandomChestContent> poolEntries = target.get(pool);
                if (poolEntries == null) {
                    poolEntries = new ArrayList<WeightedRandomChestContent>();
                    target.put(pool, poolEntries);
                }
                for (WeightedRandomChestContent entry : entries) {
                    if (entry != null) {
                        poolEntries.add(entry);
                    }
                }
            }
        }
    }

    private static void parsePoolSelection(String definition, PoolChoice[][] target) {
        if (definition == null || definition.trim().isEmpty()) {
            return;
        }
        String[] fields = definition.split("\\|", -1);
        if (fields.length < 2) {
            warn(definition, "expected tier|pool[,pool...]");
            return;
        }
        int tier = parseTier(fields[0]);
        if (tier < 0) {
            warn(definition, "unknown chest tier");
            return;
        }
        String sourceList = fields[1].trim();
        if (sourceList.isEmpty()) {
            warn(definition, "pool list is empty");
            return;
        }
        if (containsNone(sourceList)) {
            target[tier] = new PoolChoice[0];
            return;
        }

        ArrayList<PoolChoice> choices = new ArrayList<PoolChoice>();
        String[] sources = sourceList.split("[,;\\s]+");
        for (String source : sources) {
            if (source == null || source.trim().isEmpty()) {
                continue;
            }
            String token = source.trim();
            int weight = 1;
            int weightSeparator = token.lastIndexOf('@');
            if (weightSeparator > 0 && weightSeparator < token.length() - 1) {
                try {
                    weight = Integer.parseInt(token.substring(weightSeparator + 1).trim());
                    token = token.substring(0, weightSeparator).trim();
                } catch (NumberFormatException ignored) {
                    warn(definition, "invalid pool selection weight");
                    continue;
                }
            }
            if (weight <= 0 || token.isEmpty()) {
                continue;
            }

            boolean forceForge = startsWithIgnoreCase(token, "forge:");
            boolean forceCustom = startsWithIgnoreCase(token, "custom:");
            if (forceForge || forceCustom) {
                token = token.substring(token.indexOf(':') + 1).trim();
            }
            if (token.isEmpty()) {
                continue;
            }

            String forgeName = canonicalForgePool(token);
            if (forceForge) {
                choices.add(new PoolChoice(forgeName == null ? token : forgeName, true, weight));
            } else if (forceCustom || forgeName == null) {
                choices.add(new PoolChoice(normalizePoolId(token), false, weight));
            } else {
                choices.add(new PoolChoice(forgeName, true, weight));
            }
        }
        if (!choices.isEmpty()) {
            target[tier] = choices.toArray(new PoolChoice[choices.size()]);
        } else {
            warn(definition, "no valid loot pools");
        }
    }

    private static void parsePoolEntry(
            String definition,
            Map<String, List<WeightedRandomChestContent>> target) {
        if (definition == null || definition.trim().isEmpty()) {
            return;
        }
        String[] fields = definition.split("\\|", -1);
        if (fields.length < 2 || fields.length > 5) {
            warn(definition, "expected pool|item[@metadata]|weight|minCount|maxCount");
            return;
        }
        String poolName = fields[0].trim();
        if (startsWithIgnoreCase(poolName, "custom:")
                || startsWithIgnoreCase(poolName, "forge:")) {
            poolName = poolName.substring(poolName.indexOf(':') + 1).trim();
        }
        String pool = normalizePoolId(poolName);
        if (pool.isEmpty()) {
            warn(definition, "pool id is empty");
            return;
        }
        int weight = parsePositiveInt(fields.length > 2 ? fields[2] : null, 1);
        int minimum = parsePositiveInt(fields.length > 3 ? fields[3] : null, 1);
        int maximum = parsePositiveInt(fields.length > 4 ? fields[4] : null, minimum);
        if (weight <= 0 || minimum <= 0 || maximum < minimum || maximum > 64) {
            warn(definition, "weight/counts must be positive and maxCount must be between minCount and 64");
            return;
        }

        ItemSelector item = resolveItem(fields[1]);
        if (item == null) {
            warn(definition, "item was not found: " + fields[1]);
            return;
        }
        List<WeightedRandomChestContent> poolEntries = target.get(pool);
        if (poolEntries == null) {
            poolEntries = new ArrayList<WeightedRandomChestContent>();
            target.put(pool, poolEntries);
        }
        poolEntries.add(new WeightedRandomChestContent(
                new ItemStack(item.item, 1, item.metadata), minimum, maximum, weight));
    }

    private static ItemStack[][] parseTierItems(String[] definitions) {
        ItemStack[][] defaults = defaultTierItems();
        ItemStack[][] result = new ItemStack[TIER_COUNT][];
        boolean[] configuredTiers = new boolean[TIER_COUNT];
        if (definitions != null) {
            for (String definition : definitions) {
                if (definition == null || definition.trim().isEmpty()) {
                    continue;
                }
                String[] fields = definition.split("\\|", -1);
                if (fields.length < 2) {
                    warn(definition, "expected tier|item[,item...] (use none to disable a tier)");
                    continue;
                }
                int tier = parseTier(fields[0]);
                if (tier < 0) {
                    warn(definition, "unknown chest tier");
                    continue;
                }
                configuredTiers[tier] = true;
                String itemList = fields[1].trim();
                if (itemList.isEmpty() || containsNone(itemList)) {
                    result[tier] = new ItemStack[0];
                    continue;
                }
                ArrayList<ItemStack> items = new ArrayList<ItemStack>();
                String[] itemTokens = itemList.split("[,;\\s]+");
                for (String token : itemTokens) {
                    if (token == null || token.trim().isEmpty()) {
                        continue;
                    }
                    ItemSelector selector = resolveItem(token.trim());
                    if (selector != null) {
                        items.add(new ItemStack(selector.item, 1, selector.metadata));
                    } else {
                        warn(definition, "tier item was not found: " + token);
                    }
                }
                if (!items.isEmpty()) {
                    result[tier] = items.toArray(new ItemStack[items.size()]);
                } else {
                    // A typo should not silently delete the original TerraArts
                    // reward table; use the built-in list unless "none" was
                    // explicitly requested.
                    result[tier] = defaults[tier];
                }
            }
        }
        for (int tier = 0; tier < TIER_COUNT; tier++) {
            if (!configuredTiers[tier]) {
                result[tier] = defaults[tier];
            }
            if (result[tier] == null) {
                result[tier] = new ItemStack[0];
            }
        }
        return result;
    }

    private static ItemStack[][] defaultTierItems() {
        ItemStack[][] defaults = new ItemStack[TIER_COUNT][];
        for (int tier = 0; tier < TIER_COUNT; tier++) {
            List<Item> artifacts = TAApi.rarityLists[tier];
            if (artifacts == null || artifacts.isEmpty()) {
                defaults[tier] = new ItemStack[0];
                continue;
            }
            ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
            for (Item artifact : artifacts) {
                if (artifact != null) {
                    stacks.add(new ItemStack(artifact, 1, 0));
                }
            }
            defaults[tier] = stacks.toArray(new ItemStack[stacks.size()]);
        }
        return defaults;
    }

    private static ItemSelector resolveItem(String rawValue) {
        if (rawValue == null) {
            return null;
        }
        String value = rawValue.trim();
        if (value.isEmpty()) {
            return null;
        }
        int metadata = 0;
        int metadataSeparator = value.lastIndexOf('@');
        if (metadataSeparator > 0 && metadataSeparator < value.length() - 1) {
            try {
                metadata = Integer.parseInt(value.substring(metadataSeparator + 1).trim());
                value = value.substring(0, metadataSeparator).trim();
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        if (metadata < 0 || metadata >  Short.MAX_VALUE) {
            return null;
        }

        String lookup = value;
        if (startsWithIgnoreCase(lookup, "terraarts:")) {
            lookup = lookup.substring(lookup.indexOf(':') + 1).trim();
        }
        Item item = ItemRegistry.getByRegistryName(lookup);
        if (item == null && ("key".equalsIgnoreCase(lookup) || "ta.key".equalsIgnoreCase(lookup))) {
            item = ItemRegistry.key;
        }
        if (item == null) {
            Object registryObject = Item.itemRegistry.getObject(value);
            if (registryObject instanceof Item) {
                item = (Item) registryObject;
            }
        }
        if (item == null) {
            String[] split = value.split(":", 2);
            if (split.length == 2) {
                item = GameRegistry.findItem(split[0], split[1]);
            }
        }
        return item == null ? null : new ItemSelector(item, metadata);
    }

    private static PoolChoice choose(PoolChoice[] choices, Random random) {
        if (choices == null || choices.length == 0) {
            return null;
        }
        long totalWeight = 0L;
        for (PoolChoice choice : choices) {
            totalWeight += choice.weight;
        }
        if (totalWeight <= 0L) {
            return null;
        }
        long roll = (long)(random.nextDouble() * totalWeight);
        for (PoolChoice choice : choices) {
            if (roll < choice.weight) {
                return choice;
            }
            roll -= choice.weight;
        }
        return choices[choices.length - 1];
    }

    private static WeightedRandomChestContent[] append(
            WeightedRandomChestContent[] first,
            WeightedRandomChestContent[] second) {
        int firstLength = first == null ? 0 : first.length;
        int secondLength = second == null ? 0 : second.length;
        if (firstLength == 0) {
            return second;
        }
        if (secondLength == 0) {
            return first;
        }
        WeightedRandomChestContent[] combined = Arrays.copyOf(
                first, firstLength + secondLength);
        System.arraycopy(second, 0, combined, firstLength, secondLength);
        return combined;
    }

    private static String canonicalForgePool(String value) {
        for (String known : FORGE_POOL_NAMES) {
            if (known.equalsIgnoreCase(value)) {
                return known;
            }
        }
        return null;
    }

    private static int parseTier(String value) {
        if (value == null) {
            return -1;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (int tier = 0; tier < TIER_COUNT; tier++) {
            if (TIER_NAMES[tier].equals(normalized)) {
                return tier;
            }
        }
        if ("good".equals(normalized)) return 0;
        if ("rare".equals(normalized)) return 1;
        if ("unique".equals(normalized)) return 2;
        if ("legendary".equals(normalized)) return 3;
        if ("ultimate".equals(normalized)) return 4;
        try {
            int numeric = Integer.parseInt(normalized);
            return numeric >= 0 && numeric < TIER_COUNT ? numeric : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static int clampTier(int rarity) {
        return rarity < 0 ? 0 : rarity >= TIER_COUNT ? TIER_COUNT - 1 : rarity;
    }

    private static int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean containsNone(String value) {
        String[] tokens = value.split("[,;\\s]+");
        for (String token : tokens) {
            if ("none".equalsIgnoreCase(token.trim())
                    || "disabled".equalsIgnoreCase(token.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean startsWithIgnoreCase(String value, String prefix) {
        return value != null && prefix != null && value.regionMatches(
                true, 0, prefix, 0, prefix.length());
    }

    private static String normalizePoolId(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static void warn(String definition, String reason) {
        FMLLog.warning("[RiftFlux] Ignoring TerraArts chest loot entry '%s': %s.", definition, reason);
    }

    private static final class ConfiguredLoot {
        private final PoolChoice[][] poolChoices;
        private final ItemStack[][] tierItems;
        private final Map<String, WeightedRandomChestContent[]> customEntries;
        private final int customRolls;
        private final boolean guaranteeTierItem;

        private ConfiguredLoot(
                PoolChoice[][] poolChoices,
                ItemStack[][] tierItems,
                Map<String, WeightedRandomChestContent[]> customEntries,
                int customRolls,
                boolean guaranteeTierItem) {
            this.poolChoices = poolChoices;
            this.tierItems = tierItems;
            this.customEntries = customEntries;
            this.customRolls = customRolls;
            this.guaranteeTierItem = guaranteeTierItem;
        }
    }

    private static final class PoolChoice {
        private final String id;
        private final boolean forgePool;
        private final int weight;

        private PoolChoice(String id, boolean forgePool, int weight) {
            this.id = id;
            this.forgePool = forgePool;
            this.weight = weight;
        }
    }

    private static final class ItemSelector {
        private final Item item;
        private final int metadata;

        private ItemSelector(Item item, int metadata) {
            this.item = item;
            this.metadata = metadata;
        }
    }
}
