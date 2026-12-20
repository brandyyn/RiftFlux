package com.voidsrift.riftflux.loot;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import com.voidsrift.riftflux.inventorypets.InventoryPetsContent;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.voidsrift.riftflux.ModConfig;

/**
 * Registers RiftFlux's configurable weighted loot entries after every module
 * has finished registering its items.
 *
 * <p>Forge chest hooks use one weighted entry for one concrete metadata value.
 * Metadata lists and ranges therefore expand into separate entries while
 * keeping the configured weight and count range for every variant.</p>
 */
public final class RiftFluxLootPools {
    private static final int MAX_METADATA = Short.MAX_VALUE;

    private static Map<String, List<WeightedRandomChestContent>> customEntriesByPool =
            Collections.emptyMap();
    private static boolean registered;

    private RiftFluxLootPools() {
    }

    /** Registers all non-custom entries once, after item registration is complete. */
    public static synchronized void register() {
        if (registered) {
            return;
        }

        Map<String, List<WeightedRandomChestContent>> customEntries =
                new Object2ObjectLinkedOpenHashMap<String, List<WeightedRandomChestContent>>();
        String[] definitions = ModConfig.riftFluxLootEntries;
        if (definitions != null) {
            for (String definition : definitions) {
                parseDefinition(definition, customEntries);
            }
        }
        registerInventoryPetsDungeonLoot();

        Map<String, List<WeightedRandomChestContent>> immutableCopy =
                new Object2ObjectLinkedOpenHashMap<String, List<WeightedRandomChestContent>>();
        for (Map.Entry<String, List<WeightedRandomChestContent>> entry : customEntries.entrySet()) {
            immutableCopy.put(
                    entry.getKey(),
                    Collections.unmodifiableList(new ArrayList<WeightedRandomChestContent>(entry.getValue())));
        }
        customEntriesByPool = Collections.unmodifiableMap(immutableCopy);
        registered = true;
    }

    /**
     * Returns entries explicitly targeted at a {@code custom:} pool.
     * TerraArts uses this for custom-only chest pools.
     */
    public static WeightedRandomChestContent[] getCustomEntriesForPool(String poolName) {
        register();
        String key = normalizePoolKey(poolName);
        List<WeightedRandomChestContent> entries = customEntriesByPool.get(key);
        if (entries == null || entries.isEmpty()) {
            return new WeightedRandomChestContent[0];
        }
        return entries.toArray(new WeightedRandomChestContent[entries.size()]);
    }

    private static void parseDefinition(
            String definition,
            Map<String, List<WeightedRandomChestContent>> customEntries) {
        if (definition == null || definition.trim().isEmpty()) {
            return;
        }

        String[] fields = definition.split("\\|", -1);
        if (fields.length < 2 || fields.length > 5) {
            warn(definition, "expected pool|item[@metadata]|rarity|minAmount|maxAmount");
            return;
        }

        PoolTarget target = parsePool(fields[0]);
        if (target == null) {
            warn(definition, "pool id is empty");
            return;
        }

        int rarity = parsePositiveInt(fields.length > 2 ? fields[2] : null, 1);
        int minimum = parsePositiveInt(fields.length > 3 ? fields[3] : null, 1);
        int maximum = parsePositiveInt(fields.length > 4 ? fields[4] : null, minimum);
        if (rarity <= 0 || minimum <= 0 || maximum < minimum || maximum > 64) {
            warn(definition, "rarity/counts must be positive and maxAmount must be between minAmount and 64");
            return;
        }

        Item item = resolveItem(fields[1]);
        if (item == null) {
            warn(definition, "item was not found: " + fields[1]);
            return;
        }

        int[] metadata = parseMetadata(fields[1], definition);
        if (metadata == null || metadata.length == 0) {
            return;
        }

        List<WeightedRandomChestContent> entries = null;
        if (!target.registerWithForge) {
            entries = customEntries.get(target.key);
            if (entries == null) {
                entries = new ArrayList<WeightedRandomChestContent>();
                customEntries.put(target.key, entries);
            }
        }

        for (int value : metadata) {
            WeightedRandomChestContent entry = new WeightedRandomChestContent(
                    new ItemStack(item, 1, value), minimum, maximum, rarity);
            if (target.registerWithForge) {
                ChestGenHooks.getInfo(target.name).addItem(entry);
            } else {
                entries.add(entry);
            }
        }
    }

