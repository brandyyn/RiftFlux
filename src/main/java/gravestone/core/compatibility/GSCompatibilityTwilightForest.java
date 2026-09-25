package gravestone.core.compatibility;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import com.voidsrift.riftflux.baubles.BaubleSlotCompatibility;
import com.voidsrift.riftflux.ModConfig;
import gravestone.config.GraveStoneConfig;
import gravestone.core.GraveStoneDeathInventory;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import makamys.satchels.compat.BaublesCompat;
import twilightforest.item.TFItems;

public class GSCompatibilityTwilightForest {
   private static final String ACTIVE_CHARM_KEY = "RiftFluxTwilightForestCharmOfKeepingHandled";
   protected static boolean isInstalled = false;

   private GSCompatibilityTwilightForest() {
   }

   /**
    * Captures the active charm before the normal death-inventory pass moves
    * Baubles or carrier contents. This mirrors Twilight Forest's one-charm
    * consumption rule while letting Gravestone restore the kept items through
    * its normal respawn path.
    */
   public static void captureCharmOfKeeping(EntityPlayer player, NBTTagList keptItems) {
      if (player == null) {
         return;
      }

      player.getEntityData().removeTag(ACTIVE_CHARM_KEY);
      if (!isInstalled() || !GraveStoneConfig.enableTwilightForestKeeping || keptItems == null) {
         return;
      }

      CharmData charm = findCharmOfKeeping(player);
      if (charm == null) {
         return;
      }

      consumeCharm(charm, player);
      player.getEntityData().setByte(ACTIVE_CHARM_KEY, (byte)charm.level);
   }

   /** Captures the vanilla slots kept by the charm so they survive respawn. */
   public static void captureKeptPlayerSlots(EntityPlayer player, NBTTagList keptItems) {
      if (!isCharmHandlingActive(player) || keptItems == null) {
         return;
      }

      int mainSlots = player.inventory.mainInventory.length;
      int totalPlayerSlots = mainSlots + player.inventory.armorInventory.length;
      int level = player.getEntityData().getByte(ACTIVE_CHARM_KEY);
      int currentItem = player.inventory.currentItem;

      for (int slot = 0; slot < mainSlots; ++slot) {
         ItemStack stack = player.inventory.mainInventory[slot];
         if (stack != null && keepsSlot(level, slot, currentItem, mainSlots, totalPlayerSlots)) {
            GraveStoneDeathInventory.addKeptMain(keptItems, slot, stack);
            player.inventory.mainInventory[slot] = null;
         }
      }

      for (int slot = 0; slot < player.inventory.armorInventory.length; ++slot) {
         ItemStack stack = player.inventory.armorInventory[slot];
         int absoluteSlot = mainSlots + slot;
         if (stack != null && keepsSlot(level, absoluteSlot, currentItem, mainSlots, totalPlayerSlots)) {
            GraveStoneDeathInventory.addKeptArmor(keptItems, slot, stack);
            player.inventory.armorInventory[slot] = null;
         }
      }
      player.inventory.markDirty();
   }

   /** Captures all Baubles after carrier contents have been extracted. */
   public static void captureKeptBaubles(EntityPlayer player, NBTTagList keptItems) {
      if (isCharmHandlingActive(player) && keptItems != null) {
         // Twilight Forest keeps all Baubles for every Charm of Keeping tier.
         captureAllBaubles(player, keptItems);
      }
   }

   /** Returns true while this death is being handled by Gravestone. */
   public static boolean isCharmHandlingActive(EntityPlayer player) {
      return player != null && player.getEntityData().getByte(ACTIVE_CHARM_KEY) > 0;
   }

   public static void clearCharmHandling(EntityPlayer player) {
      if (player != null) {
         player.getEntityData().removeTag(ACTIVE_CHARM_KEY);
      }
   }

   public static boolean handleCharmsOfKeeping(List<ItemStack> items, EntityPlayer player) {
      if (!isCharmHandlingActive(player) || items == null) {
         return false;
      }

      int level = player.getEntityData().getByte(ACTIVE_CHARM_KEY);
      int mainSlots = player.inventory.mainInventory.length;
      int totalPlayerSlots = mainSlots + player.inventory.armorInventory.length;
      Iterator<ItemStack> iterator = items.iterator();
      while (iterator.hasNext()) {
         ItemStack item = iterator.next();
         int slot = getTaggedSlot(item);
         if (slot < 0 || slot >= totalPlayerSlots) {
            continue;
         }

         if (keepsSlot(level, slot, player.inventory.currentItem,
               mainSlots, totalPlayerSlots)) {
            removeSlotTag(item);
            iterator.remove();
         } else {
            clearPlayerSlot(player, slot, mainSlots);
         }
      }

      return true;
   }

   public static void addSlotTags(List<ItemStack> items) {
      if (isInstalled() && GraveStoneConfig.enableTwilightForestKeeping && items != null) {
         for (int i = 0; i < items.size(); ++i) {
            ItemStack item = items.get(i);
            if (item != null) {
               NBTTagCompound nbt = item.getTagCompound();
               if (nbt == null) {
                  nbt = new NBTTagCompound();
               }
               nbt.setByte("slot", (byte)i);
               item.setTagCompound(nbt);
            }
         }
      }
   }

   public static void removeSlotTags(List<ItemStack> items) {
      if (isInstalled() && GraveStoneConfig.enableTwilightForestKeeping && items != null) {
         for (ItemStack item : items) {
            removeSlotTag(item);
         }
      }
   }

