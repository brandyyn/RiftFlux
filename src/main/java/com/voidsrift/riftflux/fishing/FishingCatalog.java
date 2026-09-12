package com.voidsrift.riftflux.fishing;

import java.util.ArrayList;
import java.util.Random;
import cpw.mods.fml.common.FMLLog;
import net.minecraft.util.EnumChatFormatting;

/** Parsed fish registry used by server rolls and item names. */
public final class FishingCatalog {
    private static final String ALTERNATE_TEXTURE_PREFIX = "classic_";
    private static FishingCatch[] catches = new FishingCatch[0];
    private static int[] catchWeights = new int[0];
    private static RarityColor[] rarityColors = new RarityColor[0];
    private static int totalWeight;

    private FishingCatalog() {
    }

    public static void configure(String[] definitions) {
        configure(definitions, null);
    }

    public static void configure(String[] definitions, String[] rarityColorDefinitions) {
        rarityColors = parseRarityColors(rarityColorDefinitions);
        ArrayList<FishingCatch> parsed = new ArrayList<FishingCatch>();
        addDefinitions(parsed, definitions);
        addAutomaticAlternateTextures(parsed);
        if (parsed.isEmpty()) {
            parsed.add(new FishingCatch("balloon_fish"));
        }

        catches = parsed.toArray(new FishingCatch[parsed.size()]);
        catchWeights = new int[catches.length];
        totalWeight = 0;
        for (int index = 0; index < catches.length; index++) {
            int weight = resolveWeight(catches[index]);
            catchWeights[index] = weight;
            if (Integer.MAX_VALUE - totalWeight < weight) {
                totalWeight = Integer.MAX_VALUE;
                break;
            }
            totalWeight += weight;
        }
    }

    private static void addDefinitions(ArrayList<FishingCatch> parsed, String[] definitions) {
        if (definitions == null) {
            return;
        }
        for (String definition : definitions) {
            FishingCatch entry = FishingCatch.parse(definition);
            if (entry != null) {
                parsed.add(entry);
            }
        }
    }

    /** Alternate sprites are hidden implementation entries, not a second user-facing table. */
    private static void addAutomaticAlternateTextures(ArrayList<FishingCatch> parsed) {
        int baseCount = parsed.size();
        for (int index = 0; index < baseCount; index++) {
            FishingCatch base = parsed.get(index);
            String alternateId = ALTERNATE_TEXTURE_PREFIX + base.id;
            if (!base.id.startsWith(ALTERNATE_TEXTURE_PREFIX) && !containsId(parsed, alternateId)) {
                parsed.add(new FishingCatch(alternateId, base.rarity, base.lootWeight));
            }
        }
    }

