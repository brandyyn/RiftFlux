package com.voidsrift.riftflux.vortex.item;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import makamys.satchels.compat.BaublesCompat;
import makamys.satchels.item.CarrierColor;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.entity.EntityItemRucksack;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;

/** Rucksack implementation used in Bauble mode. Intentionally not an ItemArmor. */
public class ItemRucksackBauble extends Item implements IBaubleExpanded, IBauble {
   @SideOnly(Side.CLIENT)
   private IIcon overlay;

   public ItemRucksackBauble() {
      setMaxStackSize(1);
   }

   @Override
   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister register) {
      this.itemIcon = register.registerIcon("riftflux:rucksack");
      this.overlay = register.registerIcon("riftflux:rucksack_overlay");
   }

   @Override
   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
      return pass == 0 ? this.itemIcon : this.overlay;
   }

   @Override
   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @Override
   public int getColorFromItemStack(ItemStack stack, int renderPass) {
      return renderPass == 0 ? CarrierColor.getColor(stack, CarrierColor.DEFAULT_COLOR) : 0xFFFFFF;
   }

   @Override
   public boolean hasCustomEntity(ItemStack stack) {
      return true;
   }

   @Override
   public Entity createEntity(World world, Entity location, ItemStack stack) {
      EntityItemRucksack result = new EntityItemRucksack(world, location.posX, location.posY, location.posZ, stack);
      EntityItem original = (EntityItem) location;
      result.motionX = original.motionX;
      result.motionY = original.motionY;
      result.motionZ = original.motionZ;
      result.delayBeforeCanPickup = original.delayBeforeCanPickup;
      return result;
   }

   @Override
   public void onCreated(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) ItemRucksack.ensureRucksackId(stack, player);
   }

   @Override
   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
      if (!world.isRemote) {
         ItemRucksack.ensureRucksackId(stack, entity instanceof EntityPlayer ? (EntityPlayer) entity : null);
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote && stack != null) {
         BaublesCompat.equipToFirstEmpty(player, stack, getBaubleTypes(stack));
      }
      return stack;
   }

   @Override
   public String[] getBaubleTypes(ItemStack stack) {
      return BaublesCompat.getTypes(BaublesCompat.ITEM_RUCKSACK, BaublesCompat.TYPE_RUCKSACK);
   }

   @Override
   public BaubleType getBaubleType(ItemStack stack) {
      return BaubleType.UNIVERSAL;
   }

   @Override
   public void onWornTick(ItemStack stack, EntityLivingBase player) {
      if (stack != null && player instanceof EntityPlayer && !player.worldObj.isRemote) {
         ItemRucksack.ensureRucksackId(stack, (EntityPlayer) player);
      }
   }

   @Override
   public void onEquipped(ItemStack stack, EntityLivingBase player) {
      if (stack != null && player instanceof EntityPlayer && !player.worldObj.isRemote) {
         ItemRucksack.ensureRucksackId(stack, (EntityPlayer) player);
         player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ,
               "satchels:item.armor.equip_leather", 1.0F, 1.0F);
      }
   }

   @Override
   public void onUnequipped(ItemStack stack, EntityLivingBase player) {
   }

   @Override
   public boolean canEquip(ItemStack stack, EntityLivingBase player) {
      return true;
   }

   @Override
   public boolean canUnequip(ItemStack stack, EntityLivingBase player) {
      if (!ModConfig.rucksackStorage && stack != null) {
         InventoryRucksack inventory = ContainerHelper.getRucksackInventory(stack);
         return inventory == null || inventory.isEmpty();
      }
      return true;
   }

   @Override
   public void onPlayerLoad(ItemStack stack, EntityLivingBase player) {
   }
}
