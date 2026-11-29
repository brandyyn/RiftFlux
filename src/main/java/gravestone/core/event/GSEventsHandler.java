package gravestone.core.event;

import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import gravestone.block.BlockGSGraveStone;
import gravestone.block.GraveStoneHelper;
import gravestone.config.GraveStoneConfig;
import gravestone.core.GSMobSpawn;
import gravestone.core.GraveStoneDeathInventory;
import gravestone.core.MobHandler;
import gravestone.core.compatibility.GSCompatibilityWitchery;
import gravestone.core.compatibility.GSCompatibilityTwilightForest;
import gravestone.core.logger.GravesLogger;
import gravestone.entity.monster.EntitySkullCrawler;
import gravestone.entity.monster.EntityWitherSkullCrawler;
import gravestone.entity.monster.EntityZombieSkullCrawler;
import gravestone.item.corpse.CorpseHelper;
import gravestone.structures.catacombs.CatacombsGenerator;
import gravestone.structures.graves.SingleGraveGenerator;
import gravestone.structures.memorials.MemorialGenerator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class GSEventsHandler {
   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public void onEntityLivingDeath(LivingDeathEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         if (GraveStoneConfig.enablePlayerDeathGraves && event.entityLiving instanceof EntityPlayer
               && !GSCompatibilityWitchery.isVampire((EntityPlayer)event.entity, event.source)) {
            GraveStoneDeathInventory.captureConfiguredItems((EntityPlayer)event.entityLiving);
         }

         if (!GraveStoneConfig.generateGravesInLava && event.source.damageType.equals("lava")) {
            return;
         }

         if (GraveStoneConfig.enablePlayerDeathGraves && GraveStoneConfig.generatePlayerGraves && event.entityLiving instanceof EntityPlayer && !GSCompatibilityWitchery.isVampire((EntityPlayer)event.entity, event.source)) {
            GraveStoneHelper.createPlayerGrave((EntityPlayer)event.entity, event, MobHandler.getAndRemoveSpawnTime(event.entity));
         } else {
            if (GraveStoneConfig.generateVillagerGraves && event.entity instanceof EntityVillager) {
               GraveStoneHelper.createGrave(event.entity, event, CorpseHelper.createCorpse(event.entityLiving), BlockGSGraveStone.EnumGraveType.PLAYER_GRAVES, true, MobHandler.getAndRemoveSpawnTime(event.entity));
               return;
            }

            if (GraveStoneConfig.generatePetGraves && PetRosterService.isOwnedPetAtDeath(event.entityLiving)) {
               GraveStoneHelper.createPetGrave(event.entityLiving, event, MobHandler.getAndRemoveSpawnTime(event.entity));
               return;
            }
         }

         if (GraveStoneConfig.spawnSkullCrawlersAtMobsDeath) {
            if (event.entity instanceof EntitySkeleton) {
               if (GSMobSpawn.isWitherSkeleton((EntitySkeleton)event.entity)) {
                  GSMobSpawn.spawnCrawler(event.entity, new EntityWitherSkullCrawler(event.entity.worldObj));
               } else {
                  GSMobSpawn.spawnCrawler(event.entity, new EntitySkullCrawler(event.entity.worldObj));
               }

               return;
            }

            if (event.entity instanceof EntityZombie) {
               GSMobSpawn.spawnCrawler(event.entity, new EntityZombieSkullCrawler(event.entity.worldObj));
            }
         }
      }

   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onCapturedPetDrops(LivingDropsEvent event) {
      if (!event.entityLiving.worldObj.isRemote
            && CorpseHelper.wasCaptured(event.entityLiving)) {
         // The corpse owns the complete inventory snapshot. Clearing at HIGHEST
         // is insufficient: later equipment handlers can repopulate the drop list.
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onPlayerClone(PlayerEvent.Clone event) {
      if (!event.entityPlayer.worldObj.isRemote) {
         gravestone.core.GravePlayerIndex.remove(event.original);
         gravestone.core.GravePlayerIndex.update(event.entityPlayer);
      }
      if (event.wasDeath && FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         GraveStoneDeathInventory.restoreConfiguredItems(event.original, event.entityPlayer);
         GSCompatibilityTwilightForest.clearCharmHandling(event.original);
         GSCompatibilityTwilightForest.clearCharmHandling(event.entityPlayer);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onPlayerDrops(PlayerDropsEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         for (ItemStack stack : GraveStoneDeathInventory.takeExtractedDeathItems(event.entityPlayer)) {
            event.drops.add(new EntityItem(event.entityPlayer.worldObj, event.entityPlayer.posX,
                  event.entityPlayer.posY, event.entityPlayer.posZ, stack));
         }
      }
   }

   @SubscribeEvent
   public void entityJoinWorldEvent(EntityJoinWorldEvent event) {
      if (!event.world.isRemote) {
         if (event.entity instanceof EntityPlayer) {
            gravestone.core.GravePlayerIndex.update((EntityPlayer)event.entity);
         }
         Entity entity = event.entity;
         if (GraveStoneConfig.generateVillagerGraves && entity instanceof EntityVillager
               || GraveStoneConfig.generatePetGraves && entity instanceof EntityLivingBase
                  && PetRosterService.isOwnedPet((EntityLivingBase)entity)) {
            MobHandler.setMobSpawnTime(event.entity);
         }

      }
   }

   @SubscribeEvent
   public void worldLoading(Load event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         if (event.world.provider.dimensionId == 0) {
            MobHandler.clearCache();
            // Spawn times are shared across dimensions and saved by the overworld.
            MobHandler.loadMobsSpawnTime(event.world);
            GravesLogger.setWorldDirectory(event.world.getSaveHandler().getWorldDirectory());
         }
      }
   }

   @SubscribeEvent
   public void worldSaving(Save event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()
            && event.world.provider.dimensionId == 0) {
         MobHandler.saveMobsSpawnTime(event.world);
      }
   }

   @SubscribeEvent
   public void worldUnloading(Unload event) {
      if (!event.world.isRemote) {
         gravestone.core.GravePlayerIndex.unload(event.world.provider.dimensionId);
         CatacombsGenerator.unloadDimension(event.world.provider.dimensionId);
         MemorialGenerator.unloadDimension(event.world.provider.dimensionId);
         SingleGraveGenerator.unloadDimension(event.world.provider.dimensionId);
      }
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()
            && event.world.provider.dimensionId == 0) {
         MobHandler.saveMobsSpawnTime(event.world);
         MobHandler.clearCache();
         SingleGraveGenerator.clearStructureCache();
         MemorialGenerator.clearStructureCache();
         CatacombsGenerator.clearStructureCache();
      }
   }
}
