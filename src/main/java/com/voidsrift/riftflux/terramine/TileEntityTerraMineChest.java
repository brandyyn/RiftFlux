package com.voidsrift.riftflux.terramine;

import net.minecraft.nbt.NBTTagCompound;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

/**
 * TerraMine chest storage uses the repaired TerraArts chest inventory and NBT
 * contract. The block supplies a default tier for manually placed chests;
 * generated chests may override it with any of TerraArts' five loot tiers.
 */
public class TileEntityTerraMineChest extends TileEntityTAChest {
    private final int defaultRarity;
    private final int inventorySize;

    protected TileEntityTerraMineChest(int defaultRarity) {
        this(defaultRarity, 9);
    }

    protected TileEntityTerraMineChest(int defaultRarity, int inventorySize) {
        this.defaultRarity = defaultRarity;
        this.inventorySize = Math.max(1, inventorySize);
        this.rarity = defaultRarity;
        resizeInventory(this.inventorySize);
    }

    @Override
    public int getSizeInventory() {
        return this.inventorySize;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (!tag.hasKey("rarity") || this.rarity < 0 || this.rarity > 4) {
            this.rarity = this.defaultRarity;
        }
    }

    public int getDefaultRarity() {
        return this.defaultRarity;
    }
}
