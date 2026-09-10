package com.voidsrift.riftflux.compat.waila;

import java.util.List;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import com.voidsrift.riftflux.terramine.BlockTerraMineChest;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineChest;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineGoldChest;

/** Supplies Waila with the custom chest stack, including its lock tier. */
public final class TerraMineChestWailaProvider implements IWailaDataProvider {
    private static final String RARITY_TAG = "rarity";

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        TileEntity tile = accessor == null ? null : accessor.getTileEntity();
        if (!(tile instanceof TileEntityTerraMineChest)) {
            return null;
        }

        TileEntityTerraMineChest chest = (TileEntityTerraMineChest) tile;
        BlockTerraMineChest block = chest instanceof TileEntityTerraMineGoldChest
                ? (BlockTerraMineChest) TerrariaContent.terraMineGoldChestBlock
                : (BlockTerraMineChest) TerrariaContent.terraMineChestBlock;
        if (block == null) {
            return null;
        }

        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return null;
        }

        int rarity = effectiveRarity(chest);
        NBTTagCompound data = accessor.getNBTData();
        if (data != null && data.hasKey(RARITY_TAG, 3)) {
            rarity = data.getInteger(RARITY_TAG);
        }
        rarity = clampRarity(rarity);

        ItemStack result = new ItemStack(item, 1, 0);
        NBTTagCompound stackTag = new NBTTagCompound();
        stackTag.setInteger(RARITY_TAG, rarity);
        result.setTagCompound(stackTag);
        return result;
    }

    @Override
    public List<String> getWailaHead(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
                                     IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
                                     IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public List<String> getWailaTail(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
                                     IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag,
                                     World world, int x, int y, int z) {
        if (!(tile instanceof TileEntityTerraMineChest)) {
            return tag;
        }

        NBTTagCompound result = tag == null ? new NBTTagCompound() : tag;
        result.setInteger(RARITY_TAG, effectiveRarity((TileEntityTerraMineChest) tile));
        return result;
    }

    private static int effectiveRarity(TileEntityTerraMineChest chest) {
        int rarity = chest.rarity;
        if (rarity < 0 || rarity > 4) {
            rarity = chest.getDefaultRarity();
        }
        return rarity;
    }

    private static int clampRarity(int rarity) {
        return rarity < 0 || rarity > 4 ? 0 : rarity;
    }
}
