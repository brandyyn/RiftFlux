package com.voidsrift.riftflux.vortex.item;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.lib.helper.GluttonyCharmAutoEat;
import makamys.satchels.compat.BaublesCompat;

public class ItemGluttonyCharm extends Item implements IBauble, IBaubleExpanded {
   private static final String[] DEFAULT_BAUBLE_TYPES = new String[]{"gem_charm"};
   public IIcon icon;

   public ItemGluttonyCharm() {
      this.setMaxStackSize(1);
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      this.icon = p_94581_1_.registerIcon("riftflux:gluttonycharm");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int par1) {
      return this.icon;
   }

   public ItemStack onItemRightClick(ItemStack itemstack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         ItemStack equipStack = itemstack.copy();
         if (BaublesCompat.equipToFirstEmpty(player, equipStack, getBaubleTypes(itemstack))
                 && !player.capabilities.isCreativeMode) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
         }
      }

      return itemstack;
   }

   public BaubleType getBaubleType(ItemStack arg0) {
      return BaubleType.AMULET;
   }

   @Override
   public String[] getBaubleTypes(ItemStack stack) {
      return BaublesCompat.getTypes(stack, DEFAULT_BAUBLE_TYPES);
   }

   public void onWornTick(ItemStack itemStack, EntityLivingBase entityLivingBase) {
      if (entityLivingBase instanceof EntityPlayer && !entityLivingBase.worldObj.isRemote) {
         EntityPlayer player = (EntityPlayer) entityLivingBase;
         if (ModConfig.GluttonyCharm) {
            GluttonyCharmAutoEat.tick(player);
         } else {
            GluttonyCharmAutoEat.stop(player);
         }
      }
   }

   public void onEquipped(ItemStack arg0, EntityLivingBase entityLivingBase) {
   }

   public void onUnequipped(ItemStack arg0, EntityLivingBase arg1) {
      if (arg1 instanceof EntityPlayer) {
         GluttonyCharmAutoEat.stop((EntityPlayer) arg1);
      }
   }

   public boolean canEquip(ItemStack arg0, EntityLivingBase arg1) {
      return true;
   }

   public boolean canUnequip(ItemStack arg0, EntityLivingBase arg1) {
      return true;
   }

   public EnumRarity getRarity(ItemStack p_77613_1_) {
      return EnumRarity.epic;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean par4) {
      list.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.gorge_your_face"));
   }
}
