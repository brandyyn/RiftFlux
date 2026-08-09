/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.WorldServer
 */
package rpgInventory.gui.rpginv;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.packets.PacketSyncOtherInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;

class SlotRpgArmor
extends Slot {
    public int slotIndex;
    public EntityPlayer player;

    SlotRpgArmor(PlayerRpgInventory par2IInventory, int par3, int par4, int par5, EntityPlayer player) {
        super((IInventory)par2IInventory, par3, par4, par5);
        this.player = player;
        this.slotIndex = par3;
    }

    public boolean canTakeStack(EntityPlayer par1EntityPlayer) {
        this.player = par1EntityPlayer;
        return super.canTakeStack(par1EntityPlayer);
    }

    public int getSlotStackLimit() {
        return 1;
    }

    public boolean isItemValid(ItemStack par1ItemStack) {
        if (par1ItemStack == null) {
            return true;
        }
        if (par1ItemStack.getItem() instanceof ItemRpgInvArmor) {
            ItemRpgInvArmor tmp = (ItemRpgInvArmor)par1ItemStack.getItem();
            switch (this.slotIndex) {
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
                    return tmp.armorType == 5 && par1ItemStack.getItemDamage() > 0;
                }
            }
            return false;
        }
        return false;
    }

    public void onSlotChanged() {
        if (!this.player.worldObj.isRemote) {
            ((WorldServer)this.player.worldObj).getEntityTracker().func_151248_b((Entity)this.player, RpgInventoryMod.SNW.getPacketFrom((IMessage)new PacketSyncOtherInventory(this.player)));
        }
        super.onSlotChanged();
    }

    public void putStack(ItemStack par1ItemStack) {
        if (this.inventory != null) {
            this.inventory.setInventorySlotContents(this.slotIndex, par1ItemStack);
        }
        this.onSlotChanged();
    }
}

