package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import gravestone.core.logger.GSLogger;
import java.util.List;
import micdoodle8.mods.galacticraft.api.inventory.AccessInventoryGC;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public class GSCompatibilityGalacticraft {
   protected static boolean isInstalled = false;

   private GSCompatibilityGalacticraft() {
   }

   public static void addItems(List<ItemStack> items, EntityPlayer player) {
      if (isInstalled() && GraveStoneConfig.storeGalacticraftItems) {
         IInventory inventory = AccessInventoryGC.getGCInventoryForPlayer((EntityPlayerMP)player);
         if (inventory != null) {
            for(int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
               ItemStack stack = inventory.getStackInSlot(slot);
               if (stack != null) {
                  ItemStack transferred = stack.copy();
                  inventory.setInventorySlotContents(slot, (ItemStack)null);
                  items.add(transferred);
               }
            }
         } else {
            GSLogger.logError("Can't save Galacticraft items!!!");
         }
      }

   }

   public static boolean isInstalled() {
      return isInstalled;
   }
}
