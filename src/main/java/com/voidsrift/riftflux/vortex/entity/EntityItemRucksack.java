package com.voidsrift.riftflux.vortex.entity;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;

public class EntityItemRucksack extends EntityItem {
   private InventoryRucksack inventoryRucksack;
   private boolean hasDroppedContents = false;

   public EntityItemRucksack(World world) {
      super(world);
   }

   public EntityItemRucksack(World world, double posX, double posY, double posZ, ItemStack itemStack) {
      super(world, posX, posY, posZ, itemStack);
      this.inventoryRucksack = ContainerHelper.getRucksackInventory(itemStack);
   }

   public void onUpdate() {
      // Only drop contents once, not every tick
      if (!this.worldObj.isRemote && !ModConfig.rucksackStorage && !hasDroppedContents) {
         if (this.inventoryRucksack == null) {
            this.inventoryRucksack = ContainerHelper.getRucksackInventory(this.getEntityItem());
         }

         hasDroppedContents = true;
         this.inventoryRucksack.dropContents(this);
      }

      super.onUpdate();
   }

   public boolean isEmpty() {
      return this.inventoryRucksack.isEmpty();
   }
}
