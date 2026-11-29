package gravestone.core;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap2D;
import com.voidsrift.riftflux.spawning.CurseCapHolder;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Server player proximity shared by grave spawners, updated on player lifecycle and movement. */
public final class GravePlayerIndex {
   private static final Int2ObjectOpenHashMap<HashMap2D<ArrayList<EntityPlayer>>> DIMENSIONS = new Int2ObjectOpenHashMap<>();
   private static final Reference2ObjectOpenHashMap<EntityPlayer, Position> PLAYERS = new Reference2ObjectOpenHashMap<>();

   private GravePlayerIndex() {}

   public static void update(EntityPlayer player) {
      if (player.worldObj.isRemote) return;
      int dimension = player.worldObj.provider.dimensionId;
      int x = MathHelper.floor_double(player.posX) >> 4;
      int z = MathHelper.floor_double(player.posZ) >> 4;
      Position previous = PLAYERS.get(player);
      if (previous != null && previous.dimension == dimension && previous.x == x && previous.z == z) return;
      remove(player);
      HashMap2D<ArrayList<EntityPlayer>> chunks = DIMENSIONS.get(dimension);
      if (chunks == null) {
         chunks = new HashMap2D<>();
         DIMENSIONS.put(dimension, chunks);
      }
      ArrayList<EntityPlayer> players = chunks.get(x, z);
      if (players == null) {
         players = new ArrayList<>();
         chunks.put(x, z, players);
      }
      players.add(player);
      PLAYERS.put(player, new Position(dimension, x, z));
   }

   public static void remove(EntityPlayer player) {
      Position position = PLAYERS.remove(player);
      if (position == null) return;
      HashMap2D<ArrayList<EntityPlayer>> chunks = DIMENSIONS.get(position.dimension);
      ArrayList<EntityPlayer> players = chunks.get(position.x, position.z);
      players.remove(player);
      if (players.isEmpty()) chunks.remove(position.x, position.z);
      if (chunks.isEmpty()) DIMENSIONS.remove(position.dimension);
   }

   public static void unload(int dimension) {
      DIMENSIONS.remove(dimension);
      Iterator<Position> positions = PLAYERS.values().iterator();
      while (positions.hasNext()) {
         if (positions.next().dimension == dimension) positions.remove();
      }
   }

   public static boolean anyInRange(World world, double x, double y, double z, int range) {
      return anyInRange(world, x, y, z, range, false);
   }

   public static boolean anyCursedInRange(World world, double x, double y, double z, int range) {
      return anyInRange(world, x, y, z, range, true);
   }

   private static boolean anyInRange(World world, double x, double y, double z, int range, boolean cursedOnly) {
      HashMap2D<ArrayList<EntityPlayer>> chunks = DIMENSIONS.get(world.provider.dimensionId);
      if (chunks == null) return false;
      int minX = MathHelper.floor_double(x - range) >> 4;
      int maxX = MathHelper.floor_double(x + range) >> 4;
      int minZ = MathHelper.floor_double(z - range) >> 4;
      int maxZ = MathHelper.floor_double(z + range) >> 4;
      double distanceSquared = (double)range * range;
      for (int cx = minX; cx <= maxX; ++cx) {
         for (int cz = minZ; cz <= maxZ; ++cz) {
            ArrayList<EntityPlayer> players = chunks.get(cx, cz);
            if (players == null) continue;
            for (int i = 0; i < players.size(); ++i) {
               EntityPlayer player = players.get(i);
               if (player.worldObj == world
                     && (!cursedOnly || player instanceof CurseCapHolder
                           && ((CurseCapHolder) player).riftflux$isCursed() && player.isEntityAlive())
                     && player.getDistanceSq(x, y, z) < distanceSquared) return true;
            }
         }
      }
      return false;
   }

   private static final class Position {
      final int dimension, x, z;
      Position(int dimension, int x, int z) {
         this.dimension = dimension;
         this.x = x;
         this.z = z;
      }
   }
}
