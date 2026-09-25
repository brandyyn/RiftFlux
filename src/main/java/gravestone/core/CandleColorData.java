package gravestone.core;

import gravestone.tileentity.TileEntityGSCandle;
import gravestone.tileentity.TileEntityGSSkullCandle;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** Shared persistence helpers for the two Gravestone candle tile entities. */
public final class CandleColorData {
   public static final int NO_TINT = -1;
   public static final String DAY_FLAME_COLOR_TAG = "CandleDayFlameColor";
   public static final String NIGHT_FLAME_COLOR_TAG = "CandleNightFlameColor";

   private CandleColorData() {
   }

   public static int getDayColor(ItemStack stack) {
      return getColor(stack, DAY_FLAME_COLOR_TAG);
   }

   public static int getNightColor(ItemStack stack) {
      return getColor(stack, NIGHT_FLAME_COLOR_TAG);
   }

   public static void writeToStack(ItemStack stack, int dayColor, int nightColor) {
      if (stack == null) {
         return;
      }
      if (dayColor == NO_TINT && nightColor == NO_TINT) {
         removeColorTags(stack);
         return;
      }
      NBTTagCompound tag = stack.getTagCompound();
      if (tag == null) {
         tag = new NBTTagCompound();
         stack.setTagCompound(tag);
      }
      writeColor(tag, DAY_FLAME_COLOR_TAG, dayColor);
      writeColor(tag, NIGHT_FLAME_COLOR_TAG, nightColor);
   }

   public static void writeTileToStack(TileEntity tileEntity, ItemStack stack) {
      if (tileEntity instanceof TileEntityGSCandle) {
         TileEntityGSCandle candle = (TileEntityGSCandle) tileEntity;
         writeToStack(stack, candle.getDayFlameColor(), candle.getNightFlameColor());
      } else if (tileEntity instanceof TileEntityGSSkullCandle) {
         TileEntityGSSkullCandle candle = (TileEntityGSSkullCandle) tileEntity;
         writeToStack(stack, candle.getDayFlameColor(), candle.getNightFlameColor());
      }
   }

   private static int getColor(ItemStack stack, String key) {
      if (stack == null) {
         return NO_TINT;
      }
      NBTTagCompound tag = stack.getTagCompound();
      return tag != null && tag.hasKey(key, 3) ? tag.getInteger(key) & 0xFFFFFF : NO_TINT;
   }

   private static void writeColor(NBTTagCompound tag, String key, int color) {
      if (color == NO_TINT) {
         tag.removeTag(key);
      } else {
         tag.setInteger(key, color & 0xFFFFFF);
      }
   }

   private static void removeColorTags(ItemStack stack) {
      NBTTagCompound tag = stack.getTagCompound();
      if (tag == null) {
         return;
      }
      tag.removeTag(DAY_FLAME_COLOR_TAG);
      tag.removeTag(NIGHT_FLAME_COLOR_TAG);
      if (tag.hasNoTags()) {
         stack.setTagCompound(null);
      }
   }
}
