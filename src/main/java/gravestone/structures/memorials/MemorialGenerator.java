package gravestone.structures.memorials;

import gravestone.config.GraveStoneConfig;
import gravestone.core.logger.GSLogger;
import gravestone.structures.GSStructureGenerator;
import gravestone.structures.PersistentStructureIndex;
import gravestone.structures.catacombs.CatacombsGenerator;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

public class MemorialGenerator implements GSStructureGenerator {
   private static MemorialGenerator instance;
   public static final double CHANCE = 0.05D;
   public static final short RANGE = 400;
   // Saved per dimension so the spacing rule survives restarts.
   private static final PersistentStructureIndex STRUCTURE_INDEX = new PersistentStructureIndex("riftflux_gravestone_memorials", RANGE);

   private MemorialGenerator() {
      instance = this;
   }

   public static MemorialGenerator getInstance() {
      return instance == null ? new MemorialGenerator() : instance;
   }

   public boolean generate(World world, Random rand, int x, int z, double chance, boolean isCommand) {
      if (!isCommand) {
         x += 6;
         z += 6;
      }

      if (!isCommand && (!GraveStoneConfig.generateMemorials || !canSpawnStructureAtCoords(world, x, z, chance) || !isNoWarterUnder(world, x, z))) {
         return false;
      } else {
         (new ComponentGSMemorial(rand.nextInt(4), rand, x, z)).addComponentParts(world, rand);
         GSLogger.logInfo("Generate memorial at " + x + "x" + z);
         STRUCTURE_INDEX.record(world, x, z);
         return true;
      }
   }

   protected static boolean canSpawnStructureAtCoords(World world, int x, int z, double chance) {
      return chance < 0.05D && isBiomeAllowed(world, x, z) && noAnyInRange(world, x, z);
   }

   protected static boolean isBiomeAllowed(World world, int x, int z) {
      return !BiomeDictionary.isBiomeOfType(world.getBiomeGenForCoords(x, z), Type.WATER);
   }

   protected static boolean noAnyInRange(World world, int x, int z) {
      if (STRUCTURE_INDEX.hasInRange(world, x, z, RANGE)) {
         return false;
      }

      if (CatacombsGenerator.hasStructureInRange(world, x, z, 100)) {
         return false;
      }

      return true;
   }

   /** Drops one dimension's cached positions; they reload from its saved data on next use. */
   public static void unloadDimension(int dimensionId) {
      STRUCTURE_INDEX.unloadDimension(dimensionId);
   }

   public static void clearStructureCache() {
      STRUCTURE_INDEX.clear();
   }

   private static boolean isNoWarterUnder(World world, int x, int z) {
      int y = world.getTopSolidOrLiquidBlock(x, z);
      return !world.getBlock(x, y, z).getMaterial().equals(Material.water);
   }
}
