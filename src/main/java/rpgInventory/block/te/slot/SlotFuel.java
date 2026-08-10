/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package rpgInventory.block.te.slot;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import rpgInventory.block.te.TEMold;

public class SlotFuel
extends Slot {
    public final int slotID;

    public SlotFuel(IInventory inv, int slotID, int y, int z) {
        super(inv, slotID, y, z);
        this.slotID = slotID;
    }

    public boolean isItemValid(ItemStack par1ItemStack) {
        return TEMold.isItemFuel(par1ItemStack);
    }

    public void onSlotChange(ItemStack par1ItemStack, ItemStack par2ItemStack) {
        this.inventory.setInventorySlotContents(this.slotID, par2ItemStack);
    }
}
