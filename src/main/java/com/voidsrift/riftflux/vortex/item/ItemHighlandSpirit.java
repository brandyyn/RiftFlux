package com.voidsrift.riftflux.vortex.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import com.voidsrift.riftflux.vortex.potion.ModPotions;

public class ItemHighlandSpirit extends ItemArmor {
   private static final int EFFECT_DURATION_TICKS = 10;
   private static final int EFFECT_REFRESH_THRESHOLD_TICKS = 3;
   private static final WeakHashMap<EntityPlayer, HeadState> HEAD_STATES =
         new WeakHashMap<EntityPlayer, HeadState>();
   public IIcon icon;

   public ItemHighlandSpirit(ArmorMaterial material, int type) {
      super(material, 0, type);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      this.icon = p_94581_1_.registerIcon("riftflux:highlandspirit");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int par1) {
      return this.icon;
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
      return "riftflux:textures/armor/kilt.png";
   }

   public boolean hasEffect(ItemStack par1ItemStack, int pass) {
      return true;
   }

   public void onArmorTick(World world, EntityPlayer player, ItemStack itemStack) {
      if (!world.isRemote) {
         HeadState state = HEAD_STATES.get(player);
         if (state == null) {
            state = new HeadState();
            HEAD_STATES.put(player, state);
         }
         int amplifier = state.updateHeadCount(player) - 9;
         PotionEffect active = player.getActivePotionEffect(ModPotions.headBuff);
         if (state.headCountChanged || active == null || active.getAmplifier() != amplifier
               || active.getDuration() <= EFFECT_REFRESH_THRESHOLD_TICKS) {
            if (active != null && active.getAmplifier() != amplifier) {
               player.removePotionEffect(ModPotions.headBuff.id);
            }
            player.addPotionEffect(new PotionEffect(
                  ModPotions.headBuff.id,
                  EFFECT_DURATION_TICKS,
                  amplifier,
                  false
            ));
         }
      }

   }

   public EnumRarity getRarity(ItemStack p_77613_1_) {
      return EnumRarity.epic;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean par4) {
      list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sslain_players_can_drop_heads", EnumChatFormatting.DARK_AQUA));
      list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sget_faster_for_each_unique_hotbar_head", EnumChatFormatting.DARK_AQUA));
   }

   private static final class HeadState {
      private final ItemStack[] hotbarStacks = new ItemStack[9];
      private final int[] stackSizes = new int[9];
      private final int[] stackDamages = new int[9];
      private final NBTTagCompound[] stackTags = new NBTTagCompound[9];
      private final String[] uniqueHeadNames = new String[9];
      private int headCount = -1;
      private boolean headCountChanged;

      private int updateHeadCount(EntityPlayer player) {
         boolean inventoryChanged = this.headCount < 0;
         for (int i = 0; i < 9; ++i) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            NBTTagCompound tag = stack == null ? null : stack.getTagCompound();
            if (this.hotbarStacks[i] != stack
                  || this.stackSizes[i] != (stack == null ? 0 : stack.stackSize)
                  || this.stackDamages[i] != (stack == null ? 0 : stack.getItemDamage())
                  || this.stackTags[i] != tag) {
               inventoryChanged = true;
            }
            this.hotbarStacks[i] = stack;
            this.stackSizes[i] = stack == null ? 0 : stack.stackSize;
            this.stackDamages[i] = stack == null ? 0 : stack.getItemDamage();
            this.stackTags[i] = tag;
         }

         this.headCountChanged = inventoryChanged;
         if (!inventoryChanged) {
            return this.headCount;
         }

         int uniqueCount = 0;
         for (int i = 0; i < 9; ++i) {
            ItemStack stack = this.hotbarStacks[i];
            if (stack == null || stack.getItem() != Items.skull || stack.getItemDamage() != 3) {
               continue;
            }
            NBTTagCompound tag = this.stackTags[i];
            if (tag == null || !tag.hasKey("SkullOwner", 8)) {
               continue;
            }
            String skullOwner = tag.getString("SkullOwner");
            if (skullOwner == null || skullOwner.isEmpty()) {
               continue;
            }
            boolean duplicate = false;
            for (int j = 0; j < uniqueCount; ++j) {
               if (skullOwner.equals(this.uniqueHeadNames[j])) {
                  duplicate = true;
                  break;
               }
            }
            if (!duplicate) {
               this.uniqueHeadNames[uniqueCount++] = skullOwner;
            }
         }
         for (int i = uniqueCount; i < this.uniqueHeadNames.length; ++i) {
            this.uniqueHeadNames[i] = null;
         }
         this.headCount = uniqueCount;
         return this.headCount;
      }
   }
}
