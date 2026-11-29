package gravestone.tileentity;

import gravestone.block.enums.EnumGraves;
import gravestone.config.GraveStoneConfig;
import gravestone.core.GSMobSpawn;
import gravestone.core.TimeHelper;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.util.MathHelper;
import java.util.List;

public class GSGraveStoneSpawn extends GSSpawner {
   private static final int BASE_DELAY = 600;
   private static final int PLAYER_RANGE = 35;
   private static final int MIN_DELAY = 500;
   private boolean getNewMob = true;
   private long nextSpawnTick = Long.MIN_VALUE;
   private static final int MAX_NEARBY_ENTITIES = 3;
   private static final int SPAWN_RANGE = 1;

   public GSGraveStoneSpawn(TileEntity tileEntity) {
      super(tileEntity, 600);
   }

   protected void clientUpdateLogic() {
   }

   public void updateScheduled() {
      World world = this.tileEntity.getWorldObj();
      long now = world.getTotalWorldTime();
      if (!canSpawnMobs(world) || world.difficultySetting == net.minecraft.world.EnumDifficulty.PEACEFUL
            || !anyPlayerInRange()) {
         if (nextSpawnTick != Long.MIN_VALUE) {
            delay = (int)Math.max(0L, nextSpawnTick - now);
            nextSpawnTick = Long.MIN_VALUE;
         }
         return;
      }
      if (nextSpawnTick == Long.MIN_VALUE) {
         if (delay < 0) updateDelay();
         nextSpawnTick = now + delay;
      }
      if (now < nextSpawnTick) return;
      delay = 0;
      serverUpdateLogic();
      nextSpawnTick = now + delay;
   }

   protected void serverUpdateLogic() {
      if (this.delay == -1) {
         this.updateDelay();
      }

      if (this.delay > 0) {
         --this.delay;
      } else {
         if (this.getNewMob) {
            this.spawnedMob = GSMobSpawn.getMobEntity(this.tileEntity.getWorldObj(), EnumGraves.getByID(((TileEntityGSGraveStone)this.tileEntity).graveType), this.tileEntity.xCoord, this.tileEntity.yCoord, this.tileEntity.zCoord);
            if (this.spawnedMob == null) {
               return;
            }

            this.getNewMob = false;
         }

         if (hasNearbyMobCap()) {
            this.updateDelay();
         } else {
            if (GSMobSpawn.checkChance(this.tileEntity.getWorldObj().rand) && GSMobSpawn.spawnMob(this.tileEntity.getWorldObj(), this.spawnedMob, (double)this.tileEntity.xCoord, (double)this.tileEntity.yCoord, (double)this.tileEntity.zCoord, true)) {
               this.getNewMob = true;
               ((TileEntityGSGraveStone)this.tileEntity).markMobSpawnedThisNight();
            }

            this.updateDelay();
         }
      }
   }

   private boolean hasNearbyMobCap() {
      World world = this.tileEntity.getWorldObj();
      AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(this.tileEntity.xCoord - 1.0D,
            this.tileEntity.yCoord - 4.0D, this.tileEntity.zCoord - 2.0D,
            this.tileEntity.xCoord + 2.0D, this.tileEntity.yCoord + 5.0D, this.tileEntity.zCoord + 3.0D);
      Class<?> mobClass = this.spawnedMob.getClass();
      if (!GraveStoneConfig.optimizeGraveSpawning) {
         return world.getEntitiesWithinAABB(mobClass, bounds).size() >= MAX_NEARBY_ENTITIES;
      }
      // Mirror vanilla's entity-radius padding and section bounds, but stop at
      // the cap instead of allocating a result list or visiting more entities.
      int minX = MathHelper.floor_double((bounds.minX - World.MAX_ENTITY_RADIUS) / 16.0D);
      int maxX = MathHelper.floor_double((bounds.maxX + World.MAX_ENTITY_RADIUS) / 16.0D);
      int minZ = MathHelper.floor_double((bounds.minZ - World.MAX_ENTITY_RADIUS) / 16.0D);
      int maxZ = MathHelper.floor_double((bounds.maxZ + World.MAX_ENTITY_RADIUS) / 16.0D);
      int minSection = MathHelper.floor_double((bounds.minY - World.MAX_ENTITY_RADIUS) / 16.0D);
      int maxSection = MathHelper.floor_double((bounds.maxY + World.MAX_ENTITY_RADIUS) / 16.0D);
      int count = 0;
      for (int x = minX; x <= maxX; ++x) {
         for (int z = minZ; z <= maxZ; ++z) {
            if (!world.getChunkProvider().chunkExists(x, z)) continue;
            Chunk chunk = world.getChunkFromChunkCoords(x, z);
            int first = MathHelper.clamp_int(minSection, 0, chunk.entityLists.length - 1);
            int last = MathHelper.clamp_int(maxSection, 0, chunk.entityLists.length - 1);
            for (int section = first; section <= last; ++section) {
               List entities = chunk.entityLists[section];
               for (int i = 0; i < entities.size(); ++i) {
                  Entity entity = (Entity)entities.get(i);
                  if (mobClass.isInstance(entity) && entity.boundingBox.intersectsWith(bounds)
                        && ++count >= MAX_NEARBY_ENTITIES) return true;
               }
            }
         }
      }
      return false;
   }

   protected boolean canSpawnMobs(World world) {
      TileEntityGSGraveStone grave = (TileEntityGSGraveStone)this.tileEntity;
      return !grave.isPlayerPlaced() && !grave.hasSpawnedMobThisNight() && TimeHelper.isGraveSpawnTime(world);
   }

   protected int getPlayerRange() {
      return 35;
   }

   protected int getSpawnRange() {
      return 1;
   }

   protected int getMinDelay() {
      return 500;
   }

   protected int getMaxDelay() {
      return GraveStoneConfig.graveSpawnRate;
   }

   protected Entity getMob() {
      return GSMobSpawn.getMobEntity(this.tileEntity.getWorldObj(), EnumGraves.getByID(((TileEntityGSGraveStone)this.tileEntity).graveType), this.tileEntity.xCoord, this.tileEntity.yCoord, this.tileEntity.zCoord);
   }
}
