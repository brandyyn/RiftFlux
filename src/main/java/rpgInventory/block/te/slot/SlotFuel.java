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

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SlotFuel
extends Slot {
    public final int slotID;

    public SlotFuel(IInventory inv, int slotID, int y, int z) {
        super(inv, slotID, y, z);
        this.slotID = slotID;
    }

    public boolean isItemValid(ItemStack par1ItemStack) {
        return par1ItemStack.getItem() == Items.coal || par1ItemStack.getItem().equals(Items.lava_bucket) || par1ItemStack.getItem().equals(Items.blaze_rod) || Item.getItemFromBlock((Block)Blocks.coal_block) == par1ItemStack.getItem();
    }

    public void onSlotChange(ItemStack par1ItemStack, ItemStack par2ItemStack) {
        this.inventory.setInventorySlotContents(this.slotID, par2ItemStack);
    }
}

