package com.voidsrift.riftflux.compat.waila;

import com.voidsrift.riftflux.bookpile.TileEntityBookPile;
import java.util.List;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class BookPileWailaProvider implements IWailaDataProvider {
    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        TileEntity tile = accessor == null ? null : accessor.getTileEntity();
        if (!(tile instanceof TileEntityBookPile)) {
            // The block update can arrive before the tile's book contents.
            // Keep Waila on a valid item icon until the description packet arrives.
            return new ItemStack(Items.book);
        }
        TileEntityBookPile pile = (TileEntityBookPile)tile;
        ItemStack top = pile.getBook(pile.getBookCount() - 1);
        return top == null ? new ItemStack(Items.book) : top.copy();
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
        return tag;
    }
}
