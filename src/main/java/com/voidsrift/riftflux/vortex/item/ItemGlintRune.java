package com.voidsrift.riftflux.vortex.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import gravestone.core.CandleColorInteraction;
import tk.nukeduck.hearts.HeartColorInteraction;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import com.voidsrift.riftflux.vortex.block.GlintLightInteraction;

public class ItemGlintRune extends Item {
   public IIcon[] icons = new IIcon[17];

   public ItemGlintRune() {
      this.setHasSubtypes(true);
      this.setMaxStackSize(16);
      this.setCreativeTab(CreativeTabs.tabMaterials);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      for(int i = 0; i < 17; ++i) {
         this.icons[i] = p_94581_1_.registerIcon("riftflux:glintrune_" + i);
      }

   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int par1) {
      return this.icons[par1];
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs p_150895_2_, List list) {
      for(int i = 0; i < 17; ++i) {
         list.add(new ItemStack(item, 1, i));
      }

   }

   public String getUnlocalizedName(ItemStack itemStack) {
      return super.getUnlocalizedName() + "_" + itemStack.getItemDamage();
   }

   @Override
   public String getItemStackDisplayName(ItemStack stack) {
      String name = super.getItemStackDisplayName(stack);
      EnumChatFormatting color = GlintRuneColors.getNameColor(stack.getItemDamage());
      return color == null ? name : color + name;
   }

   @Override
   public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
         int side, float hitX, float hitY, float hitZ) {
      // Client must continue through block activation so Forge sends the placement
      // packet. Returning true client-side would consume the click locally only.
      return !world.isRemote
            && (HeartColorInteraction.applyToBlock(world, x, y, z, player, stack)
                  || CandleColorInteraction.applyToBlock(world, x, y, z, player, stack)
                  || GlintLightInteraction.applyToBlock(world, x, y, z, player, stack));
   }

   /** One rarity per rune colour so chat links ("[Cyan Rune]") draw their brackets in the rune colour, not epic purple. */
   private static final EnumRarity[] RUNE_RARITIES = new EnumRarity[GlintRuneColors.BLANK_RUNE_METADATA];

   static {
      for (int i = 0; i < RUNE_RARITIES.length; i++) {
         RUNE_RARITIES[i] = EnumHelper.addRarity("RIFTFLUX_GLINT_RUNE_" + i, GlintRuneColors.getNameColor(i), "Glint Rune " + i);
      }
   }

   public EnumRarity getRarity(ItemStack stack) {
      int meta = stack.getItemDamage();
      return GlintRuneColors.isColoredRune(meta) ? RUNE_RARITIES[meta] : EnumRarity.epic;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
      list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("tooltip.riftflux.glintrune"));
   }
}
