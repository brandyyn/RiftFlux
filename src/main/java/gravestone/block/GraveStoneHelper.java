package gravestone.block;

import com.voidsrift.riftflux.ferrets.EntityFerret;
import com.voidsrift.riftflux.util.CaseInsensitiveString;

import gravestone.block.enums.EnumGraves;
import gravestone.config.GraveStoneConfig;
import gravestone.core.GSBlock;
import gravestone.core.GSMobSpawn;
import gravestone.core.compatibility.GSCompatibilityAntiqueAtlas;
import gravestone.core.compatibility.GSCompatibilityBackpacksMod;
import gravestone.core.compatibility.GSCompatibilityBattlegear;
import gravestone.core.compatibility.GSCompatibilityBaubles;
import gravestone.core.compatibility.GSCompatibilityEnderIO;
import gravestone.core.compatibility.GSCompatibilityGalacticraft;
import gravestone.core.compatibility.GSCompatibilityMariculture;
import gravestone.core.compatibility.GSCompatibilityRpgInventory;
import gravestone.core.compatibility.GSCompatibilityTheCampingMod;
import gravestone.core.compatibility.GSCompatibilityTinkerConstruct;
import gravestone.core.compatibility.GSCompatibilityTwilightForest;
import gravestone.core.compatibility.GSCompatibilityTravellersGear;
import gravestone.core.compatibility.GSCompatibilityisArsMagica;
import gravestone.core.GraveStoneDeathInventory;
import gravestone.core.logger.GSLogger;
import gravestone.inventory.GraveInventory;
import cpw.mods.fml.common.registry.GameRegistry;
import gravestone.item.corpse.CorpseHelper;
import gravestone.tileentity.DeathMessageInfo;
import gravestone.tileentity.TileEntityGSGraveStone;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class GraveStoneHelper {
   private static final int MIN_GRAVE_Y = 1;
   private static final int MAX_GRAVE_Y = 255;
   private static final int[] GRAVE_SEARCH_OFFSETS = createGraveSearchOffsets();
   public static ArrayList<Item> swordsList = new ArrayList<>(Arrays.asList(Items.wooden_sword, Items.stone_sword, Items.iron_sword, Items.golden_sword, Items.diamond_sword));
   public static final Item[] GENERATED_SWORD_GRAVES = new Item[]{Items.wooden_sword, Items.stone_sword};
   public static final EnumGraves[] GENERATED_WOODEN_GRAVES = new EnumGraves[]{EnumGraves.WOODEN_VERTICAL_PLATE, EnumGraves.WOODEN_CROSS, EnumGraves.WOODEN_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_SANDSTONE_GRAVES = new EnumGraves[]{EnumGraves.SANDSTONE_VERTICAL_PLATE, EnumGraves.SANDSTONE_CROSS, EnumGraves.SANDSTONE_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_STONE_GRAVES = new EnumGraves[]{EnumGraves.STONE_VERTICAL_PLATE, EnumGraves.STONE_CROSS, EnumGraves.STONE_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_MOSSY_GRAVES = new EnumGraves[]{EnumGraves.MOSSY_VERTICAL_PLATE, EnumGraves.MOSSY_CROSS, EnumGraves.MOSSY_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_IRON_GRAVES = new EnumGraves[]{EnumGraves.IRON_VERTICAL_PLATE, EnumGraves.IRON_CROSS, EnumGraves.IRON_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_GOLDEN_GRAVES = new EnumGraves[]{EnumGraves.GOLDEN_VERTICAL_PLATE, EnumGraves.GOLDEN_CROSS, EnumGraves.GOLDEN_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_DIAMOND_GRAVES = new EnumGraves[]{EnumGraves.DIAMOND_VERTICAL_PLATE, EnumGraves.DIAMOND_CROSS, EnumGraves.DIAMOND_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_EMERALD_GRAVES = new EnumGraves[]{EnumGraves.EMERALD_VERTICAL_PLATE, EnumGraves.EMERALD_CROSS, EnumGraves.EMERALD_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_LAPIS_GRAVES = new EnumGraves[]{EnumGraves.LAPIS_VERTICAL_PLATE, EnumGraves.LAPIS_CROSS, EnumGraves.LAPIS_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_REDSTONE_GRAVES = new EnumGraves[]{EnumGraves.REDSTONE_VERTICAL_PLATE, EnumGraves.REDSTONE_CROSS, EnumGraves.REDSTONE_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_OBSIDIAN_GRAVES = new EnumGraves[]{EnumGraves.OBSIDIAN_VERTICAL_PLATE, EnumGraves.OBSIDIAN_CROSS, EnumGraves.OBSIDIAN_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_QUARTZ_GRAVES = new EnumGraves[]{EnumGraves.QUARTZ_VERTICAL_PLATE, EnumGraves.QUARTZ_CROSS, EnumGraves.QUARTZ_HORISONTAL_PLATE};
   public static final EnumGraves[] GENERATED_ICE_GRAVES = new EnumGraves[]{EnumGraves.ICE_VERTICAL_PLATE, EnumGraves.ICE_CROSS, EnumGraves.ICE_HORISONTAL_PLATE};
   public static final EnumGraves[] PETS_GRAVES = new EnumGraves[]{EnumGraves.WOODEN_DOG_STATUE, EnumGraves.WOODEN_CAT_STATUE, EnumGraves.SANDSTONE_DOG_STATUE, EnumGraves.SANDSTONE_CAT_STATUE, EnumGraves.STONE_DOG_STATUE, EnumGraves.STONE_CAT_STATUE, EnumGraves.MOSSY_DOG_STATUE, EnumGraves.MOSSY_CAT_STATUE, EnumGraves.IRON_DOG_STATUE, EnumGraves.IRON_CAT_STATUE, EnumGraves.GOLDEN_DOG_STATUE, EnumGraves.GOLDEN_CAT_STATUE, EnumGraves.DIAMOND_DOG_STATUE, EnumGraves.DIAMOND_CAT_STATUE, EnumGraves.EMERALD_DOG_STATUE, EnumGraves.EMERALD_CAT_STATUE, EnumGraves.LAPIS_DOG_STATUE, EnumGraves.LAPIS_CAT_STATUE, EnumGraves.REDSTONE_DOG_STATUE, EnumGraves.REDSTONE_CAT_STATUE, EnumGraves.OBSIDIAN_DOG_STATUE, EnumGraves.OBSIDIAN_CAT_STATUE, EnumGraves.QUARTZ_DOG_STATUE, EnumGraves.QUARTZ_CAT_STATUE, EnumGraves.ICE_DOG_STATUE, EnumGraves.ICE_CAT_STATUE};
   public static final byte[] DOGS_GRAVES = new byte[]{(byte)EnumGraves.WOODEN_DOG_STATUE.ordinal(), (byte)EnumGraves.SANDSTONE_DOG_STATUE.ordinal(), (byte)EnumGraves.STONE_DOG_STATUE.ordinal(), (byte)EnumGraves.MOSSY_DOG_STATUE.ordinal(), (byte)EnumGraves.IRON_DOG_STATUE.ordinal(), (byte)EnumGraves.GOLDEN_DOG_STATUE.ordinal(), (byte)EnumGraves.DIAMOND_DOG_STATUE.ordinal(), (byte)EnumGraves.EMERALD_DOG_STATUE.ordinal(), (byte)EnumGraves.LAPIS_DOG_STATUE.ordinal(), (byte)EnumGraves.REDSTONE_DOG_STATUE.ordinal(), (byte)EnumGraves.OBSIDIAN_DOG_STATUE.ordinal(), (byte)EnumGraves.QUARTZ_DOG_STATUE.ordinal(), (byte)EnumGraves.ICE_DOG_STATUE.ordinal()};
   public static final EnumGraves[] CATS_GRAVES = new EnumGraves[]{EnumGraves.WOODEN_CAT_STATUE, EnumGraves.SANDSTONE_CAT_STATUE, EnumGraves.STONE_CAT_STATUE, EnumGraves.MOSSY_CAT_STATUE, EnumGraves.IRON_CAT_STATUE, EnumGraves.GOLDEN_CAT_STATUE, EnumGraves.DIAMOND_CAT_STATUE, EnumGraves.EMERALD_CAT_STATUE, EnumGraves.LAPIS_CAT_STATUE, EnumGraves.REDSTONE_CAT_STATUE, EnumGraves.OBSIDIAN_CAT_STATUE, EnumGraves.QUARTZ_CAT_STATUE, EnumGraves.ICE_CAT_STATUE};
   public static final EnumGraves[] DOG_WOODEN_GRAVES = new EnumGraves[]{EnumGraves.WOODEN_DOG_STATUE};
   public static final EnumGraves[] DOG_SANDSTONE_GRAVES = new EnumGraves[]{EnumGraves.SANDSTONE_DOG_STATUE};
   public static final EnumGraves[] DOG_STONE_GRAVES = new EnumGraves[]{EnumGraves.STONE_DOG_STATUE};
   public static final EnumGraves[] DOG_MOSSY_GRAVES = new EnumGraves[]{EnumGraves.MOSSY_DOG_STATUE};
   public static final EnumGraves[] DOG_GOLDEN_GRAVES = new EnumGraves[]{EnumGraves.GOLDEN_DOG_STATUE};
   public static final EnumGraves[] DOG_DIAMOND_GRAVES = new EnumGraves[]{EnumGraves.DIAMOND_DOG_STATUE};
   public static final EnumGraves[] DOG_OBSIDIAN_GRAVES = new EnumGraves[]{EnumGraves.OBSIDIAN_DOG_STATUE};
   public static final EnumGraves[] DOG_QUARTZ_GRAVES = new EnumGraves[]{EnumGraves.QUARTZ_DOG_STATUE};
   public static final EnumGraves[] DOG_ICE_GRAVES = new EnumGraves[]{EnumGraves.ICE_DOG_STATUE};
   public static final EnumGraves[] CAT_WOODEN_GRAVES = new EnumGraves[]{EnumGraves.WOODEN_CAT_STATUE};
   public static final EnumGraves[] CAT_SANDSTONE_GRAVES = new EnumGraves[]{EnumGraves.SANDSTONE_CAT_STATUE};
   public static final EnumGraves[] CAT_STONE_GRAVES = new EnumGraves[]{EnumGraves.STONE_CAT_STATUE};
   public static final EnumGraves[] CAT_MOSSY_GRAVES = new EnumGraves[]{EnumGraves.MOSSY_CAT_STATUE};
   public static final EnumGraves[] CAT_GOLDEN_GRAVES = new EnumGraves[]{EnumGraves.GOLDEN_CAT_STATUE};
   public static final EnumGraves[] CAT_DIAMOND_GRAVES = new EnumGraves[]{EnumGraves.DIAMOND_CAT_STATUE};
   public static final EnumGraves[] CAT_OBSIDIAN_GRAVES = new EnumGraves[]{EnumGraves.OBSIDIAN_CAT_STATUE};
   public static final EnumGraves[] CAT_QUARTZ_GRAVES = new EnumGraves[]{EnumGraves.QUARTZ_CAT_STATUE};
   public static final EnumGraves[] CAT_ICE_GRAVES = new EnumGraves[]{EnumGraves.ICE_CAT_STATUE};
   public static final EnumGraves[] HORSE_WOODEN_GRAVES = new EnumGraves[]{EnumGraves.WOODEN_HORSE_STATUE};
   public static final EnumGraves[] HORSE_SANDSTONE_GRAVES = new EnumGraves[]{EnumGraves.SANDSTONE_HORSE_STATUE};
   public static final EnumGraves[] HORSE_STONE_GRAVES = new EnumGraves[]{EnumGraves.STONE_HORSE_STATUE};
   public static final EnumGraves[] HORSE_MOSSY_GRAVES = new EnumGraves[]{EnumGraves.MOSSY_HORSE_STATUE};
   public static final EnumGraves[] HORSE_OBSIDIAN_GRAVES = new EnumGraves[]{EnumGraves.OBSIDIAN_HORSE_STATUE};
   public static final EnumGraves[] HORSE_QUARTZ_GRAVES = new EnumGraves[]{EnumGraves.QUARTZ_HORSE_STATUE};
   public static final EnumGraves[] HORSE_ICE_GRAVES = new EnumGraves[]{EnumGraves.ICE_HORSE_STATUE};
   public static final List<Block> FLOWERS_GROUND = Arrays.asList(Blocks.grass, Blocks.dirt);
   private static final List<ItemStack> FLOWERS = new ArrayList<ItemStack>();
   private static boolean flowersInitialized;
   public static final List<EnumGraves> FLOWER_GRAVES = Arrays.asList(EnumGraves.WOODEN_VERTICAL_PLATE, EnumGraves.WOODEN_CROSS, EnumGraves.SANDSTONE_VERTICAL_PLATE, EnumGraves.SANDSTONE_CROSS, EnumGraves.STONE_VERTICAL_PLATE, EnumGraves.STONE_CROSS, EnumGraves.MOSSY_VERTICAL_PLATE, EnumGraves.MOSSY_CROSS, EnumGraves.IRON_VERTICAL_PLATE, EnumGraves.IRON_CROSS, EnumGraves.GOLDEN_VERTICAL_PLATE, EnumGraves.GOLDEN_CROSS, EnumGraves.DIAMOND_VERTICAL_PLATE, EnumGraves.DIAMOND_CROSS, EnumGraves.EMERALD_VERTICAL_PLATE, EnumGraves.EMERALD_CROSS, EnumGraves.LAPIS_VERTICAL_PLATE, EnumGraves.LAPIS_CROSS, EnumGraves.REDSTONE_VERTICAL_PLATE, EnumGraves.REDSTONE_CROSS, EnumGraves.OBSIDIAN_VERTICAL_PLATE, EnumGraves.OBSIDIAN_CROSS, EnumGraves.QUARTZ_VERTICAL_PLATE, EnumGraves.QUARTZ_CROSS, EnumGraves.ICE_VERTICAL_PLATE, EnumGraves.ICE_CROSS);

   private GraveStoneHelper() {
   }

   public static ItemStack oldCheckSword(List<ItemStack> items) {
      if (items != null) {
         for(ItemStack stack : items) {
            if (stack != null && swordsList.contains(stack.getItem())) {
               ItemStack sword = stack.copy();
               items.remove(stack);
               return sword;
            }
         }
      }

      return null;
   }

   public static boolean isSwordGrave(byte graveType) {
      return graveType == EnumGraves.SWORD.ordinal();
   }

   public static byte getGraveType(World world, int x, int z, Random random, BlockGSGraveStone.EnumGraveType graveType) {
      switch(graveType) {
      case PLAYER_GRAVES:
         if ((double)random.nextFloat() > 0.1D) {
            return getRandomGrave(getPlayerGraveTypes(world, x, z), random);
         }

         return (byte)EnumGraves.SWORD.ordinal();
      case PETS_GRAVES: {
         ArrayList<EnumGraves> petsGravesList = new ArrayList<>();
         petsGravesList.addAll(getDogGraveTypes(world, x, z));
         petsGravesList.addAll(getCatGraveTypes(world, x, z));
         return getRandomGrave(petsGravesList, random);
      }
      case DOGS_GRAVES:
         return getRandomGrave(getDogGraveTypes(world, x, z), random);
      case CATS_GRAVES:
         return getRandomGrave(getCatGraveTypes(world, x, z), random);
      case ALL_GRAVES:
      default: {
         if ((double)random.nextFloat() > 0.2D) {
            return (double)random.nextFloat() > 0.1D ? getRandomGrave(getPlayerGraveTypes(world, x, z), random) : (byte)EnumGraves.SWORD.ordinal();
         } else {
            ArrayList<EnumGraves> petsGravesList = new ArrayList<>();
            petsGravesList.addAll(getDogGraveTypes(world, x, z));
            petsGravesList.addAll(getCatGraveTypes(world, x, z));
            return getRandomGrave(petsGravesList, random);
         }
      }
      }
   }

   public static int getMetaDirection(int direction) {
      switch(direction) {
      case 0:
         return 1;
      case 1:
         return 2;
      case 2:
         return 0;
      case 3:
         return 3;
      default:
         return 0;
      }
   }

   public static boolean isPetGrave(byte graveType) {
      return Arrays.binarySearch(PETS_GRAVES, EnumGraves.getByID(graveType)) >= 0;
   }

   public static byte oldGraveTypeToSwordType(byte graveType) {
      return (byte)(graveType - 4);
   }

   public static void replaceGround(World world, int x, int y, int z) {
      if (!GraveStoneConfig.convertGrassToDirtBelowGraves) {
         return;
      }
      Block botBlock = world.getBlock(x, y, z);
      if (botBlock.equals(Blocks.grass) || botBlock.equals(Blocks.mycelium)) {
         world.setBlock(x, y, z, Blocks.dirt);
      }

   }

   public static void spawnMob(World world, int x, int y, int z) {
      if (GraveStoneConfig.spawnMobAtGraveDestruction && world.rand.nextInt(10) == 0) {
         TileEntityGSGraveStone tileEntity = (TileEntityGSGraveStone)world.getTileEntity(x, y, z);
         if (tileEntity != null && !tileEntity.isPlayerPlaced()) {
            Entity mob = GSMobSpawn.getMobEntity(world, tileEntity.getGraveType(), x, y, z);
            if (mob != null) {
               GSMobSpawn.spawnMob(world, mob, (double)x, (double)y, (double)z, false);
            }
         }
      }

   }

   public static boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return canPlaceBlockAt(world, world.getBlock(x, y, z), x, y, z);
   }

   public static boolean canPlaceBlockAt(World world, Block block, int x, int y, int z) {
      if (GraveStoneConfig.canPlaceGravesEveryWhere) {
         return true;
      } else {
         int meta = world.getBlockMetadata(x, y, z);
         String tool = block.getHarvestTool(meta);
         return tool != null ? tool.equals("shovel") : false;
      }
   }

   public static int getMetadataBasedOnRotation(int rotation) {
      if (rotation < 315 && rotation >= 45) {
         if (rotation >= 45 && rotation < 135) {
            return 2;
         } else {
            return rotation >= 135 && rotation < 225 ? 0 : 3;
         }
      } else {
         return 1;
      }
   }

   private static int[] createGraveSearchOffsets() {
      int maxRadius = GraveStoneConfig.MAX_DEATH_GRAVE_SEARCH_RADIUS;
      int width = maxRadius * 2 + 1;
      int[] offsets = new int[width * width * 2];
      int next = 0;
      // Nearest square ring first, including the death column at radius zero.
      for (int radius = 0; radius <= maxRadius; ++radius) {
         for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
               offsets[next++] = dx;
               offsets[next++] = dz;
            }
         }
      }
      return offsets;
   }

   public static int[] findPlaceForGrave(World world, int x, int y, int z) {
      int startY = MathHelper.clamp_int(y, MIN_GRAVE_Y, MAX_GRAVE_Y);
      int width = GraveStoneConfig.deathGraveSearchRadius * 2 + 1;
      int offsetCount = width * width * 2;
      int minY = Math.max(MIN_GRAVE_Y, startY - GraveStoneConfig.deathGraveSearchDepth);
      int maxY = Math.min(MAX_GRAVE_Y, startY + GraveStoneConfig.deathGraveSearchDepth);
      for (int graveY = startY; graveY >= minY; --graveY) {
         int[] spot = findGraveOnLayer(world, x, graveY, z, offsetCount, GravePlacement.SUPPORTED);
         if (spot != null) return spot;
      }
      for (int graveY = startY + 1; graveY <= maxY; ++graveY) {
         int[] spot = findGraveOnLayer(world, x, graveY, z, offsetCount, GravePlacement.SUPPORTED);
         if (spot != null) return spot;
      }
      for (int distance = GraveStoneConfig.deathGraveSearchDepth + 1;
            distance <= Math.max(startY - MIN_GRAVE_Y, MAX_GRAVE_Y - startY); ++distance) {
         if (startY - distance >= MIN_GRAVE_Y) {
            int[] spot = findGraveOnLayer(world, x, startY - distance, z, 2, GravePlacement.SUPPORTED);
            if (spot != null) return spot;
         }
         if (startY + distance <= MAX_GRAVE_Y) {
            int[] spot = findGraveOnLayer(world, x, startY + distance, z, 2, GravePlacement.SUPPORTED);
            if (spot != null) return spot;
         }
      }

      for (GravePlacement placement : EMERGENCY_PLACEMENTS) {
         for (int graveY = startY; graveY >= MIN_GRAVE_Y; --graveY) {
            int[] spot = findGraveOnLayer(world, x, graveY, z, offsetCount, placement);
            if (spot != null) return spot;
         }
         for (int graveY = startY + 1; graveY <= MAX_GRAVE_Y; ++graveY) {
            int[] spot = findGraveOnLayer(world, x, graveY, z, offsetCount, placement);
            if (spot != null) return spot;
         }
      }
      return null;
   }

   private static int[] findGraveOnLayer(World world, int x, int y, int z, int offsetCount, GravePlacement placement) {
      for (int i = 0; i < offsetCount; i += 2) {
         int graveX = x + GRAVE_SEARCH_OFFSETS[i];
         int graveZ = z + GRAVE_SEARCH_OFFSETS[i + 1];
         Block support = world.getBlock(graveX, y - 1, graveZ);
         boolean solidSupport = support.getMaterial().isSolid();
         if (placement == GravePlacement.SUPPORTED) {
            if (!solidSupport && !hasRootedFoliageBelow(world, graveX, y, graveZ, support)) continue;
         } else if (placement == GravePlacement.PLATFORM ? solidSupport : !solidSupport) continue;

         Block target = world.getBlock(graveX, y, graveZ);
         if (placement == GravePlacement.EMERGENCY_REPLACEMENT) {
            if (target == Blocks.bedrock || target == GSBlock.graveStone
                  || target.hasTileEntity(world.getBlockMetadata(graveX, y, graveZ))
                  || (!GraveStoneConfig.deathGravesReplaceFoliage && isGraveFoliage(target))
                  || target.getBlockHardness(world, graveX, y, graveZ) < 0.0F) continue;
         } else {
            if (!isReplaceableForDeathGrave(world, graveX, y, graveZ, target)) continue;
            if (placement == GravePlacement.PLATFORM) {
               if (!isReplaceableForDeathGrave(world, graveX, y - 1, graveZ, support)
                     || !world.setBlock(graveX, y - 1, graveZ, Blocks.cobblestone, 0, 2)) continue;
               GSLogger.logInfoGrave("Created emergency grave support at " + graveX + "x" + (y - 1) + "x" + graveZ);
            }
         }
         return new int[]{graveX, y, graveZ};
      }
      return null;
   }

   private static boolean isGraveFoliage(Block block) {
      return block instanceof BlockBush || block instanceof IPlantable
            || block.getMaterial() == Material.plants || block.getMaterial() == Material.vine;
   }

   static boolean hasRootedFoliageBelow(World world, int x, int y, int z, Block support) {
      return y >= 2 && !support.getMaterial().isSolid() && isGraveFoliage(support)
            && world.getBlock(x, y - 2, z).getMaterial().isSolid();
   }

   private static boolean isReplaceableForDeathGrave(World world, int x, int y, int z, Block block) {
      if (block.isAir(world, x, y, z)) return true;
      if (block.hasTileEntity(world.getBlockMetadata(x, y, z))) return false;
      if (isGraveFoliage(block)) {
         return GraveStoneConfig.deathGravesReplaceFoliage && !block.getMaterial().isSolid()
               && block.isReplaceable(world, x, y, z);
      }
      return block.getMaterial().isLiquid() || block.getMaterial().isReplaceable();
   }

   private enum GravePlacement {
      SUPPORTED, PLATFORM, EMERGENCY_REPLACEMENT
   }

   private static final GravePlacement[] EMERGENCY_PLACEMENTS = {
         GravePlacement.PLATFORM, GravePlacement.EMERGENCY_REPLACEMENT
   };

   public static void createPlayerGrave(EntityPlayer player, LivingDeathEvent event, long spawnTime) {
      if (!GraveStoneConfig.enablePlayerDeathGraves) {
         return;
      }
      if (player.worldObj != null && !player.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory") && GraveStoneConfig.graveItemsCount > 0 && !isInRestrictedArea(player.worldObj, Vec3.createVectorHelper(player.posX, player.posY, player.posZ))) {
         List<ItemStack> items = new LinkedList<>();
         GSCompatibilityAntiqueAtlas.placeDeathMarkerAtDeath(player);
         items.addAll(Arrays.asList(player.inventory.mainInventory));
         items.addAll(Arrays.asList(player.inventory.armorInventory));
         GraveStoneDeathInventory.addExtractedDeathItems(items, player);
         GSCompatibilityisArsMagica.excludeSoulboundPlayerInventory(items, player);
         GSCompatibilityTwilightForest.addSlotTags(items);
         GSCompatibilityBattlegear.addItems(items, player);
         if (!GSCompatibilityTwilightForest.handleCharmsOfKeeping(items, player)) {
            GSCompatibilityisArsMagica.clearNonSoulboundPlayerInventory(player);
         }

         GSCompatibilityTheCampingMod.addItems(items, player);
         GSCompatibilityBaubles.addItems(items, player);
         GSCompatibilityTravellersGear.addItems(items, player);
         GSCompatibilityMariculture.addItems(items, player);
         GSCompatibilityTinkerConstruct.addItems(items, player);
         GSCompatibilityRpgInventory.addItems(items, player);
         GSCompatibilityGalacticraft.addItems(items, player);
         GSCompatibilityBackpacksMod.addItems(items, player);
         GSCompatibilityisArsMagica.getSoulboundItemsBack(items, player);
         GSCompatibilityEnderIO.getSoulboundItemsBack(items, player);
         GSCompatibilityTwilightForest.removeSlotTags(items);
         createGrave(player, event, items, BlockGSGraveStone.EnumGraveType.PLAYER_GRAVES, false, spawnTime);
      } else {
         createGrave(player, event, (List<ItemStack>)null, BlockGSGraveStone.EnumGraveType.PLAYER_GRAVES, false, spawnTime);
      }

   }

   public static void createGrave(Entity entity, LivingDeathEvent event, List<ItemStack> items, BlockGSGraveStone.EnumGraveType entityType, boolean isVillager, long spawnTime) {
      Vec3 position = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
      if (isInRestrictedArea(entity.worldObj, position)) {
         GSLogger.logInfo("Can't generate " + entity.getCommandSenderName() + "'s grave in restricted area. " + position.toString());
         if (items != null) {
            for(int i = 0; i < items.size(); ++i) {
               if (items.get(i) != null) {
                  GraveInventory.dropItem(items.get(i), entity.worldObj, (int)entity.posX, (int)entity.posY, (int)entity.posZ);
               }
            }
         }
      } else {
         int age = (int)(entity.worldObj.getWorldTime() - spawnTime) / 24000;
         GSBlock.graveStone.createOnDeath(entity, entity.worldObj, (int)entity.posX, (int)entity.posY, (int)entity.posZ - 1, getDeathMessage((EntityLivingBase)entity, event.source.damageType, isVillager), MathHelper.floor_float(entity.rotationYaw), items, age, entityType, event.source);
      }

   }

   public static void createPetGrave(EntityLivingBase pet, LivingDeathEvent event, long spawnTime) {
      BlockGSGraveStone.EnumGraveType graveType = BlockGSGraveStone.EnumGraveType.PLAYER_GRAVES;
      if (pet instanceof EntityFerret || pet instanceof EntityWolf) {
         graveType = BlockGSGraveStone.EnumGraveType.DOGS_GRAVES;
      } else if (pet instanceof EntityOcelot) {
         graveType = BlockGSGraveStone.EnumGraveType.CATS_GRAVES;
      } else if (pet instanceof EntityHorse) {
         graveType = BlockGSGraveStone.EnumGraveType.HORSE_GRAVES;
      }
      createGrave(pet, event, CorpseHelper.createCorpse(pet), graveType, false, spawnTime);
   }

   private static DeathMessageInfo getDeathMessage(EntityLivingBase entity, String damageType, boolean isVillager) {
      EntityLivingBase killer = entity.func_94060_bK();
      String shortString = "death.attack." + damageType;
      String fullString = shortString + ".player";
      String entityName = entity.getCommandSenderName();
      if (entityName == null) {
         entityName = "entity." + EntityList.getEntityString(entity) + ".name";
      }

      if (killer != null) {
         String killerName;
         if (killer instanceof EntityPlayer) {
            killerName = ((EntityPlayer)killer).getDisplayName();
            if (isVillager) {
               GSLogger.logInfoGrave("Villager was killed by " + killerName);
            }
         } else {
            killerName = EntityList.getEntityString(killer);
            if (killerName == null) {
               killerName = "entity.generic.name";
            } else {
               killerName = "entity." + killerName + ".name";
            }
         }

         return StatCollector.canTranslate(fullString) ? new DeathMessageInfo(entityName, fullString, killerName) : new DeathMessageInfo(entityName, shortString, killerName);
      } else {
         return new DeathMessageInfo(entityName, shortString, (String)null);
      }
   }

   public static void addSwordInfo(NBTTagCompound nbt, ItemStack sword) {
      NBTTagCompound swordNBT = new NBTTagCompound();
      sword.writeToNBT(swordNBT);
      GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(sword.getItem());
      if (identifier != null) {
         swordNBT.setString("RiftFluxItemId", identifier.toString());
      }
      nbt.setTag("Sword", swordNBT);
   }

   public static ItemStack loadSwordInfo(NBTTagCompound nbt) {
      if (nbt == null || !nbt.hasKey("Sword")) {
         return null;
      }
      NBTTagCompound swordNBT = nbt.getCompoundTag("Sword");
      if (swordNBT.hasKey("RiftFluxItemId")) {
         try {
            GameRegistry.UniqueIdentifier identifier = new GameRegistry.UniqueIdentifier(swordNBT.getString("RiftFluxItemId"));
            Item item = GameRegistry.findItem(identifier.modId, identifier.name);
            if (item != null) {
               ItemStack sword = new ItemStack(item, swordNBT.getByte("Count") & 255, swordNBT.getShort("Damage"));
               if (swordNBT.hasKey("tag")) {
                  sword.setTagCompound((NBTTagCompound)swordNBT.getCompoundTag("tag").copy());
               }
               return sword;
            }
         } catch (RuntimeException error) {
            GSLogger.logError("Could not load sword gravestone item '" + swordNBT.getString("RiftFluxItemId") + "'.");
         }
      }
      return ItemStack.loadItemStackFromNBT(swordNBT);
   }

   public static ItemStack getSwordAsGrave(Item grave, ItemStack sword) {
      ItemStack graveStoneStack = new ItemStack(grave, 1, 0);
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setByte("GraveType", (byte)EnumGraves.SWORD.ordinal());
      addSwordInfo(nbt, sword);
      graveStoneStack.setTagCompound(nbt);
      return graveStoneStack;
   }

   public static Item getRandomSwordForGeneration(byte graveType, Random random) {
      return graveType == EnumGraves.SWORD.ordinal() ? GENERATED_SWORD_GRAVES[random.nextInt(GENERATED_SWORD_GRAVES.length)] : null;
   }

   public static void addSwordToSwordsList(Item sword) {
      swordsList.add(sword);
   }

   public static byte getRandomGrave(List<EnumGraves> graveTypes, Random rand) {
      return graveTypes.size() > 0 ? (byte)graveTypes.get(rand.nextInt(graveTypes.size())).ordinal() : 0;
   }

   /** Allocation-free counterpart for the fixed death-grave variant arrays. */
   public static byte getRandomGraveForDeath(EnumGraves[] variants, DamageSource damageSource,
         String damageType, Random random) {
      if (isFireDamage(damageSource, damageType) || isLavaDamage(damageSource, damageType)
            || isBlastDamage(damageType) || isFireballDamage(damageType)) {
         return variants.length > 0 ? (byte)variants[random.nextInt(variants.length)].ordinal() : 0;
      }
      return 0;
   }

   public static boolean canFlowerBePlaced(World world, int x, int y, int z, ItemStack item, TileEntityGSGraveStone te) {
      Block flower = item == null ? Blocks.air : Block.getBlockFromItem(item.getItem());
      return isSupportedGraveFlower(item)
              && (flower.canBlockStay(world, x, y, z)
                  || world.getBlock(x, y - 1, z).canSustainPlant(
                      world, x, y - 1, z, ForgeDirection.UP, (IPlantable)flower))
              && canFlowerBePlacedOnGrave(te);
   }

   public static synchronized List<ItemStack> getRegisteredGraveFlowers() {
      if (!flowersInitialized) {
         flowersInitialized = true;
         addFlowerCandidate(new ItemStack(Blocks.yellow_flower));
         for (int metadata = 0; metadata < 9; ++metadata) {
            addFlowerCandidate(new ItemStack(Blocks.red_flower, 1, metadata));
         }

         for (Object registered : Block.blockRegistry) {
            if (registered instanceof Block) {
               Block block = (Block)registered;
               Item item = Item.getItemFromBlock(block);
               if (item != null && (block instanceof BlockFlower || block instanceof IPlantable)) {
                  addFlowerCandidate(new ItemStack(item, 1, 0));
               }
            }
         }

         for (String oreName : OreDictionary.getOreNames()) {
            if (CaseInsensitiveString.startsWith(oreName, "flower")) {
               for (ItemStack flower : OreDictionary.getOres(oreName)) {
                  if (flower != null) {
                     ItemStack candidate = flower.copy();
                     candidate.stackSize = 1;
                     if (candidate.getItemDamage() == OreDictionary.WILDCARD_VALUE) {
                        candidate.setItemDamage(0);
                     }
                     addFlowerCandidate(candidate);
                  }
               }
            }
         }
      }
      return FLOWERS;
   }

   private static void addFlowerCandidate(ItemStack candidate) {
      if (!isSupportedGraveFlower(candidate)) {
         return;
      }
      for (ItemStack existing : FLOWERS) {
         if (existing.getItem() == candidate.getItem()
               && existing.getItemDamage() == candidate.getItemDamage()) {
            return;
         }
      }
      FLOWERS.add(candidate);
   }

   public static boolean isSupportedGraveFlower(ItemStack stack) {
      if (stack == null) {
         return false;
      }
      Block block = Block.getBlockFromItem(stack.getItem());
      // Forge has no dedicated flower interface. IPlantable is the common contract used
      // by 1.7.10 modded flowers, including ones with custom world render IDs.
      return block != null && block != Blocks.air
              && (block instanceof BlockFlower || block instanceof IPlantable);
   }

   public static boolean canFlowerBePlacedOnGrave(TileEntityGSGraveStone te) {
      return GraveStoneConfig.allowFlowersOnAllGraves
              || !te.isSwordGrave() && FLOWER_GRAVES.contains(te.getGraveType());
   }

   public static ArrayList<EnumGraves> getPlayerGraveTypes(World world, int x, int z) {
      BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (BiomeDictionary.isBiomeOfType(biome, Type.SANDY) || BiomeDictionary.isBiomeOfType(biome, Type.BEACH)) {
         java.util.Collections.addAll(graveTypes, GENERATED_SANDSTONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE) || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP)) {
         java.util.Collections.addAll(graveTypes, GENERATED_MOSSY_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.MOUNTAIN) || BiomeDictionary.isBiomeOfType(biome, Type.HILLS) || BiomeDictionary.isBiomeOfType(biome, Type.PLAINS) || BiomeDictionary.isBiomeOfType(biome, Type.MUSHROOM)) {
         java.util.Collections.addAll(graveTypes, GENERATED_STONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.FOREST)) {
         java.util.Collections.addAll(graveTypes, GENERATED_WOODEN_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) {
         java.util.Collections.addAll(graveTypes, GENERATED_ICE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.NETHER)) {
         java.util.Collections.addAll(graveTypes, GENERATED_QUARTZ_GRAVES);
      }

      if (graveTypes.isEmpty()) {
         java.util.Collections.addAll(graveTypes, GENERATED_STONE_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getDogGraveTypes(World world, int x, int z) {
      BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (BiomeDictionary.isBiomeOfType(biome, Type.SANDY) || BiomeDictionary.isBiomeOfType(biome, Type.BEACH)) {
         java.util.Collections.addAll(graveTypes, DOG_SANDSTONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE) || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP)) {
         java.util.Collections.addAll(graveTypes, DOG_MOSSY_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.MOUNTAIN) || BiomeDictionary.isBiomeOfType(biome, Type.HILLS) || BiomeDictionary.isBiomeOfType(biome, Type.PLAINS) || BiomeDictionary.isBiomeOfType(biome, Type.MUSHROOM)) {
         java.util.Collections.addAll(graveTypes, DOG_STONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.FOREST)) {
         java.util.Collections.addAll(graveTypes, DOG_WOODEN_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) {
         java.util.Collections.addAll(graveTypes, DOG_ICE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.NETHER)) {
         java.util.Collections.addAll(graveTypes, DOG_QUARTZ_GRAVES);
      }

      if (graveTypes.isEmpty()) {
         java.util.Collections.addAll(graveTypes, DOG_STONE_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getCatGraveTypes(World world, int x, int z) {
      BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (BiomeDictionary.isBiomeOfType(biome, Type.SANDY) || BiomeDictionary.isBiomeOfType(biome, Type.BEACH)) {
         java.util.Collections.addAll(graveTypes, CAT_SANDSTONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE) || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP)) {
         java.util.Collections.addAll(graveTypes, CAT_MOSSY_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.MOUNTAIN) || BiomeDictionary.isBiomeOfType(biome, Type.HILLS) || BiomeDictionary.isBiomeOfType(biome, Type.PLAINS) || BiomeDictionary.isBiomeOfType(biome, Type.MUSHROOM)) {
         java.util.Collections.addAll(graveTypes, CAT_STONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.FOREST)) {
         java.util.Collections.addAll(graveTypes, CAT_WOODEN_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) {
         java.util.Collections.addAll(graveTypes, CAT_ICE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.NETHER)) {
         java.util.Collections.addAll(graveTypes, CAT_QUARTZ_GRAVES);
      }

      if (graveTypes.isEmpty()) {
         java.util.Collections.addAll(graveTypes, CAT_STONE_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getHorseGraveTypes(World world, int x, int z) {
      BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (BiomeDictionary.isBiomeOfType(biome, Type.SANDY) || BiomeDictionary.isBiomeOfType(biome, Type.BEACH)) {
         java.util.Collections.addAll(graveTypes, HORSE_SANDSTONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE) || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP)) {
         java.util.Collections.addAll(graveTypes, HORSE_MOSSY_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.MOUNTAIN) || BiomeDictionary.isBiomeOfType(biome, Type.HILLS) || BiomeDictionary.isBiomeOfType(biome, Type.PLAINS) || BiomeDictionary.isBiomeOfType(biome, Type.MUSHROOM)) {
         java.util.Collections.addAll(graveTypes, HORSE_STONE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.FOREST)) {
         java.util.Collections.addAll(graveTypes, HORSE_WOODEN_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) {
         java.util.Collections.addAll(graveTypes, HORSE_ICE_GRAVES);
      }

      if (BiomeDictionary.isBiomeOfType(biome, Type.NETHER)) {
         java.util.Collections.addAll(graveTypes, HORSE_QUARTZ_GRAVES);
      }

      if (graveTypes.isEmpty()) {
         java.util.Collections.addAll(graveTypes, HORSE_STONE_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getPlayerGraveForDeath(DamageSource damageSource, String damageType) {
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (isFireDamage(damageSource, damageType) || isLavaDamage(damageSource, damageType) || isBlastDamage(damageType) || isFireballDamage(damageType)) {
         java.util.Collections.addAll(graveTypes, GENERATED_OBSIDIAN_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getDogGraveForDeath(DamageSource damageSource, String damageType) {
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (isFireDamage(damageSource, damageType) || isLavaDamage(damageSource, damageType) || isBlastDamage(damageType) || isFireballDamage(damageType)) {
         java.util.Collections.addAll(graveTypes, DOG_OBSIDIAN_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getCatGraveForDeath(DamageSource damageSource, String damageType) {
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (isFireDamage(damageSource, damageType) || isLavaDamage(damageSource, damageType) || isBlastDamage(damageType) || isFireballDamage(damageType)) {
         java.util.Collections.addAll(graveTypes, CAT_OBSIDIAN_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getHorseGraveForDeath(DamageSource damageSource, String damageType) {
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (isFireDamage(damageSource, damageType) || isLavaDamage(damageSource, damageType) || isBlastDamage(damageType) || isFireballDamage(damageType)) {
         java.util.Collections.addAll(graveTypes, HORSE_OBSIDIAN_GRAVES);
      }

      return graveTypes;
   }

   public static ArrayList<EnumGraves> getPlayerGraveForLevel(Entity entity) {
      ArrayList<EnumGraves> graveTypes = new ArrayList<>();
      if (entity instanceof EntityPlayer) {
         int level = ((EntityPlayer)entity).experienceLevel;
         if (level >= 65) {
            java.util.Collections.addAll(graveTypes, GENERATED_EMERALD_GRAVES);
         } else if (level >= 55) {
            java.util.Collections.addAll(graveTypes, GENERATED_DIAMOND_GRAVES);
         } else if (level >= 45) {
            java.util.Collections.addAll(graveTypes, GENERATED_REDSTONE_GRAVES);
         } else if (level >= 35) {
            java.util.Collections.addAll(graveTypes, GENERATED_GOLDEN_GRAVES);
         } else if (level >= 25) {
            java.util.Collections.addAll(graveTypes, GENERATED_LAPIS_GRAVES);
         } else if (level >= 15) {
            java.util.Collections.addAll(graveTypes, GENERATED_IRON_GRAVES);
         }
      }

      return graveTypes;
   }

   public static boolean isFireDamage(DamageSource damageSource, String damageType) {
      return DamageSource.inFire.equals(damageSource) || DamageSource.onFire.equals(damageSource) || CaseInsensitiveString.contains(damageType, "nFire");
   }

   public static boolean isLavaDamage(DamageSource damageSource, String damageType) {
      return DamageSource.lava.equals(damageSource) || CaseInsensitiveString.contains(damageType, "lava");
   }

   public static boolean isBlastDamage(String damageType) {
      return CaseInsensitiveString.contains(damageType, "explosion");
   }

   public static boolean isFireballDamage(String damageType) {
      return CaseInsensitiveString.contains(damageType, "fireball");
   }

   public static boolean isMagicDamage(DamageSource damageSource, String damageType) {
      return DamageSource.magic.equals(damageSource) || CaseInsensitiveString.contains(damageType, "magic");
   }

   private static boolean isInRestrictedArea(World world, Vec3 position) {
      for(GraveStoneHelper.RestrictedArea area : GraveStoneConfig.restrictGraveGenerationInArea) {
         if (area.isInArea(world, position)) {
            return true;
         }
      }

      return false;
   }

   public static class RestrictedArea {
      private final int dimensionId;
      private final Vec3 firstPoint;
      private final Vec3 lastPoint;

      public RestrictedArea(int startX, int startY, int startZ, int endX, int endY, int endZ) {
         this(0, startX, startY, startZ, endX, endY, endZ);
      }

      public RestrictedArea(int dimensionId, int startX, int startY, int startZ, int endX, int endY, int endZ) {
         this.dimensionId = dimensionId;
         this.firstPoint = Vec3.createVectorHelper((double)startX, (double)startY, (double)startZ);
         this.lastPoint = Vec3.createVectorHelper((double)endX, (double)endY, (double)endZ);
      }

      public boolean isInArea(World world, Vec3 position) {
         return world.provider.dimensionId == this.dimensionId && position.xCoord >= this.firstPoint.xCoord && position.xCoord <= this.lastPoint.xCoord && position.yCoord >= this.firstPoint.yCoord && position.yCoord <= this.lastPoint.yCoord && position.zCoord >= this.firstPoint.zCoord && position.zCoord <= this.lastPoint.zCoord;
      }

      public static GraveStoneHelper.RestrictedArea getFromString(String area) {
         String[] coordinates = area.split(",");
         if (coordinates.length == 7) {
            try {
               return new GraveStoneHelper.RestrictedArea(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]), Integer.parseInt(coordinates[2]), Integer.parseInt(coordinates[3]), Integer.parseInt(coordinates[4]), Integer.parseInt(coordinates[5]), Integer.parseInt(coordinates[6]));
            } catch (NumberFormatException var4) {
               var4.printStackTrace();
            }
         } else if (coordinates.length == 6) {
            try {
               return new GraveStoneHelper.RestrictedArea(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]), Integer.parseInt(coordinates[2]), Integer.parseInt(coordinates[3]), Integer.parseInt(coordinates[4]), Integer.parseInt(coordinates[5]));
            } catch (NumberFormatException var3) {
               var3.printStackTrace();
            }
         }

         return null;
      }
   }
}
