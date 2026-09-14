package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class GSCompatibilityBattlegear {
   private static final short FIRST_SLOT = 150;
   private static final short LAST_SLOT = 155;
   private static final String SET_SLOT_METHOD = "battlegear2$setInventorySlotContents";
   protected static boolean isInstalled = false;

   private GSCompatibilityBattlegear() {
   }

   public static void addItems(List<ItemStack> items, EntityPlayer player) {
      if (isInstalled() && GraveStoneConfig.storeBattlegearItems && player != null && player.inventory != null) {
         // Battlegear-for-Backhand removes the old IInventoryPlayerBattle API and
         // uses Backhand's single offhand slot instead. Resolve the legacy setter
         // from the transformed inventory only when that API is present.
         Method setSlotMethod;
         try {
            setSlotMethod = player.inventory.getClass().getMethod(
                  SET_SLOT_METHOD, int.class, ItemStack.class, boolean.class);
         } catch (NoSuchMethodException exception) {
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

         try {
            for (int slot = FIRST_SLOT; slot <= LAST_SLOT; ++slot) {
               setSlotMethod.invoke(player.inventory, Integer.valueOf(slot), null, Boolean.TRUE);
            }
         } catch (ReflectiveOperationException | LinkageError exception) {
            // Optional legacy API boundary: restore captured slots if a setter
            // invocation fails partway, preventing item loss or duplication.
            for (int index = 0; index < battleItems.length; ++index) {
               try {
                  setSlotMethod.invoke(player.inventory, Integer.valueOf(FIRST_SLOT + index), battleItems[index], Boolean.TRUE);
               } catch (ReflectiveOperationException | LinkageError ignored) {
                  // Setter failure already handled; do not let optional API break death handling.
               }
            }
            return;
         }
         items.addAll(Arrays.asList(battleItems));
      }

   }

   public static boolean isInstalled() {
      return isInstalled;
   }
}
