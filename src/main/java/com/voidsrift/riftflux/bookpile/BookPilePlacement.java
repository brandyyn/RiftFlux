package com.voidsrift.riftflux.bookpile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class BookPilePlacement {
    private BookPilePlacement() {
    }

    public static boolean tryPlaceOrStack(
            ItemStack held,
            EntityPlayer player,
            World world,
            int clickedX,
            int clickedY,
            int clickedZ,
            int side
    ) {
        if (!player.isSneaking() || !isPlaceableBook(held)) {
            return false;
        }

        if (world.getBlock(clickedX, clickedY, clickedZ) == BookPileContent.bookPile) {
            TileEntity tile = world.getTileEntity(clickedX, clickedY, clickedZ);
            if (!(tile instanceof TileEntityBookPile) || ((TileEntityBookPile)tile).getBookCount() >= 4) {
                return false;
            }
            if (!world.isRemote && ((TileEntityBookPile)tile).addBook(held)) {
                consumeOne(player, held);
                world.playSoundEffect(
                        clickedX + 0.5D,
                        clickedY + 0.5D,
                        clickedZ + 0.5D,
                        "dig.cloth",
                        0.5F,
                        1.0F
                );
            }
            return true;
        }

        if (side != 1) {
            return false;
        }
        int x = clickedX;
        int y = clickedY + 1;
        int z = clickedZ;
        if (!world.isAirBlock(x, y, z)
                || !BookPileContent.bookPile.canPlaceBlockAt(world, x, y, z)
                || !world.canMineBlock(player, x, y, z)
                || !player.canPlayerEdit(x, y, z, side, held)) {
            return false;
        }

        if (!world.isRemote && world.setBlock(x, y, z, BookPileContent.bookPile, 0, 3)) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityBookPile && ((TileEntityBookPile)tile).addBook(held)) {
                consumeOne(player, held);
                world.playSoundEffect(x + 0.5D, y + 0.15D, z + 0.5D, "dig.cloth", 0.6F, 0.9F);
            }
        }
        return true;
    }

    public static boolean isPlaceableBook(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Item item = stack.getItem();
        return item == Items.book
                || item == Items.writable_book
                || item == Items.written_book
                || item == Items.enchanted_book;
    }

    private static void consumeOne(EntityPlayer player, ItemStack stack) {
        if (player.capabilities.isCreativeMode) {
            return;
        }
        stack.stackSize--;
        if (stack.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }
}
