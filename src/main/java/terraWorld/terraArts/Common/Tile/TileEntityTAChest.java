/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  DummyCore.Utils.MiscUtils
 *  cpw.mods.fml.common.Loader
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.nbt.NBTTagList
 *  net.minecraft.network.NetworkManager
 *  net.minecraft.network.play.server.S35PacketUpdateTileEntity
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.world.WorldProvider
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraftforge.common.BiomeDictionary
 *  net.minecraftforge.common.BiomeDictionary$Type
 */
package terraWorld.terraArts.Common.Tile;

import cpw.mods.fml.common.Loader;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import terraWorld.terraArts.Utils.EnumOverlay;

public class TileEntityTAChest
extends TileEntity
implements ISidedInventory {
    private static final int[] ALL_SLOTS_9 = createSlotIndexes(9);
    private static final int[] ALL_SLOTS_18 = createSlotIndexes(18);
    public int textureIndex = -1;
    public int rarity = -1;
    public boolean unlocked = false;
    /** Vanilla/TerraMine-compatible lid animation state. */
    public float lidAngle;
    public float prevLidAngle;
    public int numUsingPlayers;
    private int ticksSinceSync;
    /**
     * Inventory storage is protected so RiftFlux chest variants can expose a
     * different, fixed slot count without duplicating the whole chest NBT and
     * inventory implementation.
     */
    protected ItemStack[] dispenserContents = new ItemStack[9];
    private Random dispenserRandom = new Random();
    protected String customName;

    /** Resize the backing inventory while preserving existing stacks. */
    protected final void resizeInventory(int size) {
        int targetSize = Math.max(1, size);
        if (this.dispenserContents.length == targetSize) {
            return;
        }
        ItemStack[] resized = new ItemStack[targetSize];
        System.arraycopy(
                this.dispenserContents,
                0,
                resized,
                0,
                Math.min(this.dispenserContents.length, targetSize));
        this.dispenserContents = resized;
    }

    public void initChest() {
        int x = this.xCoord;
        int y = this.yCoord;
        int z = this.zCoord;
        BiomeGenBase b = this.worldObj.getBiomeGenForCoords(x, z);
        float temperature = b.getFloatTemperature(x, y, z);
        float rainfall = b.rainfall;
        WorldProvider p = this.worldObj.provider;
        if (p != null) {
            boolean hellWorld = p.isHellWorld;
            boolean hasNoSky = p.hasNoSky;
            BiomeDictionary.Type[] t = BiomeDictionary.getTypesForBiome((BiomeGenBase)b);
            List<BiomeDictionary.Type> tp = Arrays.asList(t);
            if (com.voidsrift.riftflux.util.ModPresence.isLoaded((String)"Thaumcraft")) {
                if ("thaumcraft.common.lib.world.dim.WorldProviderOuter".equals(p.getClass().getName())) {
                    this.textureIndex = EnumOverlay.ELDRITCH.getID();
                    return;
                }
            }
            if (p.dimensionId == 1) {
                this.textureIndex = EnumOverlay.END.getID();
                return;
            }
            if (hellWorld) {
                this.textureIndex = EnumOverlay.HELL.getID();
                return;
            }
            if (tp.contains(BiomeDictionary.Type.SANDY)) {
                this.textureIndex = EnumOverlay.SURFACE_DESERT.getID();
                return;
            }
            if (tp.contains(BiomeDictionary.Type.SWAMP)) {
                this.textureIndex = EnumOverlay.SURFACE_SWAMP.getID();
                return;
            }
            if (y > p.getAverageGroundLevel()) {
                if (tp.contains(BiomeDictionary.Type.JUNGLE)) {
                    this.textureIndex = EnumOverlay.SURFACE_JUNGLE.getID();
                    return;
                }
                this.textureIndex = EnumOverlay.SURFACE_GENERIC.getID();
                return;
            }
            if (tp.contains(BiomeDictionary.Type.JUNGLE)) {
                this.textureIndex = EnumOverlay.UNDERGROUND_JUNGLE.getID();
                return;
            }
            if (tp.contains(BiomeDictionary.Type.COLD)) {
                this.textureIndex = EnumOverlay.UNDERGROUND_COLD.getID();
                return;
            }
            this.textureIndex = EnumOverlay.UNDERGROUND_GENERIC.getID();
            return;
        }
    }

    public int getSizeInventory() {
        return 9;
    }

    public ItemStack getStackInSlot(int par1) {
        return this.dispenserContents[par1];
    }

    public ItemStack decrStackSize(int par1, int par2) {
        if (this.dispenserContents[par1] != null) {
            if (this.dispenserContents[par1].stackSize <= par2) {
                ItemStack itemstack = this.dispenserContents[par1];
                this.dispenserContents[par1] = null;
                this.markDirty();
                return itemstack;
            }
            ItemStack itemstack = this.dispenserContents[par1].splitStack(par2);
            if (this.dispenserContents[par1].stackSize == 0) {
                this.dispenserContents[par1] = null;
            }
            this.markDirty();
            return itemstack;
        }
        return null;
    }

    public ItemStack getStackInSlotOnClosing(int par1) {
        if (this.dispenserContents[par1] != null) {
            ItemStack itemstack = this.dispenserContents[par1];
            this.dispenserContents[par1] = null;
            return itemstack;
        }
        return null;
    }

    public int getRandomStackFromInventory() {
        int i = -1;
        int j = 1;
        for (int k = 0; k < this.dispenserContents.length; ++k) {
            if (this.dispenserContents[k] == null || this.dispenserRandom.nextInt(j++) != 0) continue;
            i = k;
        }
        return i;
    }

    public void setInventorySlotContents(int par1, ItemStack par2ItemStack) {
        this.dispenserContents[par1] = par2ItemStack;
        if (par2ItemStack != null && par2ItemStack.stackSize > this.getInventoryStackLimit()) {
            par2ItemStack.stackSize = this.getInventoryStackLimit();
        }
        this.markDirty();
    }

    public int addItem(ItemStack par1ItemStack) {
        for (int i = 0; i < this.dispenserContents.length; ++i) {
            if (this.dispenserContents[i] != null && this.dispenserContents[i].stackSize != 0) continue;
            this.setInventorySlotContents(i, par1ItemStack);
            return i;
        }
        return -1;
    }

    public String getInvName() {
        return "container.terraarts.chest";
    }

    public boolean onPlaced() {
        if (this.worldObj != null) {
            this.markDirty();
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
        return true;
    }

    @Override
    public net.minecraft.network.Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    public void setCustomName(String par1Str) {
        this.customName = par1Str;
    }

    public boolean isInvNameLocalized() {
        return this.customName != null;
    }

    public void readFromNBT(NBTTagCompound par1NBTTagCompound) {
        super.readFromNBT(par1NBTTagCompound);
        NBTTagList nbttaglist = par1NBTTagCompound.getTagList("Items", 10);
        this.dispenserContents = new ItemStack[this.getSizeInventory()];
        this.rarity = par1NBTTagCompound.getInteger("rarity");
        this.textureIndex = par1NBTTagCompound.getInteger("textureIndex");
        this.unlocked = par1NBTTagCompound.getBoolean("unlocked");
        for (int i = 0; i < nbttaglist.tagCount(); ++i) {
            NBTTagCompound nbttagcompound1 = nbttaglist.getCompoundTagAt(i);
            int j = nbttagcompound1.getByte("Slot") & 0xFF;
            if (j < 0 || j >= this.dispenserContents.length) continue;
            this.dispenserContents[j] = ItemStack.loadItemStackFromNBT((NBTTagCompound)nbttagcompound1);
        }
        if (par1NBTTagCompound.hasKey("CustomName")) {
            this.customName = par1NBTTagCompound.getString("CustomName");
        }
    }

    public void writeToNBT(NBTTagCompound par1NBTTagCompound) {
        super.writeToNBT(par1NBTTagCompound);
        NBTTagList nbttaglist = new NBTTagList();
        par1NBTTagCompound.setInteger("rarity", this.rarity);
        par1NBTTagCompound.setInteger("textureIndex", this.textureIndex);
        par1NBTTagCompound.setBoolean("unlocked", this.unlocked);
        for (int i = 0; i < this.dispenserContents.length; ++i) {
            if (this.dispenserContents[i] == null) continue;
            NBTTagCompound nbttagcompound1 = new NBTTagCompound();
            nbttagcompound1.setByte("Slot", (byte)i);
            this.dispenserContents[i].writeToNBT(nbttagcompound1);
            nbttaglist.appendTag((NBTBase)nbttagcompound1);
        }
        par1NBTTagCompound.setTag("Items", (NBTBase)nbttaglist);
        if (this.isInvNameLocalized()) {
            par1NBTTagCompound.setString("CustomName", this.customName);
        }
    }

    public int getInventoryStackLimit() {
        return 64;
    }

    public boolean isUseableByPlayer(EntityPlayer par1EntityPlayer) {
        return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this ? false : par1EntityPlayer.getDistanceSq((double)this.xCoord + 0.5, (double)this.yCoord + 0.5, (double)this.zCoord + 0.5) <= 64.0;
    }

    public void openChest() {
        openInventory();
    }

    public void closeChest() {
        closeInventory();
    }

    public boolean isItemValidForSlot(int par1, ItemStack par2ItemStack) {
        return true;
    }

    public String getInventoryName() {
        return this.getInvName();
    }

    public boolean hasCustomInventoryName() {
        return this.isInvNameLocalized();
    }

    public void openInventory() {
        if (this.worldObj == null) return;
        if (this.numUsingPlayers < 0) {
            this.numUsingPlayers = 0;
        }
        ++this.numUsingPlayers;
        this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord,
                this.getBlockType(), 1, this.numUsingPlayers);
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord - 1, this.zCoord, this.getBlockType());
    }

    public void closeInventory() {
        if (this.worldObj == null) return;
        if (this.numUsingPlayers > 0) --this.numUsingPlayers;
        this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord,
                this.getBlockType(), 1, this.numUsingPlayers);
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord - 1, this.zCoord, this.getBlockType());
    }

    @Override
    public boolean receiveClientEvent(int event, int value) {
        if (event == 1) {
            this.numUsingPlayers = Math.max(0, value);
            return true;
        }
        return super.receiveClientEvent(event, value);
    }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (this.worldObj == null) {
            return;
        }
        ++this.ticksSinceSync;

        // Recover from a player disconnecting or a GUI being replaced without
        // sending the normal close callback. This is the same infrequent
        // reconciliation used by vanilla chests, not an accessory scan.
        if (!this.worldObj.isRemote && this.numUsingPlayers != 0
                && (this.ticksSinceSync + this.xCoord + this.yCoord + this.zCoord) % 200 == 0) {
            this.numUsingPlayers = 0;
            List nearbyPlayers = this.worldObj.getEntitiesWithinAABB(
                    EntityPlayer.class,
                    AxisAlignedBB.getBoundingBox(
                            this.xCoord - 5.0D, this.yCoord - 5.0D, this.zCoord - 5.0D,
                            this.xCoord + 6.0D, this.yCoord + 6.0D, this.zCoord + 6.0D));
            for (Object value : nearbyPlayers) {
                if (value instanceof EntityPlayer && isUsingThisChest((EntityPlayer) value)) {
                    ++this.numUsingPlayers;
                }
            }
            this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord,
                    this.getBlockType(), 1, this.numUsingPlayers);
        }

        this.prevLidAngle = this.lidAngle;
        if (this.numUsingPlayers > 0 && this.lidAngle == 0.0F) {
            this.worldObj.playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D,
                    "random.chestopen", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
        }
        if (this.numUsingPlayers == 0 && this.lidAngle > 0.0F
                || this.numUsingPlayers > 0 && this.lidAngle < 1.0F) {
            float previousAngle = this.lidAngle;
            this.lidAngle += this.numUsingPlayers > 0 ? 0.1F : -0.1F;
            if (this.lidAngle < 0.5F && previousAngle >= 0.5F && this.numUsingPlayers == 0) {
                this.worldObj.playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D,
                        "random.chestclosed", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
            }
            if (this.lidAngle > 1.0F) {
                this.lidAngle = 1.0F;
            }
            if (this.lidAngle < 0.0F) {
                this.lidAngle = 0.0F;
            }
        }
    }

    private boolean isUsingThisChest(EntityPlayer player) {
        if (player.openContainer == null || player.openContainer.inventorySlots == null) {
            return false;
        }
        for (Object value : player.openContainer.inventorySlots) {
            if (value instanceof Slot && ((Slot) value).inventory == this) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        int size = this.getSizeInventory();
        if (size == ALL_SLOTS_9.length) return ALL_SLOTS_9;
        if (size == ALL_SLOTS_18.length) return ALL_SLOTS_18;
        return createSlotIndexes(size);
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return slot >= 0 && slot < this.getSizeInventory();
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return slot >= 0 && slot < this.getSizeInventory();
    }

    private static int[] createSlotIndexes(int size) {
        int[] slots = new int[Math.max(0, size)];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
        }
        return slots;
    }

    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        this.readFromNBT(pkt.func_148857_g());
        this.worldObj.markBlockRangeForRenderUpdate(this.xCoord - 3, this.yCoord - 3, this.zCoord - 3, this.xCoord + 3, this.yCoord + 3, this.zCoord + 3);
    }
}
