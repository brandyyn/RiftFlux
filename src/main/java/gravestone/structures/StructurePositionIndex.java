package gravestone.structures;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap2D;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;

public final class StructurePositionIndex {
   private final int bucketSize;
   private final Int2ObjectOpenHashMap<HashMap2D<List<Position>>> dimensions = new Int2ObjectOpenHashMap<>();

   public StructurePositionIndex(int bucketSize) {
      this.bucketSize = Math.max(1, bucketSize);
   }

   public void add(int dimensionId, int x, int z) {
      HashMap2D<List<Position>> buckets = this.dimensions.get(dimensionId);
      if (buckets == null) {
         buckets = new HashMap2D<>();
         this.dimensions.put(dimensionId, buckets);
      }
      int bucketX = Math.floorDiv(x, this.bucketSize);
      int bucketZ = Math.floorDiv(z, this.bucketSize);
      List<Position> positions = buckets.get(bucketX, bucketZ);
      if (positions == null) {
         positions = new ArrayList<>();
         buckets.put(bucketX, bucketZ, positions);
      }
      positions.add(new Position(x, z));
   }

   public boolean hasInRange(int dimensionId, int x, int z, int range) {
      HashMap2D<List<Position>> buckets = this.dimensions.get(dimensionId);
      if (buckets == null || buckets.isEmpty()) {
         return false;
      }
      int minBucketX = Math.floorDiv(x - range, this.bucketSize);
      int maxBucketX = Math.floorDiv(x + range, this.bucketSize);
      int minBucketZ = Math.floorDiv(z - range, this.bucketSize);
      int maxBucketZ = Math.floorDiv(z + range, this.bucketSize);
      for (int bucketX = minBucketX; bucketX <= maxBucketX; bucketX++) {
         for (int bucketZ = minBucketZ; bucketZ <= maxBucketZ; bucketZ++) {
            List<Position> positions = buckets.get(bucketX, bucketZ);
            if (positions == null) {
               continue;
            }
            for (Position position : positions) {
               if (position.x > x - range && position.x < x + range
                     && position.z > z - range && position.z < z + range) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   public void clear() {
      this.dimensions.clear();
   }

   public void clear(int dimensionId) {
      this.dimensions.remove(dimensionId);
   }
   private static final class Position {
      private final int x;
      private final int z;

      private Position(int x, int z) {
         this.x = x;
         this.z = z;
      }
   }
}
