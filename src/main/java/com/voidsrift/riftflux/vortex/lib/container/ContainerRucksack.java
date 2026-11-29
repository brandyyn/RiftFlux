package com.voidsrift.riftflux.vortex.lib.container;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;

public class ContainerRucksack extends ContainerPlayer {
   public final InventoryRucksack inventoryRucksack;
   private final EntityPlayer player;
   private static final Random GUI_ID_RANDOM = new Random();

   public ContainerRucksack(final EntityPlayer player) {
      super(player.inventory, !player.worldObj.isRemote, player);
      this.player = player;
      ItemStack rucksack = com.voidsrift.riftflux.vortex.item.ItemRucksack.getEquippedRucksack(player);
      this.inventoryRucksack = ContainerHelper.getRucksackInventory(rucksack);
      if (!player.worldObj.isRemote) {
         this.ensureRucksackGuiId(rucksack);
      }

      // Rucksack inventory at the bottom (extension; vanilla inventory unchanged)
      for (int row = 0; row < 3; ++row) {
         for (int col = 0; col < 9; ++col) {
            final int slot = col + row * 9;
            this.addSlotToContainer(new Slot(this.inventoryRucksack, slot, 8 + col * 18, 166 + row * 18) {
               @Override
               public boolean isItemValid(ItemStack itemStack) {
                  return itemStack != null && itemStack.getItem() != ModItems.rucksack;
               }
            });
         }
      }

      this.onCraftMatrixChanged(this.craftMatrix);
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return player == this.player && this.inventoryRucksack.isUseableByPlayer(player);
   }

   @Override
   public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
      if (!this.canInteractWith(player)) return null;
      return super.slotClick(slot, button, mode, player);
   }

   public void detectAndSendChanges() {
      boolean changed = false;

      for(int i = 0; i < this.inventorySlots.size(); ++i) {
         ItemStack itemstack = ((Slot)this.inventorySlots.get(i)).getStack();
         ItemStack itemstack1 = (ItemStack)this.inventoryItemStacks.get(i);
         if (!ItemStack.areItemStacksEqual(itemstack1, itemstack)) {
            itemstack1 = itemstack == null ? null : itemstack.copy();
            this.inventoryItemStacks.set(i, itemstack1);

            for(int j = 0; j < this.crafters.size(); ++j) {
               ((ICrafting)this.crafters.get(j)).sendSlotContents(this, i, itemstack1);
            }

            changed = true;
         }
      }

      if (changed && this.player instanceof EntityPlayerMP) {
         ((EntityPlayerMP)this.player).sendContainerToPlayer(this.player.inventoryContainer);
      }

   }

   private void ensureRucksackGuiId(ItemStack itemStack) {
      NBTTagCompound nbttagcompound = itemStack.getTagCompound();
      if (nbttagcompound == null) {
         nbttagcompound = new NBTTagCompound();
         itemStack.setTagCompound(nbttagcompound);
      }

      if (!nbttagcompound.hasKey("rucksackGuiId", 3)) {
         int id = GUI_ID_RANDOM.nextInt();
         nbttagcompound.setInteger("rucksackGuiId", id);
         makamys.satchels.Satchels.onEquipmentChanged(this.player);
         if (this.player instanceof EntityPlayerMP) {
            try {
               EntityPlayerMP mp = (EntityPlayerMP)this.player;
               com.voidsrift.riftflux.vortex.network.ModPackets.instance
                       .sendTo(new com.voidsrift.riftflux.vortex.network.PacketRucksackSync(this.player, id), mp);
            } catch (Throwable ignored) {
            }
         }
      }
   }
}
