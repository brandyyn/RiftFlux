package gravestone.core.compatibility;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.legendgear.SoulTether;
import gravestone.config.GraveStoneConfig;
import java.util.List;
import java.util.Map;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * Items that stay with the player through death are left in the inventory instead of going into the grave: Ars Magica
 * soulbound (enchantment or armour imbuement) and RiftFlux Soul Tether. Their own handlers then keep them through the
 * drops and move them to the respawned player.
 */
public class GSCompatibilityisArsMagica {
   protected static boolean isInstalled = false;

   private GSCompatibilityisArsMagica() {
   }

   public static void excludeSoulboundPlayerInventory(List<ItemStack> items, EntityPlayer player) {
      if (!isSoulboundHandlingEnabled()) {
         return;
      }

      int itemIndex = 0;
      for(ItemStack stack : player.inventory.mainInventory) {
         if (hasSoulbound(stack)) {
            items.set(itemIndex, (ItemStack)null);
         }
         ++itemIndex;
      }

      for(ItemStack stack : player.inventory.armorInventory) {
         if (hasSoulbound(stack)) {
            items.set(itemIndex, (ItemStack)null);
         }
         ++itemIndex;
      }
   }

   public static void clearNonSoulboundPlayerInventory(EntityPlayer player) {
      if (!isSoulboundHandlingEnabled()) {
         player.inventory.clearInventory((net.minecraft.item.Item)null, -1);
         return;
      }

      for(int i = 0; i < player.inventory.mainInventory.length; ++i) {
         if (!hasSoulbound(player.inventory.mainInventory[i])) {
            player.inventory.mainInventory[i] = null;
         }
      }

      for(int i = 0; i < player.inventory.armorInventory.length; ++i) {
         if (!hasSoulbound(player.inventory.armorInventory[i])) {
            player.inventory.armorInventory[i] = null;
         }
      }

      player.inventory.markDirty();
   }

   public static void getSoulboundItemsBack(List<ItemStack> items, EntityPlayer player) {
      if (isSoulboundHandlingEnabled()) {
         for (int i = 0; i < items.size();) {
            ItemStack stack = items.get(i);
            if (stack != null && hasSoulbound(stack)) {
               // Claim the saved entry before inventory callbacks can trigger another restoration.
               items.remove(i);
               if (!player.inventory.addItemStackToInventory(stack) && stack.stackSize > 0) {
                  player.dropPlayerItemWithRandomChoice(stack, false);
               }
            } else ++i;
         }
      }

   }

   private static boolean hasSoulbound(ItemStack stack) {
      if (stack == null) {
         return false;
      }

      Map enchantments = EnchantmentHelper.getEnchantments(stack);

      if (SoulTether.isTethered(stack)) {
         return true;
      }
      if (!isArsMagicaHandlingEnabled()) {
         return false;
      }

      for(Object id : enchantments.keySet()) {
         Enchantment ench = Enchantment.enchantmentsList[((Integer)id).shortValue()];
         if (ench != null && ench.getClass().getName().equals("am2.enchantments.EnchantmentSoulbound")) {
            return true;
         }
      }

      // soulbound armour imbuement
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey(AM2_ARMOR_PROPS)) {
         return stack.getTagCompound().getCompoundTag(AM2_ARMOR_PROPS).getString(AM2_ARMOR_EFFECTS).contains(AM2_SOULBOUND_IMBUEMENT);
      }
      return false;
   }

   private static final String AM2_ARMOR_PROPS = "AMArmorProperties";
   private static final String AM2_ARMOR_EFFECTS = "armorEffects";
   private static final String AM2_SOULBOUND_IMBUEMENT = "soulbnd";

   private static boolean isArsMagicaHandlingEnabled() {
      return isInstalled() && GraveStoneConfig.enableArsMagicaSoulbound;
   }

   private static boolean isSoulboundHandlingEnabled() {
      return isArsMagicaHandlingEnabled() || ModConfig.legendGearSoulTetherEnabled;
   }

   public static boolean isInstalled() {
      return isInstalled;
   }
}
