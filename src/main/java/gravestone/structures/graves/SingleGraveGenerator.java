package gravestone.structures.graves;

import gravestone.config.GraveStoneConfig;
import gravestone.structures.GSStructureGenerator;
import gravestone.structures.PersistentStructureIndex;
import gravestone.structures.catacombs.CatacombsGenerator;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

public class SingleGraveGenerator implements GSStructureGenerator {
   private static SingleGraveGenerator instance;
   public static final double CHANCE = 0.1D;
   public static final byte RANGE = 100;
   // Saved per dimension so the spacing rule survives restarts.
   private static final PersistentStructureIndex STRUCTURE_INDEX = new PersistentStructureIndex("riftflux_gravestone_single_graves", RANGE);

   private SingleGraveGenerator() {
      instance = this;
   }

   public static SingleGraveGenerator getInstance() {
      return instance == null ? new SingleGraveGenerator() : instance;
   }

   public boolean generate(World world, Random rand, int x, int z, double chance, boolean isCommand) {
      if (isCommand || GraveStoneConfig.generateSingleGraves && canSpawnStructureAtCoords(world, x, z, chance)) {
         if (!isCommand) {
            x += 7;
            z += 7;
         }

         (new ComponentGSSingleGrave(rand.nextInt(4), rand, x, z)).addComponentParts(world, rand);
         STRUCTURE_INDEX.record(world, x, z);
         return true;
      } else {
         return false;
      }
   }

   protected static boolean canSpawnStructureAtCoords(World world, int x, int z, double chance) {
      return chance < 0.1D && isBiomeAllowed(world, x, z) && noAnyInRange(world, x, z);
   }

   protected static boolean isBiomeAllowed(World world, int x, int z) {
      BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
      return !BiomeDictionary.isBiomeOfType(biome, Type.WATER)
            && (GraveStoneConfig.generateGravesInMushroomBiomes
                  || !BiomeDictionary.isBiomeOfType(biome, Type.MUSHROOM));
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
}
