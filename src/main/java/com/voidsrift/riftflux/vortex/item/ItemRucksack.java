package com.voidsrift.riftflux.vortex.item;

import baubles.api.BaublesApi;
import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import java.util.Random;
import com.voidsrift.riftflux.vortex.client.model.item.ModelRucksack;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.entity.EntityItemRucksack;
import com.voidsrift.riftflux.vortex.item.ModItems;
import makamys.satchels.compat.BaublesCompat;
import makamys.satchels.item.CarrierColor;

public class ItemRucksack extends ItemArmor implements IBaubleExpanded, IBauble {
   private static final Random GUI_ID_RANDOM = new Random();

   @SideOnly(Side.CLIENT)
   private ModelBiped model;
   @SideOnly(Side.CLIENT)
   public IIcon icon;
   @SideOnly(Side.CLIENT)
   public IIcon overlay;

   public ItemRucksack(ArmorMaterial material, int type) {
      super(material, 0, type);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      this.icon = p_94581_1_.registerIcon("riftflux:rucksack");
      this.overlay = p_94581_1_.registerIcon("riftflux:rucksack_overlay");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
      return pass == 0 ? this.icon : this.overlay;
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.model == null) {
         this.model = new ModelRucksack();
      }

      ((ModelRucksack)this.model).setColor(this.getColor(itemStack));

      this.model.isSneak = entityLiving.isSneaking();
      this.model.isRiding = entityLiving.isRiding();
      this.model.isChild = entityLiving.isChild();
      this.model.aimedBow = false;
      this.model.heldItemRight = entityLiving.getHeldItem() != null ? 1 : 0;
      int n = this.model.heldItemRight;
      if (entityLiving instanceof EntityPlayer && ((EntityPlayer)entityLiving).getItemInUseDuration() > 0) {
         EnumAction enumaction = ((EntityPlayer)entityLiving).getItemInUse().getItemUseAction();
         if (enumaction == EnumAction.block) {
            this.model.heldItemRight = 3;
         } else if (enumaction == EnumAction.bow) {
            this.model.aimedBow = true;
         }
      }

