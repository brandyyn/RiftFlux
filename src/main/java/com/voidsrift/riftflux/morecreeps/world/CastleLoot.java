package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The 1.12.2 castle chest loot tables ({@code loot_tables/chests/castle*.json}) written as code, with the vanilla
 * 1.12.2 {@code LootTable.fillInventory} placement: pools roll their weighted entries, stacks larger than one are
 * split over the remaining empty slots, and everything lands in shuffled empty slots.
 */
public final class CastleLoot {
    /** {@code chests/castle}. */
    public static final Table CASTLE = new Table(castlePool(6, 10));
    public static final Table EARTH_GEM = gemTable(CreepsItems.earthGem, 2);
    public static final Table FIRE_GEM = gemTable(CreepsItems.fireGem, 3);
    public static final Table HEALING_GEM = gemTable(CreepsItems.healingGem, 2);
    public static final Table MINING_GEM = gemTable(CreepsItems.miningGem, 2);
    public static final Table SKY_GEM = gemTable(CreepsItems.skyGem, 2);

    private CastleLoot() {
    }

    /**
     * The shared "castle" pool. The plain castle table rolls money 1-6 and goo donuts at weight 10; the gem tables
     * roll money 1-5 and goo donuts at weight 8.
     */
    private static Pool castlePool(int moneyMax, int gooDonutWeight) {
        return new Pool(4, 8,
                new Entry(CreepsItems.money, 25, 1, moneyMax),
                new Entry(Items.arrow, 20, 1, 3),
                new Entry(Items.wheat, 15, 1, 3),
                new Entry(CreepsItems.blorpCola, 12, 1, 2),
                new Entry(CreepsItems.evilEgg, 12, 1, 3),
                new Entry(Items.cookie, 12, 1, 3),
                new Entry(Items.reeds, 12, 1, 3),
                new Entry(CreepsItems.bandaid, 8, 1, 2),
                new Entry(CreepsItems.lolly, 8, 1, 1),
                new Entry(Items.golden_boots, 2, 1, 1),
                new Entry(Items.golden_helmet, 2, 1, 1),
                new Entry(Items.milk_bucket, 1, 1, 1),
                new Entry(Items.bucket, 1, 1, 1),
                new Entry(Items.iron_shovel, 1, 1, 1),
                new Entry(Items.iron_pickaxe, 1, 1, 1),
                new Entry(Items.iron_axe, 1, 1, 1),
                new Entry(Items.wooden_axe, 2, 1, 1),
                new Entry(Items.bow, 2, 1, 1),
                new Entry(CreepsItems.gooDonut, gooDonutWeight, 1, 1));
    }

    /** {@code chests/castle_<gem>_gem}: the gem, 2-6 special rolls, then the castle pool. */
    private static Table gemTable(Item gem, int emeraldMax) {
        Pool gemPool = new Pool(1, 1, new Entry(gem, 1, 1, 1));
        Pool special = new Pool(2, 6,
                new Entry(CreepsItems.horseHeadGem, 4, 1, 1),
                new Entry(CreepsItems.shrinkRay, 5, 1, 1),
                new Entry(CreepsItems.frisbee, 8, 1, 1),
                new Entry(Items.apple, 10, 2, 2),
                new Entry(Items.sign, 10, 2, 2),
                new Entry(Items.leather, 10, 2, 2),
                new Entry(Items.diamond_helmet, 2, 1, 1),
                new Entry(Items.diamond, 5, 1, 1),
                new Entry(Items.emerald, 8, 1, emeraldMax),
                new Entry(Items.cake, 4, 1, 1),
                new Entry(Items.paper, 10, 1, 5));
        return new Table(gemPool, special, castlePool(5, 8));
    }

    /** 1.12.2 {@code MathHelper.getInt(rand, min, max)}. */
    private static int randomInt(Random rand, int min, int max) {
        return min >= max ? min : rand.nextInt(max - min + 1) + min;
    }

    public static final class Table {
        private final Pool[] pools;

        Table(Pool... pools) {
            this.pools = pools;
        }