    private static void registerInventoryPetsDungeonLoot() {
        if (!ModConfig.enableInventoryPetsModule
                || ModConfig.inventoryPetsDungeonLootChance <= 0
                || InventoryPetsContent.getDungeonLootItems().length == 0) {
            return;
        }
        ChestGenHooks.getInfo(ChestGenHooks.DUNGEON_CHEST)
                .addItem(new InventoryPetsDungeonLootEntry(1));
    }

    private static PoolTarget parsePool(String rawPool) {
        if (rawPool == null) {
            return null;
        }

        String pool = rawPool.trim();
        if (pool.isEmpty()) {
            return null;
        }

        boolean custom = startsWithIgnoreCase(pool, "custom:");
        if (custom || startsWithIgnoreCase(pool, "forge:")) {
            pool = pool.substring(pool.indexOf(':') + 1).trim();
        }
        if (pool.isEmpty() || "none".equalsIgnoreCase(pool)) {
            return null;
        }

        String canonical = canonicalPoolName(pool);
        return new PoolTarget(canonical, normalizePoolKey(canonical), !custom);
    }

    private static String canonicalPoolName(String value) {
        if (value.equalsIgnoreCase("dungeon") || value.equalsIgnoreCase("dungeonChest")) {
            return ChestGenHooks.DUNGEON_CHEST;
        }
        if (value.equalsIgnoreCase("mineshaft") || value.equalsIgnoreCase("mineshaftCorridor")) {
            return ChestGenHooks.MINESHAFT_CORRIDOR;
        }
        if (value.equalsIgnoreCase("pyramidDesert") || value.equalsIgnoreCase("pyramidDesertyChest")) {
            return ChestGenHooks.PYRAMID_DESERT_CHEST;
        }
        if (value.equalsIgnoreCase("pyramidJungle") || value.equalsIgnoreCase("pyramidJungleChest")) {
            return ChestGenHooks.PYRAMID_JUNGLE_CHEST;
        }
        if (value.equalsIgnoreCase("strongholdCorridor")) {
            return ChestGenHooks.STRONGHOLD_CORRIDOR;
        }
        if (value.equalsIgnoreCase("strongholdCrossing")) {
            return ChestGenHooks.STRONGHOLD_CROSSING;
        }
        if (value.equalsIgnoreCase("strongholdLibrary")) {
            return ChestGenHooks.STRONGHOLD_LIBRARY;
        }
        if (value.equalsIgnoreCase("village") || value.equalsIgnoreCase("villageBlacksmith")) {
            return ChestGenHooks.VILLAGE_BLACKSMITH;
        }
        if (value.equalsIgnoreCase("bonus") || value.equalsIgnoreCase("bonusChest")) {
            return ChestGenHooks.BONUS_CHEST;
        }
        if (value.equalsIgnoreCase("netherFortress")) {
            return "netherFortress";
        }
        return value;
    }

