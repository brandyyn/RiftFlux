package com.voidsrift.riftflux.vortex.item;

import com.voidsrift.riftflux.legendgear.LegendGearContent;
import com.voidsrift.riftflux.util.ConfiguredPotionEffectHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import net.nmccoy.legendgear.PlayerStarstatsExtension;

public class ItemButterflyKnife extends ItemSword {
   public IIcon icon;
   public IIcon iconFlick;
   public IIcon iconAlt;
   private static final String TAG_FLICK_UNTIL = "rf_flick_until";
   private static final String TAG_PARRY_UNTIL = "rf_parry_until";
   private static final String TAG_FLICK_COOLDOWN_UNTIL = "rf_flick_cooldown_until";
   private static final String TAG_FLICK_ALT = "rf_flick_alt";
   private static final String TAG_LAST_BACKSTAB = "rf_last_backstab";
   private static final String TAG_LAST_NORMAL_HIT = "rf_last_normal_hit";
   private static final String TAG_BACKSTAB_COUNT = "rf_backtrak";
   private static final int FLICK_TICKS = 12;
   private static final int BOOST_NONE = 0;
   private static final int BOOST_BACKSTAB = 1;
   private static final int BOOST_NORMAL = 2;

   public ItemButterflyKnife(ToolMaterial material) {
      super(material);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      this.icon = p_94581_1_.registerIcon("riftflux:butterflyknife");
      this.iconFlick = p_94581_1_.registerIcon("riftflux:butterflyknife_flick");
      this.iconAlt = p_94581_1_.registerIcon("riftflux:butterflyknifealt");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int par1) {
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconIndex(ItemStack stack) {
      // Keep GUI/inventory rendering on the base icon.
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int pass) {
      if (this.iconFlick != null && isFlickActive(stack)) {
         return this.iconFlick;
      }
      if (this.iconAlt != null && isAltActiveForRender(stack) && isEquipped(stack)) {
         return this.iconAlt;
      }
      return this.icon;
   }

   public ItemStack onItemRightClick(ItemStack p_77659_1_, World p_77659_2_, EntityPlayer p_77659_3_) {
      if (p_77659_2_ != null) {
         net.minecraft.nbt.NBTTagCompound tag = p_77659_1_.getTagCompound();
         tag = (tag == null) ? new net.minecraft.nbt.NBTTagCompound() : (net.minecraft.nbt.NBTTagCompound) tag.copy();
         long now = p_77659_2_.getTotalWorldTime();
         if (now < tag.getLong(TAG_FLICK_COOLDOWN_UNTIL)) {
            return p_77659_1_;
         }
         int boostType = getRecentBoostType(tag, now);
         if (!p_77659_2_.isRemote && boostType != BOOST_NONE) {
            float manaCost = boostType == BOOST_BACKSTAB
                    ? com.voidsrift.riftflux.ModConfig.butterflyKnifeBackstabFlickManaCost
                    : com.voidsrift.riftflux.ModConfig.butterflyKnifeNormalFlickManaCost;
            if (!hasEnoughLegendGearMana(p_77659_3_, manaCost)) {
               return p_77659_1_;
            }
         }
         tag.setLong(TAG_FLICK_UNTIL, now + FLICK_TICKS - 1L);
         tag.setLong(
                 TAG_PARRY_UNTIL,
                 now + com.voidsrift.riftflux.ModConfig.butterflyKnifeFlickParryWindowTicks - 1L);
         tag.setLong(
                 TAG_FLICK_COOLDOWN_UNTIL,
                 now + com.voidsrift.riftflux.ModConfig.butterflyKnifeFlickCooldownTicks);
         boolean alt = tag.getBoolean(TAG_FLICK_ALT);
         if (alt) {
            tag.removeTag(TAG_FLICK_ALT);
         } else {
            tag.setBoolean(TAG_FLICK_ALT, true);
         }
         p_77659_1_.setTagCompound(tag);
         if (!p_77659_2_.isRemote) {
            p_77659_2_.playSoundAtEntity(p_77659_3_, "riftflux:butterflyknife_flick", 0.6F, 1.0F);
            if (boostType == BOOST_BACKSTAB) {
               maybeApplyBackstabBoost(p_77659_1_, p_77659_2_, p_77659_3_);
            } else if (boostType == BOOST_NORMAL) {
               maybeApplyNormalFlickBoost(p_77659_1_, p_77659_2_, p_77659_3_);
            }
         }
      }
      return p_77659_1_;
   }

   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
      if (stack != null && world != null) {
         clearFlickTagIfExpired(stack, world);
      }
      super.onUpdate(stack, world, entity, slot, isHeld);
   }