   private static CharmData findCharmOfKeeping(EntityPlayer player) {
      CharmData best = null;

      // Twilight Forest checks Baubles before the main inventory. Preserve
      // that ordering for equal tiers, while still selecting the strongest
      // tier wherever it is equipped when the Bauble-only rule is disabled.
      if (GSCompatibilityBaubles.isInstalled()) {
         IInventory baubles = BaublesApi.getBaubles(player);
         if (baubles != null) {
            for (int slot = 0; slot < baubles.getSizeInventory(); ++slot) {
               ItemStack stack = baubles.getStackInSlot(slot);
               if (!ModConfig.twilightForestCharmsRequireBauble
                     || isCharmAllowedInBaubleSlot(player, stack, slot)) {
                  best = considerCharm(best, stack, slot, true);
               }
            }
         }
      }

      if (!ModConfig.twilightForestCharmsRequireBauble) {
         for (int slot = 0; slot < player.inventory.mainInventory.length; ++slot) {
            best = considerCharm(best, player.inventory.mainInventory[slot], slot, false);
         }
      }

      return best;
   }

   private static boolean isCharmAllowedInBaubleSlot(EntityPlayer player, ItemStack stack, int slot) {
      if (stack == null || !isCharmOfKeeping(stack)) {
         return false;
      }

      String itemName = Item.itemRegistry.getNameForObject(stack.getItem());
      String[] slotTypes = BaublesCompat.getTypes(itemName, "gem_charm");
      for (String slotType : slotTypes) {
         int[] assignedSlots = BaubleExpandedSlots.getIndexesOfAssignedSlotsOfType(slotType);
         if (assignedSlots == null) {
            continue;
         }
         for (int assignedSlot : assignedSlots) {
            if (assignedSlot == slot
                  && BaubleSlotCompatibility.isItemValidForSlot(stack, player, slotType)) {
               return true;
            }
         }
      }
      return false;
   }

   private static CharmData considerCharm(CharmData current, ItemStack stack, int slot, boolean bauble) {
      if (stack == null) {
         return current;
      }

      int level = getCharmLevel(stack);
      return level > 0 && (current == null || level > current.level)
            ? new CharmData(level, slot, bauble) : current;
   }

   private static int getCharmLevel(ItemStack stack) {
      if (stack == null) {
         return 0;
      }
      if (stack.getItem() == TFItems.charmOfKeeping3) {
         return 3;
      }
      if (stack.getItem() == TFItems.charmOfKeeping2) {
         return 2;
      }
      if (stack.getItem() == TFItems.charmOfKeeping1) {
         return 1;
      }
      return 0;
   }

   private static boolean isCharmOfKeeping(ItemStack stack) {
      return getCharmLevel(stack) > 0;
   }

   private static void consumeCharm(CharmData charm, EntityPlayer player) {
      if (charm.bauble) {
         IInventory baubles = BaublesApi.getBaubles(player);
         if (baubles != null) {
            ItemStack stack = baubles.getStackInSlot(charm.slot);
            if (stack != null) {
               --stack.stackSize;
               if (stack.stackSize <= 0) {
                  baubles.setInventorySlotContents(charm.slot, null);
               }
               baubles.markDirty();
            }
         }
      } else {
         ItemStack stack = player.inventory.mainInventory[charm.slot];
         if (stack != null) {
            --stack.stackSize;
            if (stack.stackSize <= 0) {
               player.inventory.mainInventory[charm.slot] = null;
            }
            player.inventory.markDirty();
         }
      }
   }

   private static void captureAllBaubles(EntityPlayer player, NBTTagList keptItems) {
      if (!GSCompatibilityBaubles.isInstalled()) {
         return;
      }

      IInventory baubles = BaublesApi.getBaubles(player);
      if (baubles == null) {
         return;
      }

      for (int slot = 0; slot < baubles.getSizeInventory(); ++slot) {
         ItemStack stack = baubles.getStackInSlot(slot);
         if (stack != null) {
            GraveStoneDeathInventory.addKeptBauble(keptItems, slot, stack);
            baubles.setInventorySlotContents(slot, null);
         }
      }
      baubles.markDirty();
   }

   private static boolean keepsSlot(int level, int slot, int currentItem, int mainSlots, int totalPlayerSlots) {
      if (level >= 3) {
         return true;
      }
      if (slot >= mainSlots && slot < totalPlayerSlots) {
         return true;
      }
      if (level == 2) {
         return slot < 9;
      }
      return currentItem >= 0 && currentItem < 9 && slot == currentItem;
   }

   private static int getTaggedSlot(ItemStack item) {
      return item != null && item.hasTagCompound() && item.getTagCompound().hasKey("slot")
            ? item.getTagCompound().getByte("slot") & 255 : -1;
   }

   private static void clearPlayerSlot(EntityPlayer player, int slot, int mainSlots) {
      if (slot < mainSlots) {
         player.inventory.mainInventory[slot] = null;
      } else {
         int armorSlot = slot - mainSlots;
         if (armorSlot >= 0 && armorSlot < player.inventory.armorInventory.length) {
            player.inventory.armorInventory[armorSlot] = null;
         }
      }
   }

   private static void removeSlotTag(ItemStack item) {
      if (item != null && item.hasTagCompound()) {
         NBTTagCompound nbt = item.getTagCompound();
         nbt.removeTag("slot");
         if (nbt.hasNoTags()) {
            item.setTagCompound(null);
         }
      }
   }

   public static boolean isInstalled() {
      return isInstalled;
   }

   private static final class CharmData {
      private final int level;
      private final int slot;
      private final boolean bauble;

      private CharmData(int level, int slot, boolean bauble) {
         this.level = level;
         this.slot = slot;
         this.bauble = bauble;
      }
   }
}
