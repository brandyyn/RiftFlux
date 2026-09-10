package gravestone.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.ModGraveStone;
import gravestone.core.GSTabs;
import gravestone.item.corpse.CorpseHelper;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemGSCorpse extends Item {
   public ItemGSCorpse() {
      this.setCreativeTab(GSTabs.otherItemsTab);
      this.setUnlocalizedName("Corpse");
      this.setHasSubtypes(false);
      this.setMaxStackSize(1);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean par4) {
      if (stack.hasTagCompound()) {
         CorpseHelper.addInfo(list, stack.getTagCompound());
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
   }

   public int getMetadata(int metadata) {
      return 0;
   }

   public String getItemStackDisplayName(ItemStack itemStack) {
      String corpseName = ModGraveStone.proxy.getLocalizedString("item.corpse");
      String displaySubject = CorpseHelper.getDisplaySubject(itemStack);
      return displaySubject.length() == 0 ? corpseName : displaySubject + "'s " + corpseName;
   }
}
