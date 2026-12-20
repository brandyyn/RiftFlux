package com.voidsrift.riftflux.fishing;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.FishingHooks;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Server-side weighted loot pools selected by dimension and the fluid/block under a shadow.
 * Legacy entries are strict pools. New add entries extend the normal catch pool, while strict
 * or replace entries select only the most-specific matching configured pool.
 */
public final class FishingLootPools {
    public static final String STANDARD_POOL_ID = "standard";
    private static final int FISH = 0;
    private static final int ITEM = 1;
    private static final int VANILLA = 2;
    private static final int ENTITY = 3;
    private static final int ADD = 0;
    private static final int STRICT = 1;
    private static final int ANY_DIMENSION = Integer.MIN_VALUE;

    private static final RollResult NO_MATCH = new RollResult(false, null);
    private static final RollResult HANDLED_EMPTY = new RollResult(true, null);
    private static Entry[] entries = new Entry[0];
    private static Map<String, String> poolDisplayKeys = new Object2ObjectOpenHashMap<String, String>();

    private FishingLootPools() {
    }

    public static void configure(String[] definitions) {
        configure(definitions, null);
    }

    public static void configure(String[] definitions, String[] poolNames) {
        Object2ObjectOpenHashMap<String, String> parsedPoolNames = new Object2ObjectOpenHashMap<String, String>();
        parsedPoolNames.put(STANDARD_POOL_ID, "riftflux.fishing.pool.standard");
        if (poolNames != null) {
            for (String definition : poolNames) {
                if (definition == null || definition.trim().isEmpty()) {
                    continue;
                }
                String[] fields = definition.split("\\|", -1);
                if (fields.length < 2) {
                    FMLLog.warning("[RiftFlux] Ignoring invalid fishing LootPoolNames entry: %s", definition);
                    continue;
                }
                String poolId = normalizePoolId(fields[0]);
                String languageKey = fields[1].trim();
                if (poolId.isEmpty() || languageKey.isEmpty()) {
                    FMLLog.warning("[RiftFlux] Ignoring invalid fishing LootPoolNames entry: %s", definition);
                    continue;
                }
                parsedPoolNames.put(poolId, languageKey);
            }
        }
        poolDisplayKeys = parsedPoolNames;

        ArrayList<Entry> parsed = new ArrayList<Entry>();
        if (definitions != null) {
            for (String definition : definitions) {
                Entry entry = Entry.parse(definition);
                if (entry != null) {
                    parsed.add(entry);
                }
            }
        }
        entries = parsed.toArray(new Entry[parsed.size()]);
    }

    public static String getPoolDisplayKey(String poolId) {
        String normalized = normalizePoolId(poolId);
        if (normalized.isEmpty()) {
            normalized = STANDARD_POOL_ID;
        }
        String key = poolDisplayKeys.get(normalized);
        return key == null ? "riftflux.fishing.pool." + normalized : key;
    }

    public static String normalizePoolId(String poolId) {
        return poolId == null ? "" : poolId.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Weight given to the rod's normal catches (RiftFlux fish and/or Forge
     * loot, per its loot mode) when add rows join them. Fixed at 100 so an add
     * row's weight reads directly against it: weight 100 is as likely as every
     * normal catch together, 150 is 60% of catches, 11 is about 10%.
     */
    public static final int NORMAL_CATCH_WEIGHT = 100;

