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
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.block.TileEntityHeartCrystal;
import tk.nukeduck.hearts.block.TileEntityHeartLantern;
import tk.nukeduck.hearts.registry.HeartsBlocks;

public final class HeartWailaProvider implements IWailaDataProvider {
    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        if (accessor == null) {
            return null;
        }

        TileEntity tile = accessor.getTileEntity();
        Item item;
        int color = HeartColorData.NO_TINT;
        if (tile instanceof TileEntityHeartCrystal) {
            item = Item.getItemFromBlock(HeartsBlocks.crystal);
            color = ((TileEntityHeartCrystal)tile).getHeartColor();
        } else if (tile instanceof TileEntityHeartLantern) {
            item = Item.getItemFromBlock(HeartsBlocks.lantern);
            color = ((TileEntityHeartLantern)tile).getHeartColor();
        } else {
            return null;
        }
        if (item == null) {
            return null;
        }

        NBTTagCompound data = accessor.getNBTData();
        if (data != null && data.hasKey(HeartColorData.COLOR_TAG, 3)) {
            color = data.getInteger(HeartColorData.COLOR_TAG) & 0xFFFFFF;
        }

        ItemStack result = new ItemStack(item);
        HeartColorData.setColor(result, color);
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
        NBTTagCompound result = tag == null ? new NBTTagCompound() : tag;
        if (tile instanceof TileEntityHeartCrystal) {
            this.writeColor(result, ((TileEntityHeartCrystal)tile).getHeartColor());
        } else if (tile instanceof TileEntityHeartLantern) {
            this.writeColor(result, ((TileEntityHeartLantern)tile).getHeartColor());
        }
        return result;
    }

    private void writeColor(NBTTagCompound tag, int color) {
        if (color == HeartColorData.NO_TINT) {
            tag.removeTag(HeartColorData.COLOR_TAG);
        } else {
            tag.setInteger(HeartColorData.COLOR_TAG, color);
        }
    }
}
