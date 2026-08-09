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
import rpgInventory.handlers.packets.PacketHelper;
import rpgInventory.handlers.packets.PacketSyncOtherInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;

public class PlayerRpgInventory
implements IInventory,
IExtendedEntityProperties {
    public ItemStack[] armorSlots = new ItemStack[7];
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
        if (this.armorSlots[par1] != null) {
            if (this.armorSlots[par1].stackSize <= par2) {
                ItemStack var3 = this.armorSlots[par1];
                this.armorSlots[par1] = null;
                this.markDirty();
                return var3;
            }
            ItemStack var3 = this.armorSlots[par1].splitStack(par2);
            if (this.armorSlots[par1].stackSize == 0) {
                this.armorSlots[par1] = null;
            }
            this.markDirty();
            return var3;
        }
        return null;
    }

    public void dropJewels(EntityPlayer player) {
        PlayerRpgInventory rpg = this;
        for (int var1 = 0; var1 < rpg.armorSlots.length; ++var1) {
            if (rpg.armorSlots[var1] == null) continue;
            player.dropPlayerItemWithRandomChoice(rpg.armorSlots[var1], true);
            rpg.armorSlots[var1] = null;
        }
    }

    private int findJewel(Item par1) {
        for (int var2 = 0; var2 < this.armorSlots.length; ++var2) {
            if (this.armorSlots[var2] == null || this.armorSlots[var2].getItem() != par1) continue;
            return var2;
        }
        return -1;
    }

    public ItemStack getCloak() {
        return this.armorSlots[2];
    }

    public ItemStack getCrystal() {
        return this.armorSlots[6];
    }

    public ItemStack getGloves() {
        return this.armorSlots[3];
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
        ItemStack[] var2 = this.armorSlots;
        if (par1 >= var2.length) {
            par1 -= var2.length;
            var2 = this.armorSlots;
        }
        return var2[par1];
    }

    public ItemStack getJewelInSlot(int par1) {
        return this.armorSlots[par1];
    }

    public ItemStack getNecklace() {
        return this.armorSlots[0];
    }

    public EntityPlayer getPlayer() {
        return this.player;
    }

    public ItemStack getRing1() {
        return this.armorSlots[4];
    }

    public ItemStack getRing2() {
        return this.armorSlots[5];
    }

    public ItemStack getShield() {
        return this.armorSlots[1];
    }

    public int getSizeInventory() {
        return this.armorSlots.length;
    }

    public ItemStack getStackInSlot(int par1) {
        if (par1 >= 0 && par1 < this.armorSlots.length) {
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
        for (int i = 0; i < nbttaglist.tagCount(); ++i) {
            NBTTagCompound nbttagcompound1 = nbttaglist.getCompoundTagAt(i);
            byte b0 = nbttagcompound1.getByte("Slot");
            if (b0 < 0 || b0 >= this.getSizeInventory()) continue;
            this.setInventorySlotContents(b0, ItemStack.loadItemStackFromNBT((NBTTagCompound)nbttagcompound1));
        }
    }

    public void saveNBTData(NBTTagCompound compound) {
        this.writeToNBT(compound);
    }

    public void setInventorySlotContents(int par1, ItemStack par2ItemStack) {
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
        for (int i = 0; i < 7; ++i) {
            this.armorSlots[i] = playerRpgInventory.armorSlots[i];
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
