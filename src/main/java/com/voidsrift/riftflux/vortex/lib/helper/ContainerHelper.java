package com.voidsrift.riftflux.vortex.lib.helper;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

import cpw.mods.fml.common.registry.GameRegistry;
import java.util.WeakHashMap;
import java.lang.ref.WeakReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.container.InventoryGluttonyCharm;
import com.voidsrift.riftflux.vortex.lib.container.InventoryToolbelt;

public class ContainerHelper {
   public static final int toolbeltWithdraw = 0;
   public static final int toolbeltInsert = 1;
   public static final int toolbeltSwap = 2;
   private static Item toolbelt;
   private static Item rucksack;
   private static Item focusPouch;
   private static Reference2ObjectOpenHashMap<Item, String> containers = new Reference2ObjectOpenHashMap();
   // ItemStack uses identity equality. Weak values prevent inventory -> carrier references
   // from retaining the weak keys after every GUI/helper releases its inventory.
   private static final WeakHashMap<ItemStack, WeakReference<InventoryRucksack>> rucksackInventories =
         new WeakHashMap<ItemStack, WeakReference<InventoryRucksack>>();

   public static final void init() {
      toolbelt = GameRegistry.findItem("riftflux", "toolbelt");
      containers.put(toolbelt, "Toolbelt");
      rucksack = GameRegistry.findItem("riftflux", "rucksack");
      containers.put(rucksack, "Rucksack");
      focusPouch = GameRegistry.findItem("Thaumcraft", "FocusPouch");
      containers.put(focusPouch, "Inventory");
   }

   public static boolean toolbeltValid(ItemStack stack) {
      return stack.getMaxStackSize() == 1 && !isContainer(stack);
   }

   public static InventoryToolbelt getToolbeltInventory(ItemStack stack) {
      return new InventoryToolbelt(stack);
   }

   public static synchronized InventoryRucksack getRucksackInventory(ItemStack stack) {
      WeakReference<InventoryRucksack> reference = rucksackInventories.get(stack);
      InventoryRucksack inventory = reference == null ? null : reference.get();
      if (inventory == null) {
         inventory = new InventoryRucksack(stack);
         rucksackInventories.put(stack, new WeakReference<InventoryRucksack>(inventory));
      }
      return inventory;
   }

   public static InventoryGluttonyCharm getGluttonyCharmInventory(ItemStack stack) {
      return new InventoryGluttonyCharm(stack);
   }

   public static boolean isContainer(ItemStack stack) {
      return containers.containsKey(stack.getItem());
   }
}
