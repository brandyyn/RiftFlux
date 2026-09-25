package gravestone.core;

import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import gravestone.block.BlockGSCandle;
import gravestone.block.BlockGSSkullCandle;
import gravestone.config.GraveStoneConfig;
import gravestone.tileentity.TileEntityGSCandle;
import gravestone.tileentity.TileEntityGSSkullCandle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Handles Glint Rune recolouring for candle day and night flame channels. */
public final class CandleColorInteraction {
   private CandleColorInteraction() {
   }

   public static boolean isRune(ItemStack stack) {
      return stack != null
         && stack.getItem() == ModItems.glintRune
         && stack.getItemDamage() >= 0
         && stack.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA;
   }

   public static boolean applyToBlock(World world, int x, int y, int z, EntityPlayer player) {
      return applyToBlock(world, x, y, z, player, player == null ? null : player.getHeldItem());
   }

   public static boolean applyToBlock(World world, int x, int y, int z,
         EntityPlayer player, ItemStack held) {
      if (world == null || player == null || !isRune(held)) {
         return false;
      }

      TileEntity tileEntity = world.getTileEntity(x, y, z);
      if (!(tileEntity instanceof TileEntityGSCandle)
         && !(tileEntity instanceof TileEntityGSSkullCandle)) {
         return false;
      }

      boolean night = isNight(world);
      // Night-green candles have a separate night channel. Ordinary candles
      // have one channel, so a night-time rune recolours that same channel.
      boolean useNightChannel = night && supportsNightFlameColor(world, x, y, z);
      int currentColor = getColor(tileEntity, useNightChannel);
      int newColor = held.getItemDamage() == GlintRuneColors.BLANK_RUNE_METADATA
         ? CandleColorData.NO_TINT : GlintRuneColors.getRgb(held.getItemDamage());
      if (!world.isRemote && currentColor != newColor) {
         setColor(tileEntity, useNightChannel, newColor);
         tileEntity.markDirty();
         world.markBlockForUpdate(x, y, z);
         consumeRune(player, held);
         world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
            "legendgear:mysterySparkle", 0.35F, 1.2F);
         player.inventory.markDirty();
      }
      player.swingItem();
      return true;
   }

   public static boolean isNight(World world) {
      long dayTime = TimeHelper.getDayTime(world);
      return dayTime >= 13000L && dayTime <= 23000L;
   }

   private static boolean supportsNightFlameColor(World world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (world.getBlock(x, y, z) instanceof BlockGSCandle) {
         return (metadata & BlockGSCandle.NIGHT_GREEN_METADATA) != 0
            || GraveStoneConfig.craftedCandlesTurnGreenAtNight;
      }
      if (world.getBlock(x, y, z) instanceof BlockGSSkullCandle) {
         return BlockGSSkullCandle.isNightGreenMetadata(metadata)
            || GraveStoneConfig.craftedCandlesTurnGreenAtNight;
      }
      return false;
   }

   private static int getColor(TileEntity tileEntity, boolean night) {
      if (tileEntity instanceof TileEntityGSCandle) {
         TileEntityGSCandle candle = (TileEntityGSCandle) tileEntity;
         return night ? candle.getNightFlameColor() : candle.getDayFlameColor();
      }
      TileEntityGSSkullCandle candle = (TileEntityGSSkullCandle) tileEntity;
      return night ? candle.getNightFlameColor() : candle.getDayFlameColor();
   }

   private static void setColor(TileEntity tileEntity, boolean night, int color) {
      if (tileEntity instanceof TileEntityGSCandle) {
         TileEntityGSCandle candle = (TileEntityGSCandle) tileEntity;
         if (night) {
            candle.setNightFlameColor(color);
         } else {
            candle.setDayFlameColor(color);
         }
      } else {
         TileEntityGSSkullCandle candle = (TileEntityGSSkullCandle) tileEntity;
         if (night) {
            candle.setNightFlameColor(color);
         } else {
            candle.setDayFlameColor(color);
         }
      }
   }

   private static void consumeRune(EntityPlayer player, ItemStack held) {
      if (player.capabilities.isCreativeMode) {
         return;
      }
      if (--held.stackSize <= 0) {
         player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
      }
   }
}