    private static int[] parseMetadata(String rawItem, String definition) {
        if (rawItem == null) {
            return null;
        }

        int separator = com.voidsrift.riftflux.util.ConfigItemId.metadataSeparator(rawItem);
        if (separator < 0) {
            return new int[]{0};
        }
        if (separator == rawItem.length() - 1) {
            warn(definition, "metadata is empty");
            return null;
        }

        String metadataText = rawItem.substring(separator + 1).trim();
        if (metadataText.isEmpty() || "*".equals(metadataText)) {
            warn(definition, "metadata must be an integer, list, or inclusive range; wildcard is not supported");
            return null;
        }

        IntLinkedOpenHashSet values = new IntLinkedOpenHashSet();
        String[] tokens = metadataText.split("[,;\\s]+");
        for (String token : tokens) {
            if (token == null || token.trim().isEmpty()) {
                continue;
            }
            String value = token.trim();
            int rangeSeparator = value.indexOf('-');
            if (rangeSeparator > 0 && rangeSeparator < value.length() - 1) {
                String firstText = value.substring(0, rangeSeparator).trim();
                String lastText = value.substring(rangeSeparator + 1).trim();
                if (!isInteger(firstText) || !isInteger(lastText)) {
                    warn(definition, "invalid metadata range: " + value);
                    return null;
                }
                int first = parseInt(firstText, -1);
                int last = parseInt(lastText, -1);
                if (first < 0 || last < first || last > MAX_METADATA) {
                    warn(definition, "metadata range is outside 0-" + MAX_METADATA + ": " + value);
                    return null;
                }
                for (int metadata = first; metadata <= last; metadata++) {
                    values.add(metadata);
                }
            } else {
                if (!isInteger(value)) {
                    warn(definition, "invalid metadata: " + value);
                    return null;
                }
                int metadata = parseInt(value, -1);
                if (metadata < 0 || metadata > MAX_METADATA) {
                    warn(definition, "metadata is outside 0-" + MAX_METADATA + ": " + value);
                    return null;
                }
                values.add(metadata);
            }
        }

        if (values.isEmpty()) {
            warn(definition, "metadata list is empty");
            return null;
        }

        int[] result = new int[values.size()];
        IntIterator iterator = values.iterator();
        int index = 0;
        while (iterator.hasNext()) {
            result[index++] = iterator.nextInt();
        }
        return result;
    }

    private static Item resolveItem(String rawItem) {
        if (rawItem == null) {
            return null;
        }

        String value = rawItem.trim();
        int separator = com.voidsrift.riftflux.util.ConfigItemId.metadataSeparator(value);
        if (separator >= 0) {
            value = value.substring(0, separator).trim();
        }
        if (value.isEmpty()) {
            return null;
        }

        Object direct = Item.itemRegistry.getObject(value);
        if (direct instanceof Item) {
            return (Item) direct;
        }

        String[] split = value.split(":", 2);
        if (split.length == 2) {
            Item item = findItem(split[0], split[1]);
            if (item != null) {
                return item;
            }
            return findItem(split[0], alternateItemName(split[1]));
        }

        Item vanillaItem = findItem("minecraft", value);
        if (vanillaItem != null) {
            return vanillaItem;
        }
        return findItem("minecraft", alternateItemName(value));
    }

    private static Item findItem(String modId, String itemName) {
        if (modId == null || itemName == null || itemName.trim().isEmpty()) {
            return null;
        }

        Item item = GameRegistry.findItem(modId.toLowerCase(Locale.ROOT), itemName);
        if (item != null) {
            return item;
        }

        Block block = GameRegistry.findBlock(modId.toLowerCase(Locale.ROOT), itemName);
        return block == null ? null : Item.getItemFromBlock(block);
    }

    private static String alternateItemName(String itemName) {
        if (itemName.startsWith("item.")) {
            return itemName.substring("item.".length());
        }
        return "item." + itemName;
    }

    private static int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            int parsed = Integer.parseInt(raw.trim());
            return parsed > 0 ? parsed : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean isInteger(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static String normalizePoolKey(String poolName) {
        if (poolName == null) {
            return "";
        }
        String value = poolName.trim();
        if (startsWithIgnoreCase(value, "custom:") || startsWithIgnoreCase(value, "forge:")) {
            value = value.substring(value.indexOf(':') + 1).trim();
        }
        return canonicalPoolName(value).toLowerCase(Locale.ROOT);
    }

    private static boolean startsWithIgnoreCase(String value, String prefix) {
        return value.length() >= prefix.length()
                && value.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private static void warn(String definition, String reason) {
        FMLLog.warning("[RiftFlux] Ignoring invalid universal loot entry (%s): %s", definition, reason);
    }

    private static final class PoolTarget {
        private final String name;
        private final String key;
        private final boolean registerWithForge;

        private PoolTarget(String name, String key, boolean registerWithForge) {
            this.name = name;
            this.key = key;
            this.registerWithForge = registerWithForge;
        }
    }
}
