/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLLog
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.nbt.NBTTagList
 *  net.minecraft.world.World
 *  net.minecraft.world.WorldServer
 *  net.minecraftforge.common.IExtendedEntityProperties
 */
package rpgInventory.gui.rpginv;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IExtendedEntityProperties;
import rpgInventory.RpgInventoryMod;
import com.voidsrift.riftflux.rpginventory.RpgInventoryBaubleBridge;
import rpgInventory.handlers.packets.PacketHelper;
import rpgInventory.handlers.packets.PacketSyncOtherInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;

public class PlayerRpgInventory
implements IInventory,
IExtendedEntityProperties {
    /** Compatibility mirror for old integrations; canonical storage is Baubles. */
    public final ItemStack[] armorSlots = new ItemStack[RpgInventoryBaubleBridge.SLOT_COUNT];
    public EntityPlayer player;
    private boolean isBlocking;
    public static final String EXT_PROP_NAME = "RpgInventory";
    private static final String tagName = "RpgInventory";

    public static final PlayerRpgInventory get(EntityPlayer p) {
        return (PlayerRpgInventory)p.getExtendedProperties("RpgInventory");
    }

    public static final void register(EntityPlayer player) {
        if (player != null) {
            player.registerExtendedProperties("RpgInventory", (IExtendedEntityProperties)new PlayerRpgInventory(player));
            FMLLog.getLogger().info("Player properties registered");
        }
    }

    public PlayerRpgInventory(EntityPlayer p) {
        if (p != null) {
            this.player = p;
        }
    }

    public void closeInventory() {
        if (!this.player.worldObj.isRemote) {
            PacketHelper.syncOwnInventory((EntityPlayerMP)this.player, this);
        }
    }

    public ItemStack decrStackSize(int par1, int par2) {
        if (par1 < 0 || par1 >= this.getSizeInventory() || par2 <= 0) {
            return null;
        }
        if (RpgInventoryBaubleBridge.isCanonicalSlot(this.player, par1)) {
            ItemStack result = RpgInventoryBaubleBridge.decrStackSize(this.player, par1, par2);
            this.armorSlots[par1] = this.getStackInSlot(par1);
            return result;
        }
        if (this.armorSlots[par1] != null) {
            if (this.armorSlots[par1].stackSize <= par2) {
                ItemStack result = this.armorSlots[par1];
                this.armorSlots[par1] = null;
                this.markDirty();
                return result;
            }
            ItemStack result = this.armorSlots[par1].splitStack(par2);
            if (this.armorSlots[par1].stackSize == 0) {
                this.armorSlots[par1] = null;
            }
            this.markDirty();
            return result;
        }
        return null;
    }

    public void dropJewels(EntityPlayer player) {
        if (player == null) {
            return;
        }
        for (int slot = 0; slot < this.getSizeInventory(); ++slot) {
            // Baubles' death handler owns canonical slots (and RiftFlux's
            // gravestone compatibility captures them before that handler runs).
            if (RpgInventoryBaubleBridge.isCanonicalSlot(player, slot)) {
                continue;
            }
            ItemStack stack = this.getStackInSlot(slot);
            if (stack == null) continue;
            player.dropPlayerItemWithRandomChoice(stack, true);
            this.setInventorySlotContents(slot, null);
        }
    }

    private int findJewel(Item par1) {
        for (int slot = 0; slot < this.getSizeInventory(); ++slot) {
            ItemStack stack = this.getStackInSlot(slot);
            if (stack != null && stack.getItem() == par1) {
                return slot;
            }
        }
        return -1;
    }

    public ItemStack getCloak() {
        return this.getStackInSlot(2);
    }

    public ItemStack getCrystal() {
        return this.getStackInSlot(6);
    }

    public ItemStack getGloves() {
        return this.getStackInSlot(3);
    }

    public String getInventoryName() {
        return "container.rpginventory";
    }

    public int getInventoryStackLimit() {
        return 1;
    }

    public boolean getJewel(Item par1) {
        int var2 = this.findJewel(par1);
        return var2 >= 0;
    }

    public ItemStack getJewelFromStack(int par1) {
        return this.getStackInSlot(par1);
    }

    public ItemStack getJewelInSlot(int par1) {
        return this.getStackInSlot(par1);
    }

    public ItemStack getNecklace() {
        return this.getStackInSlot(0);
    }

    public EntityPlayer getPlayer() {
        return this.player;
    }

    public ItemStack getRing1() {
        return this.getStackInSlot(4);
    }

    public ItemStack getRing2() {
        return this.getStackInSlot(5);
    }

    public ItemStack getShield() {
        return this.getStackInSlot(1);
    }

    public int getSizeInventory() {
        return RpgInventoryBaubleBridge.SLOT_COUNT;
    }

    public ItemStack getStackInSlot(int par1) {
        if (par1 >= 0 && par1 < this.getSizeInventory()) {
            ItemStack stack = RpgInventoryBaubleBridge.getStack(this.player, par1);
            if (RpgInventoryBaubleBridge.isCanonicalSlot(this.player, par1)) {
                this.armorSlots[par1] = stack;
                return stack;
            }
            return this.armorSlots[par1];
        }
        return null;
    }

    public ItemStack getStackInSlotOnClosing(int par1) {
        if (!this.player.worldObj.isRemote) {
            PacketHelper.syncOwnInventory((EntityPlayerMP)this.player, this);
        }
        return null;
    }

    public boolean hasClass(String rpgenum) {
        return RpgInventoryMod.playerHasClass(this.player, rpgenum);
    }

    public boolean hasCustomInventoryName() {
        return false;
    }

    public void init(Entity entity, World world) {
    }

    public boolean isItemValidForSlot(int i, ItemStack itemstack) {
        if (itemstack.getItem() instanceof ItemRpgInvArmor) {
            ItemRpgInvArmor tmp = (ItemRpgInvArmor)itemstack.getItem();
            switch (i) {
                case 0: {
                    return tmp.armorType == 0;
                }
                case 1: {
                    return tmp.armorType == 1;
                }
                case 2: {
                    return tmp.armorType == 2;
                }
                case 3: {
                    return tmp.armorType == 3;
                }
                case 4: {
                    return tmp.armorType == 4;
                }
                case 5: {
                    return tmp.armorType == 4;
                }
                case 6: {
                    return tmp.armorType == 5 && itemstack.getItemDamage() > 0;
                }
            }
            return false;
        }
        return false;
    }

    public boolean isUseableByPlayer(EntityPlayer par1EntityPlayer) {
        return par1EntityPlayer.getDistanceSqToEntity((Entity)this.player) <= 64.0;
    }

    public void loadNBTData(NBTTagCompound compound) {
        this.readFromNBT(compound);
    }

    public void markDirty() {
        if (!this.player.worldObj.isRemote) {
            PacketHelper.syncOwnInventory((EntityPlayerMP)this.player, this);
        }
    }

    public void openInventory() {
    }

    public void readFromNBT(NBTTagCompound tagcompound) {
        this.setBlocking(tagcompound.getBoolean("isBlocking"));
        NBTTagList nbttaglist = tagcompound.getTagList("RpgInventory", 10);
        ItemStack[] legacy = new ItemStack[this.getSizeInventory()];
        for (int i = 0; i < nbttaglist.tagCount(); ++i) {
            NBTTagCompound nbttagcompound1 = nbttaglist.getCompoundTagAt(i);
            byte b0 = nbttagcompound1.getByte("Slot");
            if (b0 < 0 || b0 >= this.getSizeInventory()) continue;
            legacy[b0] = ItemStack.loadItemStackFromNBT((NBTTagCompound)nbttagcompound1);
        }
        // Old worlds stored this array on RPGInventory's properties. Import it
        // only into empty Baubles slots; existing Baubles data remains the
        // source of truth.
        RpgInventoryBaubleBridge.migrateLegacySlots(this.player, legacy);
        for (int slot = 0; slot < this.getSizeInventory(); ++slot) {
            if (!RpgInventoryBaubleBridge.isCanonicalSlot(this.player, slot)) {
                this.armorSlots[slot] = legacy[slot];
            } else {
                this.armorSlots[slot] = this.getStackInSlot(slot);
            }
        }
    }

    public void saveNBTData(NBTTagCompound compound) {
        this.writeToNBT(compound);
    }

    public void setInventorySlotContents(int par1, ItemStack par2ItemStack) {
        if (par1 < 0 || par1 >= this.getSizeInventory()) {
            return;
        }
        if (RpgInventoryBaubleBridge.isCanonicalSlot(this.player, par1)) {
            RpgInventoryBaubleBridge.setStack(this.player, par1, par2ItemStack);
        }
        this.armorSlots[par1] = par2ItemStack;
    }

    public void writeToNBT(NBTTagCompound tagcompound) {
        tagcompound.setBoolean("isBlocking", this.isBlocking());
        NBTTagList nbttaglist = new NBTTagList();
        for (int i = 0; i < this.getSizeInventory(); ++i) {
            if (this.getStackInSlot(i) == null) continue;
            NBTTagCompound nbttagcompound1 = new NBTTagCompound();
            nbttagcompound1.setByte("Slot", (byte)i);
            this.getStackInSlot(i).writeToNBT(nbttagcompound1);
            nbttaglist.appendTag((NBTBase)nbttagcompound1);
        }
        tagcompound.setTag("RpgInventory", (NBTBase)nbttaglist);
    }

    public void copyOver(PlayerRpgInventory playerRpgInventory) {
        if (playerRpgInventory == null) {
            return;
        }
        for (int i = 0; i < this.getSizeInventory(); ++i) {
            this.setInventorySlotContents(i, playerRpgInventory.getStackInSlot(i));
        }
    }

    public boolean isBlocking() {
        return this.isBlocking;
    }

    public void setBlocking(boolean b) {
        this.isBlocking = b;
        if (!this.player.worldObj.isRemote) {
            ((WorldServer)this.player.worldObj).getEntityTracker().func_151248_b((Entity)this.player, RpgInventoryMod.SNW.getPacketFrom((IMessage)new PacketSyncOtherInventory(this.player)));
        }
    }
}
