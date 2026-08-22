package com.voidsrift.riftflux.bookpile;

import java.util.Random;
import net.minecraft.init.Items;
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
    private final int[] visualTypes = new int[CAPACITY];
    private final float[] visualAngles = new float[CAPACITY];
    private boolean visualsDirty = true;
    private int cachedRenderBrightness = Integer.MIN_VALUE;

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
        this.visualsDirty = true;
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
        this.visualsDirty = true;
        this.syncState();
        return removed;
    }

    public void clearBooks() {
        for (int i = 0; i < this.books.length; i++) {
            this.books[i] = null;
        }
        this.visualsDirty = true;
    }

    public int getVisualType(int index) {
        this.ensureVisuals();
        return index >= 0 && index < CAPACITY ? this.visualTypes[index] : 0;
    }

    public float getVisualAngle(int index) {
        this.ensureVisuals();
        return index >= 0 && index < CAPACITY ? this.visualAngles[index] : 0.0F;
    }

    public boolean isRenderMeshDirty(int brightness) {
        return this.visualsDirty || this.cachedRenderBrightness != brightness;
    }

    public void markRenderMeshBuilt(int brightness) {
        this.cachedRenderBrightness = brightness;
    }

    /** Mirrors Supplementaries VisualBook's position-seeded per-slot randomization. */
    private void ensureVisuals() {
        if (!this.visualsDirty) {
            return;
        }
        this.visualsDirty = false;
        int[] remainingColors = {0, 1, 2, 3, 4, 5, 6, 7, 8};
        int remainingCount = remainingColors.length;
        long seed = packBlockPos(this.xCoord, this.yCoord - 2, this.zCoord);
        Random random = new Random(seed);
        for (int index = 0; index < CAPACITY; index++) {
            random.setSeed(seed);
            for (int skipped = 0; skipped < index; skipped++) {
                random.nextInt();
            }
            this.visualAngles[index] = random.nextInt(32) * 11.25F;
            ItemStack stack = this.books[index];
            if (stack != null && stack.getItem() == Items.enchanted_book) {
                this.visualTypes[index] = 9;
            } else if (stack != null && stack.getItem() == Items.writable_book) {
                this.visualTypes[index] = 10;
            } else if (stack != null && stack.getItem() == Items.written_book) {
                this.visualTypes[index] = 11;
            } else if (remainingCount > 0) {
                int selected = random.nextInt(remainingCount);
                this.visualTypes[index] = remainingColors[selected];
                remainingColors[selected] = remainingColors[--remainingCount];
            } else {
                this.visualTypes[index] = 0;
            }
        }
    }

    private static long packBlockPos(int x, int y, int z) {
        return ((long)x & 0x3FFFFFFL) << 38
                | ((long)z & 0x3FFFFFFL) << 12
                | (long)y & 0xFFFL;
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