    /**
     * Rolls a configured pool. A handled result means the caller must not fall back to the
     * rod's normal catches, even when the selected reward is null.
     *
     * Strict rows: every strict row matching this pool, dimension and liquid is
     * rolled together by weight, and nothing else can be caught. Add rows: each
     * matching add row is rolled against {@link #NORMAL_CATCH_WEIGHT}.
     */
    public static RollResult roll(
            World world,
            EntityPlayer player,
            FishingSpot spot,
            Random random,
            int excludedFishIndex,
            String poolId,
            FishingRodCompatibility.RodProfile.LootMode lootMode
    ) {
        if (world == null || player == null || spot == null || random == null || entries.length == 0) {
            return NO_MATCH;
        }

        String selectedPool = poolId == null || poolId.isEmpty() ? STANDARD_POOL_ID : poolId;

        double worldTime = world.getTotalWorldTime();
        int liquidX = spot.getWaterBlockX(worldTime);
        int liquidY = spot.getWaterBlockY(world, worldTime);
        int liquidZ = spot.getWaterBlockZ(worldTime);
        Block liquid = world.getBlock(liquidX, liquidY, liquidZ);
        int liquidMetadata = world.getBlockMetadata(liquidX, liquidY, liquidZ);
        Fluid fluid = FishingWaterRules.getFluid(world, liquidX, liquidY, liquidZ);
        int dimensionId = world.provider.dimensionId;
        int strictWeight = 0;
        int additiveWeight = 0;
        for (Entry entry : entries) {
            if (!entry.poolId.equals(selectedPool)
                    || !entry.matches(dimensionId, liquid, liquidMetadata, fluid)) {
                continue;
            }
            if (entry.mode == STRICT) {
                strictWeight = addWeight(strictWeight, entry.weight);
            } else {
                additiveWeight = addWeight(additiveWeight, entry.weight);
            }
        }

        if (strictWeight > 0) {
            return chooseEntry(player, random, STRICT, dimensionId, liquid, liquidMetadata, fluid,
                    selectedPool, random.nextInt(strictWeight));
        }
        if (additiveWeight <= 0) {
            return NO_MATCH;
        }

        int roll = random.nextInt(addWeight(NORMAL_CATCH_WEIGHT, additiveWeight));
        if (roll < NORMAL_CATCH_WEIGHT) {
            return new RollResult(true, createNormalCatch(player, random, excludedFishIndex, lootMode));
        }
        return chooseEntry(player, random, ADD, dimensionId, liquid, liquidMetadata, fluid,
                selectedPool, roll - NORMAL_CATCH_WEIGHT);
    }

    private static RollResult chooseEntry(
            EntityPlayer player,
            Random random,
            int mode,
            int dimensionId,
            Block liquid,
            int liquidMetadata,
            Fluid fluid,
            String poolId,
            int roll
    ) {
        for (Entry entry : entries) {
            if (entry.mode != mode || !entry.poolId.equals(poolId)
                    || !entry.matches(dimensionId, liquid, liquidMetadata, fluid)) {
                continue;
            }
            if (roll < entry.weight) {
                return entry.createResult(player, random);
            }
            roll -= entry.weight;
        }
        return HANDLED_EMPTY;
    }

    /** The rod's normal catch under its loot mode, used when add rows lose their roll. */
    private static ItemStack createNormalCatch(
            EntityPlayer player,
            Random random,
            int excludedFishIndex,
            FishingRodCompatibility.RodProfile.LootMode lootMode
    ) {
        if (lootMode == FishingRodCompatibility.RodProfile.LootMode.CATALOG) {
            return createCatalogReward(random, excludedFishIndex);
        }
        if (lootMode == FishingRodCompatibility.RodProfile.LootMode.FORGE
                || random.nextFloat() * 100.0F < ModConfig.fishingVanillaLootChancePercent) {
            return createVanillaReward(player, random);
        }
        return createCatalogReward(random, excludedFishIndex);
    }

    private static ItemStack createCatalogReward(Random random, int excludedFishIndex) {
        if (FishingContent.toontownFish == null) {
            return null;
        }
        FishingCatch fish = FishingCatalog.choose(random, excludedFishIndex);
        int fishIndex = FishingCatalog.indexOf(fish);
        return fish == null || fishIndex < 0
                ? null
                : new ItemStack(FishingContent.toontownFish, 1, fishIndex);
    }

    private static ItemStack createVanillaReward(EntityPlayer player, Random random) {
        return FishingHooks.getRandomFishable(
                random,
                random.nextFloat(),
                EnchantmentHelper.func_151386_g(player),
                EnchantmentHelper.func_151387_h(player)
        );
    }

    private static int addWeight(int first, int second) {
        if (Integer.MAX_VALUE - first < second) {
            return Integer.MAX_VALUE;
        }
        return first + second;
    }

    public static final class RollResult {
        private final boolean handled;
        private final ItemStack reward;
        private final Entry entityEntry;
        private final int entityCount;

        private RollResult(boolean handled, ItemStack reward) {
            this(handled, reward, null, 0);
        }

        private RollResult(boolean handled, ItemStack reward, Entry entityEntry, int entityCount) {
            this.handled = handled;
            this.reward = reward;
            this.entityEntry = entityEntry;
            this.entityCount = entityCount;
        }

        /** Wraps a non-pool reward, such as a catalog fish or Forge loot fallback. */
        public static RollResult item(ItemStack reward) {
            return new RollResult(true, reward);
        }

        /** Registered name of the caught entity type, or null when this roll caught no entity. */
        public String getEntityName() {
            return this.entityEntry == null ? null : this.entityEntry.entityName;
        }

