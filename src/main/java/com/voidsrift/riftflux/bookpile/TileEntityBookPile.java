package com.voidsrift.riftflux.bookpile;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public final class TileEntityBookPile extends TileEntity {
    private static final int CAPACITY = 4;

    private final ItemStack[] books = new ItemStack[CAPACITY];

    public int getBookCount() {
        int count = 0;
        while (count < this.books.length && this.books[count] != null) {
            count++;
        }
        return count;
    }

    public ItemStack getBook(int index) {
        return index >= 0 && index < this.books.length ? this.books[index] : null;
    }

    public boolean addBook(ItemStack source) {
        int index = this.getBookCount();
        if (index >= CAPACITY || !BookPilePlacement.isPlaceableBook(source)) {
            return false;
        }
        this.books[index] = source.copy();
        this.books[index].stackSize = 1;
        this.syncState();
        return true;
    }

    public ItemStack removeTopBook() {
        int index = this.getBookCount() - 1;
        if (index < 0) {
            return null;
        }
        ItemStack removed = this.books[index];
        this.books[index] = null;
        this.syncState();
        return removed;
    }

    public void clearBooks() {
        for (int i = 0; i < this.books.length; i++) {
            this.books[i] = null;
        }
    }

    private void syncState() {
        this.markDirty();
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        int count = this.getBookCount();
        if (count > 0) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, count - 1, 3);
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.books.length; i++) {
            if (this.books[i] == null) {
                continue;
            }
            NBTTagCompound bookTag = new NBTTagCompound();
            bookTag.setByte("Slot", (byte)i);
            this.books[i].writeToNBT(bookTag);
            list.appendTag(bookTag);
        }
        tag.setTag("Books", list);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.clearBooks();
        NBTTagList list = tag.getTagList("Books", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound bookTag = list.getCompoundTagAt(i);
            int slot = bookTag.getByte("Slot") & 255;
            if (slot < this.books.length) {
                this.books[slot] = ItemStack.loadItemStackFromNBT(bookTag);
            }
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
        if (this.worldObj != null) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }
}