        /** 1.12.2 {@code LootTable.fillInventory}. */
        public void fillInventory(IInventory inventory, Random rand) {
            List<ItemStack> stacks = new ArrayList<ItemStack>();
            for (Pool pool : pools) {
                pool.generateLoot(stacks, rand);
            }

            IntArrayList emptySlots = new IntArrayList();
            for (int i = 0; i < inventory.getSizeInventory(); i++) {
                if (inventory.getStackInSlot(i) == null) {
                    emptySlots.add(i);
                }
            }
            // Same algorithm as Collections.shuffle(list, rand).
            for (int i = emptySlots.size(); i > 1; i--) {
                int j = rand.nextInt(i);
                int value = emptySlots.getInt(i - 1);
                emptySlots.set(i - 1, emptySlots.getInt(j));
                emptySlots.set(j, value);
            }

            shuffleItems(stacks, emptySlots.size(), rand);

            for (ItemStack stack : stacks) {
                if (emptySlots.isEmpty()) {
                    return;
                }
                inventory.setInventorySlotContents(emptySlots.removeInt(emptySlots.size() - 1), stack);
            }
        }

        /** 1.12.2 {@code LootTable.shuffleItems}: splits multi-item stacks to spread them over the free slots. */
        private static void shuffleItems(List<ItemStack> stacks, int emptySlotCount, Random rand) {
            List<ItemStack> splittable = new ArrayList<ItemStack>();
            for (int i = stacks.size() - 1; i >= 0; i--) {
                ItemStack stack = stacks.get(i);
                if (stack.stackSize > 1) {
                    splittable.add(stack);
                    stacks.remove(i);
                }
            }
            // The 1.12.2 iterator walked forwards; keep that order for the split candidates.
            Collections.reverse(splittable);

            int remaining = emptySlotCount - stacks.size();
            while (remaining > 0 && !splittable.isEmpty()) {
                ItemStack stack = splittable.remove(randomInt(rand, 0, splittable.size() - 1));
                int amount = randomInt(rand, 1, stack.stackSize / 2);
                ItemStack split = stack.splitStack(amount);

                if (stack.stackSize > 1 && rand.nextBoolean()) {
                    splittable.add(stack);
                } else {
                    stacks.add(stack);
                }

                if (split.stackSize > 1 && rand.nextBoolean()) {
                    splittable.add(split);
                } else {
                    stacks.add(split);
                }
                // Like 1.12.2 the counter is not decremented; the loop ends once nothing is left to split and
                // fillInventory drops whatever no longer fits.
            }

            stacks.addAll(splittable);
            Collections.shuffle(stacks, rand);
        }
    }

    static final class Pool {
        private final int minRolls;
        private final int maxRolls;
        private final Entry[] entries;
        private final int totalWeight;

        Pool(int minRolls, int maxRolls, Entry... entries) {
            this.minRolls = minRolls;
            this.maxRolls = maxRolls;
            this.entries = entries;
            int total = 0;
            for (Entry entry : entries) {
                total += entry.weight;
            }
            this.totalWeight = total;
        }

        void generateLoot(List<ItemStack> stacks, Random rand) {
            int rolls = randomInt(rand, minRolls, maxRolls);
            for (int roll = 0; roll < rolls; roll++) {
                int pick = rand.nextInt(totalWeight);
                for (Entry entry : entries) {
                    pick -= entry.weight;
                    if (pick < 0) {
                        entry.addLoot(stacks, rand);
                        break;
                    }
                }
            }
        }
    }

    static final class Entry {
        private final Item item;
        private final int weight;
        private final int minCount;
        private final int maxCount;

        Entry(Item item, int weight, int minCount, int maxCount) {
            this.item = item;
            this.weight = weight;
            this.minCount = minCount;
            this.maxCount = maxCount;
        }

        /** 1.12.2 {@code LootEntryItem.addLoot} with {@code set_count}: oversized stacks are split by max size. */
        void addLoot(List<ItemStack> stacks, Random rand) {
            int count = randomInt(rand, minCount, maxCount);
            int maxStack = item.getItemStackLimit();
            while (count > 0) {
                int size = Math.min(count, maxStack);
                stacks.add(new ItemStack(item, size));
                count -= size;
            }
        }
    }
}
