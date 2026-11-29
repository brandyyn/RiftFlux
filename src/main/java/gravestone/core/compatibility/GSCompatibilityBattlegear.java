package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class GSCompatibilityBattlegear {
   private static final short FIRST_SLOT = 150;
   private static final short LAST_SLOT = 155;
   private static final String SET_SLOT_METHOD = "battlegear2$setInventorySlotContents";
   private static final ClassValue<MethodHandle> SLOT_SETTERS = new ClassValue<MethodHandle>() {
      @Override
      protected MethodHandle computeValue(Class<?> inventoryClass) {
         try {
            // The method is injected by optional legacy Battlegear versions;
            // no shared source interface exists across the Backhand fork.
            return MethodHandles.publicLookup().unreflect(inventoryClass.getMethod(
                  SET_SLOT_METHOD, int.class, ItemStack.class, boolean.class))
                  .asType(MethodType.methodType(void.class, Object.class, int.class, ItemStack.class, boolean.class));
         } catch (NoSuchMethodException exception) {
            // Cache absence too: the Backhand fork deliberately removes this API.
            return null;
         } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Cannot access legacy Battlegear inventory setter", exception);
         }
      }
   };
   protected static boolean isInstalled = false;

   private GSCompatibilityBattlegear() {
   }

   public static void addItems(List<ItemStack> items, EntityPlayer player) {
      if (isInstalled() && GraveStoneConfig.storeBattlegearItems && player != null && player.inventory != null) {
         // Battlegear-for-Backhand removes the old IInventoryPlayerBattle API and
         // uses Backhand's single offhand slot instead. Resolve the legacy setter
         // from the transformed inventory only when that API is present.
         MethodHandle setSlotMethod = SLOT_SETTERS.get(player.inventory.getClass());
         if (setSlotMethod == null) return;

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
               setSlotMethod.invokeExact((Object)player.inventory, slot, (ItemStack)null, true);
            }
         } catch (Throwable exception) {
            // Optional legacy API boundary: restore captured slots if a setter
            // invocation fails partway, preventing item loss or duplication.
            for (int index = 0; index < battleItems.length; ++index) {
               try {
                  setSlotMethod.invokeExact((Object)player.inventory, FIRST_SLOT + index, battleItems[index], true);
               } catch (Throwable ignored) {
                  // Setter failure already handled; do not let optional API break death handling.
               }
            }
            return;
         }
         for (ItemStack stack : battleItems) items.add(stack);
      }

   }

   public static boolean isInstalled() {
      return isInstalled;
   }
}