        /**
         * Spawns caught entities at the hook and flings them toward the player
         * along the same reel-in arc as items. Returns how many spawned.
         */
        public int spawnEntities(EntityPlayer player, double x, double y, double z) {
            if (this.entityEntry == null || player == null || player.worldObj == null) {
                return 0;
            }
            World world = player.worldObj;
            // Every entity in this catch shares one launch arc.
            double distanceX = player.posX - x;
            double distanceY = player.posY - y;
            double distanceZ = player.posZ - z;
            double distance = MathHelper.sqrt_double(
                    distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);
            double motionX = distanceX * 0.1D;
            double motionY = distanceY * 0.1D + MathHelper.sqrt_double(distance) * 0.08D;
            double motionZ = distanceZ * 0.1D;
            int spawned = 0;
            for (int index = 0; index < this.entityCount; index++) {
                Entity entity = this.entityEntry.createEntity(world);
                if (entity == null) {
                    break;
                }
                entity.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360.0F, 0.0F);
                if (entity instanceof EntityLiving) {
                    // Same initialisation as a natural spawn: equipment, variants, riders.
                    ((EntityLiving) entity).onSpawnWithEgg(null);
                }
                entity.motionX = motionX;
                entity.motionY = motionY;
                entity.motionZ = motionZ;
                if (world.spawnEntityInWorld(entity)) {
                    spawned++;
                }
            }
            return spawned;
        }

        public boolean isHandled() {
            return this.handled;
        }

