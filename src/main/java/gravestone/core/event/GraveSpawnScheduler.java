package gravestone.core.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import gravestone.tileentity.TileEntityGSGraveStone;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import net.minecraftforge.event.world.WorldEvent;

/** Processes only spawn-capable graves, distributed across sixteen server ticks. */
public final class GraveSpawnScheduler {
   private static final Int2ObjectOpenHashMap<Buckets> DIMENSIONS = new Int2ObjectOpenHashMap<>();

   public static void track(TileEntityGSGraveStone grave) {
      if (grave.getWorldObj() == null || grave.getWorldObj().isRemote || grave.isPlayerPlaced()
            || !grave.getGraveType().canSpawnMobs()) return;
      int dimension = grave.getWorldObj().provider.dimensionId;
      Buckets buckets = DIMENSIONS.get(dimension);
      if (buckets == null) {
         buckets = new Buckets();
         DIMENSIONS.put(dimension, buckets);
      }
      if (grave.spawnScheduled) return;
      buckets.phases.get(phase(grave)).add(grave);
      grave.spawnScheduled = true;
   }

   public static void untrack(TileEntityGSGraveStone grave) {
      if (!grave.spawnScheduled) return;
      grave.spawnScheduled = false;
      if (grave.getWorldObj() == null) return;
      Buckets buckets = DIMENSIONS.get(grave.getWorldObj().provider.dimensionId);
      if (buckets != null) buckets.phases.get(phase(grave)).remove(grave);
   }

   private static int phase(TileEntityGSGraveStone grave) {
      return (grave.xCoord * 31 + grave.yCoord * 17 + grave.zCoord) & 15;
   }

   @SubscribeEvent
   public void tick(TickEvent.WorldTickEvent event) {
      if (event.side != cpw.mods.fml.relauncher.Side.SERVER || event.phase != TickEvent.Phase.END) return;
      Buckets buckets = DIMENSIONS.get(event.world.provider.dimensionId);
      if (buckets == null) return;
      ArrayList<TileEntityGSGraveStone> graves = buckets.phases.get((int)(event.world.getTotalWorldTime() & 15L));
      // Proximity and weather can change continuously. Sixteen ticks bounds
      // reaction latency while avoiding per-grave checks on every server tick.
      for (int i = graves.size() - 1; i >= 0; --i) {
         TileEntityGSGraveStone grave = graves.get(i);
         if (!grave.isInvalid() && grave.getWorldObj() == event.world) grave.updateScheduledSpawn();
      }
   }

   @SubscribeEvent
   public void unload(WorldEvent.Unload event) {
      if (!event.world.isRemote) DIMENSIONS.remove(event.world.provider.dimensionId);
   }

   private static final class Buckets {
      final ArrayList<ArrayList<TileEntityGSGraveStone>> phases = new ArrayList<>(16);
      Buckets() {
         for (int i = 0; i < 16; ++i) phases.add(new ArrayList<TileEntityGSGraveStone>());
      }
   }
}
