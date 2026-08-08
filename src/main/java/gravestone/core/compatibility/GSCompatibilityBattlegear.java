package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import java.util.Arrays;
import java.util.List;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class GSCompatibilityBattlegear {
   private static final short FIRST_SLOT = 150;
   private static final short LAST_SLOT = 155;
   protected static boolean isInstalled = false;

   private GSCompatibilityBattlegear() {
   }

   public static void addItems(List<ItemStack> items, EntityPlayer player) {
      if (isInstalled() && GraveStoneConfig.storeBattlegearItems) {
         if (!(player.inventory instanceof IInventoryPlayerBattle)) {
            return;
         }

         ItemStack[] battleItems = new ItemStack[LAST_SLOT - FIRST_SLOT + 1];
         NBTTagList inventoryData = player.inventory.writeToNBT(new NBTTagList());
         for (int index = 0; index < inventoryData.tagCount(); ++index) {
            NBTTagCompound itemData = inventoryData.getCompoundTagAt(index);
            int slot = itemData.getByte("Slot") & 255;
            if (slot >= FIRST_SLOT && slot <= LAST_SLOT) {
               battleItems[slot - FIRST_SLOT] = ItemStack.loadItemStackFromNBT(itemData);
            }
         }

         IInventoryPlayerBattle battleInventory = (IInventoryPlayerBattle)player.inventory;
         for (int slot = FIRST_SLOT; slot <= LAST_SLOT; ++slot) {
            battleInventory.battlegear2$setInventorySlotContents(slot, (ItemStack)null, true);
         }
         items.addAll(Arrays.asList(battleItems));
      }

   }

   public static boolean isInstalled() {
      return isInstalled;
   }
}
