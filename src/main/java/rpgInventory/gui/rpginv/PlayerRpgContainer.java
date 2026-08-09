/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.inventory.Container
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.WorldServer
 */
package rpgInventory.gui.rpginv;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.gui.rpginv.SlotRpgArmor;
import rpgInventory.handlers.packets.PacketHelper;
import rpgInventory.handlers.packets.PacketSyncOtherInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;

public class PlayerRpgContainer
extends Container {
    public PlayerRpgInventory inventory;

    public PlayerRpgContainer(EntityPlayer player, PlayerRpgInventory inv) {
        int var4;
        if (inv == null) {
            inv = PlayerRpgInventory.get(player);
        }
        if (this.isPlayerNotUsingContainer(player)) {
            this.setPlayerIsPresent(player, true);
        }
        this.addSlotToContainer(new SlotRpgArmor(inv, 0, 6, 16, player));
        this.addSlotToContainer(new SlotRpgArmor(inv, 1, 6, 37, player));
        this.addSlotToContainer(new SlotRpgArmor(inv, 2, 82, 16, player));
        this.addSlotToContainer(new SlotRpgArmor(inv, 3, 82, 38, player));
        this.addSlotToContainer(new SlotRpgArmor(inv, 4, 82, 59, player));
        this.addSlotToContainer(new SlotRpgArmor(inv, 5, 6, 58, player));
        this.addSlotToContainer(new SlotRpgArmor(inv, 6, 105, 16, player));
        for (var4 = 0; var4 < 9; ++var4) {
            this.addSlotToContainer(new Slot((IInventory)player.inventory, var4, 8 + var4 * 18, 142));
        }
        for (var4 = 0; var4 < 3; ++var4) {
            for (int var5 = 0; var5 < 9; ++var5) {
                this.addSlotToContainer(new Slot((IInventory)player.inventory, var5 + (var4 + 1) * 9, 8 + var5 * 18, 84 + var4 * 18));
            }
        }
        this.inventory = inv;
    }

    public boolean canInteractWith(EntityPlayer var1) {
        return true;
    }

    public boolean doesGuiPauseGame() {
        return false;
    }

    public void onContainerClosed(EntityPlayer par1EntityPlayer) {
        if (!par1EntityPlayer.worldObj.isRemote) {
            if (this.inventory != null && par1EntityPlayer != null) {
                PacketHelper.syncOwnInventory((EntityPlayerMP)par1EntityPlayer, this.inventory);
            }
            ((WorldServer)par1EntityPlayer.worldObj).getEntityTracker().func_151248_b((Entity)par1EntityPlayer, RpgInventoryMod.SNW.getPacketFrom((IMessage)new PacketSyncOtherInventory(par1EntityPlayer)));
        }
        super.onContainerClosed(par1EntityPlayer);
    }

    public void onCraftMatrixChanged(IInventory par1IInventory) {
        super.onCraftMatrixChanged(par1IInventory);
    }

    public ItemStack slotClick(int par1, int par2, int par3, EntityPlayer par4EntityPlayer) {
        ItemStack rv = super.slotClick(par1, par2, par3, par4EntityPlayer);
        if (!par4EntityPlayer.worldObj.isRemote) {
            PacketHelper.syncOwnInventory((EntityPlayerMP)par4EntityPlayer, this.inventory);
        }
        return rv;
    }

    public ItemStack transferStackInSlot(EntityPlayer player, int slotnumber) {
        if (slotnumber - 7 >= 0) {
            ItemStack tmp1 = player.inventory.getStackInSlot(slotnumber - 7);
            if (tmp1 != null && tmp1.getItem() instanceof ItemRpgInvArmor) {
                ItemRpgInvArmor tmp = (ItemRpgInvArmor)tmp1.getItem();
                switch (tmp.armorType) {
                    case 0: {
                        if (((SlotRpgArmor)this.getSlot(0)).getStack() != null) {
                            return null;
                        }
                        player.inventory.setItemStack(player.inventory.getStackInSlot(slotnumber - 7));
                        player.inventory.setInventorySlotContents(slotnumber - 7, null);
                        this.slotClick(0, 0, 0, player);
                    }
                    case 1: {
                        if (((SlotRpgArmor)this.getSlot(1)).getStack() != null) {
                            return null;
                        }
                        player.inventory.setItemStack(player.inventory.getStackInSlot(slotnumber - 7));
                        player.inventory.setInventorySlotContents(slotnumber - 7, null);
                        this.slotClick(1, 0, 0, player);
                    }
                    case 2: {
                        if (((SlotRpgArmor)this.getSlot(2)).getStack() != null) {
                            return null;
                        }
                        player.inventory.setItemStack(player.inventory.getStackInSlot(slotnumber - 7));
                        player.inventory.setInventorySlotContents(slotnumber - 7, null);
                        this.slotClick(2, 0, 0, player);
                    }
                    case 3: {
                        if (((SlotRpgArmor)this.getSlot(3)).getStack() != null) {
                            return null;
                        }
                        player.inventory.setItemStack(player.inventory.getStackInSlot(slotnumber - 7));
                        player.inventory.setInventorySlotContents(slotnumber - 7, null);
                        this.slotClick(3, 0, 0, player);
                    }
                    case 4: {
                        if (((SlotRpgArmor)this.getSlot(4)).getStack() != null && ((SlotRpgArmor)this.getSlot(5)).getStack() != null) {
                            return null;
                        }
                        player.inventory.setItemStack(player.inventory.getStackInSlot(slotnumber - 7));
                        player.inventory.setInventorySlotContents(slotnumber - 7, null);
                        if (((SlotRpgArmor)this.getSlot(4)).getStack() == null) {
                            this.slotClick(4, 0, 0, player);
                        } else {
                            this.slotClick(5, 0, 0, player);
                        }
                    }
                    case 5: {
                        if (((SlotRpgArmor)this.getSlot(6)).getStack() != null) {
                            return null;
                        }
                        if (tmp1.getItemDamage() == 0) {
                            return null;
                        }
                        player.inventory.setItemStack(player.inventory.getStackInSlot(slotnumber - 7));
                        player.inventory.setInventorySlotContents(slotnumber - 7, null);
                        this.slotClick(6, 0, 0, player);
                    }
                }
            }
        } else if (this.inventory != null) {
            int i = 0;
            for (ItemStack is : player.inventory.mainInventory) {
                if (is == null) {
                    player.inventory.setInventorySlotContents(i, this.inventory.getStackInSlot(slotnumber));
                    this.inventory.setInventorySlotContents(slotnumber, null);
                    if (!player.worldObj.isRemote) {
                        ((WorldServer)player.worldObj).getEntityTracker().func_151248_b((Entity)player, RpgInventoryMod.SNW.getPacketFrom((IMessage)new PacketSyncOtherInventory(player)));
                    }
                    return null;
                }
                ++i;
            }
        }
        return null;
    }
}