   public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
      if (player.isSneaking() && entity.isEntityAlive() && entity instanceof EntityLivingBase && !player.worldObj.isRemote && this.isBackstab(player, (EntityLivingBase)entity)) {
         float backstabDamage = com.voidsrift.riftflux.ModConfig.butterflyKnifeBackstabDamage;
         entity.attackEntityFrom(DamageSource.causePlayerDamage(player).setDamageBypassesArmor(), backstabDamage);
         player.onCriticalHit(entity);
         player.worldObj.playSoundAtEntity(entity, "riftflux:backstab", 0.4F, 1.0F);
         stack.damageItem(1, player);
         markBackstabSuccess(stack, player.worldObj);
         restoreBackstabMana(player);
         return true;
      } else {
         return super.onLeftClickEntity(stack, player, entity);
      }
   }

   
@Override
public boolean hitEntity(ItemStack stack, net.minecraft.entity.EntityLivingBase target, net.minecraft.entity.EntityLivingBase attacker) {
    // Consume durability on successful melee hit
    if (stack != null) {
        stack.damageItem(1, attacker);
    }
    if (attacker instanceof EntityPlayer
            && attacker.worldObj != null
            && !attacker.worldObj.isRemote) {
        markNormalHit(stack, attacker.worldObj);
    }
    return true;
}

   public static boolean isBackstabTarget(EntityPlayer attacker, EntityLivingBase target) {
      if (attacker == null || target == null) {
         return false;
      }
      float attackerAngle = 180.0F + MathHelper.wrapAngleTo180_float(attacker.rotationYawHead);
      float angle2 = (float)(Math.atan2(attacker.posX - target.posX, attacker.posZ - target.posZ) * 180.0D / 3.141592653589793D);
      if (angle2 >= 0.0F) {
         angle2 = 180.0F - angle2;
      } else {
         angle2 = -180.0F - angle2;
      }

      angle2 += 180.0F;
      float targetAngle = 180.0F + MathHelper.wrapAngleTo180_float(target.renderYawOffset);
      float difference = 180.0F - Math.abs(Math.abs(attackerAngle - targetAngle) - 180.0F);
      float difference2 = 180.0F - Math.abs(Math.abs(angle2 - targetAngle) - 180.0F);
      return difference < 75.0F && difference2 < 75.0F;
   }

   private boolean isBackstab(EntityPlayer attacker, EntityLivingBase target) {
      return isBackstabTarget(attacker, target);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean p_77624_4_) {
      list.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.backstabs_while_sneaking_right_click_to_flip"));
      if (com.voidsrift.riftflux.ModConfig.butterflyKnifeFlickParry) {
         list.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.flick_at_the_moment_of_impact_to_parry"));
      }
      list.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.flipping_after_a_successful_hit_gives_a_configur"));
      if (com.voidsrift.riftflux.ModConfig.butterflyKnifeShowBackstabCounter) {
         int count = getBackstabCount(stack);
         String label = com.voidsrift.riftflux.ModConfig.butterflyKnifeBackstabCounterLabel;
         if (label == null || label.trim().isEmpty()) {
            label = "BackTrak: %d";
         }
         list.add(String.format(label, count));
      }
   }

   @SideOnly(Side.CLIENT)
   private static boolean isFlickActive(ItemStack stack) {
      if (stack == null) return false;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      if (tag == null || !tag.hasKey(TAG_FLICK_UNTIL, 4)) return false;
      if (Minecraft.getMinecraft() == null || Minecraft.getMinecraft().theWorld == null) return false;
      long now = Minecraft.getMinecraft().theWorld.getTotalWorldTime();
      if (now > tag.getLong(TAG_FLICK_UNTIL)) {
         clearFlickTagIfExpired(stack, Minecraft.getMinecraft().theWorld);
         return false;
      }
      return true;
   }

   private static void clearFlickTagIfExpired(ItemStack stack, World world) {
      if (stack == null) return;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      if (tag == null || !tag.hasKey(TAG_FLICK_UNTIL, 4)) return;
      long now = world.getTotalWorldTime();
      if (now > tag.getLong(TAG_FLICK_UNTIL)) {
         endFlick(stack, tag);
      }
   }

   public static boolean isFlickParryActive(ItemStack stack, World world) {
      if (stack == null || world == null) return false;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      return tag != null
              && tag.hasKey(TAG_PARRY_UNTIL, 4)
              && world.getTotalWorldTime() <= tag.getLong(TAG_PARRY_UNTIL);
   }

   @SideOnly(Side.CLIENT)
   private static boolean isEquipped(ItemStack stack) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc == null || mc.thePlayer == null) return false;
      return mc.thePlayer.getCurrentEquippedItem() == stack;
   }

   @SideOnly(Side.CLIENT)
   private static boolean isAltActiveForRender(ItemStack stack) {
      if (stack == null) return false;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      return tag != null && tag.getBoolean(TAG_FLICK_ALT);
   }

   private static void markBackstabSuccess(ItemStack stack, World world) {
      if (stack == null || world == null) return;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      if (tag == null) {
         tag = new net.minecraft.nbt.NBTTagCompound();
      }
      tag.setLong(TAG_LAST_BACKSTAB, world.getTotalWorldTime());
      tag.removeTag(TAG_LAST_NORMAL_HIT);
      int count = tag.getInteger(TAG_BACKSTAB_COUNT);
      tag.setInteger(TAG_BACKSTAB_COUNT, Math.max(0, count + 1));
      stack.setTagCompound(tag);
   }

   private static void markNormalHit(ItemStack stack, World world) {
      if (stack == null || world == null) return;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      if (tag == null) {
         tag = new net.minecraft.nbt.NBTTagCompound();
      }
      tag.setLong(TAG_LAST_NORMAL_HIT, world.getTotalWorldTime());
      tag.removeTag(TAG_LAST_BACKSTAB);
      stack.setTagCompound(tag);
   }

   private static int getBackstabCount(ItemStack stack) {
      if (stack == null) return 0;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      return tag != null ? tag.getInteger(TAG_BACKSTAB_COUNT) : 0;
   }

   private static void maybeApplyBackstabBoost(ItemStack stack, World world, EntityPlayer player) {
      if (stack == null || world == null || player == null) return;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      if (tag == null || !tag.hasKey(TAG_LAST_BACKSTAB, 4)) return;
      long last = tag.getLong(TAG_LAST_BACKSTAB);
      if (!isWithinWindow(world.getTotalWorldTime(), last,
              com.voidsrift.riftflux.ModConfig.butterflyKnifeBackstabFlickBoostWindowTicks)) {
         return;
      }
      applyBoostEffects(player, buildBackstabBoostEffects());
      maybeApplyStaminaBoost(player);
      spendLegendGearMana(stack, player, com.voidsrift.riftflux.ModConfig.butterflyKnifeBackstabFlickManaCost);
      tag.removeTag(TAG_LAST_BACKSTAB);
      stack.setTagCompound(tag.hasNoTags() ? null : tag);
   }

   private static void maybeApplyNormalFlickBoost(ItemStack stack, World world, EntityPlayer player) {
      if (stack == null || world == null || player == null) return;
      net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
      if (tag == null || !tag.hasKey(TAG_LAST_NORMAL_HIT, 4)) return;
      long last = tag.getLong(TAG_LAST_NORMAL_HIT);
      if (!isWithinWindow(world.getTotalWorldTime(), last,
              com.voidsrift.riftflux.ModConfig.butterflyKnifeNormalFlickBoostWindowTicks)) {
         return;
      }
      applyBoostEffects(player, buildNormalBoostEffects());
      spendLegendGearMana(stack, player, com.voidsrift.riftflux.ModConfig.butterflyKnifeNormalFlickManaCost);
      tag.removeTag(TAG_LAST_NORMAL_HIT);
      stack.setTagCompound(tag.hasNoTags() ? null : tag);
   }

   private static int getRecentBoostType(net.minecraft.nbt.NBTTagCompound tag, long now) {
      if (tag == null) return BOOST_NONE;
      if (tag.hasKey(TAG_LAST_BACKSTAB, 4)
              && isWithinWindow(now, tag.getLong(TAG_LAST_BACKSTAB),
              com.voidsrift.riftflux.ModConfig.butterflyKnifeBackstabFlickBoostWindowTicks)) {
         return BOOST_BACKSTAB;
      }
      if (tag.hasKey(TAG_LAST_NORMAL_HIT, 4)
              && isWithinWindow(now, tag.getLong(TAG_LAST_NORMAL_HIT),
              com.voidsrift.riftflux.ModConfig.butterflyKnifeNormalFlickBoostWindowTicks)) {
         return BOOST_NORMAL;
      }
      return BOOST_NONE;
   }

   private static boolean isWithinWindow(long now, long eventTime, int windowTicks) {
      return windowTicks > 0 && now >= eventTime && now - eventTime <= windowTicks;
   }

   private static void applyBoostEffects(EntityPlayer player, List<PotionEffect> effects) {
      if (player == null || effects == null) return;
      for (PotionEffect effect : effects) {
         if (effect != null) {
            player.addPotionEffect(new PotionEffect(
                    effect.getPotionID(), effect.getDuration(), effect.getAmplifier(), true));
         }
      }
   }

   private static void maybeApplyStaminaBoost(EntityPlayer player) {
      if (player == null) return;
      if (!com.voidsrift.riftflux.ModConfig.dssEnabled) return;
      if (!com.voidsrift.riftflux.ModConfig.butterflyKnifeStaminaBoost) return;
      float amount = com.voidsrift.riftflux.ModConfig.butterflyKnifeStaminaBoostAmount;
      if (amount <= 0.0F) return;
      RINPlayer2 props = RINPlayer2.get(player);
      if (props == null) return;
      props.restoreStamina(amount);
   }

   private static List<PotionEffect> buildBoostEffects() {
      return ConfiguredPotionEffectHelper.parseEffects(
              com.voidsrift.riftflux.ModConfig.butterflyKnifeFlickBoostEffects);
   }

   private static List<PotionEffect> buildBackstabBoostEffects() {
      return buildBoostEffects();
   }

   private static List<PotionEffect> buildNormalBoostEffects() {
      return ConfiguredPotionEffectHelper.parseEffects(
              com.voidsrift.riftflux.ModConfig.butterflyKnifeNormalFlickBoostEffects);
   }

   private static boolean hasEnoughLegendGearMana(EntityPlayer player, float amount) {
      if (player == null || player.capabilities.isCreativeMode || amount <= 0.0F
              || !LegendGearContent.isEnabled()) {
         return true;
      }
      PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
      return stats != null && PlayerStarstatsExtension.availableMana(player) + 1.0e-4F >= amount;
   }

   private static void spendLegendGearMana(ItemStack stack, EntityPlayer player, float amount) {
      if (player == null || player.capabilities.isCreativeMode || amount <= 0.0F
              || !LegendGearContent.isEnabled()) {
         return;
      }
      PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
      if (stats != null) {
         stats.expendMana(stack, amount);
      }
   }

   private static void restoreBackstabMana(EntityPlayer player) {
      if (player == null || player.capabilities.isCreativeMode
              || !LegendGearContent.isEnabled()) {
         return;
      }
      float amount = com.voidsrift.riftflux.ModConfig.butterflyKnifeBackstabManaRegen;
      if (amount <= 0.0F) return;
      PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
      if (stats != null) {
         stats.adjustManaFatigue(-amount);
      }
   }

   @Override
   public Set getToolClasses(ItemStack stack) {
      return Collections.singleton("sword");
   }

   private static void endFlick(ItemStack stack, net.minecraft.nbt.NBTTagCompound tag) {
      if (stack == null || tag == null) return;
      net.minecraft.nbt.NBTTagCompound copy = (net.minecraft.nbt.NBTTagCompound) tag.copy();
      copy.removeTag(TAG_FLICK_UNTIL);
      copy.removeTag(TAG_PARRY_UNTIL);
      if (copy.hasNoTags()) {
         stack.setTagCompound(null);
      } else {
         stack.setTagCompound(copy);
      }
   }
}