        public ItemStack getReward() {
            return this.reward;
        }
    }

    private static final class Entry {
        private final String poolId;
        private final int dimensionId;
        private final Block liquid;
        private final Fluid fluid;
        private final int liquidMetadata;
        private final int mode;
        private final int type;
        private final int fishIndex;
        private final Item item;
        private final int itemMetadata;
        /** Exact registered entity name, resolved while parsing (post-init). */
        private final String entityName;
        /** Optional NBT for item rows, parsed once; each reward gets a copy. */
        private final net.minecraft.nbt.NBTTagCompound itemTag;
        private final int weight;
        private final int minimumCount;
        private final int maximumCount;

        private Entry(
                String poolId,
                int dimensionId,
                Block liquid,
                Fluid fluid,
                int liquidMetadata,
                int mode,
                int type,
                int fishIndex,
                Item item,
                int itemMetadata,
                String entityName,
                net.minecraft.nbt.NBTTagCompound itemTag,
                int weight,
                int minimumCount,
                int maximumCount
        ) {
            this.itemTag = itemTag;
            this.poolId = poolId;
            this.dimensionId = dimensionId;
            this.liquid = liquid;
            this.fluid = fluid;
            this.liquidMetadata = liquidMetadata;
            this.mode = mode;
            this.type = type;
            this.fishIndex = fishIndex;
            this.item = item;
            this.itemMetadata = itemMetadata;
            this.entityName = entityName;
            this.weight = weight;
            this.minimumCount = minimumCount;
            this.maximumCount = maximumCount;
        }

        private static Entry parse(String definition) {
            if (definition == null || definition.trim().isEmpty()) {
                return null;
            }
            // NBT is removed first so '|' or '@' inside it cannot split the row.
            com.voidsrift.riftflux.util.ConfigItemNbt.Entry nbtEntry =
                    com.voidsrift.riftflux.util.ConfigItemNbt.extract(definition, "fishing LootPools");
            if (nbtEntry == null) {
                return null;
            }
            String[] fields = nbtEntry.text.split("\\|", -1);
            int mode = STRICT;
            int dimensionIndex = 0;
            int liquidIndex = 1;
            int typeIndex = 2;
            int valueIndex = 3;
            int weightIndex = 4;
            int minimumIndex = 5;
            int maximumIndex = 6;
            String poolId = STANDARD_POOL_ID;

            int firstMode = parseMode(fields.length == 0 ? null : fields[0]);
            if (firstMode >= 0) {
                mode = firstMode;
                dimensionIndex++;
                liquidIndex++;
                typeIndex++;
                valueIndex++;
                weightIndex++;
                minimumIndex++;
                maximumIndex++;
            } else if (fields.length > 1 && parseMode(fields[1]) >= 0) {
                poolId = normalizePoolId(fields[0]);
                mode = parseMode(fields[1]);
                dimensionIndex = 2;
                liquidIndex = 3;
                typeIndex = 4;
                valueIndex = 5;
                weightIndex = 6;
                minimumIndex = 7;
                maximumIndex = 8;
            } else if (fields.length > 2) {
                int inlineMode = parseMode(fields[2]);
                if (inlineMode >= 0) {
                    mode = inlineMode;
                    typeIndex++;
                    valueIndex++;
                    weightIndex++;
                    minimumIndex++;
                    maximumIndex++;
                }
            }

            if (fields.length <= weightIndex) {
                FMLLog.warning("[RiftFlux] Ignoring invalid fishing loot pool entry: %s", definition);
                return null;
            }

            int dimensionId = ANY_DIMENSION;
            String dimension = fields[dimensionIndex].trim();
            if (!dimension.equals("*") && !dimension.isEmpty()) {
                try {
                    dimensionId = Integer.parseInt(dimension);
                } catch (NumberFormatException exception) {
                    FMLLog.warning("[RiftFlux] Invalid fishing loot pool dimension: %s", definition);
                    return null;
                }
            }

            LiquidSelector liquidSelector = parseLiquid(fields[liquidIndex], definition);
            if (liquidSelector == null) {
                return null;
            }

            int type = parseType(fields[typeIndex]);
            if (type < 0) {
                FMLLog.warning("[RiftFlux] Invalid fishing loot pool type: %s", definition);
                return null;
            }

            int weight;
            try {
                weight = Integer.parseInt(fields[weightIndex].trim());
            } catch (NumberFormatException exception) {
                FMLLog.warning("[RiftFlux] Invalid fishing loot pool weight: %s", definition);
                return null;
            }
            if (weight <= 0) {
                FMLLog.warning("[RiftFlux] Fishing loot pool weight must be positive: %s", definition);
                return null;
            }

            int minimumCount = 1;
            int maximumCount = 1;
            try {
                if (fields.length > minimumIndex && !fields[minimumIndex].trim().isEmpty()) {
                    minimumCount = Integer.parseInt(fields[minimumIndex].trim());
                }
                if (fields.length > maximumIndex && !fields[maximumIndex].trim().isEmpty()) {
                    maximumCount = Integer.parseInt(fields[maximumIndex].trim());
                } else {
                    maximumCount = minimumCount;
                }
            } catch (NumberFormatException exception) {
                FMLLog.warning("[RiftFlux] Invalid fishing loot pool count: %s", definition);
                return null;
            }
            if (minimumCount < 1 || maximumCount < minimumCount || maximumCount > 64) {
                FMLLog.warning("[RiftFlux] Fishing loot pool counts must be between 1 and 64: %s", definition);
                return null;
            }

            int fishIndex = -1;
            Item item = null;
            int itemMetadata = 0;
            String entityName = null;
            String value = fields[valueIndex].trim();
            if (type == FISH) {
                fishIndex = FishingCatalog.indexOfId(value);
                if (fishIndex < 0) {
                    FMLLog.warning("[RiftFlux] Fishing loot pool fish id not found: %s", value);
                    return null;
                }
            } else if (type == ITEM) {
                ItemSelector itemSelector = parseItem(value, definition);
                if (itemSelector == null) {
                    return null;
                }
                item = itemSelector.item;
                itemMetadata = itemSelector.metadata;
            } else if (type == ENTITY) {
                entityName = resolveEntityName(value);
                if (entityName == null) {
                    FMLLog.warning("[RiftFlux] Fishing loot pool entity not found (use the /summon name): %s",
                            definition);
                    return null;
                }
            }

            return new Entry(
                    poolId.isEmpty() ? STANDARD_POOL_ID : poolId,
                    dimensionId,
                    liquidSelector.block,
                    liquidSelector.fluid,
                    liquidSelector.metadata,
                    mode,
                    type,
                    fishIndex,
                    item,
                    itemMetadata,
                    entityName,
                    nbtEntry.tag,
                    weight,
                    minimumCount,
                    maximumCount
            );
        }

        private static int parseMode(String value) {
            String mode = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
            if (mode.equals("add") || mode.equals("append") || mode.equals("additional")) {
                return ADD;
            }
            if (mode.equals("strict") || mode.equals("replace") || mode.equals("override")) {
                return STRICT;
            }
            return -1;
        }

        private static int parseType(String value) {
            String type = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
            if (type.equals("fish")) return FISH;
            if (type.equals("item")) return ITEM;
            if (type.equals("vanilla")) return VANILLA;
            if (type.equals("entity") || type.equals("mob")) return ENTITY;
            return -1;
        }

        private static LiquidSelector parseLiquid(String value, String definition) {
            String liquid = value == null ? "" : value.trim();
            if (liquid.equals("*") || liquid.isEmpty()) {
                return new LiquidSelector(null, null, -1);
            }
            if (isFluidDefinition(liquid)) {
                String fluidName = liquid.substring(6).trim();
                Fluid fluid = FluidRegistry.getFluid(fluidName);
                if (fluid == null) {
                    FMLLog.warning("[RiftFlux] Fishing loot pool fluid not found: %s", fluidName);
                    return null;
                }
                return new LiquidSelector(null, fluid, -1);
            }
            int metadata = -1;
            int separator = liquid.lastIndexOf('@');
            if (separator > 0 && separator < liquid.length() - 1) {
                try {
                    metadata = Integer.parseInt(liquid.substring(separator + 1).trim());
                    liquid = liquid.substring(0, separator).trim();
                } catch (NumberFormatException exception) {
                    FMLLog.warning("[RiftFlux] Invalid fishing loot pool liquid metadata: %s", definition);
                    return null;
                }
            }
            Object resolved = Block.blockRegistry.getObject(liquid);
            if (!(resolved instanceof Block)) {
                FMLLog.warning("[RiftFlux] Fishing loot pool liquid block not found: %s", liquid);
                return null;
            }
            return new LiquidSelector((Block) resolved, null, metadata);
        }

        private static boolean isFluidDefinition(String value) {
            return value.length() > 6
                    && (value.regionMatches(true, 0, "fluid:", 0, 6)
                    || value.regionMatches(true, 0, "fluid=", 0, 6));
        }

        private static ItemSelector parseItem(String value, String definition) {
            String itemValue = value == null ? "" : value.trim();
            int metadata = 0;
            int separator = com.voidsrift.riftflux.util.ConfigItemId.metadataSeparator(itemValue);
            if (separator > 0 && separator < itemValue.length() - 1) {
                try {
                    metadata = Integer.parseInt(itemValue.substring(separator + 1).trim());
                    itemValue = itemValue.substring(0, separator).trim();
                } catch (NumberFormatException exception) {
                    FMLLog.warning("[RiftFlux] Invalid fishing loot pool item metadata: %s", definition);
                    return null;
                }
            }
            Object resolved = Item.itemRegistry.getObject(itemValue);
            if (!(resolved instanceof Item)) {
                FMLLog.warning("[RiftFlux] Fishing loot pool item not found: %s", itemValue);
                return null;
            }
            return new ItemSelector((Item) resolved, metadata);
        }


        private boolean matches(int dimension, Block block, int metadata, Fluid fluid) {
            return (this.dimensionId == ANY_DIMENSION || this.dimensionId == dimension)
                    && (this.liquid == null && this.fluid == null
                    || this.liquid != null && this.liquid == block
                    && (this.liquidMetadata < 0 || this.liquidMetadata == metadata)
                    || this.fluid != null && this.fluid == fluid);
        }

        private RollResult createResult(EntityPlayer player, Random random) {
            int count = this.minimumCount;
            if (this.maximumCount > this.minimumCount) {
                count += random.nextInt(this.maximumCount - this.minimumCount + 1);
            }
            if (this.type == ENTITY) {
                return new RollResult(true, null, this, count);
            }
            if (this.type == FISH) {
                if (FishingContent.toontownFish == null) {
                    return HANDLED_EMPTY;
                }
                return new RollResult(true, new ItemStack(FishingContent.toontownFish, count, this.fishIndex));
            }
            if (this.type == ITEM) {
                return new RollResult(true, com.voidsrift.riftflux.util.ConfigItemNbt.apply(
                        // Counts above the stack limit are split into separate
                        // stacks when the catch is spawned.
                        new ItemStack(this.item, count, this.itemMetadata),
                        this.itemTag));
            }
            return new RollResult(true, createVanillaReward(player, random));
        }

        private Entity createEntity(World world) {
            return EntityList.createEntityByName(this.entityName, world);
        }

        /**
         * Accepts the /summon name in any letter case, with or without a
         * minecraft: prefix (Zombie, zombie, minecraft:zombie), and returns the
         * exact registered name, or null when no entity has that name.
         */
        private static String resolveEntityName(String value) {
            String wanted = value;
            if (wanted.regionMatches(true, 0, "minecraft:", 0, 10)) {
                wanted = wanted.substring(10);
            }
            if (wanted.isEmpty()) {
                return null;
            }
            Map<?, ?> registered = EntityList.stringToClassMapping;
            if (registered.containsKey(wanted)) {
                return wanted;
            }
            for (Object key : registered.keySet()) {
                if (key instanceof String && ((String) key).equalsIgnoreCase(wanted)) {
                    return (String) key;
                }
            }
            return null;
        }
    }

    private static final class LiquidSelector {
        private final Block block;
        private final Fluid fluid;
        private final int metadata;

        private LiquidSelector(Block block, Fluid fluid, int metadata) {
            this.block = block;
            this.fluid = fluid;
            this.metadata = metadata;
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