      return this.model;
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
      return type == null ? "riftflux:textures/armor/rucksack.png" : "riftflux:textures/armor/rucksack_overlay.png";
   }

   public boolean hasCustomEntity(ItemStack stack) {
      return true;
   }

   public Entity createEntity(World world, Entity location, ItemStack itemStack) {
      EntityItemRucksack entityItemRucksack = new EntityItemRucksack(world, location.posX, location.posY, location.posZ, itemStack);
      EntityItem entityItem = (EntityItem)location;
      entityItemRucksack.motionX = entityItem.motionX;
      entityItemRucksack.motionY = entityItem.motionY;
      entityItemRucksack.motionZ = entityItem.motionZ;
      entityItemRucksack.delayBeforeCanPickup = entityItem.delayBeforeCanPickup;
      return entityItemRucksack;
   }

   public void onCreated(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         ensureRucksackId(stack, player);
      }
   }

   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
      if (!world.isRemote) {
         EntityPlayer player = entity instanceof EntityPlayer ? (EntityPlayer) entity : null;
         ensureRucksackId(stack, player);
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (ModConfig.rucksackBaubleEnabled && !world.isRemote && stack != null) {
         if (BaublesCompat.equipToFirstEmpty(player, stack, getBaubleTypes(stack))) {
            return stack;
         }
      }
      return stack;
   }

   public int getColor(ItemStack p_82814_1_) {
      return CarrierColor.getColor(p_82814_1_, CarrierColor.DEFAULT_COLOR);
   }

   public void func_82813_b(ItemStack itemStack, int color) {
      CarrierColor.setColor(itemStack, color);
   }

   @Override
   public boolean hasColor(ItemStack stack) {
      return CarrierColor.hasColor(stack);
   }

   @Override
   public void removeColor(ItemStack stack) {
      CarrierColor.removeColor(stack);
   }

   @Override
   public int getColorFromItemStack(ItemStack stack, int renderPass) {
      return renderPass == 0 ? getColor(stack) : 0xFFFFFF;
   }

   public boolean isDamaged(ItemStack stack) {
      return isDurabilityEnabled() && super.isDamaged(stack);
   }

   public int getMaxDamage(ItemStack stack) {
      if (!isDurabilityEnabled()) {
         return 0;
      }
      return Math.max(1, ModConfig.rucksackDurabilityAmount);
   }

   public void setDamage(ItemStack stack, int damage) {
      if (isDurabilityEnabled()) {
         super.setDamage(stack, damage);
      }

   }

   @Override
   public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
      return !ModConfig.rucksackBaubleEnabled && armorType == 1;
   }

   @Override
   public String[] getBaubleTypes(ItemStack stack) {
      if (!ModConfig.rucksackBaubleEnabled) {
         return new String[0];
      }
      return BaublesCompat.getTypes(BaublesCompat.ITEM_RUCKSACK, BaublesCompat.TYPE_RUCKSACK);
   }

   @Override
   public BaubleType getBaubleType(ItemStack stack) {
      return BaubleType.UNIVERSAL;
   }

   @Override
   public void onWornTick(ItemStack stack, EntityLivingBase player) {
      if (stack != null && player instanceof EntityPlayer && !player.worldObj.isRemote) {
         ensureRucksackId(stack, (EntityPlayer) player);
      }
   }

   @Override
   public void onEquipped(ItemStack stack, EntityLivingBase player) {
      if (stack != null && player instanceof EntityPlayer && !player.worldObj.isRemote) {
         ensureRucksackId(stack, (EntityPlayer) player);
         player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ,
               "satchels:item.armor.equip_leather", 1.0F, 1.0F);
      }
   }

   @Override
   public void onUnequipped(ItemStack stack, EntityLivingBase player) {
   }

   @Override
   public boolean canEquip(ItemStack stack, EntityLivingBase player) {
      return ModConfig.rucksackBaubleEnabled;
   }

   @Override
   public boolean canUnequip(ItemStack stack, EntityLivingBase player) {
      if (!ModConfig.rucksackStorage && stack != null) {
         com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack inv = com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper.getRucksackInventory(stack);
         if (inv != null && !inv.isEmpty()) {
            return false;
         }
      }
      return true;
   }

   @Override
   public void onPlayerLoad(ItemStack stack, EntityLivingBase player) {
   }

   public static ItemStack getEquippedRucksack(EntityPlayer player) {
      if (player == null) {
         return null;
      }
      if (!ModConfig.rucksackBaubleEnabled) {
         ItemStack chest = player.getCurrentArmor(2);
         return chest != null && chest.getItem() == ModItems.rucksack ? chest : null;
      }
      return BaublesCompat.getBaubleStack(
              player,
              ModItems.rucksack,
              0,
              BaublesCompat.getTypes(BaublesCompat.ITEM_RUCKSACK, BaublesCompat.TYPE_RUCKSACK)
      );
   }

   public static boolean isDurabilityEnabled() {
      return !ModConfig.rucksackBaubleEnabled && ModConfig.rucksackDurability;
   }

   static void ensureRucksackId(ItemStack stack, EntityPlayer player) {
      if (stack == null) return;
      NBTTagCompound tag = stack.getTagCompound();
      if (tag == null) {
         tag = new NBTTagCompound();
         stack.setTagCompound(tag);
      }
      boolean changed = false;
      int id;
      if (!tag.hasKey("rucksackGuiId", 3)) {
         id = GUI_ID_RANDOM.nextInt();
         tag.setInteger("rucksackGuiId", id);
         changed = true;
      } else {
         id = tag.getInteger("rucksackGuiId");
      }

      ItemStack equipped = player != null ? getEquippedRucksack(player) : null;
      boolean isEquipped = equipped == stack;

      // If the equipped rucksack shares an ID with another rucksack, reassign to keep IDs unique.
      if (isEquipped) {
         if (hasDuplicateRucksackId(player, stack, id)) {
            id = GUI_ID_RANDOM.nextInt();
            tag.setInteger("rucksackGuiId", id);
            changed = true;
         }
      }

      if (changed && player != null && player.inventory != null) {
         makamys.satchels.Satchels.onEquipmentChanged(player);
         player.inventory.markDirty();
         if (player instanceof net.minecraft.entity.player.EntityPlayerMP) {
            net.minecraft.entity.player.EntityPlayerMP mp = (net.minecraft.entity.player.EntityPlayerMP) player;
            mp.inventoryContainer.detectAndSendChanges();
            try {
               // Only sync via PacketRucksackSync when this stack is actually equipped.
               // Otherwise, rely on normal inventory syncing to avoid overwriting the equipped rucksack's ID.
               if (isEquipped) {
                  com.voidsrift.riftflux.vortex.network.ModPackets.instance
                          .sendTo(new com.voidsrift.riftflux.vortex.network.PacketRucksackSync(player, id), mp);
               }
            } catch (Throwable ignored) {
            }
         }
      }
   }

   private static boolean hasDuplicateRucksackId(EntityPlayer player, ItemStack self, int id) {
      if (player == null || player.inventory == null) return false;
      ItemStack[] main = player.inventory.mainInventory;
      if (main != null) {
         for (ItemStack stack : main) {
            if (stack == null || stack == self) continue;
            if (stack.getItem() != ModItems.rucksack) continue;
            NBTTagCompound tag = stack.getTagCompound();
            if (tag != null && tag.hasKey("rucksackGuiId", 3) && tag.getInteger("rucksackGuiId") == id) {
               return true;
            }
         }
      }
      ItemStack[] armor = player.inventory.armorInventory;
      if (armor != null) {
         for (ItemStack stack : armor) {
            if (stack == null || stack == self) continue;
            if (stack.getItem() != ModItems.rucksack) continue;
            NBTTagCompound tag = stack.getTagCompound();
            if (tag != null && tag.hasKey("rucksackGuiId", 3) && tag.getInteger("rucksackGuiId") == id) {
               return true;
            }
         }
      }
      IInventory baubles = BaublesApi.getBaubles(player);
      if (baubles != null) {
         for (int i = 0; i < baubles.getSizeInventory(); i++) {
            ItemStack stack = baubles.getStackInSlot(i);
            if (stack == null || stack == self) continue;
            if (stack.getItem() != ModItems.rucksack) continue;
            NBTTagCompound tag = stack.getTagCompound();
            if (tag != null && tag.hasKey("rucksackGuiId", 3) && tag.getInteger("rucksackGuiId") == id) {
               return true;
            }
         }
      }
      return false;
   }
}
