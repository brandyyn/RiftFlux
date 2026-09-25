package gravestone.block;

import com.voidsrift.riftflux.mist.MistRenderer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.config.GraveStoneConfig;
import gravestone.core.CandleColorData;
import gravestone.core.GSTabs;
import gravestone.core.TimeHelper;
import gravestone.particle.EntityColoredFlameFX;
import gravestone.particle.EntityGreenFlameFX;
import gravestone.tileentity.TileEntityGSCandle;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class BlockGSCandle extends BlockContainer {
   public static final int NIGHT_GREEN_METADATA = 1;

   public BlockGSCandle() {
      super(Material.carpet);
      this.setStepSound(Block.soundTypeCloth);
      this.setBlockName("candle");
      this.setHardness(0.0F);
      this.setLightLevel(GraveStoneConfig.candleLightLevel / 15.0F);
      this.setResistance(0.0F);
      this.setBlockTextureName("snow");
      this.setCreativeTab(GSTabs.otherItemsTab);
      this.setBlockBounds(0.4F, 0.0F, 0.4F, 0.6F, 0.6F, 0.6F);
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(World world, int x, int y, int z, Random random) {
      double xPos = (double)x + 0.5D;
      double yPos = (double)y + 0.5D;
      double zPos = (double)z + 0.5D;
      long dayTime = TimeHelper.getDayTime(world);
      boolean night = dayTime >= 13000L && dayTime <= 23000L;
      boolean greenAtNight = (world.getBlockMetadata(x, y, z) & NIGHT_GREEN_METADATA) != 0
         || GraveStoneConfig.craftedCandlesTurnGreenAtNight;
      boolean suppressFlame = GraveStoneConfig.suppressCandleFlamesDuringMist
         && MistRenderer.isMistActive(world);
      TileEntity tile = world.getTileEntity(x, y, z);
      TileEntityGSCandle candle = tile instanceof TileEntityGSCandle
         ? (TileEntityGSCandle)tile : null;
      if (!suppressFlame) {
         int customColor = getVisibleFlameColor(candle, night, greenAtNight);
         if (customColor != CandleColorData.NO_TINT) {
            EntityFX entityfx = new EntityColoredFlameFX(
               world, xPos, yPos, zPos, 0.0D, 0.0D, 0.0D, customColor);
            Minecraft.getMinecraft().effectRenderer.addEffect(entityfx);
         } else if (greenAtNight && night) {
            EntityFX entityfx = new EntityGreenFlameFX(
               world, xPos, yPos, zPos, 0.0D, 0.0D, 0.0D);
            Minecraft.getMinecraft().effectRenderer.addEffect(entityfx);
         } else {
            world.spawnParticle("flame", xPos, yPos, zPos, 0.0D, 0.0D, 0.0D);
         }
      }
      world.spawnParticle("smoke", xPos, yPos, zPos, 0.0D, 0.0D, 0.0D);
   }

   private static int getVisibleFlameColor(TileEntityGSCandle candle,
         boolean night, boolean greenAtNight) {
      if (candle == null) {
         return CandleColorData.NO_TINT;
      }
      int dayColor = candle.getDayFlameColor();
      int nightColor = candle.getNightFlameColor();
      if (!night || !greenAtNight) {
         return dayColor;
      }
      return nightColor != CandleColorData.NO_TINT
         ? nightColor : CandleColorData.NO_TINT;
   }

   public int damageDropped(int metadata) {
      return metadata & NIGHT_GREEN_METADATA;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z,
         EntityLivingBase entity, ItemStack stack) {
      TileEntity tileEntity = world.getTileEntity(x, y, z);
      if (tileEntity instanceof TileEntityGSCandle) {
         TileEntityGSCandle candle = (TileEntityGSCandle)tileEntity;
         candle.setDayFlameColor(CandleColorData.getDayColor(stack));
         candle.setNightFlameColor(CandleColorData.getNightColor(stack));
         candle.markDirty();
         world.markBlockForUpdate(x, y, z);
      }
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z,
         int metadata, int fortune) {
      ArrayList<ItemStack> drops = super.getDrops(world, x, y, z, metadata, fortune);
      TileEntity tileEntity = world.getTileEntity(x, y, z);
      for (ItemStack drop : drops) {
         if (drop == null || drop.getItem() != Item.getItemFromBlock(this)) {
            continue;
         }
         CandleColorData.writeTileToStack(tileEntity, drop);
         break;
      }
      return drops;
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world,
         int x, int y, int z, EntityPlayer player) {
      Item item = Item.getItemFromBlock(this);
      if (item == null) {
         return null;
      }
      ItemStack stack = new ItemStack(item, 1,
         this.damageDropped(world.getBlockMetadata(x, y, z)));
      CandleColorData.writeTileToStack(world.getTileEntity(x, y, z), stack);
      return stack;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world,
         int x, int y, int z) {
      return null;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return GraveStoneConfig.candleRenderID;
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return this.canPlaceCandleOn(world, x, y - 1, z);
   }

   public void onNeighborBlockChange(World world, int x, int y, int z,
         Block block) {
      if (!this.canPlaceCandleOn(world, x, y - 1, z)) {
         this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlockToAir(x, y, z);
      }
   }

   private boolean canPlaceCandleOn(World world, int x, int y, int z) {
      if (World.doesBlockHaveSolidTopSurface(world, x, y, z)) {
         return true;
      }
      Block block = world.getBlock(x, y, z);
      return block != null && block.canPlaceTorchOnTop(world, x, y, z);
   }

   public TileEntity createNewTileEntity(World world, int var2) {
      return new TileEntityGSCandle();
   }
}
