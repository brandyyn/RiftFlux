package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import java.util.List;
import java.util.Map;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class GSCompatibilityEnderIO {
   protected static boolean isInstalled = false;

   private GSCompatibilityEnderIO() {
   }

   public static void getSoulboundItemsBack(List<ItemStack> items, EntityPlayer player) {
      if (isInstalled() && GraveStoneConfig.enableEnderIOSoulbound) {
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
      Map enchantments = EnchantmentHelper.getEnchantments(stack);

      for(Object id : enchantments.keySet()) {
         Enchantment ench = Enchantment.enchantmentsList[((Integer)id).shortValue()];
         if (ench != null && ench.getName().equals("enchantment.enderio.soulBound")) {
            return true;
         }
      }

      return false;
   }

   public static boolean isInstalled() {
      return isInstalled;
   }
}
