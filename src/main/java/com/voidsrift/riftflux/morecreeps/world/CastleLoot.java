package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;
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
    /** {@code chests/castle}: the CastleChestLoot rolls. */
    public static final Table CASTLE = new Table(castlePool());
    public static final Table EARTH_GEM = gemTable(CreepsItems.earthGem);
    public static final Table FIRE_GEM = gemTable(CreepsItems.fireGem);
    public static final Table HEALING_GEM = gemTable(CreepsItems.healingGem);
    public static final Table MINING_GEM = gemTable(CreepsItems.miningGem);
    public static final Table SKY_GEM = gemTable(CreepsItems.skyGem);

    private CastleLoot() {
    }

    /** The shared castle pool (option CastleChestLoot). */
    private static Pool castlePool() {
        return new Pool(LootConfig.CASTLE_CHEST_ROLLS_MIN, LootConfig.CASTLE_CHEST_ROLLS_MAX, LootConfig.CASTLE_CHEST);
    }

    /** {@code chests/castle_<gem>_gem}: the gem, the CastleGemChestLoot rolls, then the castle pool. */
    private static Table gemTable(Item gem) {
        return new Table(new FixedItem(gem),
                new Pool(LootConfig.CASTLE_GEM_CHEST_ROLLS_MIN, LootConfig.CASTLE_GEM_CHEST_ROLLS_MAX, LootConfig.CASTLE_GEM_CHEST),
                castlePool());
    }

    /** 1.12.2 {@code MathHelper.getInt(rand, min, max)}. */
    private static int randomInt(Random rand, int min, int max) {
        return min >= max ? min : rand.nextInt(max - min + 1) + min;
    }

    /** A part of a loot table that adds stacks. */
    interface Loot {
        void generateLoot(List<ItemStack> stacks, Random rand);
    }

    /** A single fixed item (the gem of a gem chest). */
    static final class FixedItem implements Loot {
        private final Item item;

        FixedItem(Item item) {
            this.item = item;
        }

        @Override
        public void generateLoot(List<ItemStack> stacks, Random rand) {
            stacks.add(new ItemStack(item, 1));
        }
    }

    public static final class Table {
        private final Loot[] pools;

        Table(Loot... pools) {
            this.pools = pools;
        }

        /** 1.12.2 {@code LootTable.fillInventory}. */
        public void fillInventory(IInventory inventory, Random rand) {
            List<ItemStack> stacks = new ArrayList<ItemStack>();
            for (Loot pool : pools) {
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

    /** Rolls weighted entries of a configured {@link CreepsLootList} min..max times. */
    static final class Pool implements Loot {
        private final int minRolls;
        private final int maxRolls;
        private final CreepsLootList entries;

        Pool(int minRolls, int maxRolls, CreepsLootList entries) {
            this.minRolls = minRolls;
            this.maxRolls = maxRolls;
            this.entries = entries;
        }

        @Override
        public void generateLoot(List<ItemStack> stacks, Random rand) {
            if (entries.isEmpty()) {
                return;
            }
            int rolls = randomInt(rand, minRolls, maxRolls);
            for (int roll = 0; roll < rolls; roll++) {
                CreepsLootList.Entry entry = entries.pickWeighted(rand, 0.0D);
                if (entry != null) {
                    stacks.add(entry.roll(rand));
                }
            }
        }
    }
}
