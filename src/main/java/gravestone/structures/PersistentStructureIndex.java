package gravestone.structures;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.World;

/**
 * Spacing index for one structure type, backed by per-dimension saved data. Generators query it for every generated
 * chunk, so each dimension's saved positions are read into the in-memory index once, on first use after load.
 */
public final class PersistentStructureIndex {
   private final String dataName;
   private final StructurePositionIndex index;
   private final IntOpenHashSet loadedDimensions = new IntOpenHashSet();

   public PersistentStructureIndex(String dataName, int bucketSize) {
      this.dataName = dataName;
      this.index = new StructurePositionIndex(bucketSize);
   }

   public boolean hasInRange(World world, int x, int z, int range) {
      int dimensionId = world.provider.dimensionId;
      this.ensureLoaded(world, dimensionId);
      return this.index.hasInRange(dimensionId, x, z, range);
   }

   public void record(World world, int x, int z) {
      int dimensionId = world.provider.dimensionId;
      this.ensureLoaded(world, dimensionId);
      this.index.add(dimensionId, x, z);
      StructurePlacementData data = StructurePlacementData.get(world, this.dataName);
      if (data != null) {
         data.record(x, z);
      }
   }

   /** Drops one dimension's cached positions; they reload from its saved data on next use. */
   public void unloadDimension(int dimensionId) {
      this.loadedDimensions.remove(dimensionId);
      this.index.clear(dimensionId);
   }

   public void clear() {
      this.loadedDimensions.clear();
      this.index.clear();
   }

   private void ensureLoaded(World world, int dimensionId) {
      if (this.loadedDimensions.add(dimensionId)) {
         StructurePlacementData data = StructurePlacementData.get(world, this.dataName);
         if (data != null) {
            data.addTo(this.index, dimensionId);
         }
      }
   }
}
