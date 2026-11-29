package com.voidsrift.riftflux.bookpile;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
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
        if (!ModConfig.enableBookPiles
                || BookPileContent.bookPile == null
                || !player.isSneaking()
                || !isPlaceableBook(held)) {
            return false;
        }

        if (world.getBlock(clickedX, clickedY, clickedZ) == BookPileContent.bookPile) {
            TileEntity tile = world.getTileEntity(clickedX, clickedY, clickedZ);
            if (!(tile instanceof TileEntityBookPile) || ((TileEntityBookPile)tile).getBookCount() >= 4) {
                return false;
            }
            // Predict the same book on the client; the server description packet
            // replaces this copy with authoritative contents and visual state.
            if (((TileEntityBookPile)tile).addBook(held) && !world.isRemote) {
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

        // Like vanilla block placement, create the client block immediately so
        // its tile already holds the exact item (including written-book NBT).
        if (world.setBlock(x, y, z, BookPileContent.bookPile, 0, 3)) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityBookPile && ((TileEntityBookPile)tile).addBook(held) && !world.isRemote) {
                consumeOne(player, held);
                world.playSoundEffect(x + 0.5D, y + 0.15D, z + 0.5D, "dig.cloth", 0.6F, 0.9F);
            }
        }
        return true;
    }

    /**
     * Detects vanilla and modded chest blocks without depending on one chest
     * implementation.  Most modded chests expose either a chest-like registry
     * name or an IInventory tile entity; both are needed for compatibility with
     * older 1.7.10 storage mods.
     */
    public static boolean isChestBlock(World world, int x, int y, int z) {
        if (world == null) {
            return false;
        }
        Block block = world.getBlock(x, y, z);
        if (block instanceof BlockChest) {
            return true;
        }
        String name = block == null ? null : block.getUnlocalizedName();
        if (containsIgnoreCase(name, "chest")
                || containsIgnoreCase(block == null ? null : block.getClass().getName(), "chest")) {
            return true;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof IInventory
                && (containsIgnoreCase(name, "storage")
                || containsIgnoreCase(block == null ? null : block.getClass().getName(), "storage")
                || containsIgnoreCase(tile.getClass().getName(), "chest")
                || containsIgnoreCase(tile.getClass().getName(), "storage"));
    }

    /** Allocation-free case-insensitive substring check for interaction paths. */
    private static boolean containsIgnoreCase(String value, String needle) {
        if (value == null || needle == null || needle.length() == 0 || value.length() < needle.length()) {
            return false;
        }
        int lastStart = value.length() - needle.length();
        for (int start = 0; start <= lastStart; start++) {
            if (value.regionMatches(true, start, needle, 0, needle.length())) {
                return true;
            }
        }
        return false;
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
