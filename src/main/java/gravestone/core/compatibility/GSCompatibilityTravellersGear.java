package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import gravestone.core.GraveStoneDeathInventory;
import gravestone.core.logger.GSLogger;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;

public final class GSCompatibilityTravellersGear {
   private static final String[] SLOT_TYPES = {"cloak", "shoulder", "vambrace", "title"};
   protected static boolean isInstalled;

   private GSCompatibilityTravellersGear() {
   }

   public static void captureKeptItems(EntityPlayer player, NBTTagList keptItems) {
      if (!isInstalled) {
         return;
      }

      try {
         ItemStack[] inventory = getInventory(player);
         if (inventory == null) {
            return;
         }

         boolean changed = false;
         ItemStack[] remaining = inventory.clone();
         NBTTagList captured = new NBTTagList();
         for(int slot = 0; slot < inventory.length; ++slot) {
            ItemStack stack = inventory[slot];
            if (stack != null && shouldKeepSlot(slot, stack)) {
               GraveStoneDeathInventory.addKeptTravellersGear(captured, slot, stack);
               remaining[slot] = null;
               changed = true;
            }
         }
         if (changed) {
            setInventory(player, remaining);
            for (int index = 0; index < captured.tagCount(); index++) {
               keptItems.appendTag(captured.getCompoundTagAt(index));
            }
         }
      } catch (Exception exception) {
         GSLogger.logError("Can't keep Traveller's Gear items after death: " + exception);
      }
   }

   public static boolean restoreKeptItem(EntityPlayer player, int slot, ItemStack stack) {
      if (!isInstalled) {
         return false;
      }

      try {
         ItemStack[] inventory = getInventory(player);
         if (inventory == null || slot < 0 || slot >= inventory.length || inventory[slot] != null) {
            return false;
         }
         inventory[slot] = stack;
         setInventory(player, inventory);
         return true;
      } catch (Exception exception) {
         GSLogger.logError("Can't restore Traveller's Gear item after death: " + exception);
         return false;
      }
   }

   private static boolean shouldKeepSlot(int slot, ItemStack stack) {
      if (GraveStoneDeathInventory.isWhitelistedItem(stack)) {
         return true;
      }
      if (!GraveStoneConfig.keepTravellersGearOnDeath) {
         return false;
      }

      String slotType = slot >= 0 && slot < SLOT_TYPES.length ? SLOT_TYPES[slot] : "";
      if (matchesSlotList(GraveStoneConfig.keepTravellersGearSlotBlacklist, slot, slotType)) {
         return false;
      }
      return GraveStoneConfig.keepTravellersGearSlotWhitelist == null
            || GraveStoneConfig.keepTravellersGearSlotWhitelist.length == 0
            || matchesSlotList(GraveStoneConfig.keepTravellersGearSlotWhitelist, slot, slotType);
   }

   private static boolean matchesSlotList(String[] entries, int slot, String slotType) {
      if (entries == null) {
         return false;
      }

      for (String configured : entries) {
         if (configured == null) {
            continue;
         }
         String entry = configured.trim();
         if (entry.equalsIgnoreCase(slotType) || entry.equalsIgnoreCase("travel_" + slotType)
               || entry.equals(Integer.toString(slot)) || entry.equalsIgnoreCase("slot:" + slot)) {
            return true;
         }
      }
      return false;
   }

   public static void addItems(List<ItemStack> items, EntityPlayer player) {
      if (!isInstalled || !GraveStoneConfig.storeTravellersGearItems) {
         return;
      }

      try {
         ItemStack[] inventory = getInventory(player);
         if (inventory == null) {
            return;
         }

         ItemStack[] transferred = new ItemStack[inventory.length];
         for (int slot = 0; slot < inventory.length; ++slot) {
            if (inventory[slot] != null) {
               transferred[slot] = inventory[slot].copy();
            }
         }
         setInventory(player, new ItemStack[inventory.length]);
         for (ItemStack stack : transferred) {
            if (stack != null) items.add(stack);
         }
      } catch (Exception exception) {
         GSLogger.logError("Can't save Traveller's Gear items: " + exception);
      }
   }

   private static ItemStack[] getInventory(EntityPlayer player) {
      return ApiBridge.getInventory(player);
   }

   private static void setInventory(EntityPlayer player, ItemStack[] inventory) {
      ApiBridge.setInventory(player, inventory);
   }

   /** Linked only after the existing installed-mod checks allow an API call. */
   private static final class ApiBridge {
      static ItemStack[] getInventory(EntityPlayer player) {
         return travellersgear.api.TravellersGearAPI.getExtendedInventory(player);
      }

      static void setInventory(EntityPlayer player, ItemStack[] inventory) {
         travellersgear.api.TravellersGearAPI.setExtendedInventory(player, inventory);
      }
   }
}
