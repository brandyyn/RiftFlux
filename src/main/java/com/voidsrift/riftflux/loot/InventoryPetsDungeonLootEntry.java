package com.voidsrift.riftflux.loot;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.inventorypets.InventoryPetsContent;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.util.WeightedRandomChestContent;

import java.util.Random;

/** One invisible dungeon-pool marker for the shared Inventory Pets roll. */
public final class InventoryPetsDungeonLootEntry extends WeightedRandomChestContent {
    public InventoryPetsDungeonLootEntry(int weight) {
        super(new ItemStack(Items.stick, 1, 0), 0, 0, weight);
    }

    @Override
    protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
        return new ItemStack[0];
    }

    public static boolean isPresent(WeightedRandomChestContent[] entries) {
        if (entries == null) {
            return false;
        }
        for (WeightedRandomChestContent entry : entries) {
            if (entry instanceof InventoryPetsDungeonLootEntry) {
                return true;
            }
        }
        return false;
    }

    public static void tryGenerate(Random random, IInventory inventory) {
        int chanceDenominator = ModConfig.inventoryPetsDungeonLootChance;
        if (random == null || inventory == null || inventory.getSizeInventory() <= 0
                || chanceDenominator <= 0 || random.nextInt(chanceDenominator) != 0) {
            return;
        }

        Item[] eligible = InventoryPetsContent.getDungeonLootItems();
        if (eligible.length == 0) {
            return;
        }

        Item item = eligible[random.nextInt(eligible.length)];
        inventory.setInventorySlotContents(
                random.nextInt(inventory.getSizeInventory()),
                new ItemStack(item, 1, 0)
        );
    }
}
