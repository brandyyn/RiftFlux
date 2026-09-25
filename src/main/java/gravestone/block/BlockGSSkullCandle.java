package gravestone.block;

import com.voidsrift.riftflux.mist.MistRenderer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.block.enums.EnumSkullCandle;
import gravestone.config.GraveStoneConfig;
import gravestone.core.CandleColorData;
import gravestone.core.GSTabs;
import gravestone.core.TimeHelper;
import gravestone.particle.EntityColoredFlameFX;
import gravestone.particle.EntityGreenFlameFX;
import gravestone.tileentity.TileEntityGSSkullCandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockGSSkullCandle extends BlockContainer {
   public static final int NIGHT_GREEN_METADATA_MASK = 8;

   public BlockGSSkullCandle() {
      super(Material.circuits);
      this.setStepSound(Block.soundTypeStone);
      this.setBlockName("Skull Candle");
      this.setHardness(0.5F);
      this.setResistance(5.0F);
      this.setLightLevel(GraveStoneConfig.candleLightLevel / 15.0F);
      this.setBlockTextureName("snow");
      this.setCreativeTab(GSTabs.otherItemsTab);
      this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return GraveStoneConfig.skullCandleRenderID;
   }

   public TileEntity createNewTileEntity(World world, int var2) {
      return new TileEntityGSSkullCandle();
   }

   public void setBlockBoundsBasedOnState(IBlockAccess access, int x, int y, int z) {
      this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getCollisionBoundingBoxFromPool(world, x, y, z);
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getSelectedBoundingBoxFromPool(world, x, y, z);
   }

   public int damageDropped(int damage) {
      return damage;
   }

   public static boolean isNightGreenMetadata(int metadata) {
      return (metadata & NIGHT_GREEN_METADATA_MASK) != 0;
   }

   public static int makeNightGreenMetadata(int metadata) {
      return (metadata & 3) | NIGHT_GREEN_METADATA_MASK;
   }

   public static int removeNightGreenMetadata(int metadata) {
      return metadata & 3;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z,
         EntityLivingBase entity, ItemStack stack) {
      world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage(), 2);
      TileEntityGSSkullCandle tileEntity = (TileEntityGSSkullCandle)world.getTileEntity(x, y, z);
      if (tileEntity != null) {
         float skullRotation = entity.rotationYaw - 180.0F - 22.5F;
         if (skullRotation < 0.0F) {
            skullRotation += 360.0F;
         }
         tileEntity.setRotation((byte)MathHelper.ceiling_double_int(
            (double)(skullRotation * 8.0F / 360.0F)));
         tileEntity.setDayFlameColor(CandleColorData.getDayColor(stack));
         tileEntity.setNightFlameColor(CandleColorData.getNightColor(stack));
         tileEntity.markDirty();
         world.markBlockForUpdate(x, y, z);
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (byte i = 0; i < EnumSkullCandle.values().length; ++i) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(World world, int x, int y, int z, Random random) {
      TileEntityGSSkullCandle tileEntity =
         (TileEntityGSSkullCandle)world.getTileEntity(x, y, z);
      if (tileEntity == null) {
         return;
      }
      double xPos = (double)x + 0.5D;
      double yPos = (double)y + 0.85D;
      double zPos = (double)z + 0.5D;
      double rotation = Math.toRadians((double)((float)(tileEntity.getRotation() * 360) / 8.0F));
      double d = 0.07D;
      double dx = -Math.sin(rotation) * d;
      double dz = Math.cos(rotation) * d;
      long dayTime = TimeHelper.getDayTime(world);
      boolean night = dayTime >= 13000L && dayTime <= 23000L;
      boolean greenAtNight = isNightGreenMetadata(world.getBlockMetadata(x, y, z))
         || GraveStoneConfig.craftedCandlesTurnGreenAtNight;
      boolean suppressFlame = GraveStoneConfig.suppressCandleFlamesDuringMist
         && MistRenderer.isMistActive(world);
      if (!suppressFlame) {
         int customColor = getVisibleFlameColor(tileEntity, night, greenAtNight);
         if (customColor != CandleColorData.NO_TINT) {
            EntityFX entityfx = new EntityColoredFlameFX(world, xPos + dx, yPos,
               zPos + dz, 0.0D, 0.0D, 0.0D, customColor);
            Minecraft.getMinecraft().effectRenderer.addEffect(entityfx);
         } else if (greenAtNight && night) {
            EntityFX entityfx = new EntityGreenFlameFX(world, xPos + dx, yPos,
               zPos + dz, 0.0D, 0.0D, 0.0D);
            Minecraft.getMinecraft().effectRenderer.addEffect(entityfx);
         } else {
            world.spawnParticle("flame", xPos + dx, yPos, zPos + dz,
               0.0D, 0.0D, 0.0D);
         }
      }
      world.spawnParticle("smoke", xPos + dx, yPos, zPos + dz,
         0.0D, 0.0D, 0.0D);
   }

   private static int getVisibleFlameColor(TileEntityGSSkullCandle candle,
         boolean night, boolean greenAtNight) {
      int dayColor = candle.getDayFlameColor();
      int nightColor = candle.getNightFlameColor();
      if (!night || !greenAtNight) {
         return dayColor;
      }
      return nightColor != CandleColorData.NO_TINT
         ? nightColor : CandleColorData.NO_TINT;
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
}
