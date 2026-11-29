package gravestone.structures;

import java.util.Arrays;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/**
 * Generated positions of one structure type in one dimension, saved with that dimension so spacing rules survive
 * restarts. Stored in per-world storage, so every dimension keeps its own list under the structure's data name.
 */
public final class StructurePlacementData extends WorldSavedData {
   private static final String TAG_POSITIONS = "Positions";

   /** Flattened x, z pairs in generation order. */
   private int[] positions = new int[0];

   public StructurePlacementData(String name) {
      super(name);
   }

   static StructurePlacementData get(World world, String name) {
      if (world.perWorldStorage == null) {
         return null;
      }
      StructurePlacementData data = (StructurePlacementData)world.perWorldStorage.loadData(StructurePlacementData.class, name);
      if (data == null) {
         data = new StructurePlacementData(name);
         world.perWorldStorage.setData(name, data);
      }
      return data;
   }

   void addTo(StructurePositionIndex index, int dimensionId) {
      for (int i = 0; i + 1 < this.positions.length; i += 2) {
         index.add(dimensionId, this.positions[i], this.positions[i + 1]);
      }
   }

   void record(int x, int z) {
      int length = this.positions.length;
      int[] grown = Arrays.copyOf(this.positions, length + 2);
      grown[length] = x;
      grown[length + 1] = z;
      this.positions = grown;
      this.markDirty();
   }

   @Override
   public void readFromNBT(NBTTagCompound tag) {
      int[] stored = tag.getIntArray(TAG_POSITIONS);
      this.positions = (stored.length & 1) == 0 ? stored : Arrays.copyOf(stored, stored.length - 1);
   }

   @Override
   public void writeToNBT(NBTTagCompound tag) {
      tag.setIntArray(TAG_POSITIONS, this.positions);
   }
}
