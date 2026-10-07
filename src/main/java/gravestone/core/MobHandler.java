package gravestone.core;

import com.google.common.io.Files;
import gravestone.core.logger.GSLogger;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class MobHandler {
   public static final String MOBS_SPAWN_TIME_FILE_NAME = "mobsSpawnTime.gs";
   public static final String MOBS_SPAWN_TIME_BACKUP_FILE_NAME = "mobsSpawnTimeBackup.gs";
   private static final Object2LongOpenHashMap<UUID> mobsSpawnTime = new Object2LongOpenHashMap<UUID>();
   private static boolean dirty;
   private static boolean recoveredFromBackup;
   static {
      mobsSpawnTime.defaultReturnValue(Long.MIN_VALUE);
   }

   public static void clearCache() {
      mobsSpawnTime.clear();
      dirty = false;
      recoveredFromBackup = false;
   }

   public static void clearMobsSpawnTime(Entity entity) {
      if (mobsSpawnTime.removeLong(entity.getUniqueID()) != Long.MIN_VALUE) {
         dirty = true;
      }
   }

   public static long getAndRemoveSpawnTime(Entity entity) {
      long time = mobsSpawnTime.removeLong(entity.getUniqueID());
      if (time != Long.MIN_VALUE) {
         dirty = true;
         return time;
      } else {
         return entity.worldObj.getWorldTime();
      }
   }

   public static long getMobSpawnTime(Entity entity) {
      UUID key = entity.getUniqueID();
      long time = mobsSpawnTime.getLong(key);
      if (time == Long.MIN_VALUE) {
         time = entity.worldObj.getWorldTime();
         mobsSpawnTime.put(key, time);
         dirty = true;
      }

      return time;
   }

   public static void setMobSpawnTime(Entity entity) {
      UUID key = entity.getUniqueID();
      if (mobsSpawnTime.getLong(key) == Long.MIN_VALUE) {
         mobsSpawnTime.put(key, entity.worldObj.getWorldTime());
         dirty = true;
      }

   }

   public static void loadMobsSpawnTime(World world) {
      try {
         File file = new File(world.getSaveHandler().getWorldDirectory(), "mobsSpawnTime.gs");
         File backup = new File(world.getSaveHandler().getWorldDirectory(), "mobsSpawnTimeBackup.gs");
         NBTTagCompound data = null;
         boolean save = false;
         boolean primaryExists = file.exists();
         if (primaryExists) {
            data = getDataFromFile(file);
         }

         // An empty compound is valid when no pets or villagers are tracked.
         // A world without either file simply has no saved spawn times yet.
         if (data == null) {
            if (primaryExists) {
               GSLogger.logError("Could not read mobs spawn time data.");
            }
            if (backup.exists()) {
               GSLogger.logInfo("Loading mobs spawn time backup data.");
               data = getDataFromFile(backup);
               save = data != null;
            }
         }

         if (data != null) {
            for(Object tagNameObject : data.func_150296_c()) {
               String tagName = (String)tagNameObject;
               mobsSpawnTime.put(UUID.fromString(tagName), data.getLong(tagName));
            }

            if (save) {
               dirty = true;
               // Repair on the next save, outside world loading. Preserve the
               // good backup until the recovered data has been written.
               recoveredFromBackup = true;
            }
         }
      } catch (Exception var8) {
         GSLogger.logError("Error loading mobs spawn time");
         var8.printStackTrace();
      }

   }

   public static void saveMobsSpawnTime(World world) {
      if (world != null && !world.isRemote && mobsSpawnTime != null && dirty) {
         try {
            File file = new File(world.getSaveHandler().getWorldDirectory(), "mobsSpawnTime.gs");
            File backup = new File(world.getSaveHandler().getWorldDirectory(), "mobsSpawnTimeBackup.gs");
            if (!recoveredFromBackup && file.exists()) {
               try {
                  Files.copy(file, backup);
               } catch (Exception var7) {
                  GSLogger.logError("Could not backup old spawn time file");
               }
            }

            try {
               if (file != null) {
                  NBTTagCompound data = new NBTTagCompound();

                  for(Object2LongMap.Entry<UUID> entry : mobsSpawnTime.object2LongEntrySet()) {
                     if (entry != null) {
                        data.setLong(entry.getKey().toString(), entry.getLongValue());
                     }
                  }

                  try (FileOutputStream fileoutputstream = new FileOutputStream(file)) {
                     CompressedStreamTools.writeCompressed(data, fileoutputstream);
                  }
                  dirty = false;
                  recoveredFromBackup = false;
               }
            } catch (Exception var8) {
               GSLogger.logError("Could not save spawn time file");
               var8.printStackTrace();
               if (file.exists()) {
                  try {
                     file.delete();
                  } catch (Exception var6) {
                  }
               }
            }
         } catch (Exception var9) {
            GSLogger.logError("Error saving mobs spawn time");
            var9.printStackTrace();
         }
      }

   }

   private static NBTTagCompound getDataFromFile(File file) {
      NBTTagCompound data = null;

      try (FileInputStream fileinputstream = new FileInputStream(file)) {
         data = CompressedStreamTools.readCompressed(fileinputstream);
      } catch (IOException var3) {
         var3.printStackTrace();
      }

      return data;
   }
}
