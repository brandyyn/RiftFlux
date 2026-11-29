package com.voidsrift.riftflux.vortex.lib.helper;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDurability;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.enchantment.StarSparkleContent;

public class EnchantHelper {
   public static final String CUSTOM_GLINT_TAG = "customGlint";
   public static final String CUSTOM_GLINT_RUNE_TAG = "customGlintRune";
   private static final int RANDOM_GLINT_COLOR_COUNT = 16;

   public static boolean canEnchantAtTable(ItemStack itemStack, Enchantment enchantment) {
      if (itemStack.getItem() != ModItems.rucksack) {
         return true;
      } else {
         return ItemRucksack.isDurabilityEnabled() || !(enchantment instanceof EnchantmentDurability);
      }
   }

   public static boolean hasCustomGlint(ItemStack itemStack) {
      return itemStack != null && itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey(CUSTOM_GLINT_TAG, 3);
   }

   public static boolean hasGlintRune(ItemStack itemStack) {
      return itemStack != null && itemStack.hasTagCompound()
              && itemStack.getTagCompound().getBoolean(CUSTOM_GLINT_RUNE_TAG);
   }

   public static boolean hasStoredEnchantments(ItemStack itemStack) {
      return itemStack != null
              && itemStack.getItem() == Items.enchanted_book
              && Items.enchanted_book.func_92110_g(itemStack).tagCount() > 0;
   }

   /** Returns true when stack contains normal or enchanted-book enchantments. */
   public static boolean hasAnyEnchantments(ItemStack itemStack) {
      if (itemStack == null || !itemStack.hasTagCompound()) {
         return false;
      }
      NBTTagCompound tag = itemStack.getTagCompound();
      if (tag.hasKey("ench", 9) && tag.getTagList("ench", 10).tagCount() > 0) {
         return true;
      }
      return tag.hasKey("StoredEnchantments", 9)
              && tag.getTagList("StoredEnchantments", 10).tagCount() > 0;
   }

   public static boolean isRandomGlintEligible(ItemStack itemStack) {
      return itemStack != null && (itemStack.isItemEnchanted() || hasStoredEnchantments(itemStack));
   }

   public static void maybeApplyRandomGlint(ItemStack itemStack) {
      maybeApplyRandomGlint(itemStack, null);
   }

   public static void maybeApplyRandomGlint(ItemStack itemStack, Random random) {
      if (!ModConfig.randomizeEnchantedGlintColors || !isRandomGlintEligible(itemStack)
              || hasCustomGlint(itemStack) || StarSparkleContent.hasOnlyStarSparkle(itemStack)) {
         return;
      }

      NBTTagCompound tag = itemStack.getTagCompound();
      if (tag == null) {
         tag = new NBTTagCompound();
         itemStack.setTagCompound(tag);
      }

      tag.setInteger(CUSTOM_GLINT_TAG, nextRandomGlintColor(random));
   }

   private static int nextRandomGlintColor(Random random) {
      return random != null ? random.nextInt(RANDOM_GLINT_COLOR_COUNT)
              : ThreadLocalRandom.current().nextInt(RANDOM_GLINT_COLOR_COUNT);
   }

   @SideOnly(Side.CLIENT)
   public static float[] generateColorsForGlint(int color) {
      int red = color >> 16 & 255;
      int green = color >> 8 & 255;
      int blue = color & 255;
      int total = red + green + blue;
      int truncColor;
      if (total > 396) {
         float multiplier = 396.0F / (float)total;
         red = (int)((float)red * multiplier);
         green = (int)((float)green * multiplier);
         blue = (int)((float)blue * multiplier);
         truncColor = -16777216 + (red << 16) + (green << 8) + blue;
      } else {
         truncColor = color;
      }

      float[] colors = new float[]{(float)(truncColor >> 16 & 255) / 255.0F, (float)(truncColor >> 8 & 255) / 255.0F, (float)(truncColor & 255) / 255.0F};
      return colors;
   }

   /**
    * Writes the additive glint tint for a customGlint tag value into {@code out} (length 3).
    * Returns false for the blank rune, whose glint pass is suppressed. Shared by every glint
    * mixin so rune colours live only in {@link GlintRuneColors}.
    */
   @SideOnly(Side.CLIENT)
   public static boolean fillGlintColor(int value, float[] out) {
      if (value == GlintRuneColors.BLANK_RUNE_METADATA) {
         out[0] = 0.0F;
         out[1] = 0.0F;
         out[2] = 0.0F;
         return false;
      }
      if (GlintRuneColors.isColoredRune(value)) {
         out[0] = GlintRuneColors.getGlintRed(value);
         out[1] = GlintRuneColors.getGlintGreen(value);
         out[2] = GlintRuneColors.getGlintBlue(value);
         return true;
      }
      float[] colors = generateColorsForGlint(value);
      out[0] = colors[0];
      out[1] = colors[1];
      out[2] = colors[2];
      return true;
   }

   /** Immutable per-rune results (runes 0-15 plus blank), built once; renderers ask for these every frame. */
   @SideOnly(Side.CLIENT)
   private static GlintColor[] runeGlintColors;

   @SideOnly(Side.CLIENT)
   public static GlintColor resolveGlintColor(int value) {
      if (value >= 0 && value <= GlintRuneColors.BLANK_RUNE_METADATA) {
         GlintColor[] table = runeGlintColors;
         if (table == null) {
            table = new GlintColor[GlintRuneColors.BLANK_RUNE_METADATA + 1];
            for (int rune = 0; rune < GlintRuneColors.BLANK_RUNE_METADATA; rune++) {
               table[rune] = new GlintColor(true, GlintRuneColors.getGlintRed(rune),
                     GlintRuneColors.getGlintGreen(rune), GlintRuneColors.getGlintBlue(rune));
            }
            table[GlintRuneColors.BLANK_RUNE_METADATA] = new GlintColor(false, 0.0F, 0.0F, 0.0F);
            runeGlintColors = table;
         }
         return table[value];
      }
      float[] colors = generateColorsForGlint(value);
      return new GlintColor(true, colors[0], colors[1], colors[2]);
   }

   /** Lazily built: GlintColor is client-only, so a static initializer would break the server side. */
   @SideOnly(Side.CLIENT)
   private static GlintColor defaultGlint;

   @SideOnly(Side.CLIENT)
   public static GlintColor defaultGlintColor() {
      GlintColor color = defaultGlint;
      if (color == null) {
         color = new GlintColor(true, 0.38F, 0.19F, 0.608F);
         defaultGlint = color;
      }
      return color;
   }

   @SideOnly(Side.CLIENT)
   public static final class GlintColor {
      public final boolean render;
      public final float red;
      public final float green;
      public final float blue;

      private GlintColor(boolean render, float red, float green, float blue) {
         this.render = render;
         this.red = red;
         this.green = green;
         this.blue = blue;
      }
   }
}
