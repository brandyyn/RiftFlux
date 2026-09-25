package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.ModConfig;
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
    private int glintRuneTint = TerraMineChestColor.NO_TINT;

    protected TileEntityTerraMineChest(int defaultRarity) {
        this(defaultRarity, configuredRowsForTier(defaultRarity) * 9);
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
        int persistedTint = tag.hasKey(TerraMineChestColor.NBT_GLINT_RUNE_TINT, 3)
                ? tag.getInteger(TerraMineChestColor.NBT_GLINT_RUNE_TINT)
                : TerraMineChestColor.NO_TINT;
        this.glintRuneTint = persistedTint < 0
                ? TerraMineChestColor.NO_TINT
                : persistedTint & 0xFFFFFF;
    }

    public int getDefaultRarity() {
        return this.defaultRarity;
    }

    public int getGlintRuneTint() {
        return this.glintRuneTint;
    }

    public void setGlintRuneTint(int tint) {
        int normalized = tint < 0 ? TerraMineChestColor.NO_TINT : tint & 0xFFFFFF;
        if (this.glintRuneTint == normalized) {
            return;
        }
        this.glintRuneTint = normalized;
        this.markDirty();
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (this.glintRuneTint < 0) {
            tag.removeTag(TerraMineChestColor.NBT_GLINT_RUNE_TINT);
        } else {
            tag.setInteger(TerraMineChestColor.NBT_GLINT_RUNE_TINT, this.glintRuneTint & 0xFFFFFF);
        }
    }

    private static int configuredRowsForTier(int rarity) {
        int tier = TerraMineChestLockInfo.clampTier(rarity);
        int configuredRows = 0;
        int[] rowsByTier = ModConfig.terraArtsChestRows;
        if (rowsByTier != null && tier < rowsByTier.length) {
            configuredRows = rowsByTier[tier];
        }
        // Config values are loaded before content registration, but retain
        // the requested tier progression if a tile is constructed earlier.
        return configuredRows > 0 ? configuredRows : tier + 1;
    }
}
