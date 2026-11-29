package gravestone.structures.catacombs;

import gravestone.config.GraveStoneConfig;
import gravestone.core.logger.GSLogger;
import gravestone.structures.GSStructureGenerator;
import gravestone.structures.PersistentStructureIndex;
import java.util.Random;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public class CatacombsGenerator implements GSStructureGenerator {
   private static CatacombsGenerator instance;
   private static final int VILLAGE_RANGE = 200;
   public static final byte CATACOMBS_RANGE = 100;
   public static final int CATACOMBS_DISTANCE = 1500;
   public static final int DISTANCE_FROM_SPAWN = 1000;
   // Saved per dimension so the spacing rule survives restarts; the data name predates the shared index.
   private static final PersistentStructureIndex STRUCTURE_INDEX = new PersistentStructureIndex("riftflux_gravestone_catacombs", 256);

   private CatacombsGenerator() {
      instance = this;
   }

   public static CatacombsGenerator getInstance() {
      return instance == null ? new CatacombsGenerator() : instance;
   }

   public boolean generate(World world, Random rand, int x, int z, double chance, boolean isCommand) {
      if (isCommand || GraveStoneConfig.generateCatacombs && canSpawnStructureAtCoords(world, x, z, chance) && isHeightAcceptable(world, x, z)) {
         int direction = rand.nextInt(4);
         CatacombsSurface surface = new CatacombsSurface(world, rand, x, z, direction);
         GSLogger.logInfo("Generate catacombs at " + x + "x" + z);
         if (surface.getMausoleumY() > 55) {
            new CatacombsUnderground(world, rand, direction, surface.getMausoleumX(), surface.getMausoleumY(), surface.getMausoleumZ());
         }

         STRUCTURE_INDEX.record(world, x, z);
         return true;
      } else {
         return false;
      }
   }

   protected static boolean canSpawnStructureAtCoords(World world, int x, int z, double chance) {
      // Cheapest decisive checks first: this runs for every generated chunk, and the chance roll
      // rejects almost all of them before any biome, structure-index or village lookup.
      return CatacombsGenerationConfig.isDimensionAllowed(world.provider.dimensionId)
            && chance < CatacombsGenerationConfig.getChance(world.provider.dimensionId)
            && CatacombsGenerationConfig.isBiomeAllowed(world, x, z)
            && noAnyInRange(x, z, world);
   }

   protected static boolean noAnyInRange(int x, int z, World world) {
      if (STRUCTURE_INDEX.hasInRange(world, x, z, CATACOMBS_DISTANCE)) {
         return false;
      }

      if (world.villageCollectionObj != null && world.villageCollectionObj.getVillageList() != null) {
         for(Object villageObj : world.villageCollectionObj.getVillageList()) {
            ChunkCoordinates villageCenter = ((Village)villageObj).getCenter();
            if (checkStructuresInRange(villageCenter.posX, villageCenter.posZ, x, z, 200)) {
               return false;
            }
         }
      }

      if (checkStructuresInRange(world.getWorldInfo().getSpawnX(), world.getWorldInfo().getSpawnZ(), x, z, 1000)) {
         return false;
      } else {
         return true;
      }
   }

   private static boolean checkStructuresInRange(int xPos, int zPos, int x, int z, int range) {
      return xPos > x - range && xPos < x + range && zPos > z - range && zPos < z + range;
   }

   public static boolean hasStructureInRange(World world, int x, int z, int range) {
      if (world == null || world.provider == null) {
         return false;
      }
      return STRUCTURE_INDEX.hasInRange(world, x, z, range);
   }

   /** Drops one dimension's cached positions; they reload from its saved data on next use. */
   public static void unloadDimension(int dimensionId) {
      STRUCTURE_INDEX.unloadDimension(dimensionId);
   }

   public static void clearStructureCache() {
      STRUCTURE_INDEX.clear();
   }

   private static boolean isHeightAcceptable(World world, int x, int z) {
      int height = 0;
      int count = 0;

      for(int xPos = x; xPos < x + 16; ++xPos) {
         for(int zPos = z; zPos < z + 16; ++zPos) {
            int top = world.getTopSolidOrLiquidBlock(xPos, zPos);
            // The mausoleum and graveyard need dry ground; a liquid surface means ocean,
            // river or lake, where the structure would be built floating on the water.
            if (top > 0 && world.getBlock(xPos, top - 1, zPos).getMaterial().isLiquid()) {
               return false;
            }
            height += top;
            ++count;
         }
      }
      return height / count < GraveStoneConfig.maxCatacombsHeight;
   }

}
