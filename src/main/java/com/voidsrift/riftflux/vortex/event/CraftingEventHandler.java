package com.voidsrift.riftflux.vortex.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.bundles.ItemBundle;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Blocks;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper;
import makamys.satchels.item.CarrierColor;
import makamys.satchels.item.ItemEquippable;

public class CraftingEventHandler {
   @SubscribeEvent
   public void onCarrierWashed(PlayerInteractEvent event) {
      if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
            || event.world.getBlock(event.x, event.y, event.z) != Blocks.cauldron) {
         return;
      }
      ItemStack held = event.entityPlayer.getHeldItem();
      if (held == null || !(held.getItem() instanceof ItemEquippable
            || held.getItem() == ModItems.rucksack || held.getItem() instanceof ItemBundle)
            || !CarrierColor.hasColor(held)) {
         return;
      }
      int waterLevel = event.world.getBlockMetadata(event.x, event.y, event.z);
      if (waterLevel <= 0) return;
      if (!event.world.isRemote) {
         CarrierColor.removeColor(held);
         event.world.setBlockMetadataWithNotify(event.x, event.y, event.z, waterLevel - 1, 2);
      }
      event.setCanceled(true);
   }

   @SubscribeEvent
   public void onAnvilUpdate(AnvilUpdateEvent event) {
      ItemStack leftInput = event.left;
      ItemStack rightInput = event.right;
      // Apply Quark Glint Runes via anvil. Config can require an existing enchantment.
      if (leftInput != null && rightInput != null && rightInput.getItem() == ModItems.glintRune) {
         if (!com.voidsrift.riftflux.ModConfig.glintRuneOnUnenchantedItems
               && !EnchantHelper.hasAnyEnchantments(leftInput)) {
            event.setCanceled(true);
            return;
         }
         ItemStack output = leftInput.copy();
         if (output.getTagCompound() == null) {
            output.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
         }
         output.getTagCompound().setInteger(EnchantHelper.CUSTOM_GLINT_TAG, rightInput.getItemDamage());
         output.getTagCompound().setBoolean(EnchantHelper.CUSTOM_GLINT_RUNE_TAG, true);
         event.output = output;
         event.cost = ModConfig.glintRuneAnvilCost;
         event.materialCost = 1;
      }

   }

   // Anvil outputs already copy the carrier's contents NBT. Dropping the input's
   // contents here would return a second copy alongside the repaired/renamed item.
}
