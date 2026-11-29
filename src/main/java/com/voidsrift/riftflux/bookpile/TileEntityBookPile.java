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
import net.minecraft.util.AxisAlignedBB;

public final class TileEntityBookPile extends TileEntity {
    /** Nothing to tick: keeps every placed book pile off the world tick list. */
    @Override
    public boolean canUpdate() {
        return false;
    }

    private static final int CAPACITY = 4;
    /** Height of the lowest floating book above the pile origin, in blocks. */
    public static final float FLOAT_BASE_OFFSET = 0.3F;
    /** Vertical gap between floating books, in blocks; a resting pile uses 0.25. */
    public static final float FLOAT_SPACING = 0.42F;

    private boolean floating;

    private final ItemStack[] books = new ItemStack[CAPACITY];
    private static final int COLOR_COUNT = 9;
    private static final int ANGLE_STEPS = 32;
    private static final float ANGLE_STEP_DEGREES = 360.0F / ANGLE_STEPS;

    private final int[] colors = new int[CAPACITY];
    private final int[] angleSteps = new int[CAPACITY];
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
        this.rollVisual(index, this.worldObj != null ? this.worldObj.rand : new Random());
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

    public boolean isFloating() {
        return this.floating;
    }

    public void setFloating(boolean floating) {
        if (this.floating == floating) {
            return;
        }
        this.floating = floating;
        this.syncState();
    }

    /** Top of the highest book in pile-local block units, covering the full bob range when floating. */
    public float getVisualHeight() {
        int count = this.getBookCount();
        if (!this.floating) {
            return count * 0.25F;
        }
        return getFloatingBookBottom(count - 1) + 0.25F + 0.1F;
    }

    /** Resting bottom of a floating book in pile-local block units, before the rendered bob. */
    public static float getFloatingBookBottom(int index) {
        return FLOAT_BASE_OFFSET + index * FLOAT_SPACING;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(
                this.xCoord - 0.25D, this.yCoord, this.zCoord - 0.25D,
                this.xCoord + 1.25D, this.yCoord + 2.0D, this.zCoord + 1.25D);
    }

    public int getVisualType(int index) {
        if (index < 0 || index >= CAPACITY) {
            return 0;
        }
        ItemStack stack = this.books[index];
        if (stack != null && stack.getItem() == Items.enchanted_book) {
            return 9;
        } else if (stack != null && stack.getItem() == Items.writable_book) {
            return 10;
        } else if (stack != null && stack.getItem() == Items.written_book) {
            return 11;
        }
        return this.colors[index];
    }

    public float getVisualAngle(int index) {
        return index >= 0 && index < CAPACITY ? this.angleSteps[index] * ANGLE_STEP_DEGREES : 0.0F;
    }

    public boolean isRenderMeshDirty(int brightness) {
        return this.visualsDirty || this.cachedRenderBrightness != brightness;
    }

    public void markRenderMeshBuilt(int brightness) {
        this.visualsDirty = false;
        this.cachedRenderBrightness = brightness;
    }

    /**
     * Rolls a fresh plain-book color and resting angle for one slot when a book is placed.
     * Colors stay unique among the plain books below it, as in Supplementaries' piles.
     */
    private void rollVisual(int index, Random random) {
        int[] remainingColors = new int[COLOR_COUNT];
        int remainingCount = 0;
        for (int color = 0; color < COLOR_COUNT; color++) {
            boolean used = false;
            for (int below = 0; below < index; below++) {
                if (this.colors[below] == color) {
                    used = true;
                    break;
                }
            }
            if (!used) {
                remainingColors[remainingCount++] = color;
            }
        }
        this.colors[index] = remainingColors[random.nextInt(remainingCount)];
        this.angleSteps[index] = random.nextInt(ANGLE_STEPS);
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
            bookTag.setByte("Color", (byte)this.colors[i]);
            bookTag.setByte("Angle", (byte)this.angleSteps[i]);
            this.books[i].writeToNBT(bookTag);
            list.appendTag(bookTag);
        }
        tag.setTag("Books", list);
        tag.setBoolean("Floating", this.floating);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.clearBooks();
        this.floating = tag.getBoolean("Floating");
        NBTTagList list = tag.getTagList("Books", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound bookTag = list.getCompoundTagAt(i);
            int slot = bookTag.getByte("Slot") & 255;
            if (slot < this.books.length) {
                this.books[slot] = ItemStack.loadItemStackFromNBT(bookTag);
                this.colors[slot] = Math.min(COLOR_COUNT - 1, bookTag.getByte("Color") & 255);
                this.angleSteps[slot] = (bookTag.getByte("Angle") & 255) % ANGLE_STEPS;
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