    private static boolean containsId(ArrayList<FishingCatch> parsed, String id) {
        for (FishingCatch entry : parsed) {
            if (entry.id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static RarityColor[] parseRarityColors(String[] definitions) {
        ArrayList<RarityColor> parsed = new ArrayList<RarityColor>();
        if (definitions != null) {
            for (String definition : definitions) {
                if (definition == null || definition.trim().isEmpty()) {
                    continue;
                }
                String[] fields = definition.split("\\|", -1);
                if (fields.length < 2) {
                    FMLLog.warning("[RiftFlux] Ignoring invalid fishing rarity color: %s", definition);
                    continue;
                }
                String rarity = FishingCatch.normalizeRarity(fields[0]);
                EnumChatFormatting color = parseColor(fields[1]);
                if (color == null) {
                    FMLLog.warning("[RiftFlux] Ignoring invalid fishing rarity color: %s", definition);
                    continue;
                }
                if (containsRarity(parsed, rarity)) {
                    continue;
                }
                parsed.add(new RarityColor(rarity, color));
            }
        }
        if (parsed.isEmpty()) {
            parsed.add(new RarityColor("common", EnumChatFormatting.WHITE));
        }
        return parsed.toArray(new RarityColor[parsed.size()]);
    }

    private static EnumChatFormatting parseColor(String value) {
        String normalized = FishingCatch.normalizeRarity(value);
        if ("black".equals(normalized)) return EnumChatFormatting.BLACK;
        if ("dark_blue".equals(normalized)) return EnumChatFormatting.DARK_BLUE;
        if ("dark_green".equals(normalized)) return EnumChatFormatting.DARK_GREEN;
        if ("dark_aqua".equals(normalized)) return EnumChatFormatting.DARK_AQUA;
        if ("dark_red".equals(normalized)) return EnumChatFormatting.DARK_RED;
        if ("dark_purple".equals(normalized)) return EnumChatFormatting.DARK_PURPLE;
        if ("gold".equals(normalized)) return EnumChatFormatting.GOLD;
        if ("gray".equals(normalized)) return EnumChatFormatting.GRAY;
        if ("dark_gray".equals(normalized)) return EnumChatFormatting.DARK_GRAY;
        if ("blue".equals(normalized)) return EnumChatFormatting.BLUE;
        if ("green".equals(normalized)) return EnumChatFormatting.GREEN;
        if ("aqua".equals(normalized)) return EnumChatFormatting.AQUA;
        if ("red".equals(normalized)) return EnumChatFormatting.RED;
        if ("light_purple".equals(normalized)) return EnumChatFormatting.LIGHT_PURPLE;
        if ("yellow".equals(normalized)) return EnumChatFormatting.YELLOW;
        if ("white".equals(normalized)) return EnumChatFormatting.WHITE;
        return null;
    }

    private static boolean containsRarity(ArrayList<RarityColor> definitions, String rarity) {
        for (RarityColor definition : definitions) {
            if (definition.name.equals(rarity)) {
                return true;
            }
        }
        return false;
    }

    private static EnumChatFormatting resolveRarityColor(String rarity) {
        for (RarityColor definition : rarityColors) {
            if (definition.name.equals(rarity)) {
                return definition.color;
            }
        }
        return EnumChatFormatting.WHITE;
    }

    private static int resolveWeight(FishingCatch fish) {
        return fish.lootWeight >= 0 ? fish.lootWeight : 1;
    }

    public static int size() {
        return catches.length;
    }

    public static int getTotalWeight() {
        return totalWeight;
    }

    /** Each fish row owns its selection weight. Missing weights default to 1. */
    public static int getWeight(int index) {
        if (index < 0 || index >= catches.length) {
            return 0;
        }
        return catchWeights[index];
    }

    public static FishingCatch get(int index) {
        if (catches.length == 0) {
            return null;
        }
        if (index < 0 || index >= catches.length) {
            return catches[0];
        }
        return catches[index];
    }

    /** Returns the configured chat color for a fish rarity. */
    public static EnumChatFormatting getRarityColor(FishingCatch fish) {
        return fish == null ? EnumChatFormatting.WHITE : resolveRarityColor(fish.rarity);
    }

    /** Resolves a config-facing fish id without allocating during fishing ticks. */
    public static int indexOfId(String id) {
        if (id == null) {
            return -1;
        }
        for (int index = 0; index < catches.length; index++) {
            if (catches[index].id.equalsIgnoreCase(id.trim())) {
                return index;
            }
        }
        return -1;
    }

    public static FishingCatch choose(Random random) {
        return choose(random, -1);
    }

    public static FishingCatch choose(Random random, int excludedIndex) {
        if (catches.length == 0) {
            return null;
        }
        if (excludedIndex < 0 || excludedIndex >= catches.length || catches.length <= 1) {
            return chooseWeighted(random, totalWeight);
        }

        int availableWeight = totalWeight - catchWeights[excludedIndex];
        if (availableWeight <= 0) {
            return chooseWeighted(random, totalWeight);
        }
        int roll = random.nextInt(availableWeight);
        for (int index = 0; index < catches.length; index++) {
            if (index == excludedIndex) {
                continue;
            }
            FishingCatch entry = catches[index];
            if (roll < catchWeights[index]) {
                return entry;
            }
            roll -= catchWeights[index];
        }
        return catches[excludedIndex == catches.length - 1 ? catches.length - 2 : catches.length - 1];
    }

    public static int indexOf(FishingCatch fish) {
        if (fish == null) {
            return -1;
        }
        for (int index = 0; index < catches.length; index++) {
            if (catches[index] == fish) {
                return index;
            }
        }
        return -1;
    }

    private static FishingCatch chooseWeighted(Random random, int weightTotal) {
        if (weightTotal <= 0) {
            return null;
        }
        int roll = random.nextInt(weightTotal);
        for (int index = 0; index < catches.length; index++) {
            if (roll < catchWeights[index]) {
                return catches[index];
            }
            roll -= catchWeights[index];
        }
        return catches[catches.length - 1];
    }

    private static final class RarityColor {
        private final String name;
        private final EnumChatFormatting color;

        private RarityColor(String name, EnumChatFormatting color) {
            this.name = name;
            this.color = color;
        }
    }
}
