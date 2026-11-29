package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import gravestone.core.logger.GSLogger;
import java.util.List;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class GSCompatibilityRpgInventory {
   protected static boolean isInstalled = false;

   private GSCompatibilityRpgInventory() {
   }

   public static void addItems(List<ItemStack> items, EntityPlayer player) {
      if (isLoaded() && GraveStoneConfig.storeRpgInventoryItems) {
         try {
            IInventory inventory = PlayerRpgInventory.get(player);
            if (inventory != null) {
               for(int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
                  ItemStack stack = inventory.getStackInSlot(slot);
                  if (stack != null) {
                     ItemStack transferred = stack.copy();
                     inventory.setInventorySlotContents(slot, (ItemStack)null);
                     items.add(transferred);
                     inventory.markDirty();
                  }
               }
            }
         } catch (Exception var8) {
            GSLogger.logError("Can't save RpgInventory items!!!");
         }
      }

   }

   public static boolean isLoaded() {
      return isInstalled && ModConfig.enableRpgInventoryModule;
   }
}
