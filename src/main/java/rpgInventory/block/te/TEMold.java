package rpgInventory.block.te;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class TEMold extends TileEntity implements IInventory {
    private static final Object2IntOpenHashMap<Item> FUEL_TIMES = new Object2IntOpenHashMap<Item>();
    private final ItemStack[] stacks = new ItemStack[5];
    public int goldBurnTime;
    public int goldItemBurnTime;
    public int goldCookTime;
    public int front;
    private boolean active;
    private static final int SMELT_TIME = 800;

    static {
        FUEL_TIMES.defaultReturnValue(0);
    }

    public static void addFuelBlock(Block block, int time) {
        addFuelItem(Item.getItemFromBlock(block), time);
    }

    public static void addFuelItem(Item item, int time) {
        if (item != null && !FUEL_TIMES.containsKey(item)) {
            FUEL_TIMES.put(item, time);
        }
    }

    public static void clearFuels() {
        FUEL_TIMES.clear();
    }

    public static int getItemTime(ItemStack stack) {
        return stack == null || stack.getItem() == null ? 0 : FUEL_TIMES.getInt(stack.getItem());
    }

    public static boolean isItemFuel(ItemStack stack) {
        return getItemTime(stack) > 0;
    }

    public static boolean isMineral(ItemStack stack) {
        return MoldRecipes.isIngredient(stack);
    }

    public static boolean isMold(ItemStack stack) {
        return MoldRecipes.isMold(stack);
    }

    public static boolean isCatalyst(ItemStack stack) {
        return MoldRecipes.isCatalyst(stack);
    }

    private MoldRecipes.Recipe currentRecipe() {
        return MoldRecipes.find(stacks[3], stacks[2], stacks[1]);
    }

    private boolean canSmelt() {
        MoldRecipes.Recipe recipe = currentRecipe();
        if (recipe == null) {
            return false;
        }
        ItemStack result = recipe.getOutput();
        ItemStack output = stacks[4];
        if (output == null) {
            return true;
        }
        if (!output.isItemEqual(result) || !ItemStack.areItemStackTagsEqual(output, result)) {
            return false;
        }
        return output.stackSize + result.stackSize <= Math.min(getInventoryStackLimit(), output.getMaxStackSize());
    }

    public void produceJewel() {
        MoldRecipes.Recipe recipe = currentRecipe();
        if (recipe == null || !canSmelt()) {
            return;
        }
        ItemStack result = recipe.getOutput();
        if (stacks[4] == null) {
            stacks[4] = result;
        } else {
            stacks[4].stackSize += result.stackSize;
        }
        consumeSlot(3);
        consumeSlot(1);
        consumeSlot(2);
        markDirty();
    }

    private void consumeSlot(int slot) {
        ItemStack stack = stacks[slot];
        if (stack == null) {
            return;
        }
        --stack.stackSize;
        if (stack.stackSize <= 0) {
            Item container = stack.getItem().getContainerItem();
            stacks[slot] = container == null ? null : new ItemStack(container);
        }
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        boolean dirty = false;
        if (goldBurnTime > 0) {
            --goldBurnTime;
        }
        if (goldBurnTime == 0 && canSmelt()) {
            goldItemBurnTime = goldBurnTime = getItemTime(stacks[0]);
            if (goldBurnTime > 0) {
                consumeSlot(0);
                dirty = true;
            }
        }
        if (goldBurnTime > 0 && canSmelt()) {
            if (++goldCookTime >= SMELT_TIME) {
                goldCookTime = 0;
                produceJewel();
                dirty = true;
            }
        } else if (goldCookTime != 0) {
            goldCookTime = 0;
            dirty = true;
        }
        boolean nowActive = goldBurnTime > 0;
        if (active != nowActive) {
            active = nowActive;
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            dirty = true;
        }
        if (dirty) {
            markDirty();
        }
    }

    public boolean isActive() { return active; }
    public boolean isBurning() { return goldBurnTime > 0; }
    public int getProgressScaled(int scale) { return goldCookTime * scale / SMELT_TIME; }
    public int getTimeRemainingScaled(int scale) {
        int total = goldItemBurnTime == 0 ? 100 : goldItemBurnTime;
        return goldBurnTime * scale / total;
    }
    public int getFrontDirection() { return front; }
    public void setFrontDirection(int direction) { front = direction; }

    @Override public int getSizeInventory() { return stacks.length; }
    @Override public ItemStack getStackInSlot(int slot) { return stacks[slot]; }
    @Override public ItemStack decrStackSize(int slot, int amount) {
        ItemStack stack = stacks[slot];
        if (stack == null) return null;
        if (stack.stackSize <= amount) {
            stacks[slot] = null;
            markDirty();
            return stack;
        }
        ItemStack split = stack.splitStack(amount);
        if (stack.stackSize == 0) stacks[slot] = null;
        markDirty();
        return split;
    }
    @Override public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = stacks[slot];
        stacks[slot] = null;
        return stack;
    }
    @Override public void setInventorySlotContents(int slot, ItemStack stack) {
        stacks[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
        markDirty();
    }
    @Override public String getInventoryName() { return "container.rpginventory.moldForge"; }
    @Override public boolean hasCustomInventoryName() { return false; }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
                && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }
    @Override public void openInventory() { }
    @Override public void closeInventory() { }
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) {
        switch (slot) {
            case 0: return isItemFuel(stack);
            case 1: return isCatalyst(stack);
            case 2: return isMold(stack);
            case 3: return isMineral(stack);
            default: return false;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int i = 0; i < stacks.length; ++i) stacks[i] = null;
        NBTTagList list = tag.getTagList("Inventory", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound itemTag = list.getCompoundTagAt(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot < stacks.length) stacks[slot] = ItemStack.loadItemStackFromNBT(itemTag);
        }
        front = tag.getInteger("FrontDirection");
        goldBurnTime = tag.getInteger("BurnTime");
        goldCookTime = tag.getInteger("CookTime");
        goldItemBurnTime = tag.getInteger("ItemBurnTime");
        active = tag.getBoolean("Active");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < stacks.length; ++i) {
            if (stacks[i] == null) continue;
            NBTTagCompound itemTag = new NBTTagCompound();
            itemTag.setByte("Slot", (byte)i);
            stacks[i].writeToNBT(itemTag);
            list.appendTag((NBTBase)itemTag);
        }
        tag.setTag("Inventory", list);
        tag.setInteger("FrontDirection", front);
        tag.setInteger("BurnTime", goldBurnTime);
        tag.setInteger("CookTime", goldCookTime);
        tag.setInteger("ItemBurnTime", goldItemBurnTime);
        tag.setBoolean("Active", active);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }
}
