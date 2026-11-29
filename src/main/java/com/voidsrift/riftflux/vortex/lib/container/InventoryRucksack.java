package com.voidsrift.riftflux.vortex.lib.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagList;
import com.voidsrift.riftflux.vortex.item.ModItems;

public class InventoryRucksack implements IInventory {
   public static final String invName = "Rucksack";
   public static final int invSize = 27;
   private final ItemStack rucksack;
   private ItemStack[] inventory = new ItemStack[27];
   private NBTBase loadedContentsTag;

   public InventoryRucksack(ItemStack stack) {
      this.rucksack = stack;
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new NBTTagCompound());
      }

      this.readFromNBT(stack.getTagCompound());
   }

   public int getSizeInventory() {
      return 27;
   }

   public ItemStack getStackInSlot(int slot) {
      this.refreshFromCarrier();
      return this.inventory[slot];
   }

   public ItemStack decrStackSize(int slot, int amount) {
      if (amount <= 0) return null;
      ItemStack stack = this.getStackInSlot(slot);
      if (stack != null) {
         if (stack.stackSize > amount) {
            stack = stack.splitStack(amount);
            this.markDirty();
         } else {
            this.setInventorySlotContents(slot, (ItemStack)null);
         }
      }

      return stack;
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      ItemStack stack = this.getStackInSlot(slot);
      if (stack != null) this.setInventorySlotContents(slot, null);
      return stack;
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      this.refreshFromCarrier();
      this.inventory[slot] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   public String getInventoryName() {
      return "Rucksack";
   }

   public boolean hasCustomInventoryName() {
      return true;
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public void markDirty() {
      this.refreshFromCarrier();
      for(int i = 0; i < this.getSizeInventory(); ++i) {
         if (this.inventory[i] != null && this.inventory[i].stackSize <= 0) {
            this.inventory[i] = null;
         }
      }

      NBTTagCompound tag = this.rucksack.getTagCompound();
      if (tag == null) {
         tag = new NBTTagCompound();
         this.rucksack.setTagCompound(tag);
      }
      this.writeToNBT(tag);
   }

   private void refreshFromCarrier() {
      NBTTagCompound tag = this.rucksack.getTagCompound();
      NBTBase contents = tag == null ? null : tag.getTag("Rucksack");
      // Network/NBT replacement may update an existing carrier. Decode only when
      // the contents tag changes, rather than retaining a stale shared view.
      if (contents != this.loadedContentsTag) {
         this.readFromNBT(tag);
      }
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return !player.isDead && this.rucksack.stackSize > 0
            && com.voidsrift.riftflux.vortex.item.ItemRucksack.getEquippedRucksack(player) == this.rucksack;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int p_94041_1_, ItemStack itemStack) {
      return itemStack.getItem() != ModItems.rucksack;
   }

   public boolean isEmpty() {
      this.refreshFromCarrier();
      for(int i = 0; i < this.inventory.length; ++i) {
         if (this.inventory[i] != null) {
            return false;
         }
      }

      return true;
   }

   public void readFromNBT(NBTTagCompound compound) {
      java.util.Arrays.fill(this.inventory, null);
      NBTTagList items = compound == null ? null : compound.getTagList("Rucksack", 10);

      for(int i = 0; items != null && i < items.tagCount(); ++i) {
         NBTTagCompound item = items.getCompoundTagAt(i);
         int slot = item.getInteger("Slot");
         if (slot >= 0 && slot < this.getSizeInventory()) {
            this.inventory[slot] = ItemStack.loadItemStackFromNBT(item);
         }
      }
      NBTTagCompound carrierTag = this.rucksack.getTagCompound();
      this.loadedContentsTag = carrierTag == null ? null : carrierTag.getTag("Rucksack");
   }

   public void writeToNBT(NBTTagCompound tagcompound) {
      NBTTagList items = new NBTTagList();

      for(int i = 0; i < this.getSizeInventory(); ++i) {
         if (this.inventory[i] != null) {
            NBTTagCompound item = new NBTTagCompound();
            item.setInteger("Slot", i);
            this.inventory[i].writeToNBT(item);
            items.appendTag(item);
         }
      }

      tagcompound.setTag("Rucksack", items);
      if (tagcompound == this.rucksack.getTagCompound()) this.loadedContentsTag = items;
   }

   /** Claims all contents and persists the empty carrier before spawning any dropped items. */
   public void dropContents(Entity owner) {
      if (this.isEmpty()) return;
      ItemStack[] dropped = this.inventory;
      this.inventory = new ItemStack[invSize];
      this.markDirty();
      for (ItemStack stack : dropped) {
         if (stack != null && stack.stackSize > 0) owner.entityDropItem(stack, 0.0F);
      }
   }
}
