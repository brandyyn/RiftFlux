/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.item.EntityXPOrb
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 */
package rpgInventory.block.te.slot;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public class SlotMold
extends Slot {
    private EntityPlayer thePlayer;
    private int field_75228_b;

    public SlotMold(EntityPlayer par1EntityPlayer, IInventory par2IInventory, int par3, int par4, int par5) {
        super(par2IInventory, par3, par4, par5);
        this.thePlayer = par1EntityPlayer;
    }

    public ItemStack decrStackSize(int par1) {
        if (this.getHasStack()) {
            this.field_75228_b += Math.min(par1, this.getStack().stackSize);
        }
        return super.decrStackSize(par1);
    }

    public void onPickupFromSlot(EntityPlayer par1EntityPlayer, ItemStack par2ItemStack) {
        this.onCrafting(par2ItemStack);
        super.onPickupFromSlot(par1EntityPlayer, par2ItemStack);
    }

    public boolean isItemValid(ItemStack par1ItemStack) {
        return false;
    }

    protected void onCrafting(ItemStack par1ItemStack) {
        par1ItemStack.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.field_75228_b);
        if (!this.thePlayer.worldObj.isRemote) {
            int var4;
            int var2 = this.field_75228_b;
            float var3 = 0.0f;
            if (var3 == 0.0f) {
                var2 = 0;
            } else if (var3 < 1.0f) {
                var4 = MathHelper.floor_float((float)((float)var2 * var3));
                if (var4 < MathHelper.ceiling_float_int((float)((float)var2 * var3)) && (float)Math.random() < (float)var2 * var3 - (float)var4) {
                    ++var4;
                }
                var2 = var4;
            }
            while (var2 > 0) {
                var4 = EntityXPOrb.getXPSplit((int)var2);
                var2 -= var4;
                this.thePlayer.worldObj.spawnEntityInWorld((Entity)new EntityXPOrb(this.thePlayer.worldObj, this.thePlayer.posX, this.thePlayer.posY + 0.5, this.thePlayer.posZ + 0.5, var4));
            }
        }
        this.field_75228_b = 0;
    }

    protected void onCrafting(ItemStack par1ItemStack, int par2) {
        this.field_75228_b += par2;
        this.onCrafting(par1ItemStack);
    }
}

