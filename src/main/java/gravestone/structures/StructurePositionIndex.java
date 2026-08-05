package gravestone.structures;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StructurePositionIndex {
   private final int bucketSize;
   private final Map<Integer, Map<Long, List<Position>>> dimensions = new HashMap<>();

   public StructurePositionIndex(int bucketSize) {
      this.bucketSize = Math.max(1, bucketSize);
   }

   public void add(int dimensionId, int x, int z) {
      Map<Long, List<Position>> buckets = this.dimensions.get(dimensionId);
      if (buckets == null) {
         buckets = new HashMap<>();
         this.dimensions.put(dimensionId, buckets);
      }
      long key = bucketKey(Math.floorDiv(x, this.bucketSize), Math.floorDiv(z, this.bucketSize));
      List<Position> positions = buckets.get(key);
      if (positions == null) {
         positions = new ArrayList<>();
         buckets.put(key, positions);
      }
      positions.add(new Position(x, z));
   }

   public boolean hasInRange(int dimensionId, int x, int z, int range) {
      Map<Long, List<Position>> buckets = this.dimensions.get(dimensionId);
      if (buckets == null || buckets.isEmpty()) {
         return false;
      }
      int minBucketX = Math.floorDiv(x - range, this.bucketSize);
      int maxBucketX = Math.floorDiv(x + range, this.bucketSize);
      int minBucketZ = Math.floorDiv(z - range, this.bucketSize);
      int maxBucketZ = Math.floorDiv(z + range, this.bucketSize);
      for (int bucketX = minBucketX; bucketX <= maxBucketX; bucketX++) {
         for (int bucketZ = minBucketZ; bucketZ <= maxBucketZ; bucketZ++) {
            List<Position> positions = buckets.get(bucketKey(bucketX, bucketZ));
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

   private static long bucketKey(int x, int z) {
      return ((long)x << 32) ^ (z & 0xFFFFFFFFL);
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
